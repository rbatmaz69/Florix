package com.florix.launcher.data

import android.content.Context
import android.hardware.display.DisplayManager
import android.util.DisplayMetrics
import android.view.Display
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Reads the *real* facts about every attached display — no mock data, no guessing.
 *
 * This exists because "the monitor shows black bars" has several possible causes that look
 * identical from the outside (system mirroring, a HyperOS virtual display sized like the
 * internal panel, the monitor's own scaler, or Florix's Presentation simply not being
 * visible). The numbers collected here tell them apart. See plan
 * ich-m-chte-wenn-ich-lexical-pixel.md.
 */
object DisplayProbe {

    /** Aspect ratios compared orientation-independently, so 1920x1080 == 1080x1920. */
    const val RATIO_16_9 = 16f / 9f
    const val RATIO_16_10 = 16f / 10f
    private const val RATIO_TOLERANCE = 0.02f

    fun ratioOf(w: Int, h: Int): Float =
        if (w <= 0 || h <= 0) 0f else max(w, h).toFloat() / min(w, h).toFloat()

    fun ratiosMatch(a: Float, b: Float): Boolean = abs(a - b) < RATIO_TOLERANCE

    fun ratioLabel(w: Int, h: Int): String {
        val r = ratioOf(w, h)
        return when {
            ratiosMatch(r, RATIO_16_9) -> "16:9"
            ratiosMatch(r, RATIO_16_10) -> "16:10"
            ratiosMatch(r, 3f / 2f) -> "3:2"
            ratiosMatch(r, 4f / 3f) -> "4:3"
            ratiosMatch(r, 21f / 9f) -> "21:9"
            else -> String.format("%.2f:1", r)
        }
    }

    data class DisplaySnapshot(
        val id: Int,
        val name: String,
        val flags: Int,
        val state: Int,
        val rotation: Int,
        /** Logical size in px, rotation already applied, *including* any `wm size` override. */
        val realW: Int,
        val realH: Int,
        val densityDpi: Int,
        /** Native panel mode, in the display's NATURAL orientation (not rotated). */
        val modeW: Int,
        val modeH: Int,
        val refreshHz: Float,
        val supportedModes: List<String>,
    ) {
        val isPresentation: Boolean get() = flags and Display.FLAG_PRESENTATION != 0
        val isPrivate: Boolean get() = flags and Display.FLAG_PRIVATE != 0

        /**
         * Heuristic for "this is not a real monitor panel". A physical display over DisplayPort
         * advertises the monitor's EDID modes — usually several. A virtual display (or a mirror
         * surface) has exactly the one mode it was created with.
         */
        val looksVirtual: Boolean get() = supportedModes.size <= 1 || isPrivate

        val logicalRatio: Float get() = ratioOf(realW, realH)
        val modeRatio: Float get() = ratioOf(modeW, modeH)

        /** True when the logical size has a different shape than the panel — the fingerprint
         *  of a forced size or of mirrored content being letterboxed onto this display. */
        val logicalDiffersFromPanel: Boolean
            get() = modeW > 0 && !ratiosMatch(logicalRatio, modeRatio)

        fun describe(): String = buildString {
            append("#$id ${name.take(28)}")
            append(" · ${realW}×${realH} (${ratioLabel(realW, realH)})")
            append(" · ${densityDpi}dpi · rot=$rotation")
            append("\n   mode ${modeW}×${modeH} (${ratioLabel(modeW, modeH)}) @${"%.0f".format(refreshHz)}Hz")
            append(" · modes=${supportedModes.size}")
            append("\n   flags=0x${flags.toString(16)} state=$state")
            if (isPresentation) append(" PRESENTATION")
            if (isPrivate) append(" PRIVATE")
            if (supportedModes.size > 1) append("\n   ${supportedModes.joinToString(", ")}")
        }
    }

    /** Verdict about why the monitor might not be filled, in plain German. */
    enum class Verdict { NO_EXTERNAL, REAL_EXTERNAL_OK, REAL_EXTERNAL_WRONG_MODE, MIRRORED_LETTERBOX, VIRTUAL_FORCED, UNKNOWN }

    data class Diagnosis(val verdict: Verdict, val text: String)

    fun snapshotAll(context: Context): List<DisplaySnapshot> {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        return dm.displays.map { snapshot(it) }
    }

    @Suppress("DEPRECATION")
    fun snapshot(d: Display): DisplaySnapshot {
        val metrics = DisplayMetrics().also { d.getRealMetrics(it) }
        val mode = runCatching { d.mode }.getOrNull()
        return DisplaySnapshot(
            id = d.displayId,
            name = d.name ?: "?",
            flags = d.flags,
            state = d.state,
            rotation = d.rotation,
            realW = metrics.widthPixels,
            realH = metrics.heightPixels,
            densityDpi = metrics.densityDpi,
            modeW = mode?.physicalWidth ?: 0,
            modeH = mode?.physicalHeight ?: 0,
            refreshHz = mode?.refreshRate ?: 0f,
            supportedModes = runCatching {
                d.supportedModes.map { "${it.physicalWidth}×${it.physicalHeight}@${"%.0f".format(it.refreshRate)}" }
            }.getOrDefault(emptyList()),
        )
    }

    /**
     * The VirtualDisplay created by [com.florix.launcher.service.AppMirrorService] also carries
     * FLAG_PRESENTATION, so it would otherwise be picked up as "the monitor". Filter it out.
     */
    fun isFlorixOwnVirtualDisplay(d: Display): Boolean =
        d.name?.contains("FlorixMirror", ignoreCase = true) == true

    /** Picks the real external display: not the default one, not our own mirror surface. */
    fun externalDisplay(context: Context): Display? {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val candidates = dm.displays.filter {
            it.displayId != Display.DEFAULT_DISPLAY && !isFlorixOwnVirtualDisplay(it)
        }
        // Prefer a real presentation-capable display, then anything else that is left.
        return candidates.firstOrNull { it.flags and Display.FLAG_PRESENTATION != 0 }
            ?: candidates.firstOrNull()
    }

    /**
     * Explains the current situation. [presentationWindowPx] is the size the Florix
     * Presentation window actually got (null if no Presentation is showing) — if that is
     * smaller than the display, the window itself is being letterboxed rather than the display.
     */
    fun classify(
        default: DisplaySnapshot,
        external: DisplaySnapshot?,
        presentationWindowPx: Pair<Int, Int>?,
    ): Diagnosis {
        if (external == null) {
            return Diagnosis(
                Verdict.NO_EXTERNAL,
                "Kein externer Bildschirm erkannt. Tablet: ${default.realW}×${default.realH} " +
                    "(${ratioLabel(default.realW, default.realH)})."
            )
        }

        val extRatio = external.logicalRatio
        val defRatio = default.logicalRatio
        val extIs169 = ratiosMatch(extRatio, RATIO_16_9)

        // The window inside the display is the wrong shape -> not a display problem.
        if (presentationWindowPx != null) {
            val (pw, ph) = presentationWindowPx
            if (pw > 0 && ph > 0 && !ratiosMatch(ratioOf(pw, ph), extRatio)) {
                return Diagnosis(
                    Verdict.UNKNOWN,
                    "Das Florix-Fenster (${pw}×${ph}, ${ratioLabel(pw, ph)}) füllt das Display " +
                        "(${external.realW}×${external.realH}) nicht aus — die Balken kommen vom " +
                        "Fenster, nicht vom Display."
                )
            }
        }

        if (external.looksVirtual) {
            return Diagnosis(
                Verdict.VIRTUAL_FORCED,
                "Der Monitor hängt nicht als echtes externes Display, sondern als virtuelle Fläche " +
                    "(${external.name}, ${external.realW}×${external.realH} = " +
                    "${ratioLabel(external.realW, external.realH)}, nur ein fester Modus). " +
                    "Die echten Monitor-Modi sind damit unsichtbar und nicht umschaltbar. " +
                    "Ohne Systemrechte ist daran nichts zu ändern — Abhilfe nur über das " +
                    "Monitor-OSD (Aspect → Fill)."
            )
        }

        if (ratiosMatch(extRatio, defRatio) && !ratiosMatch(defRatio, RATIO_16_9)) {
            return Diagnosis(
                Verdict.MIRRORED_LETTERBOX,
                "Das externe Display hat exakt das Format des Tablets " +
                    "(${ratioLabel(external.realW, external.realH)}) — der Monitor spiegelt also " +
                    "nur und stellt das Bild deshalb mit Balken dar. Eine normale App kann das " +
                    "nicht auflösen: Abhilfe über das Monitor-OSD (Aspect → Fill) oder ein Gerät " +
                    "mit echtem Zweitbildschirm-Modus."
            )
        }

        if (extIs169) {
            return Diagnosis(
                Verdict.REAL_EXTERNAL_OK,
                "Das externe Display meldet bereits 16:9 (${external.realW}×${external.realH}). " +
                    "Falls trotzdem Balken zu sehen sind, skaliert der Monitor selbst — " +
                    "dann hilft nur dessen OSD-Einstellung (Aspect → Fill)."
            )
        }

        val has169Mode = external.supportedModes.any { m ->
            val parts = m.substringBefore('@').split('×')
            parts.size == 2 && ratiosMatch(
                ratioOf(parts[0].toIntOrNull() ?: 0, parts[1].toIntOrNull() ?: 0), RATIO_16_9
            )
        }
        return Diagnosis(
            Verdict.REAL_EXTERNAL_WRONG_MODE,
            "Externes Display: ${external.realW}×${external.realH} " +
                "(${ratioLabel(external.realW, external.realH)}), Panel-Mode ${external.modeW}×${external.modeH}. " +
                if (has169Mode) "Ein 16:9-Modus wird angeboten." else "Kein 16:9-Modus in der Modusliste."
        )
    }

}
