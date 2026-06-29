package com.florix.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.ui.desktop.dateStr
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

private data class QTile(val on: Boolean, val icon: String, val title: String, val sub: String, val onClick: () -> Unit)

@Composable
fun QuickSettings(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val tg = vm.toggles
    val tiles = listOf(
        QTile(tg.wifi, "wifi", "Wi-Fi", if (tg.wifi) "HomeNet 5G" else "Off") { vm.tog("wifi") },
        QTile(tg.bt, "bluetooth", "Bluetooth", if (tg.bt) "2 devices" else "Off") { vm.tog("bt") },
        QTile(vm.dark, if (vm.dark) "dark_mode" else "light_mode", "Theme", if (vm.dark) "Dark" else "Light") { vm.dark = !vm.dark },
        QTile(tg.dnd, "do_not_disturb_on", "Do Not Disturb", if (tg.dnd) "On" else "Off") { vm.tog("dnd") },
        QTile(false, "flight", "Airplane", "Off") {},
        QTile(false, "cast", "Cast", "Ready") {},
    )

    Box(Modifier.fillMaxSize().clickable { vm.closeOverlays() })
    Box(Modifier.fillMaxSize().padding(end = 12.dp, bottom = 74.dp), contentAlignment = Alignment.BottomEnd) {
        Column(
            Modifier.width(380.dp).clip(RoundedCornerShape(28.dp)).background(c.surfaceCont)
                .border(1.dp, c.outlineVar, RoundedCornerShape(28.dp)).clickable(enabled = false) {}.padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Sym("brightness_high", 22, c.onSurfaceVar, filled = false)
                Slider(value = vm.brightness, onValueChange = { vm.brightness = it }, valueRange = 0f..100f, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.size(16.dp))
            // tiles 2-col
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.chunked(2).forEach { rowTiles ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowTiles.forEach { t -> Tile(t, Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Sym("volume_up", 22, c.onSurfaceVar, filled = false)
                Slider(value = vm.volume, onValueChange = { vm.volume = it }, valueRange = 0f..100f, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.size(8.dp))
            Text("NOTIFICATIONS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.outline, letterSpacing = 0.5.sp)
            Spacer(Modifier.size(10.dp))
            Notification("system_update", "System update ready", "Desktop Mode 2.4 · restart to install")
            Spacer(Modifier.size(8.dp))
            Notification("screenshot_monitor", "Screenshot saved", "Pictures › Screenshots")
            Spacer(Modifier.size(14.dp))
            Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
            Spacer(Modifier.size(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(dateStr(vm.now), fontSize = 12.5.sp, color = c.onSurfaceVar, modifier = Modifier.weight(1f))
                Sym("usb", 21, c.onSurfaceVar, filled = false, modifier = Modifier.clickable { vm.connection = true; vm.quickOpen = false })
                Spacer(Modifier.width(14.dp))
                Sym("power_settings_new", 21, c.onSurfaceVar, filled = false)
            }
        }
    }
}

@Composable
private fun Tile(t: QTile, modifier: Modifier) {
    val c = LocalFlorix.current
    Row(
        modifier.clip(RoundedCornerShape(20.dp)).background(if (t.on) c.primary else c.surfaceHigh)
            .clickable { t.onClick() }.padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Sym(t.icon, 22, if (t.on) c.onPrimary else c.onSurface, filled = true)
        Column {
            Text(t.title, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = if (t.on) c.onPrimary else c.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(t.sub, fontSize = 11.sp, color = if (t.on) c.onPrimary else c.onSurface, maxLines = 1)
        }
    }
}

@Composable
private fun Notification(icon: String, title: String, sub: String) {
    val c = LocalFlorix.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surface).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Sym(icon, 20, c.primary, filled = false)
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Text(sub, fontSize = 11.5.sp, color = c.onSurfaceVar)
        }
    }
}
