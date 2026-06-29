package com.florix.launcher.ui.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.model.AppInfo
import com.florix.launcher.ui.components.PlaceholderBox
import com.florix.launcher.ui.theme.AppTile
import com.florix.launcher.ui.theme.LocalFlorix

@Composable
fun GenericApp(app: AppInfo) {
    val c = LocalFlorix.current
    Column(
        Modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
    ) {
        AppTile(app.hue, app.icon, tileSize = 80.dp, radius = 24.dp, glyphSize = 44)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(app.name, fontSize = 19.sp, fontWeight = FontWeight.Medium, color = c.onSurface, textAlign = TextAlign.Center)
            Text("Running in desktop mode", fontSize = 13.sp, color = c.onSurfaceVar, textAlign = TextAlign.Center)
        }
        PlaceholderBox(
            "app content",
            Modifier.fillMaxWidth().widthIn(max = 440.dp).height(160.dp).clip(RoundedCornerShape(14.dp)),
        )
    }
}
