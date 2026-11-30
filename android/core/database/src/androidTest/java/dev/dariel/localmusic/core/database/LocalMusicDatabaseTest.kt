package dev.dariel.localmusic.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalMusicDatabaseTest {
    private lateinit var database: LocalMusicDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LocalMusicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun playlistTracks_keepOrderAndCascadeOnDelete() = runBlocking {
        val playlist = PlaylistEntity("p1", "Drive", 1, 1)
        database.playlistDao().upsertPlaylist(playlist)
        database.playlistDao().replaceTracks(
            "p1",
            listOf(
                PlaylistTrackEntity("p1", 0, "external", 8, "content://8", 1),
                PlaylistTrackEntity("p1", 1, "external", 3, "content://3", 1),
            ),
        )

        assertEquals(listOf(8L, 3L), database.playlistDao().getTracks("p1").map { it.mediaStoreId })
        database.playlistDao().deletePlaylistById("p1")
        assertTrue(database.playlistDao().getTracks("p1").isEmpty())
    }

    @Test
    fun favorite_addAndRemovePersists() = runBlocking {
        database.favoriteDao().add(FavoriteEntity("external", 4, "content://4", 1))
        assertEquals(1, database.favoriteDao().observeFavorites().first().size)
        database.favoriteDao().remove("external", 4)
        assertTrue(database.favoriteDao().observeFavorites().first().isEmpty())
    }
}
