package com.florix.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.FlorixState
import com.florix.launcher.ui.desktop.DesktopIcons
import com.florix.launcher.ui.desktop.DiagOverlay
import com.florix.launcher.ui.desktop.RunningAppWindowFrame
import com.florix.launcher.ui.desktop.Taskbar
import com.florix.launcher.ui.desktop.WindowFrame
import com.florix.launcher.ui.overlays.ContextMenu
import com.florix.launcher.ui.overlays.OverlayPermissionPrompt
import com.florix.launcher.ui.overlays.QuickSettings
import com.florix.launcher.ui.overlays.StartMenu
import com.florix.launcher.ui.overlays.TaskView
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.oklch
import kotlinx.coroutines.delay

@Composable
fun DesktopRoot(vm: LauncherViewModel, desktopModeActive: Boolean = false) {
    val c = LocalFlorix.current
    val density = LocalDensity.current
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        while (true) { vm.now = System.currentTimeMillis(); delay(1000) }
    }

    Box(
        Modifier.fillMaxSize().background(c.surface)
            .focusRequester(focus).focusable()
            .onSizeChanged {
                with(density) { vm.screenW = it.width.toDp().value; vm.screenH = it.height.toDp().value }
            }
            .onKeyEvent { ke ->
                if (ke.type == KeyEventType.KeyDown) when (ke.key) {
                    Key.Escape -> { vm.closeOverlays(); vm.snapFor = null; true }
                    Key.Grave -> { vm.taskView = !vm.taskView; vm.startOpen = false; vm.quickOpen = false; true }
                    else -> false
                } else false
            }
    ) {
        Wallpaper()

        // work area (above taskbar)
        Box(
            Modifier.fillMaxSize().padding(bottom = 64.dp)
                .onSizeChanged {
                    with(density) { vm.areaW = it.width.toDp().value; vm.areaH = it.height.toDp().value }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Press) {
                                val ch = event.changes.firstOrNull()
                                val consumed = ch?.isConsumed == true
                                if (event.buttons.isSecondaryPressed && !consumed && ch != null) {
                                    val p = ch.position
                                    with(density) { vm.ctx = Offset(p.x.toDp().value, p.y.toDp().value) }
                                    vm.startOpen = false; vm.quickOpen = false
                                } else if (event.buttons.isPrimaryPressed && !consumed) {
                                    if (vm.startOpen || vm.quickOpen || vm.ctx != null) vm.closeOverlays()
                                }
                            }
                        }
                    }
                }
        ) {
            DesktopIcons(vm)

            // snap drop preview
            vm.snapPreview?.let { zone ->
                val g = vm.geomFor(zone)
                Box(
                    Modifier.offset(x = (g.x + 6).dp, y = (g.y + 6).dp).size((g.w - 12).dp, (g.h - 12).dp)
                        .clip(RoundedCornerShape(14.dp)).background(c.primary.copy(alpha = 0.22f))
                        .padding(0.dp)
                        .drawBehind {
                            drawRoundRect(
                                color = c.primary,
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
                            )
                        }
                )
            }

            // windows
            vm.windows.filter { !it.min }.forEach { WindowFrame(vm, it) }
            FlorixState.runningApps.filter { !it.min }.forEach { RunningAppWindowFrame(vm, it) }
        }

        // taskbar
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) { Taskbar(vm) }

        // overlays
        if (vm.startOpen) StartMenu(vm)
        if (vm.quickOpen) QuickSettings(vm)
        if (vm.taskView) TaskView(vm)
        if (vm.ctx != null) ContextMenu(vm)
        if (desktopModeActive) OverlayPermissionPrompt()

        // in-app diagnostics (the user has no logcat at hand)
        Box(Modifier.align(Alignment.TopCenter)) { DiagOverlay() }

        // remote cursor, driven by the phone's touchpad surface (PhoneCompanion)
        if (vm.cursorVisible) {
            Box(
                Modifier
                    .offset(x = (vm.cursorPos.x - 8).dp, y = (vm.cursorPos.y - 8).dp)
                    .size(16.dp)
                    .drawBehind {
                        drawCircle(color = Color.White, radius = size.minDimension / 2)
                        drawCircle(
                            color = c.primary,
                            radius = size.minDimension / 2,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
                        )
                    }
            )
        }

        if (vm.showDisplayMarkers) DisplayMarkers(vm)
    }

    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}

/**
 * Diagnostic overlay: a frame around the very edge of the desktop plus corner marks and the
 * measured size. If the marks reach the monitor's physical corners, Android is filling the
 * screen and any bars are added by the monitor itself; if they sit inside the bars, Android
 * is rendering the wrong aspect ratio.
 */
@Composable
private fun DisplayMarkers(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().border(2.dp, c.primary))
        listOf(
            Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd,
        ).forEach { corner ->
            Box(Modifier.align(corner).size(40.dp).background(c.primary))
        }
        Box(
            Modifier.align(Alignment.Center).background(c.primary).padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                "${vm.screenW.toInt()} × ${vm.screenH.toInt()} dp",
                fontSize = 13.sp, color = c.onPrimary,
            )
        }
    }
}

@Composable
private fun Wallpaper() {
    val c = LocalFlorix.current
    val d = c.isDark
    Box(
        Modifier.fillMaxSize().drawBehind {
            val w = size.width
            val h = size.height
            val r = maxOf(w, h)
            // base
            drawRect(
                Brush.linearGradient(
                    colors = if (d) listOf(Color(0xFF16131C), Color(0xFF100D16)) else listOf(Color(0xFFF1EAF7), Color(0xFFE6DEF1)),
                    start = Offset(0f, 0f), end = Offset(w * 0.5f, h),
                )
            )
            fun glow(cx: Float, cy: Float, color: Color, rad: Float) {
                drawRect(Brush.radialGradient(listOf(color, Color.Transparent), center = Offset(cx, cy), radius = rad))
            }
            glow(w * 0.18f, h * 0.12f, if (d) oklch(0.30, 0.07, 285.0) else oklch(0.92, 0.06, 285.0), r * 0.6f)
            glow(w * 0.85f, h * 0.18f, if (d) oklch(0.28, 0.06, 230.0) else oklch(0.93, 0.05, 230.0), r * 0.55f)
            glow(w * 0.72f, h * 0.96f, if (d) oklch(0.30, 0.06, 320.0) else oklch(0.94, 0.05, 320.0), r * 0.6f)
        }
    )
}
