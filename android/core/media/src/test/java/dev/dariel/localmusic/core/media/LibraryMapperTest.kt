package dev.dariel.localmusic.core.media

import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryMapperTest {
    @Test
    fun groupsAndOrdersAlbumsArtistsAndTracksDeterministically() {
        val songs = listOf(
            song(2, "Álpha", "Beyoncé", "Album", track = 2),
            song(1, "Zulu", "Beyoncé", "Album", track = 1),
            song(3, "Solo", "Other", "Second", albumId = 2, track = 1),
        )

        val result = LibraryMapper.toSnapshot(songs)

        assertEquals(2, result.albums.size)
        assertEquals(listOf("Zulu", "Álpha"), result.albums.first().songs.map { it.title })
        assertEquals(2, result.artists.size)
        assertEquals(3, result.songs.size)
    }

    private fun song(
        id: Long,
        title: String,
        artist: String,
        album: String,
        albumId: Long = 1,
        track: Int,
    ) = Song(
        id = SongId("external", id),
        contentUri = "content://media/external/audio/media/$id",
        title = title,
        artistName = artist,
        albumKey = AlbumKey("external", albumId),
        albumName = album,
        durationMs = 1_000,
        trackNumber = track,
        dateAddedSeconds = 1,
    )
}

