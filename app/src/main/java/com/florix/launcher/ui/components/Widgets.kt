package com.florix.launcher.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.florix.launcher.ui.theme.LocalFlorix

/** Adds a background only while a pointer is hovering (mouse / trackpad). */
fun Modifier.hoverBg(color: Color, shape: Shape = RectangleShape): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    hoverable(interaction).then(if (hovered) Modifier.background(color, shape) else Modifier)
}

/** Material-style pill toggle — visual only; the surrounding row handles the click.
 *  Port of sw() in the mockup (lines 551-557). */
@Composable
fun FloSwitch(on: Boolean) {
    val c = LocalFlorix.current
    val thumb by animateDpAsState(if (on) 16.dp else 12.dp, label = "thumb")
    val offsetX by animateDpAsState(if (on) 24.dp else 6.dp, label = "offsetX")
    Box(
        Modifier
            .size(48.dp, 28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (on) c.primary else c.surfaceHighest)
            .border(2.dp, if (on) c.primary else c.outline, RoundedCornerShape(14.dp))
    ) {
        Box(
            Modifier
                .offset(x = offsetX, y = (28.dp - thumb) / 2)
                .size(thumb)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (on) c.onPrimary else c.outline)
        )
    }
}

/** A rounded settings card with a title, subtitle and trailing switch. */
@Composable
fun ToggleRow(title: String, subtitle: String, on: Boolean, onToggle: () -> Unit) {
    val c = LocalFlorix.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surfaceCont)
            .clickable { onToggle() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, color = c.onSurface)
            Text(subtitle, fontSize = 12.5.sp, color = c.onSurfaceVar)
        }
        FloSwitch(on)
    }
}

/** Diagonal striped "content placeholder" background (port of placeholderBg). */
fun Modifier.stripedPlaceholder(): Modifier = composed {
    val c = LocalFlorix.current
    drawBehind {
        drawRect(c.surfaceHigh)
        val band = 12.dp.toPx()
        val step = band * 2
        val h = size.height
        val w = size.width
        var x = -h
        while (x < w) {
            val p = Path().apply {
                moveTo(x, h)
                lineTo(x + h, 0f)
                lineTo(x + h + band, 0f)
                lineTo(x + band, h)
                close()
            }
            drawPath(p, c.surfaceCont)
            x += step
        }
    }
}

/** Striped placeholder with a centered mono label. */
@Composable
fun PlaceholderBox(label: String, modifier: Modifier = Modifier) {
    val c = LocalFlorix.current
    Box(modifier.stripedPlaceholder(), contentAlignment = Alignment.Center) {
        Text(
            label,
            color = c.outline,
            fontSize = 13.sp,
            fontFamily = com.florix.launcher.ui.theme.MonoFamily,
            letterSpacing = 1.sp,
        )
    }
}

/** A segmented pill button (used in connection + settings option groups). */
@Composable
fun SegButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    transparentWhenOff: Boolean = false,
    onClick: () -> Unit,
) {
    val c = LocalFlorix.current
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    selected -> c.primaryCont
                    transparentWhenOff -> Color.Transparent
                    else -> c.surface
                }
            )
            .border(
                1.dp,
                if (selected) c.primary else c.outlineVar,
                RoundedCornerShape(12.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) c.onPrimaryCont else c.onSurface,
        )
    }
}
