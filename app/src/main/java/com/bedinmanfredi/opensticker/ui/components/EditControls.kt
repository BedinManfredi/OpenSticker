package com.bedinmanfredi.opensticker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bedinmanfredi.opensticker.ui.theme.AppShapes
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.AppType
import com.bedinmanfredi.opensticker.ui.theme.Sizes
import com.bedinmanfredi.opensticker.ui.theme.Spacing

/** Small caption under a round tool or a colour. */
private val captionStyle get() = AppType.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp)

/**
 * A round tool with its name underneath. [selected] while its panel is open; [active] (a blue
 * dot) while what it does is in use on the sticker.
 */
@Composable
fun ToolButton(
    painter: Painter,
    label: String,
    selected: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = AppTheme.colors
    val tint = if (selected) colors.accent else colors.onBackground
    Column(
        modifier = modifier
            .clip(AppShapes.button)
            .clickable(enabled = enabled, role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Box {
            Box(
                Modifier
                    .size(Sizes.minTouchTarget)
                    .clip(AppShapes.round)
                    .background(if (selected) colors.primaryContainer else colors.surface)
                    .border(
                        if (selected) Sizes.buttonBorder else Sizes.border,
                        if (selected) colors.accent else colors.outline,
                        AppShapes.round
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(painter, contentDescription = null, tint = tint, modifier = Modifier.size(Sizes.icon))
            }
            if (active) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .size(12.dp)
                        .clip(AppShapes.round)
                        .background(colors.background)
                        .padding(2.dp)
                        .clip(AppShapes.round)
                        .background(colors.primary)
                )
            }
        }
        Text(
            label,
            style = captionStyle,
            color = if (selected) colors.accent else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * A colour to pick for the sticker, round, with an optional caption. [color] null is "none":
 * drawn as a struck-out circle.
 */
@Composable
fun ColorSwatch(
    color: Color?,
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    size: Dp = 40.dp
) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .clip(AppShapes.button)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                this.selected = selected
            }
            .padding(Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(size + 8.dp)
                .border(Sizes.buttonBorder, if (selected) colors.accent else Color.Transparent, AppShapes.round)
                .padding(4.dp)
                .clip(AppShapes.round)
                .background(color ?: colors.surface)
                .border(Sizes.border, colors.outline, AppShapes.round),
            contentAlignment = Alignment.Center
        ) {
            if (color == null) {
                Box(
                    Modifier
                        .rotate(-45f)
                        .size(width = size * 0.6f, height = 2.dp)
                        .background(colors.danger)
                )
            }
        }
        if (caption != null) {
            Text(caption, style = captionStyle, color = if (selected) colors.accent else colors.onSurfaceVariant)
        }
    }
}

/** A value between two ends, with a title above and optional words at the ends. */
@Composable
fun LabeledSlider(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    start: String? = null,
    end: String? = null,
    range: ClosedFloatingPointRange<Float> = 0f..1f
) {
    val colors = AppTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(title, style = AppType.bodySmall.copy(fontWeight = FontWeight.Bold), color = colors.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            start?.let { Text(it, style = captionStyle, color = colors.onSurfaceVariant) }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = colors.primary,
                    activeTrackColor = colors.primary,
                    inactiveTrackColor = colors.outline
                )
            )
            end?.let { Text(it, style = captionStyle, color = colors.onSurfaceVariant) }
        }
    }
}
