package dev.dariel.localmusic.core.datastore

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.dariel.localmusic.core.model.PlaybackSnapshot
import dev.dariel.localmusic.core.model.RepeatMode
import dev.dariel.localmusic.core.model.SongId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataStoreSettingsRepositoryTest {
    @Test
    fun themeHistoryAndPlaybackSnapshot_surviveRepositoryRecreation() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = DataStoreSettingsRepository(context)
        val snapshot = PlaybackSnapshot(
            queueIds = listOf(SongId("external", 7)),
            currentIndex = 0,
            positionMs = 4_200,
            repeatMode = RepeatMode.All,
        )
        repository.clearSearchHistory()
        repository.setThemeMode(ThemeMode.Dark)
        repository.addSearchHistory("Beyonce")
        repository.savePlaybackSnapshot(snapshot)

        val recreated = DataStoreSettingsRepository(context)

        assertEquals(ThemeMode.Dark, recreated.themeMode.first())
        assertEquals(listOf("Beyonce"), recreated.searchHistory.first())
        assertEquals(snapshot, recreated.playbackSnapshot.first())
    }
}
