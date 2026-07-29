package com.florix.launcher.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.data.DiagLog
import com.florix.launcher.ui.theme.LocalFlorix

/** Shows [DiagLog] as a compact card; tap to dismiss. Invisible while the log is empty. */
@Composable
fun DiagOverlay() {
    val c = LocalFlorix.current
    val lines = DiagLog.lines
    if (lines.isEmpty()) return
    Column(
        Modifier
            .padding(10.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xE6101014))
            .border(1.dp, c.outlineVar, RoundedCornerShape(12.dp))
            .clickable { DiagLog.clear() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text("FLORIX (tippen zum Schließen)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9AA0AA))
        lines.forEach { line ->
            Text(line, fontSize = 12.sp, color = Color(0xFFE6E6EA))
        }
    }
}
