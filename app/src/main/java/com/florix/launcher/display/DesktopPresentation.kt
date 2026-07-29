package com.florix.launcher.display

import android.app.Presentation
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
import android.view.Display
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.DisplayModeSwitcher
import com.florix.launcher.data.DiagLog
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

        // Ask the monitor for a 16:9 output mode. preferredDisplayModeId applies to the display
        // this window lives on, and dies with the window — nothing to clean up later.
        DisplayModeSwitcher.tryApply(display, window)
        DisplayModeSwitcher.lastResult?.let { DiagLog.log(it) }

        // Bridges taps from the phone's touchpad surface into real touch
        // events on this window, so the existing clickable composables
        // (Start menu, icons, taskbar...) react exactly as if tapped directly.
        vm.onRemoteTap = { xDp, yDp ->
            val density = context.resources.displayMetrics.density
            val xPx = xDp * density
            val yPx = yDp * density
            val t = SystemClock.uptimeMillis()
            val down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, xPx, yPx, 0)
            val up = MotionEvent.obtain(t, t + 10, MotionEvent.ACTION_UP, xPx, yPx, 0)
            composeView.dispatchTouchEvent(down)
            composeView.dispatchTouchEvent(up)
            down.recycle()
            up.recycle()
        }
        setOnDismissListener {
            vm.onRemoteTap = null
            vm.cursorVisible = false
        }
    }
}
