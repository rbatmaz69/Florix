package com.florix.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.ui.components.hoverBg
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import kotlin.math.min

private sealed interface CtxEntry
private data class CtxRow(val icon: String, val label: String, val onClick: () -> Unit) : CtxEntry
private data object CtxSep : CtxEntry

@Composable
fun ContextMenu(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val pos = vm.ctx ?: return
    val close = { vm.ctx = null }
    val entries = listOf(
        CtxRow("create_new_folder", "New folder", close),
        CtxRow("content_paste", "Paste", close),
        CtxRow("sort", "Sort by name", close),
        CtxRow("refresh", "Refresh", close),
        CtxSep,
        CtxRow("wallpaper", "Change wallpaper", close),
        CtxRow(if (vm.dark) "light_mode" else "dark_mode", if (vm.dark) "Light theme" else "Dark theme") { vm.dark = !vm.dark; vm.ctx = null },
        CtxRow("settings", "Display settings") { vm.ctx = null; vm.settingsTab = "Display"; vm.openApp("settings") },
    )

    Box(Modifier.fillMaxSize().clickable { vm.ctx = null }) {
        val x = min(pos.x, vm.areaW - 240f)
        val y = min(pos.y, vm.areaH - 260f)
        Column(
            Modifier.offset(x = x.dp, y = y.dp).width(228.dp).clip(RoundedCornerShape(14.dp))
                .background(c.surfaceCont).border(1.dp, c.outlineVar, RoundedCornerShape(14.dp))
                .clickable(enabled = false) {}.padding(6.dp),
        ) {
            entries.forEach { e ->
                when (e) {
                    is CtxSep -> Box(Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 8.dp).background(c.outlineVar))
                    is CtxRow -> Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).hoverBg(c.surfaceHigh, RoundedCornerShape(10.dp))
                            .clickable { e.onClick() }.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
                    ) {
                        Sym(e.icon, 19, c.onSurfaceVar, filled = false)
                        Text(e.label, fontSize = 13.5.sp, color = c.onSurface, fontWeight = FontWeight.Normal)
                    }
                }
            }
        }
    }
}
