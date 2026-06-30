package com.florix.launcher.model

enum class AppKind { Files, Browser, Photos, Settings, Generic }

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

/** A real external app launched through Florix, tracked for the recents/running-apps UI. */
data class RunningApp(val packageName: String, val launchedAt: Long = System.currentTimeMillis())

enum class SnapZone { Left, Right, Full, TL, TR, BL, BR }

data class Toggles(
    val wifi: Boolean = true,
    val bt: Boolean = true,
    val dnd: Boolean = false,
    val hdr: Boolean = true,
    val nightlight: Boolean = false,
    val extend: Boolean = true,
    val mirror: Boolean = false,
    val natscroll: Boolean = true,
    val phonepad: Boolean = false,
    val bglimit: Boolean = true,
    val hwaccel: Boolean = true,
    val remember: Boolean = true,
    val forcedesktop: Boolean = true,
    val autohide: Boolean = false,
) {
    fun toggled(key: String): Toggles = when (key) {
        "wifi" -> copy(wifi = !wifi)
        "bt" -> copy(bt = !bt)
        "dnd" -> copy(dnd = !dnd)
        "hdr" -> copy(hdr = !hdr)
        "nightlight" -> copy(nightlight = !nightlight)
        "extend" -> copy(extend = !extend)
        "mirror" -> copy(mirror = !mirror)
        "natscroll" -> copy(natscroll = !natscroll)
        "phonepad" -> copy(phonepad = !phonepad)
        "bglimit" -> copy(bglimit = !bglimit)
        "hwaccel" -> copy(hwaccel = !hwaccel)
        "remember" -> copy(remember = !remember)
        "forcedesktop" -> copy(forcedesktop = !forcedesktop)
        "autohide" -> copy(autohide = !autohide)
        else -> this
    }

    operator fun get(key: String): Boolean = when (key) {
        "wifi" -> wifi
        "bt" -> bt
        "dnd" -> dnd
        "hdr" -> hdr
        "nightlight" -> nightlight
        "extend" -> extend
        "mirror" -> mirror
        "natscroll" -> natscroll
        "phonepad" -> phonepad
        "bglimit" -> bglimit
        "hwaccel" -> hwaccel
        "remember" -> remember
        "forcedesktop" -> forcedesktop
        "autohide" -> autohide
        else -> false
    }
}

/** The full app catalog — a 1:1 port of APPS() in the mockup (lines 430-452). */
val FLORIX_APPS: List<AppInfo> = listOf(
    AppInfo("files", "Files", "folder", AppKind.Files, 255, "System"),
    AppInfo("browser", "Browser", "public", AppKind.Browser, 150, "System"),
    AppInfo("mail", "Mail", "mail", AppKind.Generic, 25, "Productivity"),
    AppInfo("photos", "Photos", "photo_library", AppKind.Photos, 80, "Media"),
    AppInfo("calendar", "Calendar", "calendar_month", AppKind.Generic, 262, "Productivity"),
    AppInfo("docs", "Docs", "description", AppKind.Generic, 250, "Productivity"),
    AppInfo("sheets", "Sheets", "table_chart", AppKind.Generic, 150, "Productivity"),
    AppInfo("slides", "Slides", "co_present", AppKind.Generic, 70, "Productivity"),
    AppInfo("drive", "Drive", "cloud", AppKind.Generic, 80, "Productivity"),
    AppInfo("calc", "Calculator", "calculate", AppKind.Generic, 195, "System"),
    AppInfo("camera", "Camera", "photo_camera", AppKind.Generic, 350, "Media"),
    AppInfo("maps", "Maps", "map", AppKind.Generic, 150, "Media"),
    AppInfo("video", "Video", "smart_display", AppKind.Generic, 25, "Media"),
    AppInfo("music", "Music", "music_note", AppKind.Generic, 55, "Media"),
    AppInfo("messages", "Messages", "chat", AppKind.Generic, 150, "Productivity"),
    AppInfo("clock", "Clock", "schedule", AppKind.Generic, 285, "System"),
    AppInfo("terminal", "Terminal", "terminal", AppKind.Generic, 210, "System"),
    AppInfo("store", "Play Store", "shop", AppKind.Generic, 130, "Media"),
    AppInfo("settings", "Settings", "settings", AppKind.Settings, 285, "System"),
)

fun appById(id: String): AppInfo = FLORIX_APPS.first { it.id == id }
