package com.florix.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.drawable.toBitmap
import com.florix.launcher.data.InstalledApp

/** Renders a real installed app's launcher icon at [size]. */
@Composable
fun AppIcon(app: InstalledApp, size: Dp, modifier: Modifier = Modifier) {
    val px = with(LocalDensity.current) { size.roundToPx() }.coerceAtLeast(1)
    val bitmap: ImageBitmap = remember(app.packageName, px) {
        app.icon.toBitmap(width = px, height = px).asImageBitmap()
    }
    Image(bitmap = bitmap, contentDescription = app.label, modifier = modifier.size(size))
}
