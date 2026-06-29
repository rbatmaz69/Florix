package com.florix.launcher

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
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
import com.florix.launcher.display.DesktopPresentation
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
        displayManager.registerDisplayListener(displayListener, null)
        syncExternalDisplay()
    }

    override fun onPause() {
        super.onPause()
        displayManager.unregisterDisplayListener(displayListener)
    }

    override fun onDestroy() {
        super.onDestroy()
        presentation?.dismiss()
        presentation = null
    }

    private fun externalDisplay(): Display? {
        val presentations = displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        if (presentations.isNotEmpty()) return presentations.first()
        return displayManager.displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }
    }

    private fun syncExternalDisplay() {
        val ext = externalDisplay()
        if (ext != null) {
            if (presentation?.display?.displayId != ext.displayId) {
                presentation?.dismiss()
                presentation = DesktopPresentation(this, ext, vm).also { it.show() }
            }
            externalActive = true
        } else {
            presentation?.dismiss()
            presentation = null
            externalActive = false
        }
    }
}
