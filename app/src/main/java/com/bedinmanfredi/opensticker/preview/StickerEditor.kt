package com.bedinmanfredi.opensticker.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.sticker.StickerColor
import com.bedinmanfredi.opensticker.sticker.StickerEdits
import com.bedinmanfredi.opensticker.sticker.StickerLook
import com.bedinmanfredi.opensticker.sticker.StickerShape
import com.bedinmanfredi.opensticker.ui.components.ColorSwatch
import com.bedinmanfredi.opensticker.ui.components.LabeledSlider
import com.bedinmanfredi.opensticker.ui.components.SecondaryButton
import com.bedinmanfredi.opensticker.ui.components.SegmentedControl
import com.bedinmanfredi.opensticker.ui.components.TextAction
import com.bedinmanfredi.opensticker.ui.components.ToolButton
import com.bedinmanfredi.opensticker.ui.theme.AppShapes
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.AppType
import com.bedinmanfredi.opensticker.ui.theme.Sizes
import com.bedinmanfredi.opensticker.ui.theme.Spacing
import kotlin.math.roundToInt

/** The tools under the sticker. Each opens its panel; the subject is for photos only. */
enum class EditTool { SHAPE, DRAW, SUBJECT, BORDER, TEXT }

/** How the subject is touched up by hand: taking away or putting back. */
enum class Brush { ERASE, RESTORE }

/** Size of the finger when touching up the subject, as a share of the side: smallest and largest. */
private const val BRUSH_MIN = 0.02f
private const val BRUSH_MAX = 0.1f

/**
 * The square of the sticker as it will come out: the video or picture inside, cut to its shape
 * and subject, with its border and writing; transparent parts show a chequered background.
 *
 * What a finger does depends on the open [tool]: it draws the shape by hand, touches up the
 * subject, or moves the writing. Otherwise two fingers enlarge the video or picture and, once
 * enlarged, one finger moves it (before that, a finger scrolls the page as usual).
 */
@Composable
fun StickerSquare(
    state: PreviewUiState,
    tool: EditTool?,
    brush: Brush,
    brushSize: Float,
    enabled: Boolean,
    onTransform: (zoomChange: Float, moveX: Float, moveY: Float) -> Unit,
    onDrawn: (List<Float>) -> Unit,
    onBrush: (fromX: Float, fromY: Float, toX: Float, toY: Float) -> Unit,
    onMoveText: (moveX: Float, moveY: Float, zoomChange: Float) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = AppTheme.colors
    val look = state.look
    val mask = remember(look) { look?.mask?.asImageBitmap() }
    val border = remember(look) { look?.border?.asImageBitmap() }
    val overlay = remember(look) { look?.overlay?.asImageBitmap() }
    val contentScale = look?.contentScale ?: 1f

    val enlarged by rememberUpdatedState(state.framing.zoom > 1f)
    val currentScale by rememberUpdatedState(StickerLook.contentScale(state.edits, StickerLook.PREVIEW_SIDE))
    val hasText by rememberUpdatedState(!state.edits.text?.text.isNullOrBlank())
    // The line being drawn by hand, and where the finger touching up the subject is.
    var drawing by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var finger by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier
            .widthIn(max = 300.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(AppShapes.card)
            .drawBehind { drawChequers(colors.surface, colors.outline) }
            .border(Sizes.border, colors.outline, AppShapes.card)
            .pointerInput(enabled, tool) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    when (tool) {
                        EditTool.DRAW -> {
                            down.consume()
                            val points = mutableListOf(down.position)
                            drawing = points.toList()
                            do {
                                val event = awaitPointerEvent()
                                event.changes.forEach { change ->
                                    if (change.positionChanged()) {
                                        points += change.position
                                        change.consume()
                                    }
                                }
                                drawing = points.toList()
                            } while (event.changes.any { it.pressed })
                            // Kept in the coordinates of the content, before it shrinks for the border.
                            onDrawn(
                                points.flatMap {
                                    listOf(
                                        (it.x / size.width - 0.5f) / currentScale + 0.5f,
                                        (it.y / size.height - 0.5f) / currentScale + 0.5f
                                    )
                                }
                            )
                            drawing = emptyList()
                        }
                        EditTool.SUBJECT -> {
                            down.consume()
                            var last = down.position
                            finger = last
                            onBrush(
                                last.x / size.width,
                                last.y / size.height,
                                last.x / size.width,
                                last.y / size.height
                            )
                            do {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (change.positionChanged()) {
                                    val now = change.position
                                    onBrush(
                                        last.x / size.width,
                                        last.y / size.height,
                                        now.x / size.width,
                                        now.y / size.height
                                    )
                                    last = now
                                    finger = now
                                    change.consume()
                                }
                            } while (event.changes.any { it.pressed })
                            finger = null
                        }
                        EditTool.TEXT -> {
                            if (!hasText) return@awaitEachGesture
                            do {
                                val event = awaitPointerEvent()
                                val pan = event.calculatePan()
                                onMoveText(pan.x / size.width, pan.y / size.height, event.calculateZoom())
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            } while (event.changes.any { it.pressed })
                        }
                        else -> {
                            do {
                                val event = awaitPointerEvent()
                                val fingers = event.changes.count { it.pressed }
                                if (fingers >= 2 || enlarged) {
                                    val pan = event.calculatePan()
                                    onTransform(event.calculateZoom(), pan.x / size.width, pan.y / size.height)
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        border?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize()) }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    // Drawn apart, so the mask cuts only the video or picture.
                    if (mask != null) compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    mask?.let {
                        drawImage(
                            it,
                            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            blendMode = BlendMode.DstIn
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            content()
        }
        overlay?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize()) }
        if (drawing.size > 1) {
            val line = remember(drawing) {
                Path().apply {
                    moveTo(drawing.first().x, drawing.first().y)
                    drawing.drop(1).forEach { lineTo(it.x, it.y) }
                }
            }
            Box(
                Modifier.fillMaxSize().drawBehind {
                    drawPath(line, Color.White, style = Stroke(width = 5.dp.toPx()))
                    drawPath(
                        line,
                        colors.primary,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 6.dp.toPx()))
                        )
                    )
                }
            )
        }
        finger?.let { at ->
            Box(
                Modifier.fillMaxSize().drawBehind {
                    val radius = brushSize * size.width
                    drawCircle(colors.primary.copy(alpha = 0.15f), radius, at)
                    drawCircle(colors.primary, radius, at, style = Stroke(width = 1.5.dp.toPx()))
                }
            )
        }
    }
}

/** The chequered background that stands for "transparent". */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawChequers(light: Color, dark: Color) {
    drawRect(light)
    val cell = 10.dp.toPx()
    val columns = (size.width / cell).toInt() + 1
    val rows = (size.height / cell).toInt() + 1
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            if ((row + column) % 2 == 1) {
                drawRect(dark, topLeft = Offset(column * cell, row * cell), size = Size(cell, cell))
            }
        }
    }
}

/** The row of tools under the sticker. A blue dot marks the tools in use. */
@Composable
fun EditToolRow(
    tools: List<EditTool>,
    selected: EditTool?,
    edits: StickerEdits,
    enabled: Boolean,
    onSelect: (EditTool) -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        tools.forEach { tool ->
            val (icon, label) = when (tool) {
                EditTool.SHAPE -> R.drawable.ic_tool_shape to R.string.edit_tool_shape
                EditTool.DRAW -> R.drawable.ic_tool_draw to R.string.edit_tool_draw
                EditTool.SUBJECT -> R.drawable.ic_tool_subject to R.string.edit_tool_subject
                EditTool.BORDER -> R.drawable.ic_tool_border to R.string.edit_tool_border
                EditTool.TEXT -> R.drawable.ic_tool_text to R.string.edit_tool_text
            }
            val active = when (tool) {
                EditTool.SHAPE -> edits.shape != StickerShape.SQUARE && edits.shape != StickerShape.DRAWN
                EditTool.DRAW -> edits.shape == StickerShape.DRAWN
                EditTool.SUBJECT -> edits.subject
                EditTool.BORDER -> edits.border != null
                EditTool.TEXT -> !edits.text?.text.isNullOrBlank()
            }
            ToolButton(
                painter = painterResource(icon),
                label = stringResource(label),
                selected = tool == selected,
                active = active,
                onClick = { onSelect(tool) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** The panel of the open [tool], under the row of tools. "Fatto" closes it. */
@Composable
fun EditPanel(
    tool: EditTool,
    state: PreviewUiState,
    viewModel: PreviewViewModel,
    brush: Brush,
    onBrush: (Brush) -> Unit,
    brushSize: Float,
    onBrushSize: (Float) -> Unit,
    enabled: Boolean,
    onDone: () -> Unit
) {
    val colors = AppTheme.colors
    val title = when (tool) {
        EditTool.SHAPE -> R.string.edit_tool_shape
        EditTool.DRAW -> R.string.edit_tool_draw
        EditTool.SUBJECT -> R.string.edit_tool_subject
        EditTool.BORDER -> R.string.edit_tool_border
        EditTool.TEXT -> R.string.edit_tool_text
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(AppShapes.card)
            .background(colors.surface)
            .border(Sizes.border, colors.outline, AppShapes.card)
            .padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(title),
                style = AppType.title,
                color = colors.onBackground,
                modifier = Modifier.weight(1f)
            )
            TextAction(text = stringResource(R.string.edit_done), onClick = onDone)
        }
        when (tool) {
            EditTool.SHAPE -> ShapePanel(state.edits.shape, enabled, viewModel::setShape)
            EditTool.DRAW -> {
                Hint(stringResource(R.string.edit_draw_hint))
                if (state.edits.shape == StickerShape.DRAWN) {
                    SecondaryButton(
                        text = stringResource(R.string.edit_draw_restart),
                        onClick = viewModel::clearDrawn,
                        enabled = enabled
                    )
                }
            }
            EditTool.SUBJECT -> SubjectPanel(state, viewModel, brush, onBrush, brushSize, onBrushSize, enabled)
            EditTool.BORDER -> BorderPanel(state.edits, viewModel)
            EditTool.TEXT -> TextPanel(state.edits, viewModel, enabled)
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = AppType.bodySmall, color = AppTheme.colors.onSurfaceVariant)
}

@Composable
private fun ShapePanel(current: StickerShape, enabled: Boolean, onSelect: (StickerShape) -> Unit) {
    val shapes = listOf(
        StickerShape.SQUARE to R.string.edit_shape_square,
        StickerShape.ROUNDED to R.string.edit_shape_rounded,
        StickerShape.CIRCLE to R.string.edit_shape_circle,
        StickerShape.HEART to R.string.edit_shape_heart,
        StickerShape.STAR to R.string.edit_shape_star,
        StickerShape.BUBBLE to R.string.edit_shape_bubble
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        shapes.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                row.forEach { (shape, label) ->
                    ShapeTile(
                        shape = shape,
                        label = stringResource(label),
                        selected = shape == current,
                        enabled = enabled,
                        onClick = { onSelect(shape) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
    Hint(stringResource(R.string.edit_shape_hint))
}

/** A shape to pick, drawn with the same outline the sticker will have. */
@Composable
private fun ShapeTile(
    shape: StickerShape,
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val tint = if (selected) colors.accent else colors.onSurfaceVariant
    Column(
        modifier
            .clip(AppShapes.button)
            .background(if (selected) colors.primaryContainer else colors.background)
            .border(
                if (selected) Sizes.buttonBorder else Sizes.border,
                if (selected) colors.accent else colors.outline,
                AppShapes.button
            )
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = Spacing.s),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Box(
            Modifier.size(28.dp).drawBehind {
                StickerEdits(shape = shape).shapePath(size.width)?.let { drawPath(it.asComposePath(), tint) }
                    ?: drawRect(tint, topLeft = Offset(size.width * 0.06f, size.width * 0.06f), size = size * 0.88f)
            }
        )
        Text(
            label,
            style = AppType.bodySmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun SubjectPanel(
    state: PreviewUiState,
    viewModel: PreviewViewModel,
    brush: Brush,
    onBrush: (Brush) -> Unit,
    brushSize: Float,
    onBrushSize: (Float) -> Unit,
    enabled: Boolean
) {
    when (state.subject) {
        SubjectSearch.NOT_STARTED, SubjectSearch.SEARCHING -> Hint(stringResource(R.string.edit_subject_searching))
        SubjectSearch.NOTHING -> Hint(stringResource(R.string.edit_subject_nothing))
        SubjectSearch.FAILED -> {
            Hint(stringResource(R.string.edit_subject_failed))
            SecondaryButton(
                text = stringResource(R.string.edit_subject_retry),
                onClick = viewModel::findSubject,
                enabled = enabled
            )
        }
        SubjectSearch.FOUND -> if (state.edits.subject) {
            Hint(stringResource(R.string.edit_subject_found))
            SegmentedControl(
                options = listOf(
                    Brush.ERASE to stringResource(R.string.edit_subject_erase),
                    Brush.RESTORE to stringResource(R.string.edit_subject_restore)
                ),
                selected = brush,
                onSelect = onBrush
            )
            LabeledSlider(
                title = stringResource(R.string.edit_subject_finger),
                value = brushSize,
                onValueChange = onBrushSize,
                range = BRUSH_MIN..BRUSH_MAX
            )
            TextAction(
                text = stringResource(R.string.edit_subject_off),
                onClick = viewModel::dropSubject,
                enabled = enabled
            )
        } else {
            SecondaryButton(
                text = stringResource(R.string.edit_subject_on),
                onClick = viewModel::findSubject,
                enabled = enabled
            )
        }
    }
}

/** Default size of the finger when touching up the subject. */
const val BRUSH_DEFAULT = 0.04f

/** The colours of the border and the writing, with their names. */
private val stickerColors = listOf(
    StickerColor.WHITE to R.string.edit_color_white,
    StickerColor.BLACK to R.string.edit_color_black,
    StickerColor.YELLOW to R.string.edit_color_yellow,
    StickerColor.RED to R.string.edit_color_red,
    StickerColor.BLUE to R.string.edit_color_blue
)

@Composable
private fun BorderPanel(edits: StickerEdits, viewModel: PreviewViewModel) {
    val options = listOf<Pair<StickerColor?, Int>>(null to R.string.edit_border_none) +
        stickerColors.filter { it.first != StickerColor.RED }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        options.forEach { (color, name) ->
            val label = stringResource(name)
            ColorSwatch(
                color = color?.let { Color(it.argb) },
                selected = edits.border == color,
                description = label,
                caption = label,
                onClick = { viewModel.setBorder(color) }
            )
        }
    }
    if (edits.border != null) {
        LabeledSlider(
            title = stringResource(R.string.edit_border_width),
            value = edits.borderWidth,
            onValueChange = viewModel::setBorderWidth,
            start = stringResource(R.string.edit_border_thin),
            end = stringResource(R.string.edit_border_thick)
        )
    }
}

@Composable
private fun TextPanel(edits: StickerEdits, viewModel: PreviewViewModel, enabled: Boolean) {
    val colors = AppTheme.colors
    val text = edits.text
    OutlinedTextField(
        value = text?.text.orEmpty(),
        onValueChange = viewModel::setText,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = AppType.body,
        placeholder = {
            Text(stringResource(R.string.edit_text_placeholder), style = AppType.body, color = colors.onSurfaceVariant)
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done
        ),
        shape = AppShapes.button,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.outline,
            cursorColor = colors.accent,
            focusedTextColor = colors.onBackground,
            unfocusedTextColor = colors.onBackground
        )
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        stickerColors.forEach { (color, name) ->
            ColorSwatch(
                color = Color(color.argb),
                selected = (text?.color ?: StickerColor.WHITE) == color,
                description = stringResource(name),
                onClick = { viewModel.setTextColor(color) },
                size = 32.dp
            )
        }
    }
    Hint(stringResource(R.string.edit_text_hint))
}
