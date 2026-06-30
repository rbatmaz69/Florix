package com.florix.launcher.ui.overlays

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

private const val PREFS_NAME = "florix_prefs"
private const val KEY_DISMISSED = "overlay_prompt_dismissed"

/**
 * Small dismissible banner asking the user to grant SYSTEM_ALERT_WINDOW so the
 * floating DeX-style taskbar can be shown over other apps. Shown only while in
 * desktop mode; desktop mode keeps working without this permission, just
 * without the floating taskbar (graceful degradation).
 */
@Composable
fun OverlayPermissionPrompt() {
    val c = LocalFlorix.current
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var dismissed by remember { mutableStateOf(prefs.getBoolean(KEY_DISMISSED, false)) }
    var granted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = Settings.canDrawOverlays(context)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (dismissed || granted) return

    Box(Modifier.fillMaxWidth().padding(top = 18.dp), contentAlignment = Alignment.TopCenter) {
        Row(
            Modifier.widthIn(max = 560.dp).clip(RoundedCornerShape(20.dp)).background(c.surface)
                .border(1.dp, c.outlineVar, RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Sym("dock_to_bottom", 22, c.primary, filled = false)
            Text(
                "Show a floating taskbar over your apps while docked?",
                fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.clip(RoundedCornerShape(16.dp)).background(c.primary)
                    .clickable {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
            ) { Text("Enable", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.onPrimary) }
            Spacer(Modifier.width(2.dp))
            Box(
                Modifier.clip(RoundedCornerShape(16.dp))
                    .clickable {
                        dismissed = true
                        prefs.edit().putBoolean(KEY_DISMISSED, true).apply()
                    }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) { Text("Not now", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.onSurfaceVar) }
        }
    }
}
