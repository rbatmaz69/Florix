package com.florix.launcher.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.florix.launcher.model.RunningApp
import com.florix.launcher.model.WinRect
import com.florix.launcher.ui.theme.Accent

/**
 * Process-scoped shared state, reachable both from the Activity-scoped
 * [com.florix.launcher.LauncherViewModel] and the standalone [com.florix.launcher.service.OverlayTaskbarService],
 * which must keep running (and showing favorites/recents) after MainActivity is stopped.
 */
object FlorixState {
    var installedApps by mutableStateOf<List<InstalledApp>>(emptyList())
    var favorites by mutableStateOf<List<String>>(emptyList())
    var dark by mutableStateOf(false)
    var accent by mutableStateOf(Accent.Violet)

    /** Set/cleared by MainActivity.syncExternalDisplay() while docked to an external monitor. */
    var externalDisplayId: Int? by mutableStateOf(null)

    /** Shared z-order counter for both built-in windows (LauncherViewModel.windows) and
     *  real-app windows (runningApps below), so the two interleave correctly. */
    var maxZ by mutableStateOf(20)

    val runningApps = mutableStateListOf<RunningApp>()

    fun appByPackage(pkg: String): InstalledApp? = installedApps.firstOrNull { it.packageName == pkg }

    fun runningByPackage(pkg: String): RunningApp? = runningApps.firstOrNull { it.packageName == pkg }

    /** Tracks/re-tracks a launch with its window geometry, preserving launchedAt across re-launches. */
    fun trackLaunch(packageName: String, bounds: WinRect, z: Int) {
        val existing = runningApps.firstOrNull { it.packageName == packageName }
        runningApps.removeAll { it.packageName == packageName }
        runningApps.add(
            RunningApp(
                packageName = packageName,
                launchedAt = existing?.launchedAt ?: System.currentTimeMillis(),
                x = bounds.x, y = bounds.y, w = bounds.w, h = bounds.h, z = z,
            )
        )
    }

    fun untrack(packageName: String) {
        runningApps.removeAll { it.packageName == packageName }
    }
}
