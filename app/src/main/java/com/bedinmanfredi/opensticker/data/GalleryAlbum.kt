package com.bedinmanfredi.opensticker.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * A folder of the phone that the gallery shows as an album. [folderUri] is set only for a folder
 * picked by the user on Android's own page: the app may write there only through that address.
 * Any other album is a folder made by the app, found by its [name].
 */
data class GalleryAlbum(val name: String, val folderUri: String? = null) {

    companion object {
        /** Where everything goes until the user picks another album. */
        val DEFAULT = GalleryAlbum("OpenSticker")

        const val MAX_NAME_LENGTH = 40

        /** Characters that cannot be in the name of a folder. */
        private val FORBIDDEN = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

        /** An album with the name typed by the user, or null when nothing usable is left of it. */
        fun named(name: String): GalleryAlbum? {
            // A folder whose name begins with a dot is hidden: the gallery would not show it.
            val clean = name.replace(FORBIDDEN, " ").trim().trimStart('.').trimEnd('.').trim()
            return if (clean.isEmpty()) null else GalleryAlbum(clean)
        }

        fun toJson(albums: List<GalleryAlbum>): String = JSONArray().apply {
            albums.forEach { album ->
                put(JSONObject().put(KEY_NAME, album.name).putOpt(KEY_FOLDER, album.folderUri))
            }
        }.toString()

        fun fromJson(json: String): List<GalleryAlbum> = try {
            val array = JSONArray(json)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                GalleryAlbum(
                    name = item.getString(KEY_NAME),
                    folderUri = if (item.has(KEY_FOLDER)) item.getString(KEY_FOLDER) else null
                )
            }
        } catch (_: Exception) {
            emptyList()
        }

        private const val KEY_NAME = "name"
        private const val KEY_FOLDER = "folder"
    }
}

/** How saving a copy to the gallery went. */
enum class GallerySave {
    SAVED,
    FAILED,

    /** The picked folder was deleted, or the app may no longer write there. */
    ALBUM_GONE
}
