package dev.dariel.localmusic.core.media

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.dariel.localmusic.core.database.LocalMusicDatabase
import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPlaylistRepositoryTest {
    private lateinit var database: LocalMusicDatabase
    private lateinit var repository: RoomPlaylistRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LocalMusicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomPlaylistRepository(database.playlistDao())
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun createRenameAddMoveRemoveAndDelete_areDurableAndOrdered() = runBlocking {
        val playlistId = repository.create("Road trip")
        repository.addSong(playlistId, song(1))
        repository.addSong(playlistId, song(2))
        assertEquals(listOf(1L, 2L), trackIds(playlistId))

        assertEquals(1, repository.addSongs(playlistId, listOf(song(2), song(3), song(3))))
        assertEquals(listOf(1L, 2L, 3L), trackIds(playlistId))

        repository.moveSong(playlistId, 0, 1)
        assertEquals(listOf(2L, 1L, 3L), trackIds(playlistId))

        repository.removeSong(playlistId, SongId("external", 2))
        assertEquals(listOf(1L, 3L), trackIds(playlistId))

        repository.rename(playlistId, "Drive")
        assertEquals("Drive", database.playlistDao().observePlaylistsWithTracks().first().single().playlist.name)

        repository.delete(playlistId)
        assertTrue(database.playlistDao().observePlaylistsWithTracks().first().isEmpty())
    }

    private suspend fun trackIds(playlistId: String): List<Long> =
        database.playlistDao().getTracks(playlistId).map { it.mediaStoreId }

    private fun song(id: Long) = Song(
        id = SongId("external", id),
        contentUri = "content://media/$id",
        title = "Song $id",
        artistName = "Artist",
        albumKey = AlbumKey("external", 1),
        albumName = "Album",
        durationMs = 1_000,
        trackNumber = id.toInt(),
        dateAddedSeconds = 1,
    )
}
