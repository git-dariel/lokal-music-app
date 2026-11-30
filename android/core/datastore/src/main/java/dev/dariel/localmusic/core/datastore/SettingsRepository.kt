package dev.dariel.localmusic.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.dariel.localmusic.core.model.PlaybackSnapshot
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.localMusicDataStore by preferencesDataStore("local_music_settings")

enum class ThemeMode { System, Light, Dark }

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val playbackSnapshot: Flow<PlaybackSnapshot?>
    val searchHistory: Flow<List<String>>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun savePlaybackSnapshot(snapshot: PlaybackSnapshot)
    suspend fun addSearchHistory(value: String)
    suspend fun removeSearchHistory(value: String)
    suspend fun clearSearchHistory()
}

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {
    override val themeMode: Flow<ThemeMode> = context.localMusicDataStore.data.map { preferences ->
        preferences[Keys.Theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.Dark
    }

    override val playbackSnapshot: Flow<PlaybackSnapshot?> = context.localMusicDataStore.data.map { preferences ->
        preferences[Keys.Playback]?.let(SettingsCodec::decodePlaybackSnapshot)
    }

    override val searchHistory: Flow<List<String>> = context.localMusicDataStore.data.map { preferences ->
        SettingsCodec.decodeSearchHistory(preferences[Keys.SearchHistory])
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.localMusicDataStore.edit { it[Keys.Theme] = mode.name }
    }

    override suspend fun savePlaybackSnapshot(snapshot: PlaybackSnapshot) {
        context.localMusicDataStore.edit { it[Keys.Playback] = SettingsCodec.encodePlaybackSnapshot(snapshot) }
    }

    override suspend fun addSearchHistory(value: String) {
        val normalized = value.trim()
        if (normalized.isEmpty()) return
        context.localMusicDataStore.edit { preferences ->
            val current = SettingsCodec.decodeSearchHistory(preferences[Keys.SearchHistory])
            preferences[Keys.SearchHistory] = SettingsCodec.encodeSearchHistory(
                listOf(normalized) + current.filterNot { it.equals(normalized, true) }.take(9),
            )
        }
    }

    override suspend fun removeSearchHistory(value: String) {
        context.localMusicDataStore.edit { preferences ->
            val current = SettingsCodec.decodeSearchHistory(preferences[Keys.SearchHistory])
            preferences[Keys.SearchHistory] = SettingsCodec.encodeSearchHistory(current.filterNot { it == value })
        }
    }

    override suspend fun clearSearchHistory() {
        context.localMusicDataStore.edit { it.remove(Keys.SearchHistory) }
    }

    private object Keys {
        val Theme: Preferences.Key<String> = stringPreferencesKey("theme_mode")
        val Playback: Preferences.Key<String> = stringPreferencesKey("playback_snapshot")
        val SearchHistory: Preferences.Key<String> = stringPreferencesKey("search_history")
    }
}

internal object SettingsCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encodePlaybackSnapshot(value: PlaybackSnapshot): String = json.encodeToString(value)
    fun decodePlaybackSnapshot(value: String): PlaybackSnapshot? =
        runCatching { json.decodeFromString<PlaybackSnapshot>(value) }.getOrNull()

    fun encodeSearchHistory(value: List<String>): String = json.encodeToString(value)
    fun decodeSearchHistory(value: String?): List<String> = value
        ?.let { runCatching { json.decodeFromString<List<String>>(it) }.getOrNull() }
        .orEmpty()
}

