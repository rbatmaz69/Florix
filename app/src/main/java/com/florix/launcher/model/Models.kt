package com.florix.launcher.model

enum class AppKind { Settings }

data class AppInfo(
    val id: String,
    val name: String,
    val icon: String,
    val kind: AppKind,
    val hue: Int,
    val cat: String,
)

data class WinRect(val x: Float, val y: Float, val w: Float, val h: Float)

data class WindowState(
    val id: String,
    val app: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val z: Int,
    val min: Boolean = false,
    val max: Boolean = false,
    val prev: WinRect? = null,
)

/**
 * A real external app launched through Florix, tracked as a window on the desktop
 * (recents/taskbar/task-switcher). Florix cannot render the app's actual content —
 * x/y/w/h/z/min only drive the placeholder [com.florix.launcher.ui.desktop.RunningAppWindowFrame],
 * the real on-screen window is OS-controlled.
 */
data class RunningApp(
    val packageName: String,
    val launchedAt: Long = System.currentTimeMillis(),
    val x: Float = 0f,
    val y: Float = 0f,
    val w: Float = 560f,
    val h: Float = 420f,
    val z: Int = 0,
    val min: Boolean = false,
)

enum class SnapZone { Left, Right, Full, TL, TR, BL, BR }

data class Toggles(
    val wifi: Boolean = true,
    val bt: Boolean = true,
    val dnd: Boolean = false,
) {
    fun toggled(key: String): Toggles = when (key) {
        "wifi" -> copy(wifi = !wifi)
        "bt" -> copy(bt = !bt)
        "dnd" -> copy(dnd = !dnd)
        else -> this
    }

    operator fun get(key: String): Boolean = when (key) {
        "wifi" -> wifi
        "bt" -> bt
        "dnd" -> dnd
        else -> false
    }
}

/** Florix's own built-in windows. Real installed apps come from
 *  [com.florix.launcher.data.AppRepository] — this list is only for screens Florix draws itself. */
val FLORIX_APPS: List<AppInfo> = listOf(
    AppInfo("settings", "Settings", "settings", AppKind.Settings, 285, "System"),
)

fun appById(id: String): AppInfo = FLORIX_APPS.first { it.id == id }
