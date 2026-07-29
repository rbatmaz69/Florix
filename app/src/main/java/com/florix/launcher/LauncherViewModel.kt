package com.florix.launcher

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import com.florix.launcher.data.FlorixState
import com.florix.launcher.data.InstalledApp
import com.florix.launcher.model.AppKind
import com.florix.launcher.model.Toggles
import com.florix.launcher.model.WinRect
import com.florix.launcher.model.WindowState
import com.florix.launcher.model.RunningApp
import com.florix.launcher.model.SnapZone
import com.florix.launcher.model.appById
import com.florix.launcher.ui.theme.Accent
import kotlin.math.max
import kotlin.math.min

/**
 * Single source of truth for the whole Florix desktop — a port of the mockup's
 * component `state` + methods (Desktop Mode Launcher.dc.html, lines 414-550).
 * One instance is shared between the on-phone surface and the external-display
 * Presentation so both stay in sync.
 *
 * Geometry units are dp (the work area measures itself in dp at runtime).
 */
class LauncherViewModel : ViewModel() {

    // --- appearance (process-scoped so the overlay taskbar's Service can match the theme) ---
    var dark: Boolean
        get() = FlorixState.dark
        set(value) { FlorixState.dark = value }
    var accent: Accent
        get() = FlorixState.accent
        set(value) { FlorixState.accent = value }

    /** Draws a frame + corner marks on the desktop. If they touch the monitor's physical
     *  edges, Android is already filling the screen and any remaining bars come from the
     *  monitor's own scaler — see plan ich-m-chte-wenn-ich-lexical-pixel.md. */
    var showDisplayMarkers by mutableStateOf(false)

    // --- overlays ---
    var startOpen by mutableStateOf(false)
    var quickOpen by mutableStateOf(false)
    var taskView by mutableStateOf(false)
    var ctx by mutableStateOf<Offset?>(null)

    // --- drawer ---
    var query by mutableStateOf("")
    var category by mutableStateOf("All")

    // --- work area geometry ---
    var areaW by mutableStateOf(1280f)
    var areaH by mutableStateOf(680f)

    // --- full screen geometry (areaW/areaH exclude the taskbar strip; the
    // cursor needs to be able to reach the whole screen, taskbar included) ---
    var screenW by mutableStateOf(1280f)
    var screenH by mutableStateOf(744f)

    // --- phone-as-touchpad: cursor lives in desktop dp space, shared between
    // the PhoneCompanion touchpad surface and DesktopRoot's cursor indicator ---
    var cursorPos by mutableStateOf(Offset(screenW / 2, screenH / 2))
    var cursorVisible by mutableStateOf(false)
    var onRemoteTap: ((Float, Float) -> Unit)? = null

    // --- real installed apps (DeX step 1), process-scoped via FlorixState (DeX step 2) ---
    var installedApps: List<InstalledApp>
        get() = FlorixState.installedApps
        set(value) { FlorixState.installedApps = value }
    var favorites: List<String>  // pinned package names
        get() = FlorixState.favorites
        set(value) { FlorixState.favorites = value }

    fun appByPackage(pkg: String): InstalledApp? = FlorixState.appByPackage(pkg)

    // --- windowing (used by Florix's own built-in screens; real apps launch externally) ---
    // maxZ is process-scoped via FlorixState so it stays shared with real-app windows,
    // which AppRepository.launchApp tracks without going through this ViewModel.
    var maxZ: Int
        get() = FlorixState.maxZ
        set(value) { FlorixState.maxZ = value }
    var snapFor by mutableStateOf<String?>(null)
    var snapPreview by mutableStateOf<SnapZone?>(null)
    val windows = mutableStateListOf<WindowState>()

    // --- settings / quick settings ---
    var settingsTab by mutableStateOf("Display")
    var brightness by mutableStateOf(78f)
    var volume by mutableStateOf(62f)
    var toggles by mutableStateOf(Toggles())

    // --- clock ---
    var now by mutableStateOf(System.currentTimeMillis())

    val battery = 64

    fun topZ(): Int = max(windows.maxOfOrNull { it.z } ?: 0, FlorixState.runningApps.maxOfOrNull { it.z } ?: 0)

    private fun replace(id: String, transform: (WindowState) -> WindowState) {
        val i = windows.indexOfFirst { it.id == id }
        if (i >= 0) windows[i] = transform(windows[i])
    }

    fun focusWin(id: String) {
        maxZ += 1
        replace(id) { it.copy(z = maxZ) }
    }

    fun minimize(id: String) = replace(id) { it.copy(min = true) }

    fun closeWin(id: String) {
        windows.removeAll { it.id == id }
        snapFor = null
    }

    fun toggleMax(id: String) {
        maxZ += 1
        snapFor = null
        replace(id) { w ->
            if (w.max) {
                val p = w.prev
                if (p != null) w.copy(x = p.x, y = p.y, w = p.w, h = p.h, max = false, z = maxZ)
                else w.copy(max = false, z = maxZ)
            } else {
                w.copy(
                    prev = WinRect(w.x, w.y, w.w, w.h),
                    x = 0f, y = 0f, w = areaW, h = areaH, max = true, z = maxZ,
                )
            }
        }
    }

    fun geomFor(zone: SnapZone, W: Float = areaW, H: Float = areaH): WinRect = when (zone) {
        SnapZone.Left -> WinRect(0f, 0f, W / 2, H)
        SnapZone.Right -> WinRect(W / 2, 0f, W / 2, H)
        SnapZone.Full -> WinRect(0f, 0f, W, H)
        SnapZone.TL -> WinRect(0f, 0f, W / 2, H / 2)
        SnapZone.TR -> WinRect(W / 2, 0f, W / 2, H / 2)
        SnapZone.BL -> WinRect(0f, H / 2, W / 2, H / 2)
        SnapZone.BR -> WinRect(W / 2, H / 2, W / 2, H / 2)
    }

    fun snapWin(id: String, zone: SnapZone) {
        val g = geomFor(zone)
        maxZ += 1
        snapFor = null
        replace(id) { it.copy(x = g.x, y = g.y, w = g.w, h = g.h, max = false, z = maxZ) }
    }

    private fun defGeom(kind: AppKind): Pair<Float, Float> {
        val (w, h) = when (kind) {
            AppKind.Settings -> 760f to 540f
        }
        return min(w, areaW - 40f) to min(h, areaH - 40f)
    }

    fun openApp(id: String) {
        startOpen = false
        val ex = windows.firstOrNull { it.app == id }
        maxZ += 1
        if (ex != null) {
            replace(ex.id) { it.copy(min = false, z = maxZ) }
            return
        }
        val app = appById(id)
        val (gw, gh) = defGeom(app.kind)
        val n = windows.size
        val x = max(20f, min(70f + n * 36f, areaW - gw - 30f))
        val y = max(20f, min(56f + n * 30f, areaH - gh - 30f))
        windows.add(
            WindowState("w" + System.currentTimeMillis(), id, x, y, gw, gh, maxZ)
        )
    }

    fun taskClick(id: String) {
        val ex = windows.firstOrNull { it.app == id }
        if (ex == null) { openApp(id); return }
        val top = topZ()
        when {
            ex.min -> { maxZ += 1; replace(ex.id) { it.copy(min = false, z = maxZ) } }
            ex.z == top -> minimize(ex.id)
            else -> focusWin(ex.id)
        }
    }

    // --- live drag / resize (driven by gesture handlers in WindowFrame) ---
    fun moveWindow(id: String, x: Float, y: Float) {
        val nx = x.coerceIn(-200f, areaW - 120f)
        val ny = y.coerceIn(0f, areaH - 44f)
        replace(id) { it.copy(x = nx, y = ny) }
    }

    fun resizeWindow(id: String, w: Float, h: Float) {
        replace(id) { it.copy(w = max(340f, w), h = max(240f, h), max = false) }
    }

    fun commitDrag(id: String) {
        val zone = snapPreview
        if (zone != null) snapWin(id, zone)
        snapPreview = null
    }

    // --- windows for real external apps (best-effort placeholders; actual on-screen
    // rendering/size of the foreign app is OS-controlled, see AppRepository.launchApp) ---
    private fun replaceRunning(pkg: String, transform: (RunningApp) -> RunningApp) {
        val i = FlorixState.runningApps.indexOfFirst { it.packageName == pkg }
        if (i >= 0) FlorixState.runningApps[i] = transform(FlorixState.runningApps[i])
    }

    fun focusRunning(pkg: String) {
        maxZ += 1
        replaceRunning(pkg) { it.copy(z = maxZ, min = false) }
    }

    fun minimizeRunning(pkg: String) = replaceRunning(pkg) { it.copy(min = true) }

    fun moveRunningWin(pkg: String, x: Float, y: Float) {
        val nx = x.coerceIn(-200f, areaW - 120f)
        val ny = y.coerceIn(0f, areaH - 44f)
        replaceRunning(pkg) { it.copy(x = nx, y = ny) }
    }

    fun resizeRunningWin(pkg: String, w: Float, h: Float) {
        replaceRunning(pkg) { it.copy(w = max(340f, w), h = max(240f, h)) }
    }

    /** Cascade position/size for a freshly launched real app, same offset pattern as openApp(). */
    fun nextCascadePosition(): WinRect {
        val gw = min(560f, areaW - 40f)
        val gh = min(420f, areaH - 40f)
        val n = windows.size + FlorixState.runningApps.size
        val x = max(20f, min(70f + n * 36f, areaW - gw - 30f))
        val y = max(20f, min(56f + n * 30f, areaH - gh - 30f))
        return WinRect(x, y, gw, gh)
    }

    fun tog(key: String) { toggles = toggles.toggled(key) }

    fun closeOverlays() {
        startOpen = false; quickOpen = false; taskView = false; ctx = null
    }
}
