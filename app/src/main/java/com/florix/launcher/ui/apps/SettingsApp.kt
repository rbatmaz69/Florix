package com.florix.launcher.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.ui.components.SegButton
import com.florix.launcher.ui.components.ToggleRow
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

private val navDef = listOf(
    Triple("Display", "desktop_windows", "Display"),
    Triple("Monitors", "screen_share", "Monitors"),
    Triple("Input", "keyboard", "Input devices"),
    Triple("Performance", "speed", "Performance"),
    Triple("Apps", "apps", "App behavior"),
)

@Composable
fun SettingsApp(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    Row(Modifier.fillMaxSize()) {
        // nav rail
        Column(
            Modifier.width(210.dp).fillMaxHeight().background(c.surfaceLow).padding(horizontal = 12.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                "Settings", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = c.onSurface,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 16.dp),
            )
            navDef.forEach { (id, icon, label) ->
                val sel = vm.settingsTab == id
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(if (sel) c.secondaryCont else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { vm.settingsTab = id }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Sym(icon, 20, if (sel) c.onSecondaryCont else c.onSurface, filled = false)
                    Text(
                        label, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                        color = if (sel) c.onSecondaryCont else c.onSurface,
                    )
                }
            }
        }
        // content
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 30.dp, vertical = 26.dp)
        ) {
            when (vm.settingsTab) {
                "Display" -> DisplayPanel(vm)
                "Monitors" -> MonitorsPanel(vm)
                "Input" -> InputPanel(vm)
                "Performance" -> PerformancePanel(vm)
                "Apps" -> AppsPanel(vm)
            }
        }
    }
}

@Composable
private fun PanelHeader(title: String, subtitle: String) {
    val c = LocalFlorix.current
    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = c.onSurface, modifier = Modifier.padding(bottom = 6.dp))
    Text(subtitle, fontSize = 13.5.sp, color = c.onSurfaceVar, modifier = Modifier.padding(bottom = 22.dp))
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    val c = LocalFlorix.current
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surfaceCont).padding(horizontal = 20.dp, vertical = 18.dp)) {
        content()
    }
}

@Composable
private fun DisplayPanel(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    PanelHeader("Display & Scaling", "Configure the external display connected over USB-C.")
    // monitor card
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surfaceCont)
            .padding(horizontal = 20.dp, vertical = 18.dp).padding(bottom = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(c.primaryCont), contentAlignment = Alignment.Center) {
            Sym("desktop_windows", 28, c.onPrimaryCont, filled = false)
        }
        Column(Modifier.weight(1f)) {
            Text("DELL U2723QE", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Text("Primary · 3840 × 2160 · 60 Hz · HDR", fontSize = 12.5.sp, color = c.onSurfaceVar)
        }
        Box(Modifier.clip(RoundedCornerShape(20.dp)).background(c.primaryCont).padding(horizontal = 14.dp, vertical = 6.dp)) {
            Text("Connected", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.onPrimaryCont)
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        InfoCard(Modifier.weight(1f), "Resolution", "3840 × 2160 (4K)")
        InfoCard(Modifier.weight(1f), "Refresh rate", "60 Hz")
    }
    Spacer(Modifier.height(18.dp))
    Card {
        Column {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("UI scaling", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                Text("${vm.scaling}%", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.primary)
            }
            Text("Larger values make text and apps bigger on the monitor.", fontSize = 12.5.sp, color = c.onSurfaceVar, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
            Slider(
                value = vm.scaling.toFloat(),
                onValueChange = { vm.scaling = (Math.round(it / 25f) * 25) },
                valueRange = 100f..200f, steps = 3,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("100%", "125%", "150%", "175%", "200%").forEach {
                    Text(it, fontSize = 11.sp, color = c.outline)
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    ToggleRow("HDR", "High dynamic range output", vm.toggles.hdr) { vm.tog("hdr") }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Night light", "Warmer colors after sunset", vm.toggles.nightlight) { vm.tog("nightlight") }
}

@Composable
private fun InfoCard(modifier: Modifier, label: String, value: String) {
    val c = LocalFlorix.current
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(c.surfaceCont).padding(horizontal = 18.dp, vertical = 16.dp)) {
        Text(label, fontSize = 13.sp, color = c.onSurfaceVar, modifier = Modifier.padding(bottom = 8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Sym("expand_more", 20, c.onSurfaceVar, filled = false)
        }
    }
}

@Composable
private fun MonitorsPanel(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    PanelHeader("Monitor arrangement", "Drag to arrange how displays are positioned.")
    Row(
        Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)).background(c.surfaceLow)
            .border(1.dp, c.outlineVar, RoundedCornerShape(16.dp)),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.width(230.dp).height(130.dp).clip(RoundedCornerShape(10.dp)).background(c.primaryCont)
                .border(2.dp, c.primary, RoundedCornerShape(10.dp)),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Sym("desktop_windows", 30, c.onPrimaryCont, filled = false)
            Text("1 · External 4K", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = c.onPrimaryCont, modifier = Modifier.padding(top = 6.dp))
            Text("Primary", fontSize = 11.sp, color = c.onPrimaryCont)
        }
        Column(
            Modifier.width(74.dp).height(130.dp).clip(RoundedCornerShape(10.dp)).background(c.surfaceHigh)
                .border(2.dp, c.outline, RoundedCornerShape(10.dp)),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Sym("smartphone", 24, c.onSurfaceVar, filled = false)
            Text("2 · Phone", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = c.onSurfaceVar, modifier = Modifier.padding(top = 5.dp))
        }
    }
    Spacer(Modifier.height(22.dp))
    ToggleRow("Extend desktop", "Use the phone as a second screen", vm.toggles.extend) { vm.tog("extend") }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Mirror displays", "Show the same content on both", vm.toggles.mirror) { vm.tog("mirror") }
}

@Composable
private fun InputPanel(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    PanelHeader("Input devices", "Mouse, keyboard and trackpad connected to the dock.")
    DeviceCard("keyboard", "Logitech MX Keys", "Bluetooth · 88%")
    Spacer(Modifier.height(10.dp))
    DeviceCard("mouse", "USB Optical Mouse", "Wired · via dock")
    Spacer(Modifier.height(18.dp))
    Card {
        Column {
            Text("Pointer speed", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface, modifier = Modifier.padding(bottom = 8.dp))
            Slider(value = 60f, onValueChange = {}, valueRange = 0f..100f)
        }
    }
    Spacer(Modifier.height(14.dp))
    ToggleRow("Natural scrolling", "Content follows finger / wheel direction", vm.toggles.natscroll) { vm.tog("natscroll") }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Use phone as trackpad", "Turn the phone screen into a touchpad", vm.toggles.phonepad) { vm.tog("phonepad") }
}

@Composable
private fun DeviceCard(icon: String, name: String, detail: String) {
    val c = LocalFlorix.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(c.surfaceCont).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Sym(icon, 24, c.onSurfaceVar, filled = false)
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Text(detail, fontSize = 12.sp, color = c.onSurfaceVar)
        }
        Text("Active", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = androidx.compose.ui.graphics.Color(0xFF1F8A5B))
    }
}

@Composable
private fun PerformancePanel(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    PanelHeader("Performance", "Balance speed, battery and thermals while docked.")
    val modes = listOf(
        "Battery saver" to "Reduce performance to extend battery",
        "Balanced" to "Recommended for most tasks",
        "Performance" to "Maximum speed while charging",
    )
    modes.forEach { (label, desc) ->
        val on = vm.perfMode == label
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(if (on) c.primaryCont else c.surfaceCont)
                .border(1.dp, if (on) c.primary else c.outlineVar, RoundedCornerShape(16.dp))
                .clickable { vm.perfMode = label }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = if (on) c.onPrimaryCont else c.onSurface)
                Text(desc, fontSize = 12.5.sp, color = if (on) c.onPrimaryCont else c.onSurface)
            }
            Sym(if (on) "radio_button_checked" else "radio_button_unchecked", 22, if (on) c.primary else c.outline, filled = false)
        }
        Spacer(Modifier.height(10.dp))
    }
    Spacer(Modifier.height(8.dp))
    ToggleRow("Limit background apps", "Pause idle mobile apps to save power", vm.toggles.bglimit) { vm.tog("bglimit") }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Hardware acceleration", "Use the GPU for window compositing", vm.toggles.hwaccel) { vm.tog("hwaccel") }
}

@Composable
private fun AppsPanel(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    PanelHeader("App behavior", "How apps open and adapt in desktop mode.")
    Card {
        Column {
            Text("Open apps in", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface, modifier = Modifier.padding(bottom = 14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Windowed", "Maximized").forEach { label ->
                    SegButton(label, vm.openMode == label, Modifier.weight(1f)) { vm.openMode = label }
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    ToggleRow("Remember window positions", "Restore size and place on next launch", vm.toggles.remember) { vm.tog("remember") }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Force desktop layout", "Request wide layouts from mobile apps", vm.toggles.forcedesktop) { vm.tog("forcedesktop") }
    Spacer(Modifier.height(10.dp))
    ToggleRow("Auto-hide taskbar", "Hide the shelf when not in use", vm.toggles.autohide) { vm.tog("autohide") }
}
