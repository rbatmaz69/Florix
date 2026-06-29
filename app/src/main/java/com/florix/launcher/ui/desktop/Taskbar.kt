package com.florix.launcher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.hoverable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.model.appById
import com.florix.launcher.ui.theme.AppTile
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val pinnedIds = listOf("files", "browser", "mail", "photos", "docs", "music", "settings")

@Composable
fun Taskbar(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val top = vm.topZ()
    val runningIds = vm.windows.map { it.app }
    val barIds = (pinnedIds + runningIds.filter { it !in pinnedIds }).distinct()

    Row(
        Modifier.fillMaxWidth().height(64.dp)
            .background(c.surfaceCont.copy(alpha = 0.85f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // start button
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                .background(if (vm.startOpen) c.primary else c.primaryCont)
                .clickable { vm.startOpen = !vm.startOpen; vm.quickOpen = false; vm.ctx = null },
            contentAlignment = Alignment.Center,
        ) { Sym("apps", 24, if (vm.startOpen) c.onPrimary else c.onPrimaryCont, filled = true) }

        Box(Modifier.width(1.dp).height(32.dp).background(c.outlineVar))

        // running / pinned apps
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            barIds.forEach { id ->
                val app = appById(id)
                val win = vm.windows.firstOrNull { it.app == id }
                val running = win != null
                val active = running && win!!.z == top && !win.min
                Box(
                    Modifier.clip(RoundedCornerShape(13.dp))
                        .background(if (active) c.surfaceHigh else Color.Transparent)
                        .clickable { vm.taskClick(id) }
                        .padding(5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AppTile(app.hue, app.icon, tileSize = 38.dp, radius = 11.dp, glyphSize = 23)
                    }
                    if (running) {
                        Box(
                            Modifier.align(Alignment.BottomCenter)
                                .width(if (active) 14.dp else 5.dp).height(3.5.dp)
                                .clip(RoundedCornerShape(3.dp)).background(c.primary)
                        )
                    }
                }
            }
        }

        // task view button
        IconBtn("overview") { vm.taskView = !vm.taskView; vm.startOpen = false; vm.quickOpen = false }

        // status cluster
        Row(
            Modifier.clip(RoundedCornerShape(14.dp)).height(44.dp)
                .clickable { vm.quickOpen = !vm.quickOpen; vm.startOpen = false; vm.ctx = null }
                .padding(start = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Sym(if (vm.toggles.wifi) "wifi" else "wifi_off", 20, c.onSurface, filled = false)
            Sym("volume_up", 20, c.onSurface, filled = false)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Sym("battery_5_bar", 20, c.onSurface, filled = false)
                Text("${vm.battery}%", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(timeStr(vm.now), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.onSurface)
                Text(dateStr(vm.now), fontSize = 10.5.sp, color = c.onSurfaceVar)
            }
        }
    }
}

@Composable
private fun IconBtn(icon: String, onClick: () -> Unit) {
    val c = LocalFlorix.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
            .background(if (hovered) c.surfaceHigh else Color.Transparent)
            .hoverable(interaction).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Sym(icon, 24, c.onSurfaceVar, filled = false) }
}

fun timeStr(millis: Long): String = SimpleDateFormat("h:mm a", Locale.US).format(Date(millis))
fun dateStr(millis: Long): String = SimpleDateFormat("EEE, MMM d", Locale.US).format(Date(millis))
