package com.florix.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log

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

    /** Launch an installed app by package name on the default display. */
    fun launchApp(context: Context, packageName: String) {
        val launch = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launch == null) {
            Log.w("Florix", "No launch intent for $packageName")
            return
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(launch) }
            .onSuccess { FlorixState.trackLaunch(packageName) }
            .onFailure { Log.w("Florix", "Failed to launch $packageName", it) }
    }
}
