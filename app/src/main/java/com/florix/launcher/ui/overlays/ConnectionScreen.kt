package com.florix.launcher.ui.overlays

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.ui.components.FloSwitch
import com.florix.launcher.ui.components.SegButton
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionScreen(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    Box(
        Modifier.fillMaxSize().background(c.scrim).clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp)).background(c.surface)
                    .border(1.dp, c.outlineVar, RoundedCornerShape(32.dp))
                    .padding(horizontal = 38.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // animated device handshake
                Box(contentAlignment = Alignment.Center, modifier = Modifier.height(120.dp).fillMaxWidth()) {
                    val transition = rememberInfiniteTransition(label = "ring")
                    val scale by transition.animateFloat(
                        initialValue = 1f, targetValue = 1.08f,
                        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "scale",
                    )
                    Box(
                        Modifier.size(150.dp).scale(scale).clip(RoundedCornerShape(percent = 50))
                            .background(Brush.radialGradient(listOf(c.primaryCont.copy(alpha = 0.5f), Color.Transparent)))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        Box(Modifier.size(78.dp).clip(RoundedCornerShape(22.dp)).background(c.secondaryCont), contentAlignment = Alignment.Center) {
                            Sym("smartphone", 40, c.onSecondaryCont, filled = false)
                        }
                        Sym("sync_alt", 30, c.primary, filled = false)
                        Box(Modifier.size(78.dp).clip(RoundedCornerShape(22.dp)).background(c.primaryCont), contentAlignment = Alignment.Center) {
                            Sym("desktop_windows", 40, c.onPrimaryCont, filled = false)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Desktop Mode active", fontSize = 26.sp, fontWeight = FontWeight.Medium, color = c.onSurface, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Pixel 9 Pro is connected to DELL U2723QE\nvia USB-C (DisplayPort Alt Mode).",
                    fontSize = 14.sp, color = c.onSurfaceVar, textAlign = TextAlign.Center, lineHeight = 21.sp,
                )
                Spacer(Modifier.height(20.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                    Chip("4K · 60 Hz"); Chip("DP Alt Mode"); Chip("⚡ Charging 64%")
                }
                Spacer(Modifier.height(28.dp))

                // auto-start row
                Row(
                    Modifier.fillMaxWidth().clickable { vm.autoStart = !vm.autoStart }.padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Sym("bolt", 22, c.onSurfaceVar, filled = false)
                    Spacer(Modifier.width(14.dp))
                    Text("Auto-start desktop mode", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface, modifier = Modifier.weight(1f))
                    FloSwitch(vm.autoStart)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVar))

                // display scaling
                Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Sym("aspect_ratio", 22, c.onSurfaceVar, filled = false)
                        Spacer(Modifier.width(14.dp))
                        Text("Display scaling", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.padding(start = 36.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(125, 150, 175).forEach { v ->
                            SegButton("$v%", vm.scaling == v, Modifier.weight(1f), transparentWhenOff = true) { vm.scaling = v }
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVar))

                // input mode
                Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Sym("mouse", 22, c.onSurfaceVar, filled = false)
                        Spacer(Modifier.width(14.dp))
                        Text("Input mode", fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                    }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(Modifier.padding(start = 36.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Mouse + Keyboard", "Phone as trackpad", "Touch").forEach { v ->
                            SegButton(v, vm.inputMode == v, transparentWhenOff = true) { vm.inputMode = v }
                        }
                    }
                }
                Spacer(Modifier.height(26.dp))

                // actions
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(26.dp))
                            .border(1.dp, c.outline, RoundedCornerShape(26.dp))
                            .clickable { vm.connection = false; vm.inputMode = "Phone as trackpad" },
                        contentAlignment = Alignment.Center,
                    ) { Text("Use phone screen", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.primary) }
                    Row(
                        Modifier.weight(1.4f).height(52.dp).clip(RoundedCornerShape(26.dp)).background(c.primary)
                            .clickable { vm.connection = false },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                    ) {
                        Text("Enter desktop", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = c.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Sym("arrow_forward", 20, c.onPrimary, filled = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun Chip(label: String) {
    val c = LocalFlorix.current
    Box(Modifier.clip(RoundedCornerShape(20.dp)).background(c.secondaryCont).padding(horizontal = 14.dp, vertical = 6.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.onSecondaryCont)
    }
}
