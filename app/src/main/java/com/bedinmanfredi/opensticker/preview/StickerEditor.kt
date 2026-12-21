package com.bedinmanfredi.opensticker.preview

import android.graphics.RectF
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.sticker.StickerColor
import com.bedinmanfredi.opensticker.sticker.StickerEdits
import com.bedinmanfredi.opensticker.sticker.StickerFont
import com.bedinmanfredi.opensticker.sticker.StickerLook
import com.bedinmanfredi.opensticker.sticker.StickerShape
import com.bedinmanfredi.opensticker.sticker.TextStyle
import com.bedinmanfredi.opensticker.ui.components.ColorSpectrum
import com.bedinmanfredi.opensticker.ui.components.ColorSwatch
import com.bedinmanfredi.opensticker.ui.components.IconAction
import com.bedinmanfredi.opensticker.ui.components.LabeledSlider
import com.bedinmanfredi.opensticker.ui.components.OtherColorSwatch
import com.bedinmanfredi.opensticker.ui.components.TextAction
import com.bedinmanfredi.opensticker.ui.components.ToolButton
import com.bedinmanfredi.opensticker.ui.theme.AppShapes
import com.bedinmanfredi.opensticker.ui.theme.AppTheme
import com.bedinmanfredi.opensticker.ui.theme.AppType
import com.bedinmanfredi.opensticker.ui.theme.Sizes
import com.bedinmanfredi.opensticker.ui.theme.Spacing
import kotlin.math.abs
import kotlin.math.roundToInt

/** The tools under the sticker. Each opens its own page; the subject is for photos only. */
enum class EditTool { SHAPE, DRAW, SUBJECT, BORDER, TEXT }

/** How the subject is touched up by hand: taking away or putting back. */
enum class Brush { ERASE, RESTORE }

/** Size of the finger when touching up the subject, as a share of the side: smallest and largest. */
private const val BRUSH_MIN = 0.02f
private const val BRUSH_MAX = 0.1f

/** Default size of the finger when touching up the subject. */
const val BRUSH_DEFAULT = 0.04f

/** Half the widest the writing can be, as a share of the side: a tap this close to its centre picks it. */
private const val TEXT_HALF_WIDTH = 0.46f

/** Side of the sticker on the main page and, at most, in the page of a tool. */
val STICKER_SIDE = 300.dp
val STICKER_SIDE_LARGE = 380.dp

/**
 * The square of the sticker as it will come out: the video or picture inside, cut to its shape
 * and subject, with its border and writing; transparent parts show a chequered background.
 *
 * What a finger does depends on the open [tool]: it moves and sizes the shape (or the picture,
 * when there is no shape to move), draws the shape by hand, touches up the subject, or moves the
 * writing. With no tool open two fingers enlarge the video or picture and, once enlarged, one
 * finger moves it (before that, a finger scrolls the page as usual); a tap on the writing opens it.
 *
 * While the writing is dragged [onTextDrag] gets where the finger is on the screen, and null
 * with the place where it was let go when it ends.
 */
@Composable
fun StickerSquare(
    state: PreviewUiState,
    tool: EditTool?,
    brush: Brush,
    brushSize: Float,
    enabled: Boolean,
    maxSide: Dp,
    onTransform: (zoomChange: Float, moveX: Float, moveY: Float) -> Unit,
    onShapeTransform: (moveX: Float, moveY: Float, zoomChange: Float) -> Unit,
    onDrawn: (List<Float>) -> Unit,
    onBrush: (fromX: Float, fromY: Float, toX: Float, toY: Float) -> Unit,
    onMoveText: (moveX: Float, moveY: Float, zoomChange: Float) -> Unit,
    onGestureStart: () -> Unit,
    onStrokeStart: () -> Unit,
    onTextTap: () -> Unit,
    onTextSelect: () -> Unit,
    onTextDrag: (finger: Offset?, released: Offset?) -> Unit,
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
    val text by rememberUpdatedState(state.edits.text)
    val edits by rememberUpdatedState(state.edits)
    // The line being drawn by hand, and where the finger touching up the subject is.
    var drawing by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    var place by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val movableShape = tool == EditTool.SHAPE &&
        state.edits.shape != StickerShape.SQUARE &&
        state.edits.shape != StickerShape.DRAWN
    val searching = tool == EditTool.SUBJECT &&
        (state.subject == SubjectSearch.SEARCHING || state.subject == SubjectSearch.NOT_STARTED)

    Box(
        modifier
            .widthIn(max = maxSide)
            .fillMaxWidth()
            .aspectRatio(1f)
            .onGloballyPositioned { place = it }
            .clip(AppShapes.card)
            .drawBehind { drawChequers(colors.surface, colors.outline) }
            .border(Sizes.border, colors.outline, AppShapes.card)
            .pointerInput(enabled, tool) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    when (tool) {
                        EditTool.SHAPE -> {
                            down.consume()
                            val shaped = edits.shape != StickerShape.SQUARE && edits.shape != StickerShape.DRAWN
                            // Near a corner of the shape one finger sizes it, elsewhere it moves it.
                            val box = shapeBox(edits, size.width.toFloat(), currentScale)
                            val corner = 32.dp.toPx()
                            val sizing = shaped &&
                                box != null &&
                                listOf(
                                    box.topLeft,
                                    box.topRight,
                                    box.bottomLeft,
                                    box.bottomRight
                                ).any { (it - down.position).getDistance() < corner }
                            var moved = false
                            var last = down.position
                            do {
                                val event = awaitPointerEvent()
                                val pan = event.calculatePan()
                                val zoom = event.calculateZoom()
                                if (pan != Offset.Zero || zoom != 1f) {
                                    if (!moved) onGestureStart()
                                    moved = true
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    when {
                                        !shaped -> onTransform(zoom, pan.x / size.width, pan.y / size.height)
                                        sizing && box != null && change != null -> {
                                            val centre = box.center
                                            val before = (last - centre).getDistance()
                                            val now = (change.position - centre).getDistance()
                                            if (before > 1f) onShapeTransform(0f, 0f, now / before)
                                        }
                                        else -> onShapeTransform(
                                            pan.x / size.width / currentScale,
                                            pan.y / size.height / currentScale,
                                            zoom
                                        )
                                    }
                                    change?.let { last = it.position }
                                }
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            } while (event.changes.any { it.pressed })
                        }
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
                            onStrokeStart()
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
                            down.consume()
                            var moved = false
                            var last = down.position
                            do {
                                val event = awaitPointerEvent()
                                val pan = event.calculatePan()
                                val zoom = event.calculateZoom()
                                if (hasText && (pan != Offset.Zero || zoom != 1f)) {
                                    if (!moved) onGestureStart()
                                    moved = true
                                    onMoveText(pan.x / size.width, pan.y / size.height, zoom)
                                    event.changes.firstOrNull { it.id == down.id }?.let { last = it.position }
                                    place?.takeIf { it.isAttached }?.let { onTextDrag(it.localToRoot(last), null) }
                                }
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            } while (event.changes.any { it.pressed })
                            if (moved) {
                                onTextDrag(null, place?.takeIf { it.isAttached }?.localToRoot(last))
                            } else {
                                // A tap on the sticker brings the keyboard back.
                                onTextTap()
                            }
                        }
                        // In the border's page the fingers move the picture, as on the main page.
                        EditTool.BORDER, null -> {
                            var moved = false
                            // A finger that travels is scrolling the page, not tapping.
                            var travelled = false
                            do {
                                val event = awaitPointerEvent()
                                event.changes.firstOrNull { it.id == down.id }?.let {
                                    if ((it.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                        travelled = true
                                    }
                                }
                                val fingers = event.changes.count { it.pressed }
                                if (fingers >= 2 || enlarged) {
                                    if (!moved) onGestureStart()
                                    moved = true
                                    val pan = event.calculatePan()
                                    onTransform(event.calculateZoom(), pan.x / size.width, pan.y / size.height)
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                            } while (event.changes.any { it.pressed })
                            // A tap on the writing opens it again, to change it or take it away.
                            val written = text
                            if (tool == null && !moved && !travelled && hasText && written != null) {
                                val x = down.position.x / size.width
                                val y = down.position.y / size.height
                                val onText = abs(x - written.x) < TEXT_HALF_WIDTH && abs(y - written.y) < written.size
                                if (onText) onTextSelect()
                            }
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
        if (movableShape) {
            val outline = state.edits
            Box(Modifier.fillMaxSize().drawBehind { drawShapeHandles(outline, contentScale, colors.primary) })
        }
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
        if (searching) {
            Column(
                Modifier.fillMaxSize().background(colors.background.copy(alpha = 0.75f)).padding(Spacing.l),
                verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = colors.primary)
                Text(
                    stringResource(R.string.edit_subject_searching),
                    style = AppType.bodySmall,
                    color = colors.onBackground,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Where the shape is, on a square of [side] pixels shown with the content shrunk by [scale]; null without a shape. */
private fun shapeBox(edits: StickerEdits, side: Float, scale: Float): Rect? {
    val path = edits.shapePath(side) ?: return null
    val bounds = RectF().also { path.computeBounds(it, true) }
    val centre = side / 2f
    fun shown(value: Float) = centre + (value - centre) * scale
    return Rect(shown(bounds.left), shown(bounds.top), shown(bounds.right), shown(bounds.bottom))
}

/** The outline of the shape, dashed, with a round handle at each corner of its box. */
private fun DrawScope.drawShapeHandles(edits: StickerEdits, scale: Float, color: Color) {
    val path = edits.shapePath(size.width) ?: return
    scale(scale, scale) {
        drawPath(
            path.asComposePath(),
            color,
            style = Stroke(
                width = 2.dp.toPx() / scale,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx()))
            )
        )
    }
    val box = shapeBox(edits, size.width, scale) ?: return
    listOf(box.topLeft, box.topRight, box.bottomLeft, box.bottomRight).forEach {
        drawCircle(Color.White, 9.dp.toPx(), it)
        drawCircle(color, 9.dp.toPx(), it, style = Stroke(width = 2.5.dp.toPx()))
    }
}

/** The chequered background that stands for "transparent". */
private fun DrawScope.drawChequers(light: Color, dark: Color) {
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
fun EditToolRow(tools: List<EditTool>, edits: StickerEdits, enabled: Boolean, onSelect: (EditTool) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        tools.forEach { tool ->
            val active = when (tool) {
                EditTool.SHAPE -> edits.shape != StickerShape.SQUARE && edits.shape != StickerShape.DRAWN
                EditTool.DRAW -> edits.shape == StickerShape.DRAWN
                EditTool.SUBJECT -> edits.subject
                EditTool.BORDER -> edits.border != null
                EditTool.TEXT -> !edits.text?.text.isNullOrBlank()
            }
            ToolButton(
                painter = painterResource(toolIcon(tool)),
                label = stringResource(toolName(tool)),
                selected = false,
                active = active,
                onClick = { onSelect(tool) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun toolIcon(tool: EditTool) = when (tool) {
    EditTool.SHAPE -> R.drawable.ic_tool_shape
    EditTool.DRAW -> R.drawable.ic_tool_draw
    EditTool.SUBJECT -> R.drawable.ic_tool_subject
    EditTool.BORDER -> R.drawable.ic_tool_border
    EditTool.TEXT -> R.drawable.ic_tool_text
}

private fun toolName(tool: EditTool) = when (tool) {
    EditTool.SHAPE -> R.string.edit_tool_shape
    EditTool.DRAW -> R.string.edit_tool_draw
    EditTool.SUBJECT -> R.string.edit_tool_subject
    EditTool.BORDER -> R.string.edit_tool_border
    EditTool.TEXT -> R.string.edit_tool_text
}

/** Top of the page of a tool: ✕ leaves it as it was, the name, ✓ keeps what was done. */
@Composable
fun ToolHeader(tool: EditTool, onCancel: () -> Unit, onDone: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconAction(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.common_cancel),
            onClick = onCancel
        )
        Text(
            stringResource(toolName(tool)),
            style = AppType.title,
            color = AppTheme.colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        DoneButton(onClick = onDone)
    }
}

/** The blue tick that closes a tool, keeping what was done. */
@Composable
private fun DoneButton(onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .size(44.dp)
            .clip(AppShapes.round)
            .background(colors.primary)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(R.drawable.ic_check),
            contentDescription = stringResource(R.string.edit_done),
            tint = colors.onPrimary,
            modifier = Modifier.size(Sizes.icon)
        )
    }
}

/** Take back the last change, or put it again. */
@Composable
fun UndoButtons(canUndo: Boolean, canRedo: Boolean, enabled: Boolean, onUndo: () -> Unit, onRedo: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        RoundIcon(R.drawable.ic_undo, stringResource(R.string.edit_undo), enabled && canUndo, onUndo)
        RoundIcon(R.drawable.ic_redo, stringResource(R.string.edit_redo), enabled && canRedo, onRedo)
    }
}

@Composable
private fun RoundIcon(
    icon: Int,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
    size: Dp = 40.dp,
    tint: Color = AppTheme.colors.onBackground,
    background: Color = AppTheme.colors.surface
) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .size(size)
            .clip(AppShapes.round)
            .background(background)
            .border(Sizes.border, if (background == colors.surface) colors.outline else background, AppShapes.round)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon),
            contentDescription = description,
            tint = if (enabled) tint else colors.outline,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = AppType.body,
        color = AppTheme.colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

/** The six shapes, large, with their names, in two rows. */
@Composable
fun ShapeChoices(current: StickerShape, enabled: Boolean, onSelect: (StickerShape) -> Unit) {
    val shapes = listOf(
        StickerShape.SQUARE to R.string.edit_shape_square,
        StickerShape.ROUNDED to R.string.edit_shape_rounded,
        StickerShape.CIRCLE to R.string.edit_shape_circle,
        StickerShape.HEART to R.string.edit_shape_heart,
        StickerShape.STAR to R.string.edit_shape_star,
        StickerShape.BUBBLE to R.string.edit_shape_bubble
    )
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        Hint(stringResource(R.string.edit_shape_hint))
        shapes.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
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
}

/** A shape to pick, drawn with the same outline the sticker will have, and its name. */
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
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(AppShapes.card)
                .background(if (selected) colors.primaryContainer else colors.surface)
                .border(
                    if (selected) Sizes.buttonBorder else Sizes.border,
                    if (selected) colors.accent else colors.outline,
                    AppShapes.card
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.size(36.dp).drawBehind {
                    StickerEdits(shape = shape).shapePath(size.width)?.let { drawPath(it.asComposePath(), tint) }
                        ?: drawRect(tint, topLeft = Offset(size.width * 0.06f, size.width * 0.06f), size = size * 0.88f)
                }
            )
        }
        Text(
            label,
            style = AppType.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) colors.accent else colors.onSurfaceVariant
        )
    }
}

/** What "A mano" needs below the sticker: just what to do. */
@Composable
fun DrawChoices() {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        Hint(stringResource(R.string.edit_draw_hint))
        Hint(stringResource(R.string.edit_draw_undo))
    }
}

/**
 * The subject: while it is looked for the sticker says so; then how it went, and, once found,
 * "Cancella" / "Rimetti" and the size of the finger.
 */
@Composable
fun SubjectChoices(
    state: PreviewUiState,
    viewModel: PreviewViewModel,
    brush: Brush,
    onBrush: (Brush) -> Unit,
    brushSize: Float,
    onBrushSize: (Float) -> Unit,
    enabled: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        when (state.subject) {
            SubjectSearch.NOT_STARTED, SubjectSearch.SEARCHING -> Unit
            SubjectSearch.NOTHING -> Hint(stringResource(R.string.edit_subject_nothing))
            SubjectSearch.FAILED -> {
                Hint(stringResource(R.string.edit_subject_failed))
                state.subjectError?.let {
                    Text(
                        stringResource(R.string.edit_subject_detail, it),
                        style = AppType.bodySmall,
                        color = AppTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TextAction(
                    text = stringResource(R.string.edit_subject_retry),
                    onClick = viewModel::findSubject,
                    enabled = enabled,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
            SubjectSearch.FOUND -> if (state.edits.subject) {
                Hint(stringResource(R.string.edit_subject_found))
                state.subjectCheck?.let {
                    Text(
                        stringResource(R.string.edit_subject_detail, it),
                        style = AppType.bodySmall,
                        color = AppTheme.colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    BigChoice(
                        text = stringResource(R.string.edit_subject_erase),
                        icon = R.drawable.ic_tool_subject_erase,
                        selected = brush == Brush.ERASE,
                        onClick = { onBrush(Brush.ERASE) },
                        modifier = Modifier.weight(1f)
                    )
                    BigChoice(
                        text = stringResource(R.string.edit_subject_restore),
                        icon = R.drawable.ic_tool_subject_restore,
                        selected = brush == Brush.RESTORE,
                        onClick = { onBrush(Brush.RESTORE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                LabeledSlider(
                    value = brushSize,
                    onValueChange = onBrushSize,
                    start = stringResource(R.string.edit_subject_finger_small),
                    end = stringResource(R.string.edit_subject_finger_large),
                    range = BRUSH_MIN..BRUSH_MAX,
                    title = stringResource(R.string.edit_subject_finger)
                )
            } else {
                TextAction(
                    text = stringResource(R.string.edit_subject_on),
                    onClick = viewModel::findSubject,
                    enabled = enabled,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

/** One of two large choices with an icon: filled when chosen. */
@Composable
private fun BigChoice(text: String, icon: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val content = if (selected) colors.background else colors.onBackground
    Row(
        modifier
            .height(52.dp)
            .clip(AppShapes.card)
            .background(if (selected) colors.onBackground else colors.surface)
            .border(Sizes.border, if (selected) colors.onBackground else colors.outline, AppShapes.card)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
        Text(text, style = AppType.body.copy(fontWeight = FontWeight.ExtraBold), color = content)
    }
}

/** The main colours of the border and the writing, with their names. */
private val stickerColors = listOf(
    StickerColor.WHITE to R.string.edit_color_white,
    StickerColor.BLACK to R.string.edit_color_black,
    StickerColor.YELLOW to R.string.edit_color_yellow,
    StickerColor.RED to R.string.edit_color_red,
    StickerColor.BLUE to R.string.edit_color_blue
)

/** True when [argb] is one of the main colours (or none): otherwise it came from the full palette. */
private fun isMainColor(argb: Int?) = argb == null || stickerColors.any { it.first.argb == argb }

/** The border: none, the main colours and "Altro" with the full palette; then how thick. */
@Composable
fun BorderChoices(edits: StickerEdits, viewModel: PreviewViewModel) {
    var palette by remember { mutableStateOf(false) }
    val options = listOf<StickerColor?>(null) + stickerColors.map { it.first }.filter { it != StickerColor.RED }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            options.forEach { color ->
                val name = stickerColors.firstOrNull { it.first == color }?.second ?: R.string.edit_border_none
                ColorSwatch(
                    color = color?.let { Color(it.argb) },
                    selected = !palette && edits.border == color?.argb,
                    description = stringResource(name),
                    caption = stringResource(name),
                    onClick = {
                        palette = false
                        viewModel.setBorder(color?.argb)
                    },
                    size = 36.dp
                )
            }
            val other = edits.border?.takeIf { !isMainColor(it) }
            OtherColorSwatch(
                color = other?.let { Color(it) },
                selected = palette || other != null,
                description = stringResource(R.string.edit_color_other),
                caption = stringResource(R.string.edit_color_other),
                onClick = { palette = true },
                size = 36.dp
            )
        }
        if (palette) ColorSpectrum(onPick = { argb, moving -> viewModel.setBorder(argb, picking = moving) })
        if (edits.border != null) {
            LabeledSlider(
                value = edits.borderWidth,
                onValueChange = viewModel::setBorderWidth,
                start = stringResource(R.string.edit_border_thin),
                end = stringResource(R.string.edit_border_thick),
                title = stringResource(R.string.edit_border_width)
            )
        }
    }
}

/** The fonts of the writing, with their names. */
private val stickerFonts = listOf(
    StickerFont.CLASSIC to R.string.edit_font_classic,
    StickerFont.COMIC to R.string.edit_font_comic,
    StickerFont.SCRIPT to R.string.edit_font_script,
    StickerFont.MARKER to R.string.edit_font_marker,
    StickerFont.TALL to R.string.edit_font_tall,
    StickerFont.PIXEL to R.string.edit_font_pixel
)

/**
 * Under the sticker while it is written: the fonts, each name in its own font; the button that
 * changes how the writing is drawn; the colours, with "Altro" that opens the full palette
 * ([palette]) in place of the keyboard.
 */
@Composable
fun TextColors(edits: StickerEdits, viewModel: PreviewViewModel, palette: Boolean, onPalette: (Boolean) -> Unit) {
    val text = edits.text
    val current = text?.color ?: StickerColor.WHITE.argb
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            stickerFonts.forEach { (font, name) ->
                FontChip(
                    name = stringResource(name),
                    family = remember(font) { FontFamily(Font(fontResource(font))) },
                    selected = (text?.font ?: StickerFont.CLASSIC) == font,
                    onClick = { viewModel.setTextFont(font) }
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextStyleButton(style = text?.style ?: TextStyle.OUTLINE, onClick = viewModel::nextTextStyle)
            stickerColors.forEach { (color, name) ->
                ColorSwatch(
                    color = Color(color.argb),
                    selected = !palette && current == color.argb,
                    description = stringResource(name),
                    onClick = {
                        onPalette(false)
                        viewModel.setTextColor(color.argb)
                    },
                    size = 28.dp
                )
            }
            OtherColorSwatch(
                color = current.takeIf { !isMainColor(it) }?.let { Color(it) },
                selected = palette || !isMainColor(current),
                description = stringResource(R.string.edit_color_other),
                onClick = { onPalette(true) },
                size = 28.dp
            )
        }
        if (palette) {
            ColorSpectrum(onPick = { argb, moving -> viewModel.setTextColor(argb, picking = moving) })
            Hint(stringResource(R.string.edit_text_again))
        }
    }
}

/** A font to pick: its name written in it; filled when chosen. */
@Composable
private fun FontChip(name: String, family: FontFamily, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Text(
        name,
        style = AppType.body.copy(fontFamily = family),
        color = if (selected) colors.background else colors.onBackground,
        maxLines = 1,
        modifier = Modifier
            .clip(AppShapes.round)
            .background(if (selected) colors.onBackground else colors.surface)
            .border(Sizes.border, if (selected) colors.onBackground else colors.outline, AppShapes.round)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

/** An "A" drawn the way the writing is drawn now; each tap moves to the next way. */
@Composable
private fun TextStyleButton(style: TextStyle, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val ink = colors.onBackground
    val description = stringResource(R.string.edit_text_style)
    Box(
        Modifier
            .padding(end = Spacing.xs)
            .size(40.dp)
            .clip(AppShapes.round)
            .background(colors.surface)
            .border(Sizes.border, colors.outline, AppShapes.round)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(26.dp)
                .drawBehind {
                    val letter = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = size.height * 0.72f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                    val baseline = size.height * 0.76f
                    drawIntoCanvas { canvas ->
                        val native = canvas.nativeCanvas
                        when (style) {
                            TextStyle.OUTLINE -> {
                                letter.style = android.graphics.Paint.Style.STROKE
                                letter.strokeWidth = size.height * 0.12f
                                letter.color = ink.toArgb()
                                native.drawText("A", size.width / 2, baseline, letter)
                                letter.style = android.graphics.Paint.Style.FILL
                                letter.color = android.graphics.Color.WHITE
                                native.drawText("A", size.width / 2, baseline, letter)
                            }
                            TextStyle.FILLED -> {
                                drawRoundRect(ink, cornerRadius = CornerRadius(size.height * 0.22f))
                                letter.color = android.graphics.Color.WHITE
                                native.drawText("A", size.width / 2, baseline, letter)
                            }
                            TextStyle.HOLLOW -> {
                                letter.style = android.graphics.Paint.Style.STROKE
                                letter.strokeWidth = size.height * 0.05f
                                letter.color = ink.toArgb()
                                native.drawText("A", size.width / 2, baseline, letter)
                            }
                        }
                    }
                }
        )
    }
}

/** The bin that shows while the writing is dragged: let go on it, and the writing is gone. */
@Composable
fun TextBin(over: Boolean, onPlaced: (Rect) -> Unit) {
    val colors = AppTheme.colors
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Box(
            Modifier
                .size(if (over) 76.dp else 64.dp)
                .onGloballyPositioned { onPlaced(it.boundsInRoot()) }
                .clip(AppShapes.round)
                .background(colors.danger),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.edit_text_remove),
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Hint(stringResource(R.string.edit_text_bin))
    }
}

/**
 * The field that receives the keyboard while writing: it is not seen, the writing shows on the
 * sticker itself. It takes the keyboard as soon as it appears, and again on [focusRequester].
 */
@Composable
fun HiddenTextField(edits: StickerEdits, viewModel: PreviewViewModel, focusRequester: FocusRequester) {
    BasicTextField(
        value = edits.text?.text.orEmpty(),
        onValueChange = viewModel::setText,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done
        ),
        modifier = Modifier
            .size(1.dp)
            .alpha(0f)
            .focusRequester(focusRequester)
    )
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}

/** True when [point] is on this box or within [margin] of it: a finger let go near the bin counts. */
fun Rect.near(point: Offset, margin: Float): Boolean =
    point.x in (left - margin)..(right + margin) && point.y in (top - margin)..(bottom + margin)
