package com.florix.launcher.ui.desktop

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.data.AppRepository
import com.florix.launcher.ui.components.AppIcon
import com.florix.launcher.ui.components.hoverBg
import com.florix.launcher.ui.theme.LocalFlorix

@Composable
fun DesktopIcons(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    val context = LocalContext.current
    val apps = vm.favorites.mapNotNull { vm.appByPackage(it) }
    Column(
        Modifier.padding(top = 22.dp, start = 22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        apps.forEach { app ->
            Column(
                Modifier.width(92.dp).clip(RoundedCornerShape(14.dp))
                    .hoverBg(Color(0x297D6EA0), RoundedCornerShape(14.dp))
                    .pointerInput(app.packageName) {
                        // A normal tap opens the app as a real freeform system window (the goal).
                        detectTapGestures(
                            onTap = { AppRepository.launchApp(context, app.packageName, vm.nextCascadePosition()) },
                            onDoubleTap = { AppRepository.launchApp(context, app.packageName, vm.nextCascadePosition()) },
                        )
                    }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                AppIcon(app, size = 56.dp)
                Text(
                    app.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
