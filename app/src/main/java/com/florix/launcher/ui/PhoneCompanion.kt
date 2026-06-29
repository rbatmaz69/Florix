package com.florix.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.florix.launcher.LauncherViewModel
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym

/**
 * The phone surface shown while the Florix desktop is running on an external
 * monitor — a status header and a touchpad area (the phone acts as input).
 */
@Composable
fun PhoneCompanion(vm: LauncherViewModel) {
    val c = LocalFlorix.current
    Column(
        Modifier.fillMaxSize().background(c.surface).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Box(Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(c.primaryCont), contentAlignment = Alignment.Center) {
            Sym("desktop_windows", 38, c.onPrimaryCont, filled = false)
        }
        Spacer(Modifier.height(16.dp))
        Text("Desktop active on monitor", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = c.onSurface, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("Florix is running on the external display.\nUse this screen as a touchpad.", fontSize = 13.sp, color = c.onSurfaceVar, textAlign = TextAlign.Center, lineHeight = 19.sp)
        Spacer(Modifier.height(24.dp))
        // touchpad surface
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp))
                .background(c.surfaceHigh).border(1.dp, c.outlineVar, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Sym("touch_app", 40, c.outline, filled = false)
                Text("Touchpad", fontSize = 13.sp, color = c.outline)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
