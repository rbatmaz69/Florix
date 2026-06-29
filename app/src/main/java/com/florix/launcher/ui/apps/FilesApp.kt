package com.florix.launcher.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.ui.components.hoverBg
import com.florix.launcher.ui.theme.LocalFlorix
import com.florix.launcher.ui.theme.Sym
import com.florix.launcher.ui.theme.glyphColor

private data class FileItem(val name: String, val icon: String, val hue: Int)

private val folders = listOf("Projects", "Reports", "Invoices", "Design", "Archive")
private val files = listOf(
    FileItem("Q3-plan.pdf", "picture_as_pdf", 25),
    FileItem("budget.xlsx", "table_chart", 150),
    FileItem("notes.txt", "description", 255),
    FileItem("cover.png", "image", 80),
    FileItem("demo.mp4", "movie", 25),
    FileItem("mixdown.mp3", "audio_file", 55),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilesApp() {
    val c = LocalFlorix.current
    Column(Modifier.fillMaxSize()) {
        // toolbar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Sym("arrow_back", 20, c.onSurfaceVar, filled = false)
            Sym("arrow_forward", 20, c.outlineVar, filled = false)
            Sym("arrow_upward", 20, c.onSurfaceVar, filled = false)
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(c.surfaceHigh)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("This device", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
                Text("›", fontSize = 13.sp, color = c.outline)
                Text("Documents", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            }
            Row(
                Modifier.width(200.dp).clip(RoundedCornerShape(10.dp)).background(c.surfaceHigh)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Sym("search", 18, c.outline, filled = false)
                Text("Search", fontSize = 13.sp, color = c.outline)
            }
        }
        Divider()
        Row(Modifier.fillMaxSize()) {
            // sidebar
            Column(
                Modifier.width(188.dp).fillMaxHeight().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    "QUICK ACCESS",
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.outline,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
                SidebarItem("description", "Documents", selected = true)
                SidebarItem("download", "Downloads")
                SidebarItem("image", "Pictures")
                SidebarItem("cloud", "Drive")
                SidebarItem("smartphone", "Internal storage")
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(c.outlineVar))
            // content
            Column(
                Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(16.dp)
            ) {
                SectionLabel("FOLDERS")
                FlowRow(
                    Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    folders.forEach { GridTile(it) { Sym("folder", 42, Color(0xFF7AA6E0), filled = true) } }
                }
                SectionLabel("FILES")
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    files.forEach { f ->
                        GridTile(f.name) { Sym(f.icon, 38, glyphColor(f.hue, c.isDark), filled = true) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Divider() {
    val c = LocalFlorix.current
    Box(Modifier.fillMaxWidth().size(1.dp).background(c.outlineVar))
}

@Composable
private fun SectionLabel(text: String) {
    val c = LocalFlorix.current
    Text(
        text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = c.outline,
        letterSpacing = 0.5.sp, modifier = Modifier.padding(bottom = 12.dp),
    )
}

@Composable
private fun SidebarItem(icon: String, label: String, selected: Boolean = false) {
    val c = LocalFlorix.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(if (selected) c.secondaryCont else Color.Transparent)
            .then(if (selected) Modifier else Modifier.hoverBg(c.surfaceHigh, RoundedCornerShape(10.dp)))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Sym(icon, 19, if (selected) c.onSecondaryCont else c.onSurfaceVar, filled = true)
        Text(
            label, fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) c.onSecondaryCont else c.onSurface,
        )
    }
}

@Composable
private fun GridTile(name: String, glyph: @Composable () -> Unit) {
    val c = LocalFlorix.current
    Column(
        Modifier.width(108.dp).clip(RoundedCornerShape(14.dp))
            .hoverBg(c.surfaceHigh, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        glyph()
        Text(name, fontSize = 12.5.sp, color = c.onSurface, maxLines = 1)
    }
}
