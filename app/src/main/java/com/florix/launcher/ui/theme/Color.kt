package com.florix.launcher.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Full Florix color set — a 1:1 port of the `renderVals()` palettes in the
 * Claude Design mockup (Desktop Mode Launcher.dc.html, lines 574-593).
 *
 * Material 3's ColorScheme doesn't expose every slot the design uses by name
 * (surfaceCont / surfaceHigh / inverseOnSurface as wallpaper text, etc.), so we
 * carry our own immutable color bag and provide it via [LocalFlorix].
 */
@Immutable
data class FlorixColors(
    val isDark: Boolean,
    val surface: Color,
    val surfaceLow: Color,
    val surfaceCont: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val onSurface: Color,
    val onSurfaceVar: Color,
    val outline: Color,
    val outlineVar: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryCont: Color,
    val onPrimaryCont: Color,
    val secondaryCont: Color,
    val onSecondaryCont: Color,
    val inverseOnSurface: Color,
    val scrim: Color,
)

enum class Accent { Violet, Blue, Green, Orange }

private data class Seed(
    val primary: Color, val onPrimary: Color,
    val primaryCont: Color, val onPrimaryCont: Color,
    val secondaryCont: Color, val onSecondaryCont: Color,
)

private val seedsLight = mapOf(
    Accent.Violet to Seed(Color(0xFF6750A4), Color(0xFFFFFFFF), Color(0xFFEADDFF), Color(0xFF21005D), Color(0xFFE8DEF8), Color(0xFF1D192B)),
    Accent.Blue to Seed(Color(0xFF415F91), Color(0xFFFFFFFF), Color(0xFFD6E3FF), Color(0xFF001B3E), Color(0xFFDAE2F9), Color(0xFF131C2B)),
    Accent.Green to Seed(Color(0xFF3F6837), Color(0xFFFFFFFF), Color(0xFFC0EFB3), Color(0xFF00210A), Color(0xFFDBE7D0), Color(0xFF131F0E)),
    Accent.Orange to Seed(Color(0xFF8F4C34), Color(0xFFFFFFFF), Color(0xFFFFDBCF), Color(0xFF3A0B00), Color(0xFFF5DDD2), Color(0xFF2C160C)),
)

private val seedsDark = mapOf(
    Accent.Violet to Seed(Color(0xFFD0BCFF), Color(0xFF381E72), Color(0xFF4F378B), Color(0xFFEADDFF), Color(0xFF4A4458), Color(0xFFE8DEF8)),
    Accent.Blue to Seed(Color(0xFFAAC7FF), Color(0xFF0A305F), Color(0xFF284777), Color(0xFFD6E3FF), Color(0xFF3E4759), Color(0xFFDAE2F9)),
    Accent.Green to Seed(Color(0xFFA5D395), Color(0xFF11380B), Color(0xFF275121), Color(0xFFC0EFB3), Color(0xFF3F4A39), Color(0xFFDBE7D0)),
    Accent.Orange to Seed(Color(0xFFFFB59B), Color(0xFF561F0B), Color(0xFF723520), Color(0xFFFFDBCF), Color(0xFF5D4036), Color(0xFFFFDBCF)),
)

fun florixColors(dark: Boolean, accent: Accent): FlorixColors {
    val seed = (if (dark) seedsDark else seedsLight).getValue(accent)
    return if (dark) {
        FlorixColors(
            isDark = true,
            surface = Color(0xFF141218),
            surfaceLow = Color(0xFF1D1B20),
            surfaceCont = Color(0xFF211F26),
            surfaceHigh = Color(0xFF2B2930),
            surfaceHighest = Color(0xFF36343B),
            onSurface = Color(0xFFE6E0E9),
            onSurfaceVar = Color(0xFFCAC4D0),
            outline = Color(0xFF938F99),
            outlineVar = Color(0xFF49454F),
            primary = seed.primary,
            onPrimary = seed.onPrimary,
            primaryCont = seed.primaryCont,
            onPrimaryCont = seed.onPrimaryCont,
            secondaryCont = seed.secondaryCont,
            onSecondaryCont = seed.onSecondaryCont,
            inverseOnSurface = Color(0xFF322F35),
            scrim = Color(0xA6000000),
        )
    } else {
        FlorixColors(
            isDark = false,
            surface = Color(0xFFFEF7FF),
            surfaceLow = Color(0xFFF7F2FA),
            surfaceCont = Color(0xFFF3EDF7),
            surfaceHigh = Color(0xFFECE6F0),
            surfaceHighest = Color(0xFFE6E0E9),
            onSurface = Color(0xFF1D1B20),
            onSurfaceVar = Color(0xFF49454F),
            outline = Color(0xFF79747E),
            outlineVar = Color(0xFFCAC4D0),
            primary = seed.primary,
            onPrimary = seed.onPrimary,
            primaryCont = seed.primaryCont,
            onPrimaryCont = seed.onPrimaryCont,
            secondaryCont = seed.secondaryCont,
            onSecondaryCont = seed.onSecondaryCont,
            inverseOnSurface = Color(0xFFF5EFF7),
            scrim = Color(0x80140C1E),
        )
    }
}

val LocalFlorix = staticCompositionLocalOf { florixColors(dark = false, accent = Accent.Violet) }
