package com.florix.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.FlorixState
import com.florix.launcher.ui.desktop.DiagOverlay
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import kotlin.math.sqrt

/**
 * The phone surface shown while the Florix desktop is running on an external
 * monitor — a status header and a touchpad area (the phone acts as input).
 */
@Composable
fun PhoneCompanion(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val density = LocalDensity.current
    Column(
        Modifier.fillMaxSize().background(c.surface).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DiagOverlay()
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(c.primaryCont), contentAlignment = Alignment.Center) {
            Sym("desktop_windows", 38, c.onPrimaryCont, filled = false)
        }
        Spacer(Modifier.height(16.dp))
        Text("Desktop active on monitor", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = c.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("Florix is running on the external display.\nUse this screen as a touchpad.", fontSize = 13.sp, color = c.onSurfaceVar, textAlign = TextAlign.Center, lineHeight = 19.sp)
        Spacer(Modifier.height(24.dp))
        // touchpad surface
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp))
                .background(c.surfaceHigh).border(1.dp, c.outlineVar, RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    val sensitivity = 2.5f
                    val tapSlopPx = with(density) { 12.dp.toPx() }
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        vm.cursorVisible = true
                        var lastPosition = down.position
                        var totalDrag = 0f
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (change.changedToUp()) {
                                if (totalDrag < tapSlopPx) {
                                    vm.onRemoteTap?.invoke(vm.cursorPos.x, vm.cursorPos.y)
                                }
                                break
                            }
                            val delta = change.position - lastPosition
                            lastPosition = change.position
                            totalDrag += sqrt(delta.x * delta.x + delta.y * delta.y)
                            change.consume()
                            val dxDp = with(density) { delta.x.toDp().value } * sensitivity
                            val dyDp = with(density) { delta.y.toDp().value } * sensitivity
                            vm.cursorPos = Offset(
                                (vm.cursorPos.x + dxDp).coerceIn(0f, vm.screenW),
                                (vm.cursorPos.y + dyDp).coerceIn(0f, vm.screenH),
                            )
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Sym("touch_app", 40, c.outline, filled = false)
                Text("Touchpad", fontSize = 13.sp, color = c.outline)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
