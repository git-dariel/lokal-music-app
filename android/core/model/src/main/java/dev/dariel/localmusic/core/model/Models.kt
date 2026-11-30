package dev.dariel.localmusic.core.model

import kotlinx.serialization.Serializable

@Serializable
data class SongId(val volumeName: String, val mediaStoreId: Long) {
    val value: String get() = "$volumeName:$mediaStoreId"

    companion object {
        fun parse(value: String): SongId? {
            val separator = value.lastIndexOf(':')
            if (separator <= 0) return null
            return SongId(
                volumeName = value.substring(0, separator),
                mediaStoreId = value.substring(separator + 1).toLongOrNull() ?: return null,
            )
        }
    }
}

@Serializable
data class AlbumKey(val volumeName: String, val mediaStoreAlbumId: Long)

enum class MediaAvailability { Available, Missing }

@Serializable
data class Song(
    val id: SongId,
    val contentUri: String,
    val title: String,
    val artistName: String,
    val albumKey: AlbumKey,
    val albumName: String,
    val durationMs: Long,
    val trackNumber: Int,
    val dateAddedSeconds: Long,
    val artworkUri: String? = null,
    val mimeType: String? = null,
    val availability: MediaAvailability = MediaAvailability.Available,
)

data class Album(
    val key: AlbumKey,
    val title: String,
    val artistName: String,
    val songs: List<Song>,
    val artworkUri: String?,
)

data class Artist(
    val key: String,
    val displayName: String,
    val albums: List<Album>,
    val songs: List<Song>,
)

data class Playlist(
    val id: String,
    val name: String,
    val songs: List<Song> = emptyList(),
)

data class LibrarySnapshot(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val isScanning: Boolean = false,
    val errorMessage: String? = null,
) {
    companion object { val Empty = LibrarySnapshot() }
}

data class ScanResult(
    val discoveredCount: Int,
    val completedAtEpochMs: Long,
)

enum class AudioPermissionState { Granted, Denied, NeedsRationale }

enum class RepeatMode { Off, All, One }

data class PlaybackState(
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val errorMessage: String? = null,
) {
    val currentSong: Song? get() = queue.getOrNull(currentIndex)
}

@Serializable
data class PlaybackSnapshot(
    val queueIds: List<SongId> = emptyList(),
    val currentIndex: Int = -1,
    val positionMs: Long = 0,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
)

