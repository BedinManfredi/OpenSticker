package com.bedinmanfredi.opensticker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** User preferences, stored with DataStore. */
class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        ThemeMode.entries.firstOrNull { it.name == preferences[THEME_MODE] } ?: ThemeMode.SYSTEM
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    val onboardingDone: Flow<Boolean> = dataStore.data.map { it[ONBOARDING_DONE] ?: false }

    val tourDone: Flow<Boolean> = dataStore.data.map { it[TOUR_DONE] ?: false }

    suspend fun setOnboardingDone(done: Boolean) {
        dataStore.edit { it[ONBOARDING_DONE] = done }
    }

    suspend fun setTourDone(done: Boolean) {
        dataStore.edit { it[TOUR_DONE] = done }
    }

    /** Pack that received the last sticker: preselected the next time. */
    val lastPackId: Flow<String?> = dataStore.data.map { it[LAST_PACK_ID] }

    suspend fun setLastPackId(id: String) {
        dataStore.edit { it[LAST_PACK_ID] = id }
    }

    /** Albums that received something, the last one used first. Empty until the first save. */
    val usedAlbums: Flow<List<GalleryAlbum>> = dataStore.data.map { readAlbums(it) }

    suspend fun rememberAlbum(album: GalleryAlbum) {
        dataStore.edit { preferences ->
            val albums = listOf(album) + (readAlbums(preferences) - album)
            preferences[USED_ALBUMS] = GalleryAlbum.toJson(albums.take(MAX_ALBUMS))
        }
    }

    suspend fun forgetAlbum(album: GalleryAlbum) {
        dataStore.edit { it[USED_ALBUMS] = GalleryAlbum.toJson(readAlbums(it) - album) }
    }

    private fun readAlbums(preferences: Preferences): List<GalleryAlbum> =
        preferences[USED_ALBUMS]?.let(GalleryAlbum::fromJson).orEmpty()

    /** True once the permission to record the phone's sound has been asked: it is asked only once. */
    val audioPermissionAsked: Flow<Boolean> = dataStore.data.map { it[AUDIO_PERMISSION_ASKED] ?: false }

    suspend fun setAudioPermissionAsked() {
        dataStore.edit { it[AUDIO_PERMISSION_ASKED] = true }
    }

    private companion object {
        /** More than these would make the list of albums too long to look through. */
        const val MAX_ALBUMS = 6

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val TOUR_DONE = booleanPreferencesKey("tour_done")
        val LAST_PACK_ID = stringPreferencesKey("last_pack_id")
        val USED_ALBUMS = stringPreferencesKey("used_albums")
        val AUDIO_PERMISSION_ASKED = booleanPreferencesKey("audio_permission_asked")
    }
}
