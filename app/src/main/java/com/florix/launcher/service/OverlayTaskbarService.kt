package com.florix.launcher.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.florix.launcher.MainActivity
import com.florix.launcher.R
import com.florix.launcher.data.FlorixState
import com.florix.launcher.ui.desktop.OverlayTaskbar
import com.florix.launcher.ui.theme.FlorixTheme

/**
 * Hosts the floating DeX-style taskbar as a [WindowManager] overlay
 * (`TYPE_APPLICATION_OVERLAY`) so it stays visible on top of any foregrounded app
 * while docked. Runs as a foreground service since it must outlive MainActivity
 * being stopped. Started/stopped only from [MainActivity.syncExternalDisplay] —
 * it does not watch displays itself, to avoid a second source of truth.
 *
 * A bare [android.app.Service] has no [androidx.lifecycle.LifecycleOwner],
 * [ViewModelStoreOwner], or [SavedStateRegistryOwner] — all required by
 * `ComposeView.setContent`. [LifecycleService] supplies the first; the other two
 * are wired manually here, the same workaround already used for the external
 * display's [com.florix.launcher.display.DesktopPresentation] (which borrows the
 * Activity's owners instead, since its window is also detached from the Activity
 * view tree — here we can't borrow the Activity since this Service must outlive it).
 */
class OverlayTaskbarService : LifecycleService(), ViewModelStoreOwner, SavedStateRegistryOwner {

    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore = ViewModelStore()

    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(null)
        startForegroundNotification()
        addOverlayView()
    }

    override fun onDestroy() {
        removeOverlayView()
        viewModelStore.clear()
        super.onDestroy()
    }

    private fun addOverlayView() {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.BOTTOM }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@OverlayTaskbarService)
            setViewTreeViewModelStoreOwner(this@OverlayTaskbarService)
            setViewTreeSavedStateRegistryOwner(this@OverlayTaskbarService)
            setContent {
                FlorixTheme(dark = FlorixState.dark, accent = FlorixState.accent) {
                    OverlayTaskbar()
                }
            }
        }
        overlayView = view
        // OEMs (MIUI etc.) can refuse the overlay window even when canDrawOverlays()
        // reports granted — degrade to "no floating taskbar" instead of crashing.
        runCatching { wm.addView(view, params) }
            .onFailure {
                Log.w("Florix", "Failed to add overlay taskbar window", it)
                overlayView = null
                stopSelf()
            }
    }

    private fun removeOverlayView() {
        val view = overlayView ?: return
        runCatching { windowManager?.removeView(view) }
        overlayView = null
    }

    private fun startForegroundNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Desktop taskbar", NotificationManager.IMPORTANCE_MIN)
        )
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Florix desktop taskbar active")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()
        ServiceCompat.startForeground(this, NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
    }

    companion object {
        private const val CHANNEL_ID = "florix_overlay_taskbar"
        private const val NOTIF_ID = 1001

        /** No-ops if the overlay permission isn't granted; safe to call repeatedly. */
        fun startIfPermitted(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            ContextCompat.startForegroundService(context, Intent(context, OverlayTaskbarService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayTaskbarService::class.java))
        }
    }
}
