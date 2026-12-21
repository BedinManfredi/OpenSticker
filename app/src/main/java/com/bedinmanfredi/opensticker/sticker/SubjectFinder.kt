package com.bedinmanfredi.opensticker.sticker

import android.content.Context
import android.graphics.Bitmap
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Finds the subject of a photo (a person, an animal, an object) with ML Kit, through Google Play
 * services: the model is not in the app, Play services downloads it the first time.
 */
object SubjectFinder {

    /** Largest side of the photo given to the model: enough for a 512x512 sticker. */
    private const val MAX_SIDE = 1024

    /** How long to wait for the model to download the first time. */
    private const val MAX_WAIT_MS = 60_000L
    private const val CHECK_EVERY_MS = 1_000L

    /**
     * The subject of [photo] as an alpha-only picture as large as [photo] scaled to at most
     * [MAX_SIDE]: opaque where the subject is. Null when there is no subject. Throws when the
     * model cannot be used (no Play services, download failed).
     */
    suspend fun find(context: Context, photo: Bitmap): Bitmap? {
        val scale = minOf(1f, MAX_SIDE.toFloat() / max(photo.width, photo.height))
        val input = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                photo,
                (photo.width * scale).roundToInt().coerceAtLeast(1),
                (photo.height * scale).roundToInt().coerceAtLeast(1),
                true
            )
        } else {
            photo
        }
        val segmenter = SubjectSegmentation.getClient(
            SubjectSegmenterOptions.Builder().enableForegroundConfidenceMask().build()
        )
        try {
            // The first time, Play services downloads the model: ask for it and wait.
            val modules = ModuleInstall.getClient(context)
            if (!modules.areModulesAvailable(segmenter).await().areModulesAvailable()) {
                modules.installModules(ModuleInstallRequest.newBuilder().addApi(segmenter).build()).await()
                var waitedMs = 0L
                while (!modules.areModulesAvailable(segmenter).await().areModulesAvailable()) {
                    if (waitedMs >= MAX_WAIT_MS) throw IllegalStateException("Subject model not downloaded")
                    delay(CHECK_EVERY_MS)
                    waitedMs += CHECK_EVERY_MS
                }
            }
            val result = segmenter.process(InputImage.fromBitmap(input, 0)).await()
            val confidence = result.foregroundConfidenceMask ?: return null
            confidence.rewind()
            val width = input.width
            val height = input.height
            val pixels = IntArray(width * height)
            var anything = false
            for (i in pixels.indices) {
                val alpha = (confidence.get() * 255f).roundToInt().coerceIn(0, 255)
                if (alpha > 128) anything = true
                pixels[i] = alpha shl 24
            }
            if (!anything) return null
            val argb = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
            val alphaOnly = argb.extractAlpha()
            argb.recycle()
            return alphaOnly.copy(Bitmap.Config.ALPHA_8, true).also { alphaOnly.recycle() }
        } finally {
            segmenter.close()
            if (input !== photo) input.recycle()
        }
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(it) }
        addOnFailureListener { continuation.resumeWithException(it) }
        addOnCanceledListener { continuation.cancel() }
    }
}
