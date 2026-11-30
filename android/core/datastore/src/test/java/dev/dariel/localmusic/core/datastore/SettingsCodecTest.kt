package dev.dariel.localmusic.core.datastore

import dev.dariel.localmusic.core.model.PlaybackSnapshot
import dev.dariel.localmusic.core.model.RepeatMode
import dev.dariel.localmusic.core.model.SongId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsCodecTest {
    @Test
    fun playbackSnapshot_roundTripsSafely() {
        val snapshot = PlaybackSnapshot(
            queueIds = listOf(SongId("external_primary", 42)),
            currentIndex = 0,
            positionMs = 12_345,
            shuffleEnabled = true,
            repeatMode = RepeatMode.All,
        )

        assertEquals(snapshot, SettingsCodec.decodePlaybackSnapshot(SettingsCodec.encodePlaybackSnapshot(snapshot)))
        assertNull(SettingsCodec.decodePlaybackSnapshot("not-json"))
    }

    @Test
    fun searchHistory_corruptionFallsBackToEmpty() {
        val history = listOf("First", "Second")
        assertEquals(history, SettingsCodec.decodeSearchHistory(SettingsCodec.encodeSearchHistory(history)))
        assertEquals(emptyList<String>(), SettingsCodec.decodeSearchHistory("{"))
    }
}
