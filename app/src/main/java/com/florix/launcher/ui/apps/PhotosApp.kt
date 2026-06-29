package com.florix.launcher.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import com.florix.launcher.ui.theme.oklch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotosApp() {
    val c = LocalFlorix.current
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Photos", fontSize = 17.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Spacer(Modifier.weight(1f))
            Sym("search", 22, c.onSurfaceVar, filled = false)
            Sym("tune", 22, c.onSurfaceVar, filled = false)
        }
        Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(
                "Today · 12 items",
                fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.onSurfaceVar,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(12) { i ->
                    val hue = ((i * 40) % 360).toDouble()
                    Box(
                        Modifier.size(110.dp).clip(RoundedCornerShape(8.dp))
                            .background(oklch(if (c.isDark) 0.30 else 0.88, 0.05, hue))
                    )
                }
            }
        }
    }
}
