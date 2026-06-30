package com.florix.launcher.display

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.ui.DesktopRoot
import com.florix.launcher.ui.theme.FlorixTheme

/**
 * Renders the full Florix desktop on the external (USB-C) display. It hosts a
 * [ComposeView], sharing the activity's [LauncherViewModel] so the phone surface
 * and the monitor stay in sync. The ViewTree owners must be wired manually since
 * a Presentation's window is detached from the activity's view tree.
 */
class DesktopPresentation(
    private val activity: ComponentActivity,
    display: Display,
    private val vm: LauncherViewModel,
) : Presentation(activity, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(activity)
            setViewTreeViewModelStoreOwner(activity)
            setViewTreeSavedStateRegistryOwner(activity)
            setContent {
                FlorixTheme(dark = vm.dark, accent = vm.accent) {
                    DesktopRoot(vm, desktopModeActive = true)
                }
            }
        }
        setContentView(composeView)
    }
}
