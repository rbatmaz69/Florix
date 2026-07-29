package com.florix.launcher.data

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * A tiny on-screen log. The user builds and installs through Android Studio and has no logcat
 * at hand, so anything worth knowing at runtime — which display was picked, whether a mode
 * request went through, why an app launch failed — has to be visible in the app itself.
 *
 * Rendered by [com.florix.launcher.ui.desktop.DiagOverlay] on both the desktop canvas and the
 * phone companion, so it shows up wherever the user is looking.
 */
object DiagLog {

    private const val MAX_LINES = 8

    var lines by mutableStateOf<List<String>>(emptyList())
        private set

    fun log(line: String) {
        Log.i("Florix", line)
        lines = (lines + line).takeLast(MAX_LINES)
    }

    fun clear() {
        lines = emptyList()
    }
}
