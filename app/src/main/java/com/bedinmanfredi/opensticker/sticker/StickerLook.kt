package com.bedinmanfredi.opensticker.sticker

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The edits of a sticker turned into pictures of [side] pixels, ready to be laid over each frame:
 *
 * - [mask]: where the video or picture shows (shape, subject and the media itself), in the
 *   coordinates of the content before it is shrunk to make room for the border;
 * - [contentScale]: how much the content is shrunk around the centre so the border fits;
 * - [border]: the coloured edge around what shows, already in place (null without a border);
 * - [overlay]: the writing, already in place (null without writing).
 *
 * The same pictures serve the preview on screen and the sticker file, so the two match. The
 * border and the mask do not change from one frame to the next: they are drawn once.
 */
class StickerLook private constructor(
    val side: Int,
    val mask: Bitmap,
    val contentScale: Float,
    val border: Bitmap?,
    val overlay: Bitmap?
) {
    private var scratch: Bitmap? = null

    /**
     * Applies the look to [target], a frame of [side] pixels with the video or picture already
     * placed as the framing says.
     */
    fun drawOn(target: Bitmap) {
        val out = scratch ?: Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).also { scratch = it }
        out.eraseColor(Color.TRANSPARENT)
        val canvas = Canvas(out)
        border?.let { canvas.drawBitmap(it, 0f, 0f, null) }
        canvas.save()
        canvas.scale(contentScale, contentScale, side / 2f, side / 2f)
        canvas.saveLayer(null, null)
        canvas.drawBitmap(target, 0f, 0f, FILTER)
        canvas.drawBitmap(mask, 0f, 0f, KEEP_INSIDE)
        canvas.restore()
        canvas.restore()
        overlay?.let { canvas.drawBitmap(it, 0f, 0f, null) }
        target.eraseColor(Color.TRANSPARENT)
        Canvas(target).drawBitmap(out, 0f, 0f, null)
    }

    fun recycle() {
        scratch?.recycle()
        scratch = null
        mask.recycle()
        border?.recycle()
        overlay?.recycle()
    }

    companion object {
        private val FILTER = Paint(Paint.FILTER_BITMAP_FLAG)
        private val KEEP_INSIDE = Paint(Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        }

        /** Side of the look drawn for the preview: the same as the sticker, so the two match. */
        const val PREVIEW_SIDE = 512

        /** How much the content shrinks so the border of [edits] fits in a square of [side] pixels. */
        fun contentScale(edits: StickerEdits, side: Int): Float =
            if (edits.border != null) (side - 2 * (edits.borderPx(side) + 2f)) / side else 1f

        /** Writing darker than this gets a white edge instead of a black one. */
        private const val DARK = 0.2f

        /** On a box lighter than this the writing is black, otherwise white. */
        private const val LIGHT = 0.5f

        /** Directions used to grow the outline into a border: enough for a round, even edge. */
        private const val BORDER_STEPS = 24

        /**
         * The look of [edits] for a video or picture placed at [media] in a square of [side]
         * pixels. [subjectMask] is the subject of the photo, as large as the photo, or null.
         * Returns null when nothing changes the sticker beyond its framing.
         */
        fun build(
            edits: StickerEdits,
            media: RectF,
            side: Int,
            typeface: Typeface?,
            subjectMask: Bitmap? = null
        ): StickerLook? {
            if (edits.isDefault) return null
            val subject = subjectMask?.takeIf { edits.subject }

            // Where the content shows: the media, cut to the shape and to the subject.
            val mask = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
            val maskCanvas = Canvas(mask)
            val opaque = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
            maskCanvas.save()
            maskCanvas.clipRect(media)
            val shape = edits.shapePath(side.toFloat())
            if (shape != null) maskCanvas.drawPath(shape, opaque) else maskCanvas.drawColor(Color.BLACK)
            maskCanvas.restore()
            if (subject != null) {
                // On the phone an alpha-only picture drawn this way left the mask untouched:
                // the same alpha in a full colour picture does cut it.
                val cut = withColour(subject)
                maskCanvas.drawBitmap(cut, null, media, KEEP_INSIDE)
                cut.recycle()
            }

            // With a border the content shrinks a little, so the border stays inside the sticker.
            val scale = contentScale(edits, side)
            val border = edits.border?.let { drawBorder(mask, scale, edits.borderPx(side), it, side) }
            val overlay = edits.text?.takeIf { it.text.isNotBlank() }?.let { text ->
                Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888).also {
                    drawText(Canvas(it), text, typeface, side.toFloat())
                }
            }
            return StickerLook(side, mask, scale, border, overlay)
        }

        /** [alpha], an alpha-only picture, as a full colour picture with the same alpha. */
        private fun withColour(alpha: Bitmap): Bitmap {
            val pixels = IntArray(alpha.width * alpha.height)
            // Read back from an alpha-only picture, each pixel is black with its alpha.
            alpha.getPixels(pixels, 0, alpha.width, 0, 0, alpha.width, alpha.height)
            return Bitmap.createBitmap(pixels, alpha.width, alpha.height, Bitmap.Config.ARGB_8888)
        }

        /** The outline of what shows, grown by [width] pixels all round, in [color]. */
        private fun drawBorder(mask: Bitmap, contentScale: Float, width: Float, color: Int, side: Int): Bitmap {
            // The outline where it ends up once the content is shrunk.
            val shrunk = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
            Canvas(shrunk).apply {
                scale(contentScale, contentScale, side / 2f, side / 2f)
                drawBitmap(mask, 0f, 0f, FILTER)
            }
            val outline = shrunk.extractAlpha()
            shrunk.recycle()

            // An alpha-only picture is drawn in the colour of the paint: stamping it all round
            // the edge, near and far, grows it into a solid band.
            val border = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(border)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.color = color }
            canvas.drawBitmap(outline, 0f, 0f, paint)
            for (ring in listOf(width, width * 0.5f)) {
                for (i in 0 until BORDER_STEPS) {
                    val angle = 2 * PI * i / BORDER_STEPS
                    canvas.drawBitmap(
                        outline,
                        (ring * cos(angle)).toFloat(),
                        (ring * sin(angle)).toFloat(),
                        paint
                    )
                }
            }
            outline.recycle()
            return border
        }

        /**
         * One line of [text] in a square of [side] pixels, in its style: filled in its colour with
         * a black edge (white for dark writing), black or white on a box of its colour, or only
         * its outline. Shrunk to fit the width.
         */
        fun drawText(canvas: Canvas, text: StickerText, typeface: Typeface?, side: Float) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                textAlign = Paint.Align.CENTER
                textSize = text.size * side
            }
            val filled = text.style == TextStyle.FILLED
            // The box takes some room on the sides.
            val maxWidth = side * if (filled) 0.8f else 0.92f
            val width = paint.measureText(text.text)
            if (width > maxWidth) paint.textSize *= maxWidth / width
            val metrics = paint.fontMetrics
            val x = text.x * side
            val baseline = text.y * side - (metrics.ascent + metrics.descent) / 2
            val dark = Color.luminance(text.color) < DARK
            when (text.style) {
                TextStyle.OUTLINE -> {
                    paint.style = Paint.Style.STROKE
                    paint.strokeJoin = Paint.Join.ROUND
                    paint.strokeWidth = paint.textSize * 0.18f
                    paint.color = if (dark) Color.WHITE else StickerColor.BLACK.argb
                    canvas.drawText(text.text, x, baseline, paint)
                    paint.style = Paint.Style.FILL
                    paint.color = text.color
                    canvas.drawText(text.text, x, baseline, paint)
                }
                TextStyle.FILLED -> {
                    val size = paint.textSize
                    val half = paint.measureText(text.text) / 2 + size * 0.35f
                    val box = RectF(
                        x - half,
                        baseline + metrics.ascent - size * 0.12f,
                        x + half,
                        baseline + metrics.descent + size * 0.12f
                    )
                    val back = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = text.color }
                    canvas.drawRoundRect(box, size * 0.3f, size * 0.3f, back)
                    paint.style = Paint.Style.FILL
                    paint.color = if (Color.luminance(text.color) > LIGHT) StickerColor.BLACK.argb else Color.WHITE
                    canvas.drawText(text.text, x, baseline, paint)
                }
                TextStyle.HOLLOW -> {
                    paint.style = Paint.Style.STROKE
                    paint.strokeJoin = Paint.Join.ROUND
                    paint.strokeWidth = paint.textSize * 0.06f
                    paint.color = text.color
                    canvas.drawText(text.text, x, baseline, paint)
                }
            }
        }
    }
}
