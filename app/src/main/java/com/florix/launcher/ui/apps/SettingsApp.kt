package com.florix.launcher.ui.apps

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.Display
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.DisplayModeSwitcher
import com.florix.launcher.data.DisplayProbe
import com.florix.launcher.data.FlorixState
import com.florix.launcher.ui.components.ToggleRow
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

private val navDef = listOf(
    Triple("Display", "desktop_windows", "Display"),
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
            DisplayPanel(vm)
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
    val context = LocalContext.current
    var probeTick by remember { mutableIntStateOf(0) }
    val snapshots = remember(FlorixState.externalDisplayId, DisplayModeSwitcher.modeRequested, probeTick) {
        DisplayProbe.snapshotAll(context)
    }
    val ext = snapshots.firstOrNull { it.id != Display.DEFAULT_DISPLAY && !it.name.contains("FlorixMirror", true) }
    val diagnosis = remember(snapshots) {
        val def = snapshots.firstOrNull { it.id == Display.DEFAULT_DISPLAY }
        if (def == null) null else DisplayProbe.classify(def, ext, null)
    }

    PanelHeader("Display & Scaling", "Real values read from the attached displays — no mock data.")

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
            Text(ext?.name ?: "No external display", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Text(
                if (ext != null)
                    "${ext.realW} × ${ext.realH} · ${"%.0f".format(ext.refreshHz)} Hz · ${ext.supportedModes.size} Modi"
                else "Connect a monitor over USB-C",
                fontSize = 12.5.sp, color = c.onSurfaceVar,
            )
        }
        Box(Modifier.clip(RoundedCornerShape(20.dp)).background(if (ext != null) c.primaryCont else c.surfaceHigh).padding(horizontal = 14.dp, vertical = 6.dp)) {
            Text(
                if (ext != null) "Connected" else "Not connected",
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                color = if (ext != null) c.onPrimaryCont else c.onSurfaceVar,
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        InfoCard(
            Modifier.weight(1f), "Monitor logical",
            if (ext != null) "${ext.realW} × ${ext.realH} (${DisplayProbe.ratioLabel(ext.realW, ext.realH)})" else "—",
        )
        InfoCard(
            Modifier.weight(1f), "Monitor panel mode",
            if (ext != null && ext.modeW > 0) "${ext.modeW} × ${ext.modeH} (${DisplayProbe.ratioLabel(ext.modeW, ext.modeH)})" else "—",
        )
    }

    // --- 16:9 output mode --------------------------------------------------------------
    Spacer(Modifier.height(18.dp))
    Card {
        Column {
            val best = remember(ext, probeTick) {
                DisplayProbe.externalDisplay(context)?.let { DisplayModeSwitcher.best169Mode(it) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("16:9 output mode", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                Text(
                    if (DisplayModeSwitcher.modeRequested) "requested" else "auto",
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    color = if (DisplayModeSwitcher.modeRequested) c.primary else c.onSurfaceVar,
                )
            }
            Text(
                if (best != null)
                    "Asks the monitor for ${best.physicalWidth} × ${best.physicalHeight} @ " +
                        "${"%.0f".format(best.refreshRate)} Hz. Public API only — nothing is changed " +
                        "system-wide and the request disappears when you unplug."
                else
                    "No 16:9 mode to pick from. That means the monitor is mirroring the tablet's " +
                        "16:10 panel rather than running as its own display — an app without system " +
                        "rights cannot change that. Try Aspect → Fill in the monitor's own menu.",
                fontSize = 12.5.sp, color = c.onSurfaceVar, lineHeight = 17.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionChip(
                    label = "Try 16:9",
                    enabled = best != null && DisplayModeSwitcher.retryOnLiveWindow != null,
                ) { DisplayModeSwitcher.retryOnLiveWindow?.invoke(); probeTick++ }
                ActionChip(
                    label = "Back to auto",
                    enabled = DisplayModeSwitcher.resetOnLiveWindow != null,
                ) { DisplayModeSwitcher.resetOnLiveWindow?.invoke(); probeTick++ }
            }
            DisplayModeSwitcher.lastResult?.let {
                Text(it, fontSize = 11.5.sp, color = c.onSurfaceVar, modifier = Modifier.padding(top = 10.dp))
            }
        }
    }

    // --- diagnosis --------------------------------------------------------------------
    Spacer(Modifier.height(18.dp))
    Card {
        Column {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Diagnosis", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionChip(label = "Refresh", enabled = true) { probeTick++ }
                    ActionChip(label = "Copy", enabled = true) {
                        val dump = buildString {
                            appendLine(diagnosis?.text ?: "—")
                            appendLine()
                            snapshots.forEach { appendLine(it.describe()) }
                            DisplayModeSwitcher.lastResult?.let { appendLine(); appendLine(it) }
                        }
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Florix display diagnosis", dump))
                    }
                }
            }
            Text(
                diagnosis?.text ?: "Noch keine Diagnose — Monitor anschließen.",
                fontSize = 12.5.sp, color = c.onSurfaceVar, lineHeight = 17.sp,
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
            )
            snapshots.forEach { s ->
                Text(
                    s.describe(),
                    fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = c.onSurfaceVar,
                    lineHeight = 15.sp, modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    ToggleRow("Corner markers on monitor", "Draws a frame and corner marks on the desktop — if they touch the monitor's edges, Android already fills it.", vm.showDisplayMarkers) { vm.showDisplayMarkers = !vm.showDisplayMarkers }
}

@Composable
private fun ActionChip(label: String, enabled: Boolean, onClick: () -> Unit) {
    val c = LocalFlorix.current
    Box(
        Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (enabled) c.primaryCont else c.surfaceHigh)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
    ) {
        Text(
            label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = if (enabled) c.onPrimaryCont else c.outline,
        )
    }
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

