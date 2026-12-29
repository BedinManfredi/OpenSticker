package com.bedinmanfredi.opensticker.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Recordings are MP4 files, and photos of an area PNG files, kept in the app's private storage
 * until the user exports them. Photos live in the same list as the videos.
 */
class RecordingRepository(context: Context) {

    private companion object {
        const val THUMBNAIL_SIZE = 160

        /** Black check: frames looked at, points per side on each, and the darkest that is not black. */
        const val BLACK_CHECK_FRAMES = 6
        const val BLACK_CHECK_GRID = 24
        const val BLACK_LEVEL = 16

        /** Pictures brought in from the phone are scaled down to this side: a sticker is 512 px. */
        private const val MAX_IMPORTED_SIDE = 2048
    }

    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver

    private fun dir(): File = File(appContext.filesDir, "recordings").apply { mkdirs() }

    fun newFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(dir(), "clip_$stamp.mp4")
    }

    fun newPhotoFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(dir(), "clip_$stamp.png")
    }

    /** Files for several recordings made at the same instant (more areas recorded together). */
    fun newFiles(count: Int, photo: Boolean): List<File> {
        if (count == 1) return listOf(if (photo) newPhotoFile() else newFile())
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val extension = if (photo) "png" else "mp4"
        return List(count) { File(dir(), "clip_${stamp}_${it + 1}.$extension") }
    }

    fun isPhoto(file: File): Boolean = file.extension == "png"

    /**
     * Copies a video or a picture chosen from the phone among the recordings, so it can be turned
     * into a sticker like one of them. Returns null when it is neither, or cannot be read.
     */
    fun importMedia(uri: Uri): File? = try {
        val type = resolver.getType(uri).orEmpty()
        when {
            type.startsWith("video/") -> {
                val file = newFile()
                val copied = try {
                    resolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } } != null
                } catch (_: Exception) {
                    false
                }
                // A file that is not really a video is of no use among the recordings.
                if (copied && durationMs(file) > 0L) {
                    file
                } else {
                    file.delete()
                    null
                }
            }
            type.startsWith("image/") -> {
                val source = ImageDecoder.createSource(resolver, uri)
                val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val longest = maxOf(info.size.width, info.size.height)
                    if (longest > MAX_IMPORTED_SIDE) {
                        val scale = MAX_IMPORTED_SIDE.toFloat() / longest
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1)
                        )
                    }
                }
                newPhotoFile().also { file ->
                    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    bitmap.recycle()
                }
            }
            else -> null
        }
    } catch (_: Exception) {
        null
    }

    fun list(): List<File> = dir().listFiles { f -> f.extension == "mp4" || f.extension == "png" }
        ?.sortedByDescending { it.lastModified() }
        ?: emptyList()

    /** True when the recording was saved to the gallery from this installation of the app. */
    fun hasGalleryCopy(file: File): Boolean = savedCopyMarker(file).exists()

    /**
     * Deletes the recording from the app. With [alsoFromGallery] it also deletes the copies saved
     * to the gallery; returns false only when one of them could not be deleted.
     */
    fun delete(file: File, alsoFromGallery: Boolean = false): Boolean {
        val marker = savedCopyMarker(file)
        var galleryDeleted = true
        if (alsoFromGallery && marker.exists()) {
            marker.readLines().filter { it.isNotBlank() }.forEach { copy ->
                try {
                    deleteCopy(Uri.parse(copy))
                } catch (_: Exception) {
                    galleryDeleted = false
                }
            }
        }
        marker.delete()
        file.delete()
        return galleryDeleted
    }

    /** Holds the address of each copy in the gallery, one per line: a recording can go into several albums. */
    private fun savedCopyMarker(file: File): File = File(file.parentFile, file.name + ".saved")

    private fun addSavedCopy(file: File, copy: Uri) {
        val marker = savedCopyMarker(file)
        val before = if (marker.exists()) marker.readLines().filter { it.isNotBlank() } else emptyList()
        marker.writeText((before + copy.toString()).joinToString("\n"))
    }

    /** Full picture of a photo, or null when the file can't be read. */
    fun photo(file: File): Bitmap? = BitmapFactory.decodeFile(file.path)

    /** Width over height of a recording as it is shown (a video filmed upright counts as upright); 1 if unknown. */
    fun aspect(file: File): Float {
        var width = 0
        var height = 0
        if (isPhoto(file)) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            width = bounds.outWidth
            height = bounds.outHeight
        } else {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(file.path)
                fun read(key: Int): Int = retriever.extractMetadata(key)?.toIntOrNull() ?: 0
                width = read(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                height = read(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                val turned = read(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION) % 180 != 0
                if (turned) width = height.also { height = width }
            } catch (_: Exception) {
                // Unknown size: treated as square below.
            } finally {
                retriever.release()
            }
        }
        return if (width > 0 && height > 0) width.toFloat() / height else 1f
    }

    /** Length of a recording; 0 for a photo. */
    fun durationMs(file: File): Long {
        if (isPhoto(file)) return 0L
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            retriever.release()
        }
    }

    /** Small first-frame thumbnail, or null when the file can't be read. */
    fun thumbnail(file: File): Bitmap? {
        if (isPhoto(file)) return photoThumbnail(file)
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.path)
            retriever.getScaledFrameAtTime(
                0L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                THUMBNAIL_SIZE,
                THUMBNAIL_SIZE
            )
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * True when the photo, or every frame looked at along the video, is black all over: what an
     * app that does not let itself be captured leaves in a recording.
     */
    fun looksBlack(file: File): Boolean {
        val frames = if (isPhoto(file)) listOfNotNull(photoThumbnail(file)) else stripFrames(file, BLACK_CHECK_FRAMES)
        return frames.isNotEmpty() && frames.all(::isBlack)
    }

    private fun isBlack(picture: Bitmap): Boolean {
        val stepX = maxOf(1, picture.width / BLACK_CHECK_GRID)
        val stepY = maxOf(1, picture.height / BLACK_CHECK_GRID)
        var y = stepY / 2
        while (y < picture.height) {
            var x = stepX / 2
            while (x < picture.width) {
                val pixel = picture.getPixel(x, y)
                if (Color.red(pixel) > BLACK_LEVEL ||
                    Color.green(pixel) > BLACK_LEVEL ||
                    Color.blue(pixel) > BLACK_LEVEL
                ) {
                    return false
                }
                x += stepX
            }
            y += stepY
        }
        return true
    }

    /** [count] small frames spread along the recording, for the strip where the section is chosen. */
    fun stripFrames(file: File, count: Int): List<Bitmap> {
        val durationMs = durationMs(file)
        if (durationMs <= 0L) return emptyList()
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.path)
            (0 until count).mapNotNull { index ->
                val timeUs = durationMs * 1000L * (2 * index + 1) / (2 * count)
                retriever.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    THUMBNAIL_SIZE,
                    THUMBNAIL_SIZE
                )
            }
        } catch (_: Exception) {
            emptyList()
        } finally {
            retriever.release()
        }
    }

    private fun photoThumbnail(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= THUMBNAIL_SIZE && bounds.outHeight / (sample * 2) >= THUMBNAIL_SIZE) {
            sample *= 2
        }
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    /** Copies a video or a photo into [album]. */
    fun saveToGallery(file: File, album: GalleryAlbum): GallerySave {
        val folder = album.folderUri?.let(Uri::parse)
        return if (folder == null) saveToOwnAlbum(file, album) else saveToPickedFolder(file, folder)
    }

    /** An album made by the app needs no permission. (The column names are the same for videos and images.) */
    private fun saveToOwnAlbum(file: File, album: GalleryAlbum): GallerySave {
        val photo = isPhoto(file)
        // Photos and videos share one folder, so they are one album in the gallery. Not in the
        // app's own album, whose videos have always been in Movies, nor on Android 10, which
        // does not take videos in Pictures.
        val inMovies = !photo && (album == GalleryAlbum.DEFAULT || Build.VERSION.SDK_INT < Build.VERSION_CODES.R)
        val folder = if (inMovies) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Video.Media.MIME_TYPE, mimeType(file))
            put(MediaStore.Video.Media.RELATIVE_PATH, "$folder/${album.name}")
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val collection = if (photo) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        }
        var uri: Uri? = null
        return try {
            uri = resolver.insert(collection, values) ?: return GallerySave.FAILED
            copyInto(file, uri)
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            addSavedCopy(file, uri)
            GallerySave.SAVED
        } catch (_: Exception) {
            uri?.let(::deleteQuietly)
            GallerySave.FAILED
        }
    }

    /** A folder picked on Android's page is written through the address that page gave. */
    private fun saveToPickedFolder(file: File, tree: Uri): GallerySave {
        val folder = try {
            DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
                .takeIf(::documentExists)
        } catch (_: Exception) {
            null
        } ?: return GallerySave.ALBUM_GONE
        var uri: Uri? = null
        return try {
            uri = DocumentsContract.createDocument(resolver, folder, mimeType(file), file.name)
                ?: return GallerySave.FAILED
            copyInto(file, uri)
            addSavedCopy(file, uri)
            GallerySave.SAVED
        } catch (_: Exception) {
            uri?.let(::deleteQuietly)
            GallerySave.FAILED
        }
    }

    /**
     * Turns the folder picked on Android's page into an album, and keeps the right to write there
     * after the app is closed.
     */
    fun pickedAlbum(tree: Uri): GalleryAlbum {
        try {
            resolver.takePersistableUriPermission(
                tree,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Not granted for good: it still works until the app is closed.
        }
        // The id looks like "primary:Pictures/Holidays".
        val id = DocumentsContract.getTreeDocumentId(tree)
        val name = id.substringAfterLast('/').substringAfterLast(':').ifEmpty { id }
        return GalleryAlbum(name, tree.toString())
    }

    private fun mimeType(file: File): String = if (isPhoto(file)) "image/png" else "video/mp4"

    private fun copyInto(file: File, uri: Uri) {
        val out = resolver.openOutputStream(uri) ?: throw IOException("No stream for the copy")
        out.use { stream -> file.inputStream().use { it.copyTo(stream) } }
    }

    private fun documentExists(uri: Uri): Boolean =
        resolver.query(uri, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID), null, null, null)
            ?.use { it.moveToFirst() } ?: false

    /** Deletes a copy, wherever it was saved. One that is no longer there counts as deleted. */
    private fun deleteCopy(uri: Uri) {
        if (!DocumentsContract.isDocumentUri(appContext, uri)) {
            resolver.delete(uri, null, null)
        } else if (documentExists(uri)) {
            DocumentsContract.deleteDocument(resolver, uri)
        }
    }

    private fun deleteQuietly(uri: Uri) {
        try {
            deleteCopy(uri)
        } catch (_: Exception) {
            // Half a copy may stay behind: nothing more can be done from here.
        }
    }
}
