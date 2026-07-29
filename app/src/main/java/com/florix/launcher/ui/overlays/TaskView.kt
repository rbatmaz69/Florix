package com.florix.launcher.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.AppRepository
import com.florix.launcher.data.FlorixState
import com.florix.launcher.model.WinRect
import com.florix.launcher.model.appById
import com.florix.launcher.ui.components.AppIcon
import com.florix.launcher.ui.components.PlaceholderBox
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import com.florix.launcher.ui.theme.glyphColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskView(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().padding(bottom = 64.dp).background(c.scrim).clickable { vm.closeOverlays() }.padding(60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "OPEN WINDOWS · press ` to switch",
            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.inverseOnSurface, letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 26.dp),
        )
        if (vm.windows.isEmpty() && FlorixState.runningApps.isEmpty()) {
            Text("No open windows", fontSize = 15.sp, color = c.inverseOnSurface)
        } else {
            FlowRow(
                Modifier.widthIn(max = 1100.dp),
                horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                vm.windows.forEach { w ->
                    val app = appById(w.app)
                    Column(
                        Modifier.width(300.dp).clip(RoundedCornerShape(18.dp)).background(c.surface)
                            .clickable {
                                vm.focusWin(w.id)
                                vm.taskView = false
                                val i = vm.windows.indexOfFirst { it.id == w.id }
                                if (i >= 0) vm.windows[i] = vm.windows[i].copy(min = false)
                            },
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Sym(app.icon, 19, glyphColor(app.hue, c.isDark), filled = true)
                            Text(app.name, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface, modifier = Modifier.weight(1f))
                            Sym("close", 19, c.onSurfaceVar, filled = false, modifier = Modifier.clickable { vm.closeWin(w.id) })
                        }
                        Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
                        PlaceholderBox(app.name, Modifier.fillMaxWidth().height(150.dp))
                    }
                }
                FlorixState.runningApps.forEach { running ->
                    val app = FlorixState.appByPackage(running.packageName) ?: return@forEach
                    Column(
                        Modifier.width(300.dp).clip(RoundedCornerShape(18.dp)).background(c.surface)
                            .clickable {
                                vm.focusRunning(app.packageName)
                                AppRepository.launchApp(context, app.packageName, WinRect(running.x, running.y, running.w, running.h))
                                vm.taskView = false
                            },
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            AppIcon(app, size = 19.dp)
                            Text(app.label, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface, modifier = Modifier.weight(1f))
                            Sym("close", 19, c.onSurfaceVar, filled = false, modifier = Modifier.clickable { FlorixState.untrack(app.packageName) })
                        }
                        Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
                        PlaceholderBox(app.label, Modifier.fillMaxWidth().height(150.dp))
                    }
                }
            }
        }
    }
}
