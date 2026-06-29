package com.florix.launcher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.model.appById
import com.florix.launcher.ui.components.hoverBg
import com.florix.launcher.ui.theme.AppTile
import com.florix.launcher.ui.theme.LocalFlorix

private val deskIds = listOf("files", "browser", "mail", "photos", "docs", "settings")

@Composable
fun DesktopIcons(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    Column(
        Modifier.padding(top = 22.dp, start = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        deskIds.forEach { id ->
            val app = appById(id)
            Column(
                Modifier.width(92.dp).clip(RoundedCornerShape(14.dp))
                    .hoverBg(Color(0x297D6EA0), RoundedCornerShape(14.dp))
                    .pointerInput(id) { detectTapGestures(onDoubleTap = { vm.openApp(id) }) }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                AppTile(app.hue, app.icon, tileSize = 56.dp, radius = 16.dp, glyphSize = 30)
                Text(
                    app.name,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = if (c.isDark) Color(0xF0FFFFFF) else c.onSurface,
                        shadow = Shadow(
                            color = if (c.isDark) Color(0x99000000) else Color(0xB3FFFFFF),
                            offset = Offset(0f, 1f), blurRadius = if (c.isDark) 4f else 2f,
                        ),
                    ),
                )
            }
        }
    }
}
