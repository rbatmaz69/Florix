package com.florix.launcher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.model.AppKind
import com.florix.launcher.model.SnapZone
import com.florix.launcher.model.WindowState
import com.florix.launcher.model.appById
import com.florix.launcher.ui.apps.BrowserApp
import com.florix.launcher.ui.apps.FilesApp
import com.florix.launcher.ui.apps.GenericApp
import com.florix.launcher.ui.apps.PhotosApp
import com.florix.launcher.ui.apps.SettingsApp
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import com.florix.launcher.ui.theme.glyphColor

@Composable
fun WindowFrame(vm: LauncherViewModel, win: WindowState) {
    val c = LocalFlorix.current
    val app = appById(win.app)
    val active = win.z == vm.topZ()
    val density = LocalDensity.current.density

    Column(
        Modifier
            .offset(x = win.x.dp, y = win.y.dp)
            .size(win.w.dp, win.h.dp)
            .zIndex(win.z.toFloat())
            .clip(RoundedCornerShape(if (win.max) 0.dp else 16.dp))
            .background(c.surface)
            .border(1.dp, c.outlineVar, RoundedCornerShape(if (win.max) 0.dp else 16.dp))
            .pointerInput(win.id) { detectTapGestures(onPress = { vm.focusWin(win.id) }) }
    ) {
        // ----- title bar -----
        Row(
            Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(if (active) c.surfaceLow else c.surface)
                .padding(start = 12.dp, end = 8.dp)
                .pointerInput(win.id, win.max) {
                    if (win.max) return@pointerInput
                    detectDragGestures(
                        onDragStart = { vm.focusWin(win.id) },
                        onDragEnd = { vm.commitDrag(win.id) },
                        onDragCancel = { vm.commitDrag(win.id) },
                    ) { change, drag ->
                        change.consume()
                        val cur = vm.windows.firstOrNull { it.id == win.id } ?: return@detectDragGestures
                        vm.moveWindow(win.id, cur.x + drag.x / density, cur.y + drag.y / density)
                        val u = vm.windows.firstOrNull { it.id == win.id } ?: return@detectDragGestures
                        val ptrX = u.x + change.position.x / density
                        vm.snapPreview = when {
                            u.y <= 4f -> SnapZone.Full
                            ptrX <= 8f -> SnapZone.Left
                            ptrX >= vm.areaW - 8f -> SnapZone.Right
                            else -> null
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(24.dp).clip(RoundedCornerShape(7.dp)).background(c.surfaceHigh),
                contentAlignment = Alignment.Center,
            ) { Sym(app.icon, 15, glyphColor(app.hue, c.isDark), filled = true) }

            Text(
                app.name,
                modifier = Modifier.weight(1f),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TitleButton("remove", 18) { vm.minimize(win.id) }
                MaxButtonWithSnap(vm, win)
                TitleButton("close", 18, danger = true) { vm.closeWin(win.id) }
            }
        }

        // ----- body -----
        Box(Modifier.fillMaxSize().background(c.surface)) {
            when (app.kind) {
                AppKind.Files -> FilesApp()
                AppKind.Photos -> PhotosApp()
                AppKind.Browser -> BrowserApp()
                AppKind.Settings -> SettingsApp(vm)
                AppKind.Generic -> GenericApp(app)
            }

            // resize handle (bottom-right)
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .pointerInput(win.id) {
                        detectDragGestures(onDragStart = { vm.focusWin(win.id) }) { change, drag ->
                            change.consume()
                            val cur = vm.windows.firstOrNull { it.id == win.id } ?: return@detectDragGestures
                            vm.resizeWindow(win.id, cur.w + drag.x / density, cur.h + drag.y / density)
                        }
                    }
            )
        }
    }
}

@Composable
private fun TitleButton(icon: String, size: Int, danger: Boolean = false, onClick: () -> Unit) {
    val c = LocalFlorix.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        hovered && danger -> Color(0xFFE3403A)
        hovered -> c.surfaceHigh
        else -> Color.Transparent
    }
    val fg = if (hovered && danger) Color.White else c.onSurfaceVar
    Box(
        Modifier
            .size(34.dp, 30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .hoverable(interaction)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Sym(icon, size, fg, filled = false) }
}

@Composable
private fun MaxButtonWithSnap(vm: LauncherViewModel, win: WindowState) {
    val c = LocalFlorix.current
    val btnHover = remember { MutableInteractionSource() }
    val menuHover = remember { MutableInteractionSource() }
    val bh by btnHover.collectIsHoveredAsState()
    val mh by menuHover.collectIsHoveredAsState()
    val open = bh || mh
    val fg = if (bh) c.onSurfaceVar else c.onSurfaceVar

    Box {
        Box(
            Modifier
                .size(34.dp, 30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (bh) c.surfaceHigh else Color.Transparent)
                .hoverable(btnHover)
                .clickable { vm.toggleMax(win.id) },
            contentAlignment = Alignment.Center,
        ) { Sym(if (win.max) "filter_none" else "crop_square", 16, fg, filled = false) }

        if (open) {
            Box(
                Modifier
                    .offset(x = (-150).dp, y = 30.dp)
                    .zIndex(50f)
                    .width(184.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.surfaceCont)
                    .border(1.dp, c.outlineVar, RoundedCornerShape(16.dp))
                    .hoverable(menuHover)
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SnapCell("dock_to_right", 18, Modifier.weight(1f).height(46.dp)) { vm.snapWin(win.id, SnapZone.Left) }
                        SnapCell("dock_to_left", 18, Modifier.weight(1f).height(46.dp)) { vm.snapWin(win.id, SnapZone.Right) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SnapCell("north_west", 15, Modifier.weight(1f).height(36.dp)) { vm.snapWin(win.id, SnapZone.TL) }
                        SnapCell("north_east", 15, Modifier.weight(1f).height(36.dp)) { vm.snapWin(win.id, SnapZone.TR) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SnapCell("south_west", 15, Modifier.weight(1f).height(36.dp)) { vm.snapWin(win.id, SnapZone.BL) }
                        SnapCell("south_east", 15, Modifier.weight(1f).height(36.dp)) { vm.snapWin(win.id, SnapZone.BR) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapCell(icon: String, size: Int, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalFlorix.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (hovered) c.primaryCont else c.surface)
            .border(1.dp, if (hovered) c.primary else c.outlineVar, RoundedCornerShape(10.dp))
            .hoverable(interaction)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Sym(icon, size, c.onSurfaceVar, filled = false) }
}
