package com.florix.launcher.ui.overlays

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.AppRepository
import com.florix.launcher.ui.components.AppIcon
import com.florix.launcher.ui.components.hoverBg
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

private val categories = listOf("All", "Apps", "System")

@Composable
fun StartMenu(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val context = LocalContext.current
    val q = vm.query.trim().lowercase()
    val apps = vm.installedApps.filter {
        val catOk = when (vm.category) {
            "Apps" -> !it.isSystem
            "System" -> it.isSystem
            else -> true
        }
        catOk && (q.isEmpty() || it.label.lowercase().contains(q))
    }
    val drawerLabel = if (q.isNotEmpty()) "RESULTS" else if (vm.category == "All") "ALL APPS" else vm.category.uppercase()

    // scrim
    Box(Modifier.fillMaxSize().clickable { vm.closeOverlays() })
    // panel
    Box(Modifier.fillMaxSize().padding(start = 12.dp, bottom = 74.dp), contentAlignment = Alignment.BottomStart) {
        Column(
            Modifier.width(660.dp).fillMaxHeight(0.78f).clip(RoundedCornerShape(28.dp))
                .background(c.surfaceCont).border(1.dp, c.outlineVar, RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}.padding(22.dp),
        ) {
            // search
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(c.surfaceHigh).padding(horizontal = 20.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Sym("search", 24, c.onSurfaceVar, filled = false)
                Box(Modifier.weight(1f)) {
                    if (vm.query.isEmpty()) {
                        Text("Search apps, files and settings", fontSize = 15.sp, color = c.outline)
                    }
                    BasicTextField(
                        value = vm.query, onValueChange = { vm.query = it },
                        textStyle = LocalTextStyle.current.copy(fontSize = 15.sp, color = c.onSurface),
                        cursorBrush = SolidColor(c.primary),
                        singleLine = true,
                    )
                }
            }
            Spacer(Modifier.size(16.dp))
            // categories
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { label ->
                    val sel = vm.category == label
                    Box(
                        Modifier.clip(RoundedCornerShape(20.dp))
                            .background(if (sel) c.primary else c.surfaceHigh)
                            .clickable { vm.category = label }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                    ) { Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = if (sel) c.onPrimary else c.onSurfaceVar) }
                }
            }
            Spacer(Modifier.size(18.dp))
            Text(drawerLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.outline, letterSpacing = 0.5.sp)
            Spacer(Modifier.size(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(apps, key = { it.packageName }) { app ->
                    Column(
                        Modifier.clip(RoundedCornerShape(18.dp)).hoverBg(c.surfaceHigh, RoundedCornerShape(18.dp))
                            .clickable {
                                AppRepository.launchApp(context, app.packageName)
                                vm.closeOverlays()
                            }
                            .padding(horizontal = 6.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        AppIcon(app, size = 52.dp)
                        Text(
                            app.label, fontSize = 12.sp, color = c.onSurface, maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
            Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
            Spacer(Modifier.size(16.dp))
            // user footer
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(percent = 50)).background(c.primary), contentAlignment = Alignment.Center) {
                    Text("P", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = c.onPrimary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Pixel User", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                    Text("Desktop session", fontSize = 11.5.sp, color = c.onSurfaceVar)
                }
                Sym("lock", 22, c.onSurfaceVar, filled = false)
                Spacer(Modifier.width(6.dp))
                Sym("power_settings_new", 22, c.onSurfaceVar, filled = false)
            }
        }
    }
}
