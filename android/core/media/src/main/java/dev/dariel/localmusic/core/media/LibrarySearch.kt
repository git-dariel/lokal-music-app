package dev.dariel.localmusic.core.media

import dev.dariel.localmusic.core.model.Album
import dev.dariel.localmusic.core.model.Artist
import dev.dariel.localmusic.core.model.LibrarySnapshot
import dev.dariel.localmusic.core.model.Playlist
import dev.dariel.localmusic.core.model.Song
import java.text.Normalizer
import java.util.Locale

data class LibrarySearchResults(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
)

fun LibrarySnapshot.search(query: String): LibrarySearchResults {
    val needle = query.toSearchKey()
    if (needle.isBlank()) return LibrarySearchResults()
    return LibrarySearchResults(
        songs = songs.filter { song ->
            sequenceOf(song.title, song.artistName, song.albumName).any { needle in it.toSearchKey() }
        },
        albums = albums.filter { album ->
            sequenceOf(album.title, album.artistName).any { needle in it.toSearchKey() }
        },
        artists = artists.filter { needle in it.displayName.toSearchKey() },
        playlists = playlists.filter { needle in it.name.toSearchKey() },
    )
}

internal fun String.toSearchKey(): String = Normalizer.normalize(this, Normalizer.Form.NFKD)
    .filterNot { Character.getType(it) == Character.NON_SPACING_MARK.toInt() }
    .lowercase(Locale.ROOT)
    .trim()
