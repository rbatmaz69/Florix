package com.florix.launcher.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.florix.launcher.model.RunningApp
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

    val runningApps = mutableStateListOf<RunningApp>()

    fun appByPackage(pkg: String): InstalledApp? = installedApps.firstOrNull { it.packageName == pkg }

    fun trackLaunch(packageName: String) {
        runningApps.removeAll { it.packageName == packageName }
        runningApps.add(RunningApp(packageName))
    }

    fun untrack(packageName: String) {
        runningApps.removeAll { it.packageName == packageName }
    }
}
