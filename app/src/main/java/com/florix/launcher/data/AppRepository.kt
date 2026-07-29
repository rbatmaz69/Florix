package com.florix.launcher.data

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.util.Log
import com.florix.launcher.model.WinRect

/**
 * Reads the device's real launchable apps and launches them. The `<queries>` entry
 * in the manifest makes the LAUNCHER activities visible on Android 11+.
 */
object AppRepository {

    /** All apps that expose a launcher entry, sorted by label, excluding Florix itself. */
    fun loadApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, 0)
        val self = context.packageName

        return resolved.asSequence()
            .mapNotNull { ri ->
                val ai = ri.activityInfo ?: return@mapNotNull null
                if (ai.packageName == self) return@mapNotNull null
                val isSystem = (ai.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                InstalledApp(
                    packageName = ai.packageName,
                    activityName = ai.name,
                    label = ri.loadLabel(pm).toString(),
                    icon = ri.loadIcon(pm),
                    isSystem = isSystem,
                )
            }
            // One entry per package (some apps expose several launcher activities).
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /**
     * Launch an installed app and track it as a window in Florix's desktop UI.
     *
     * [bounds] (dp, in Florix's desktop coordinate space) is passed to the system as a
     * best-effort [ActivityOptions.setLaunchBounds] hint — Android only honors it when the
     * device is already in some multi-window/freeform/desktop-windowing mode; on a normal
     * phone the app still opens fullscreen exactly as before, it's just also tracked here.
     * Florix has no way to embed the foreign app's UI or to terminate its process — "close"
     * (see [FlorixState.untrack]) only removes it from Florix's own tracking.
     *
     * [overrideDisplayId], when set, targets a specific display instead of
     * [FlorixState.externalDisplayId].
     */
    fun launchApp(context: Context, packageName: String, bounds: WinRect? = null, overrideDisplayId: Int? = null) {
        val launch = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launch == null) {
            Log.w("Florix", "No launch intent for $packageName")
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val resolved = FlorixState.runningByPackage(packageName)
        val resolvedBounds = bounds ?: resolved?.let { WinRect(it.x, it.y, it.w, it.h) } ?: WinRect(60f, 50f, 560f, 420f)

        val displayId = overrideDisplayId ?: FlorixState.externalDisplayId

        DiagLog.clear()
        launchWithOptions(context, launch, packageName, resolvedBounds, displayId)
    }

    /**
     * The one and only launch path: public [ActivityOptions] only. Bounds and target display are
     * hints — Android honors them in multi-window/desktop-windowing contexts and silently ignores
     * them otherwise, in which case the app simply opens fullscreen.
     */
    private fun launchWithOptions(context: Context, launch: Intent, packageName: String, resolvedBounds: WinRect, displayId: Int?) {
        val optionsBundle = runCatching {
            val options = ActivityOptions.makeBasic()
            val density = displayDensity(context, displayId)
            options.setLaunchBounds(
                Rect(
                    (resolvedBounds.x * density).toInt(),
                    (resolvedBounds.y * density).toInt(),
                    ((resolvedBounds.x + resolvedBounds.w) * density).toInt(),
                    ((resolvedBounds.y + resolvedBounds.h) * density).toInt(),
                )
            )
            if (displayId != null) options.setLaunchDisplayId(displayId)
            options.toBundle()
        }.getOrNull()

        DiagLog.log(
            if (displayId != null) "Start auf Display $displayId" else "Start auf dem Gerätebildschirm"
        )

        runCatching { context.startActivity(launch, optionsBundle) }
            .onSuccess {
                FlorixState.maxZ += 1
                FlorixState.trackLaunch(packageName, resolvedBounds, FlorixState.maxZ)
            }
            .onFailure {
                Log.w("Florix", "Failed to launch $packageName", it)
                DiagLog.log("Fehler Start: ${it.javaClass.simpleName}")
            }
    }

    private fun displayDensity(context: Context, displayId: Int?): Float {
        if (displayId == null) return context.resources.displayMetrics.density
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display = dm.getDisplay(displayId) ?: return context.resources.displayMetrics.density
        return runCatching { context.createDisplayContext(display).resources.displayMetrics.density }
            .getOrDefault(context.resources.displayMetrics.density)
    }
}
