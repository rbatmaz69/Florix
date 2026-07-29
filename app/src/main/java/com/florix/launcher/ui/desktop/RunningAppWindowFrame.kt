package com.florix.launcher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.AppRepository
import com.florix.launcher.data.FlorixState
import com.florix.launcher.model.RunningApp
import com.florix.launcher.model.WinRect
import com.florix.launcher.ui.components.AppIcon
import com.florix.launcher.ui.components.PlaceholderBox
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

/**
 * Window-chrome stand-in for a real, externally launched app. Florix cannot render the
 * app's own UI (see [AppRepository.launchApp]) — this gives it the same drag/resize/focus
 * affordances as [WindowFrame] over a placeholder body, so the app stays visible and
 * manageable as a window instead of just vanishing from Florix's desktop. No maximize/snap:
 * the real app's actual on-screen size is OS-controlled, so offering it here would mislead.
 */
@Composable
fun RunningAppWindowFrame(vm: LauncherViewModel, win: RunningApp) {
    val c = LocalFlorix.current
    val context = LocalContext.current
    val app = FlorixState.appByPackage(win.packageName) ?: return
    val active = win.z == vm.topZ()
    val density = LocalDensity.current.density

    Column(
        Modifier
            .offset(x = win.x.dp, y = win.y.dp)
            .size(win.w.dp, win.h.dp)
            .zIndex(win.z.toFloat())
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.outlineVar, RoundedCornerShape(16.dp))
            .pointerInput(win.packageName) { detectTapGestures(onPress = { vm.focusRunning(win.packageName) }) }
    ) {
        // ----- title bar -----
        Row(
            Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(if (active) c.surfaceLow else c.surface)
                .padding(start = 12.dp, end = 8.dp)
                .pointerInput(win.packageName) {
                    detectDragGestures(onDragStart = { vm.focusRunning(win.packageName) }) { change, drag ->
                        change.consume()
                        val cur = FlorixState.runningByPackage(win.packageName) ?: return@detectDragGestures
                        vm.moveRunningWin(win.packageName, cur.x + drag.x / density, cur.y + drag.y / density)
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AppIcon(app, size = 20.dp)

            Text(
                app.label,
                modifier = Modifier.weight(1f),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                RunningTitleButton("remove", 18) { vm.minimizeRunning(win.packageName) }
                RunningTitleButton("close", 18, danger = true) { FlorixState.untrack(win.packageName) }
            }
        }

        // ----- body: placeholder only, tap re-fronts the real app at its remembered bounds -----
        Box(Modifier.fillMaxSize()) {
            PlaceholderBox(
                app.label,
                Modifier.fillMaxSize()
                    .clickable {
                        AppRepository.launchApp(context, win.packageName, WinRect(win.x, win.y, win.w, win.h))
                    },
            )

            // resize handle (bottom-right)
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .pointerInput(win.packageName) {
                        detectDragGestures(onDragStart = { vm.focusRunning(win.packageName) }) { change, drag ->
                            change.consume()
                            val cur = FlorixState.runningByPackage(win.packageName) ?: return@detectDragGestures
                            vm.resizeRunningWin(win.packageName, cur.w + drag.x / density, cur.h + drag.y / density)
                        }
                    }
            )
        }
    }
}

@Composable
private fun RunningTitleButton(icon: String, size: Int, danger: Boolean = false, onClick: () -> Unit) {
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
