package com.florix.launcher.data

import android.graphics.drawable.Drawable

/** A real launchable app installed on the device. */
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable,
    val isSystem: Boolean,
)
