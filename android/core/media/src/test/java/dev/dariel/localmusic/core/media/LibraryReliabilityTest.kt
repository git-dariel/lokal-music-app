package dev.dariel.localmusic.core.media

import dev.dariel.localmusic.core.database.PlaylistEntity
import dev.dariel.localmusic.core.database.PlaylistTrackEntity
import dev.dariel.localmusic.core.database.PlaylistWithTracks
import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.LibrarySnapshot
import dev.dariel.localmusic.core.model.MediaAvailability
import dev.dariel.localmusic.core.model.Playlist
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryReliabilityTest {
    @Test
    fun search_isAccentInsensitiveAndCoversAllLibraryTypes() {
        val song = song(1, "Halo", "Beyonce", "I Am")
        val snapshot = LibraryMapper.toSnapshot(
            songs = listOf(song.copy(artistName = "Beyonce\u0301")),
            playlists = listOf(Playlist("favorites", "Cafe\u0301 Mix", listOf(song))),
        )

        assertEquals(listOf("Halo"), snapshot.search("beyonce").songs.map { it.title })
        assertEquals(listOf("Cafe\u0301 Mix"), snapshot.search("cafe").playlists.map { it.name })
    }

    @Test
    fun playlistMapping_preservesUnavailableReferencesAndStableOrder() {
        val available = song(2, "Available", "Artist", "Album")
        val record = PlaylistWithTracks(
            playlist = PlaylistEntity("p1", "Road trip", 1, 1),
            tracks = listOf(
                track("p1", 1, available.id),
                track("p1", 0, SongId("external", 99)),
            ),
        )

        val playlist = playlistRecordsToDomain(listOf(record), listOf(available)).single()

        assertEquals(listOf(99L, 2L), playlist.songs.map { it.id.mediaStoreId })
        assertEquals(MediaAvailability.Missing, playlist.songs.first().availability)
        assertEquals(MediaAvailability.Available, playlist.songs.last().availability)
    }

    @Test
    fun mapper_handlesTenThousandSongsWithoutDroppingStableIds() {
        val songs = (1L..10_000L).map { id ->
            song(id, "Song $id", "Artist ${id % 100}", "Album ${id % 500}")
        }

        val snapshot: LibrarySnapshot = LibraryMapper.toSnapshot(songs)

        assertEquals(10_000, snapshot.songs.size)
        assertEquals(10_000, snapshot.songs.map { it.id }.toSet().size)
        assertTrue(snapshot.albums.isNotEmpty())
        assertTrue(snapshot.artists.isNotEmpty())
    }

    @Test
    fun mediaMetadata_preservesUnicodeAndNormalizesUnknownValues() {
        assertEquals("Unknown artist", cleanMediaMetadata("<unknown>", "Unknown artist"))
        assertEquals("Unknown title", cleanMediaMetadata("   ", "Unknown title"))
        assertEquals("Mga Bituin", cleanMediaMetadata("  Mga Bituin  ", "Unknown title"))
    }

    private fun track(playlistId: String, position: Int, id: SongId) = PlaylistTrackEntity(
        playlistId = playlistId,
        position = position,
        volumeName = id.volumeName,
        mediaStoreId = id.mediaStoreId,
        contentUri = "content://media/${id.mediaStoreId}",
        addedAtEpochMs = 1,
    )

    private fun song(id: Long, title: String, artist: String, album: String) = Song(
        id = SongId("external", id),
        contentUri = "content://media/$id",
        title = title,
        artistName = artist,
        albumKey = AlbumKey("external", id % 500),
        albumName = album,
        durationMs = 1_000,
        trackNumber = 1,
        dateAddedSeconds = 1,
    )
}
