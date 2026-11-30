package dev.dariel.localmusic.core.media

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.dariel.localmusic.core.database.PlaylistDao
import dev.dariel.localmusic.core.database.PlaylistWithTracks
import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.Album
import dev.dariel.localmusic.core.model.Artist
import dev.dariel.localmusic.core.model.LibrarySnapshot
import dev.dariel.localmusic.core.model.MediaAvailability
import dev.dariel.localmusic.core.model.Playlist
import dev.dariel.localmusic.core.model.ScanResult
import dev.dariel.localmusic.core.model.Song
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface LibraryRepository {
    val library: Flow<LibrarySnapshot>
    suspend fun refresh(): ScanResult
}

@Singleton
class OfflineLibraryRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val mediaStoreGateway: MediaStoreGateway,
    private val playlistDao: PlaylistDao,
) : LibraryRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()
    private val mutableLibrary = MutableStateFlow(LibrarySnapshot.Empty)
    override val library = mutableLibrary.asStateFlow()
    private var playlistRecords: List<PlaylistWithTracks> = emptyList()
    private var contentChangeJob: Job? = null

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            contentChangeJob?.cancel()
            contentChangeJob = scope.launch {
                delay(CONTENT_CHANGE_DEBOUNCE_MS)
                runCatching { refresh() }
            }
        }
    }

    init {
        context.contentResolver.registerContentObserver(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            true,
            observer,
        )
        scope.launch {
            playlistDao.observePlaylistsWithTracks().collect { records ->
                playlistRecords = records
                val current = mutableLibrary.value
                mutableLibrary.value = current.copy(
                    playlists = playlistRecordsToDomain(records, current.songs),
                )
            }
        }
    }

    override suspend fun refresh(): ScanResult = refreshMutex.withLock {
        mutableLibrary.value = mutableLibrary.value.copy(isScanning = true, errorMessage = null)
        runCatching { mediaStoreGateway.readSongs() }
            .fold(
                onSuccess = { songs ->
                    mutableLibrary.value = LibraryMapper.toSnapshot(
                        songs,
                        playlistRecordsToDomain(playlistRecords, songs),
                    )
                    ScanResult(songs.size, System.currentTimeMillis())
                },
                onFailure = { error ->
                    mutableLibrary.value = mutableLibrary.value.copy(
                        isScanning = false,
                        errorMessage = error.message ?: "Unable to scan local music",
                    )
                    throw error
                },
            )
    }

}

internal fun playlistRecordsToDomain(
    records: List<PlaylistWithTracks>,
    availableSongs: List<Song>,
): List<Playlist> {
    val songsById = availableSongs.associateBy(Song::id)
    return records.map { record ->
        Playlist(
            id = record.playlist.id,
            name = record.playlist.name,
            songs = record.tracks.sortedBy { it.position }.map { track ->
                val id = dev.dariel.localmusic.core.model.SongId(track.volumeName, track.mediaStoreId)
                songsById[id] ?: Song(
                    id = id,
                    contentUri = track.contentUri,
                    title = "Unavailable track",
                    artistName = "File unavailable",
                    albumKey = AlbumKey(track.volumeName, -1),
                    albumName = "Unknown album",
                    durationMs = 0,
                    trackNumber = track.position + 1,
                    dateAddedSeconds = 0,
                    availability = MediaAvailability.Missing,
                )
            },
        )
    }
}

object LibraryMapper {
    fun toSnapshot(songs: List<Song>, playlists: List<Playlist> = emptyList()): LibrarySnapshot {
        val albums = songs.groupBy { it.albumKey }.map { (key, albumSongs) ->
            val ordered = albumSongs.sortedWith(compareBy<Song> { it.trackNumber }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.title })
            Album(
                key = key,
                title = ordered.first().albumName,
                artistName = ordered.first().artistName,
                songs = ordered,
                artworkUri = ordered.firstNotNullOfOrNull { it.artworkUri },
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
        val artists = songs.groupBy { normalizedArtistKey(it.artistName) }.map { (key, artistSongs) ->
            Artist(
                key = key,
                displayName = artistSongs.first().artistName,
                albums = albums.filter { album -> album.songs.any { it.id in artistSongs.map(Song::id) } },
                songs = artistSongs.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }),
            )
        }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.displayName })
        return LibrarySnapshot(
            songs = songs,
            albums = albums,
            artists = artists,
            playlists = playlists,
            isScanning = false,
        )
    }

    private fun normalizedArtistKey(value: String): String = Normalizer
        .normalize(value, Normalizer.Form.NFKC)
        .lowercase(Locale.ROOT)
        .trim()

}

private const val CONTENT_CHANGE_DEBOUNCE_MS = 750L

