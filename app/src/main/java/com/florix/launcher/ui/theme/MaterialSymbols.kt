package com.florix.launcher.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.florix.launcher.R

/**
 * Material Symbols Rounded rendered as ligatures — `Sym("desktop_windows")`
 * draws the icon, keeping the exact icon names from the mockup.
 *
 * The bundled file is the variable font, so we derive two families from it via
 * the FILL axis: filled (FILL 1) for app glyphs, outlined (FILL 0) for chrome.
 */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun symbolsFamily(fill: Float, weight: Int): FontFamily =
    FontFamily(
        Font(
            resId = R.font.material_symbols_rounded,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight),
                FontVariation.Setting("FILL", fill),
                FontVariation.Setting("GRAD", 0f),
            ),
        )
    )

val SymbolsFilled: FontFamily = symbolsFamily(1f, 500)
val SymbolsOutlined: FontFamily = symbolsFamily(0f, 400)

@Composable
fun Sym(
    name: String,
    size: Int,
    color: Color = LocalContentColor.current,
    filled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Text(
        text = name,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        lineHeight = size.sp,
        fontFamily = if (filled) SymbolsFilled else SymbolsOutlined,
        style = androidx.compose.ui.text.TextStyle(
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.Both,
            ),
        ),
    )
}
