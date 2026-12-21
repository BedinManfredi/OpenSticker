package com.bedinmanfredi.opensticker.sticker

import android.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The outline of the sticker: what falls outside it is transparent. */
enum class StickerShape { SQUARE, ROUNDED, CIRCLE, HEART, STAR, BUBBLE, DRAWN }

/** Colours offered for the border and the writing. They are the sticker's own, not the app's. */
enum class StickerColor(val argb: Int) {
    WHITE(0xFFFFFFFF.toInt()),
    BLACK(0xFF111111.toInt()),
    YELLOW(0xFFFFD43B.toInt()),
    RED(0xFFFF5A5F.toInt()),
    BLUE(0xFF2347FF.toInt())
}

/**
 * A line of writing on the sticker. [x] and [y] place its centre and [size] its height, all as
 * shares of the side of the sticker.
 */
data class StickerText(
    val text: String = "",
    val color: StickerColor = StickerColor.WHITE,
    val x: Float = 0.5f,
    val y: Float = 0.86f,
    val size: Float = 0.13f
) {
    companion object {
        const val MAX_LENGTH = 40
        const val MIN_SIZE = 0.06f
        const val MAX_SIZE = 0.3f
    }
}

/**
 * Everything changed on the sticker beyond its framing: its [shape] (with the line [drawn] by
 * hand, as x, y pairs in shares of the side, for [StickerShape.DRAWN]), whether only the
 * [subject] of a photo is kept, its [border] and [borderWidth] (0 to 1), and its [text].
 */
data class StickerEdits(
    val shape: StickerShape = StickerShape.SQUARE,
    val drawn: List<Float> = emptyList(),
    val subject: Boolean = false,
    val border: StickerColor? = null,
    val borderWidth: Float = 0.5f,
    val text: StickerText? = null
) {
    val isDefault: Boolean
        get() = shape == StickerShape.SQUARE && !subject && border == null && text?.text.isNullOrBlank()

    /** Width of the border in pixels of a sticker of [side] pixels. */
    fun borderPx(side: Int): Float = side * (0.01f + 0.03f * borderWidth.coerceIn(0f, 1f))

    /**
     * The shape as a path in a square of [side] pixels, or null for the plain square (nothing
     * to cut). A line drawn by hand with too few points counts as the plain square.
     */
    fun shapePath(side: Float): Path? {
        val s = side / 100f
        val path = Path()
        when (shape) {
            StickerShape.SQUARE -> return null
            StickerShape.ROUNDED -> path.addRoundRect(6 * s, 6 * s, 94 * s, 94 * s, 18 * s, 18 * s, Path.Direction.CW)
            StickerShape.CIRCLE -> path.addCircle(50 * s, 50 * s, 44 * s, Path.Direction.CW)
            StickerShape.HEART -> {
                path.moveTo(50 * s, 90 * s)
                path.cubicTo(18 * s, 66 * s, 6 * s, 48 * s, 6 * s, 31 * s)
                path.cubicTo(6 * s, 17 * s, 17 * s, 8 * s, 29 * s, 8 * s)
                path.cubicTo(39 * s, 8 * s, 46 * s, 14 * s, 50 * s, 22 * s)
                path.cubicTo(54 * s, 14 * s, 61 * s, 8 * s, 71 * s, 8 * s)
                path.cubicTo(83 * s, 8 * s, 94 * s, 17 * s, 94 * s, 31 * s)
                path.cubicTo(94 * s, 48 * s, 82 * s, 66 * s, 50 * s, 90 * s)
                path.close()
            }
            StickerShape.STAR -> {
                for (i in 0 until 10) {
                    val radius = if (i % 2 == 0) 47f else 21f
                    val angle = -PI / 2 + i * PI / 5
                    val x = (50 + radius * cos(angle)).toFloat() * s
                    val y = (54 + radius * sin(angle)).toFloat() * s
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            StickerShape.BUBBLE -> {
                path.moveTo(20 * s, 8 * s)
                path.lineTo(80 * s, 8 * s)
                path.quadTo(94 * s, 8 * s, 94 * s, 22 * s)
                path.lineTo(94 * s, 62 * s)
                path.quadTo(94 * s, 76 * s, 80 * s, 76 * s)
                path.lineTo(44 * s, 76 * s)
                path.lineTo(26 * s, 92 * s)
                path.lineTo(30 * s, 76 * s)
                path.lineTo(20 * s, 76 * s)
                path.quadTo(6 * s, 76 * s, 6 * s, 62 * s)
                path.lineTo(6 * s, 22 * s)
                path.quadTo(6 * s, 8 * s, 20 * s, 8 * s)
                path.close()
            }
            StickerShape.DRAWN -> {
                if (drawn.size < MIN_DRAWN_POINTS * 2) return null
                path.moveTo(drawn[0] * side, drawn[1] * side)
                var i = 2
                while (i + 1 < drawn.size) {
                    path.lineTo(drawn[i] * side, drawn[i + 1] * side)
                    i += 2
                }
                path.close()
            }
        }
        return path
    }

    companion object {
        /** Fewer points than this make no shape: a tap, not a line. */
        const val MIN_DRAWN_POINTS = 8
    }
}
