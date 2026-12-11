package dev.dariel.localmusic.core.player

import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import dev.dariel.localmusic.core.model.MediaAvailability
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class QueueEditorTest {
    @Test
    fun insertMoveAndRemove_areDeterministic() {
        val original = listOf(song(1), song(2), song(3))
        val inserted = QueueEditor.insert(original, 1, song(4))
        val moved = QueueEditor.move(inserted, 3, 0)
        val removed = QueueEditor.remove(moved, 2)

        assertEquals(listOf(3L, 1L, 2L), removed.map { it.id.mediaStoreId })
    }

    @Test
    fun invalidMutations_leaveOriginalQueueUntouched() {
        val original = listOf(song(1), song(2))

        assertSame(original, QueueEditor.move(original, -1, 1))
        assertSame(original, QueueEditor.remove(original, 5))
    }

    @Test
    fun recovery_skipsFailedItemsAndStopsWhenAllFailed() {
        val queue = listOf(song(1), song(2), song(3))

        assertEquals(2, RecoverySelector.nextPlayableIndex(queue, 0, setOf(song(2).id.value)))
        assertEquals(null, RecoverySelector.nextPlayableIndex(queue, 0, queue.map { it.id.value }.toSet()))
    }

    @Test
    fun playableQueue_removesMissingSongsAndRemapsSelectedIndex() {
        val queue = listOf(song(1), song(2, MediaAvailability.Missing), song(3))

        val selection = PlayableQueue.resolve(queue, 2)

        assertEquals(listOf(1L, 3L), selection?.songs?.map { it.id.mediaStoreId })
        assertEquals(1, selection?.startIndex)
        assertEquals(null, PlayableQueue.resolve(queue, 1))
    }

    private fun song(id: Long, availability: MediaAvailability = MediaAvailability.Available) = Song(
        id = SongId("external", id),
        contentUri = "content://media/$id",
        title = "Song $id",
        artistName = "Artist",
        albumKey = AlbumKey("external", 1),
        albumName = "Album",
        durationMs = 1_000,
        trackNumber = id.toInt(),
        dateAddedSeconds = 1,
        availability = availability,
    )
}
