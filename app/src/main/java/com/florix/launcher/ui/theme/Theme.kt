package com.florix.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun FlorixTheme(
    dark: Boolean,
    accent: Accent,
    content: @Composable () -> Unit,
) {
    val colors = florixColors(dark, accent)
    // Feed the same palette into a Material3 scheme so ripples/text selection
    // and any stock components inherit sensible colors.
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryCont,
            onPrimaryContainer = colors.onPrimaryCont,
            secondaryContainer = colors.secondaryCont,
            onSecondaryContainer = colors.onSecondaryCont,
            background = colors.surface,
            onBackground = colors.onSurface,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceHigh,
            onSurfaceVariant = colors.onSurfaceVar,
            outline = colors.outline,
            outlineVariant = colors.outlineVar,
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryCont,
            onPrimaryContainer = colors.onPrimaryCont,
            secondaryContainer = colors.secondaryCont,
            onSecondaryContainer = colors.onSecondaryCont,
            background = colors.surface,
            onBackground = colors.onSurface,
            surface = colors.surface,
            onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceHigh,
            onSurfaceVariant = colors.onSurfaceVar,
            outline = colors.outline,
            outlineVariant = colors.outlineVar,
        )
    }
    CompositionLocalProvider(LocalFlorix provides colors) {
        MaterialTheme(colorScheme = scheme, typography = FlorixTypography, content = content)
    }
}
