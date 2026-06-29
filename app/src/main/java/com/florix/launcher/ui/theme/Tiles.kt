package com.florix.launcher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * oklch → sRGB conversion, so the per-app hued tiles match the mockup exactly
 * (the design expresses every app color as `oklch(L C hue)`).
 */
fun oklch(l: Double, c: Double, hueDeg: Double): Color {
    val h = Math.toRadians(hueDeg)
    val a = c * cos(h)
    val b = c * sin(h)
    val l_ = l + 0.3963377774 * a + 0.2158037573 * b
    val m_ = l - 0.1055613458 * a - 0.0638541728 * b
    val s_ = l - 0.0894841775 * a - 1.2914855480 * b
    val l3 = l_ * l_ * l_
    val m3 = m_ * m_ * m_
    val s3 = s_ * s_ * s_
    val r = 4.0767416621 * l3 - 3.3077115913 * m3 + 0.2309699292 * s3
    val g = -1.2684380046 * l3 + 2.6097574011 * m3 - 0.3413193965 * s3
    val bb = -0.0041960863 * l3 - 0.7034186147 * m3 + 1.7076147010 * s3
    return Color(gamma(r), gamma(g), gamma(bb))
}

private fun gamma(x: Double): Float {
    val c = x.coerceIn(0.0, 1.0)
    val v = if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1.0 / 2.4) - 0.055
    return v.toFloat().coerceIn(0f, 1f)
}

// Ports of tile()/glyph() in the mockup (lines 559-570).
fun tileBg(hue: Int, dark: Boolean): Color =
    if (dark) oklch(0.34, 0.06, hue.toDouble()) else oklch(0.93, 0.05, hue.toDouble())

fun glyphColor(hue: Int, dark: Boolean): Color =
    if (dark) oklch(0.85, 0.11, hue.toDouble()) else oklch(0.50, 0.14, hue.toDouble())

/** A rounded, hue-tinted app tile with its centered filled glyph. */
@Composable
fun AppTile(hue: Int, icon: String, tileSize: Dp, radius: Dp, glyphSize: Int) {
    val colors = LocalFlorix.current
    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(RoundedCornerShape(radius))
            .background(tileBg(hue, colors.isDark)),
        contentAlignment = Alignment.Center,
    ) {
        Sym(icon, glyphSize, glyphColor(hue, colors.isDark), filled = true)
    }
}
