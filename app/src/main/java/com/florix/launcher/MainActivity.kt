package com.florix.launcher

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.util.Log
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.florix.launcher.data.AppRepository
import com.florix.launcher.data.DiagLog
import com.florix.launcher.data.DisplayModeSwitcher
import com.florix.launcher.data.DisplayProbe
import com.florix.launcher.data.FlorixState
import com.florix.launcher.display.DesktopPresentation
import com.florix.launcher.service.OverlayTaskbarService
import com.florix.launcher.ui.DesktopRoot
import com.florix.launcher.ui.PhoneCompanion
import com.florix.launcher.ui.theme.FlorixTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val vm: LauncherViewModel by viewModels()
    private lateinit var displayManager: DisplayManager
    private var presentation: DesktopPresentation? = null

    // True while the desktop is being shown on a connected external display.
    private var externalActive by mutableStateOf(false)

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = syncExternalDisplay()
        override fun onDisplayRemoved(displayId: Int) = syncExternalDisplay()
        override fun onDisplayChanged(displayId: Int) = syncExternalDisplay()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        displayManager = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        // Registered here (not onResume) so an external-display removal is detected
        // promptly even while an externally launched app — not Florix — has focus;
        // the overlay taskbar service's stop-on-undock depends on this.
        displayManager.registerDisplayListener(displayListener, null)
        loadInstalledApps()
        setContent {
            FlorixTheme(dark = vm.dark, accent = vm.accent) {
                // When a monitor is attached, the desktop lives on it (via the
                // Presentation) and the phone shows the companion surface.
                // Otherwise the phone screen itself hosts the desktop.
                if (externalActive) PhoneCompanion(vm) else DesktopRoot(vm)
            }
        }
    }

    /** Load real installed apps off the main thread and publish them to the shared VM. */
    private fun loadInstalledApps() {
        lifecycleScope.launch {
            val apps = withContext(Dispatchers.IO) { AppRepository.loadApps(applicationContext) }
            vm.installedApps = apps
            if (vm.favorites.isEmpty()) {
                vm.favorites = apps.take(7).map { it.packageName }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Also re-checks the overlay permission via syncExternalDisplay() ->
        // startIfPermitted(), so returning from the Settings grant screen starts
        // the service immediately.
        syncExternalDisplay()
    }

    override fun onDestroy() {
        super.onDestroy()
        displayManager.unregisterDisplayListener(displayListener)
        dismissPresentation()
    }

    private fun dismissPresentation() {
        presentation?.dismiss()
        presentation = null
        DisplayModeSwitcher.retryOnLiveWindow = null
        DisplayModeSwitcher.resetOnLiveWindow = null
    }

    /** The monitor — never a Florix-owned virtual display, which also carries
     *  FLAG_PRESENTATION and would otherwise be mistaken for it. */
    private fun externalDisplay(): Display? = DisplayProbe.externalDisplay(this)

    private fun syncExternalDisplay() {
        val ext = externalDisplay()
        if (ext != null) {
            if (presentation?.display?.displayId != ext.displayId) {
                presentation?.dismiss()
                // show() throws InvalidDisplayException if the display vanishes in between —
                // this runs from a DisplayListener callback, so an escape would kill the app.
                presentation = DesktopPresentation(this, ext, vm).also { p ->
                    runCatching { p.show() }.onFailure {
                        Log.w("Florix", "Presentation.show() failed", it)
                        DiagLog.log("Desktop-Fenster auf dem Monitor abgelehnt: ${it.javaClass.simpleName}")
                        presentation = null
                    }
                }
                // Let the settings UI retry the 16:9 mode request on the live window.
                presentation?.let { p ->
                    DisplayModeSwitcher.retryOnLiveWindow = { DisplayModeSwitcher.tryApply(ext, p.window) }
                    DisplayModeSwitcher.resetOnLiveWindow = { DisplayModeSwitcher.clear(p.window) }
                }
            }
            externalActive = true
            FlorixState.externalDisplayId = ext.displayId
            OverlayTaskbarService.startIfPermitted(this)
        } else {
            dismissPresentation()
            externalActive = false
            FlorixState.externalDisplayId = null
            OverlayTaskbarService.stop(this)
        }
    }
}
