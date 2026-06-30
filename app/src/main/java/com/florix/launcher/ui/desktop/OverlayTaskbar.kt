package com.florix.launcher.ui.desktop

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.MainActivity
import com.florix.launcher.data.AppRepository
import com.florix.launcher.data.FlorixState
import com.florix.launcher.ui.components.AppIcon
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import kotlinx.coroutines.delay

/**
 * Floating taskbar shown by [com.florix.launcher.service.OverlayTaskbarService] on top of
 * whatever app is in the foreground while docked. Self-contained (reads [FlorixState]
 * directly) since the hosting Service has no [com.florix.launcher.LauncherViewModel].
 */
@Composable
fun OverlayTaskbar() {
    val c = LocalFlorix.current
    val context = LocalContext.current
    val barApps = FlorixState.favorites.mapNotNull { FlorixState.appByPackage(it) }

    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }

    Row(
        Modifier.fillMaxWidth().height(64.dp)
            .background(c.surfaceCont.copy(alpha = 0.85f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // home button — bring Florix's own desktop canvas back to the foreground
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                .background(c.primaryCont)
                .clickable {
                    context.startActivity(
                        Intent(context, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    )
                },
            contentAlignment = Alignment.Center,
        ) { Sym("home", 24, c.onPrimaryCont, filled = true) }

        Box(Modifier.width(1.dp).height(32.dp).background(c.outlineVar))

        // pinned favorites
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            barApps.forEach { app ->
                Box(
                    Modifier.clip(RoundedCornerShape(13.dp))
                        .clickable { AppRepository.launchApp(context, app.packageName) }
                        .padding(5.dp),
                    contentAlignment = Alignment.Center,
                ) { AppIcon(app, size = 38.dp) }
            }
        }

        if (barApps.isNotEmpty() && FlorixState.runningApps.isNotEmpty()) {
            Box(Modifier.width(1.dp).height(32.dp).background(c.outlineVar))
        }

        // running apps (recents) — tap to bring forward, × to forget
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            FlorixState.runningApps.forEach { running ->
                val app = FlorixState.appByPackage(running.packageName) ?: return@forEach
                Box(
                    Modifier.clip(RoundedCornerShape(13.dp))
                        .background(c.surfaceHigh)
                        .clickable { AppRepository.launchApp(context, app.packageName) }
                        .padding(start = 7.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        AppIcon(app, size = 32.dp)
                        Sym(
                            "close", 16, c.onSurfaceVar, filled = false,
                            modifier = Modifier.clickable { FlorixState.untrack(app.packageName) },
                        )
                    }
                }
            }
        }

        // status cluster
        Row(
            Modifier.clip(RoundedCornerShape(14.dp)).height(44.dp)
                .padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Sym("wifi", 20, c.onSurface, filled = false)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Sym("battery_5_bar", 20, c.onSurface, filled = false)
                Text("64%", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(timeStr(now), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                Text(dateStr(now), fontSize = 10.5.sp, color = c.onSurfaceVar)
            }
        }
    }
}
