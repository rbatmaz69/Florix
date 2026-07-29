package com.florix.launcher.data

import android.view.Display
import android.view.Window
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Asks the system for a 16:9 output mode on the external display, using the public
 * [android.view.WindowManager.LayoutParams.preferredDisplayModeId] (API 23+). No permission,
 * no privileged helper, nothing global.
 *
 * The request rides on a window: it applies to whichever display that window lives on, so it is
 * set on the [com.florix.launcher.display.DesktopPresentation] window. That also makes it
 * inherently safe — when the window goes away the request goes with it. Nothing is persisted,
 * nothing survives a reboot, nothing can be left behind by a crash.
 *
 * Honest limits: this only does something when the monitor is attached as a *real* external
 * display that advertises a 16:9 mode. If Android is merely mirroring the 16:10 panel, the
 * external display has no modes of its own to pick from and this changes nothing — see
 * [DisplayProbe.classify] for how to tell the two apart.
 */
object DisplayModeSwitcher {

    /** Last outcome, shown in the settings UI. */
    var lastResult by mutableStateOf<String?>(null)
        private set

    /** True while a non-default mode is being requested. */
    var modeRequested by mutableStateOf(false)
        private set

    /** Wired up by MainActivity while a Presentation exists, so the settings UI can retry
     *  without unplugging the monitor. Null when nothing is docked. */
    var retryOnLiveWindow: (() -> Unit)? = null
    var resetOnLiveWindow: (() -> Unit)? = null

    /** The 16:9 mode with the largest area, ties broken by the highest refresh rate. */
    fun best169Mode(display: Display): Display.Mode? =
        runCatching {
            display.supportedModes
                .filter {
                    DisplayProbe.ratiosMatch(
                        DisplayProbe.ratioOf(it.physicalWidth, it.physicalHeight),
                        DisplayProbe.RATIO_16_9,
                    )
                }
                .maxWithOrNull(
                    compareBy<Display.Mode> { it.physicalWidth.toLong() * it.physicalHeight }
                        .thenBy { it.refreshRate }
                )
        }.getOrNull()

    /**
     * Requests [mode] for the display [window] is on. Returns false if the window has no
     * attributes yet (nothing is thrown either way).
     */
    fun apply(window: Window?, mode: Display.Mode): Boolean = runCatching {
        val attrs = window?.attributes ?: return false
        attrs.preferredDisplayModeId = mode.modeId
        window.attributes = attrs
        modeRequested = true
        lastResult = "16:9 angefragt: ${mode.physicalWidth}×${mode.physicalHeight} " +
            "@${"%.0f".format(mode.refreshRate)}Hz"
        true
    }.getOrElse {
        lastResult = "Modus-Anfrage fehlgeschlagen: ${it.javaClass.simpleName}"
        false
    }

    /** Hands the mode choice back to the system (modeId 0 = automatic). */
    fun clear(window: Window?): Boolean = runCatching {
        val attrs = window?.attributes ?: return false
        attrs.preferredDisplayModeId = 0
        window.attributes = attrs
        modeRequested = false
        lastResult = "Zurück auf automatische Modus-Wahl"
        true
    }.getOrElse {
        lastResult = "Zurücksetzen fehlgeschlagen: ${it.javaClass.simpleName}"
        false
    }

    /**
     * Convenience for the dock path: picks the best 16:9 mode for [display] and requests it.
     * Reports why nothing happened when there is nothing to pick.
     */
    fun tryApply(display: Display, window: Window?): Boolean {
        val mode = best169Mode(display)
        if (mode == null) {
            val count = runCatching { display.supportedModes.size }.getOrDefault(0)
            lastResult = if (count <= 1)
                "Kein 16:9-Modus wählbar — der Monitor meldet nur einen festen Modus " +
                    "(typisch beim Spiegeln). Ohne Systemrechte nicht änderbar."
            else "Kein 16:9-Modus unter den $count angebotenen Modi."
            return false
        }
        val current = runCatching { display.mode }.getOrNull()
        if (current != null && current.modeId == mode.modeId) {
            lastResult = "Bereits ${mode.physicalWidth}×${mode.physicalHeight} — nichts zu tun."
            modeRequested = true
            return true
        }
        return apply(window, mode)
    }
}
