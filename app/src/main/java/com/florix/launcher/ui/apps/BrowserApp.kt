package com.florix.launcher.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.ui.components.stripedPlaceholder
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

@Composable
fun BrowserApp() {
    val c = LocalFlorix.current
    Column(Modifier.fillMaxSize()) {
        // tab strip
        Row(
            Modifier.fillMaxWidth().background(c.surfaceLow).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)).background(c.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Sym("public", 16, c.onSurfaceVar, filled = false)
                Text("New Tab", fontSize = 13.sp, color = c.onSurface)
                Sym("close", 15, c.outline, filled = false)
            }
            Sym("add", 20, c.onSurfaceVar, filled = false)
        }
        Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
        // address bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Sym("arrow_back", 20, c.onSurfaceVar, filled = false)
            Sym("arrow_forward", 20, c.outline, filled = false)
            Sym("refresh", 20, c.onSurfaceVar, filled = false)
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(c.surfaceHigh)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Sym("lock", 16, Color(0xFF1F8A5B), filled = true)
                Text("https://www.example.com", fontSize = 13.sp, color = c.onSurface)
            }
            Sym("more_vert", 20, c.onSurfaceVar, filled = false)
        }
        Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
        Box(Modifier.fillMaxSize().stripedPlaceholder(), contentAlignment = Alignment.Center) {
            Text(
                "web content", color = c.outline, fontSize = 13.sp,
                fontFamily = com.florix.launcher.ui.theme.MonoFamily, letterSpacing = 1.sp,
            )
        }
    }
}
