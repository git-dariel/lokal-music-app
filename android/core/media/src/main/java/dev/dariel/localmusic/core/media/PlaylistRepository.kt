package dev.dariel.localmusic.core.media

import dev.dariel.localmusic.core.database.PlaylistDao
import dev.dariel.localmusic.core.database.PlaylistEntity
import dev.dariel.localmusic.core.database.PlaylistTrackEntity
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface PlaylistRepository {
    suspend fun create(name: String): String
    suspend fun rename(playlistId: String, name: String)
    suspend fun delete(playlistId: String)
    suspend fun addSong(playlistId: String, song: Song)
    suspend fun addSongs(playlistId: String, songs: List<Song>): Int
    suspend fun removeSong(playlistId: String, songId: SongId)
    suspend fun moveSong(playlistId: String, fromIndex: Int, toIndex: Int)
}

@Singleton
class RoomPlaylistRepository @Inject constructor(
    private val playlistDao: PlaylistDao,
) : PlaylistRepository {
    override suspend fun create(name: String): String {
        val cleanName = name.cleanPlaylistName()
        val now = System.currentTimeMillis()
        return UUID.randomUUID().toString().also { id ->
            playlistDao.upsertPlaylist(PlaylistEntity(id, cleanName, now, now))
        }
    }

    override suspend fun rename(playlistId: String, name: String) {
        playlistDao.renamePlaylist(playlistId, name.cleanPlaylistName(), System.currentTimeMillis())
    }

    override suspend fun delete(playlistId: String) = playlistDao.deletePlaylistById(playlistId)

    override suspend fun addSong(playlistId: String, song: Song) {
        addSongs(playlistId, listOf(song))
    }

    override suspend fun addSongs(playlistId: String, songs: List<Song>): Int {
        val now = System.currentTimeMillis()
        return playlistDao.appendUniqueTracks(
            playlistId,
            songs.map { song ->
                PlaylistTrackEntity(
                    playlistId = playlistId,
                    position = 0,
                    volumeName = song.id.volumeName,
                    mediaStoreId = song.id.mediaStoreId,
                    contentUri = song.contentUri,
                    addedAtEpochMs = now,
                )
            },
        )
    }

    override suspend fun removeSong(playlistId: String, songId: SongId) =
        playlistDao.removeFirstTrack(playlistId, songId.volumeName, songId.mediaStoreId)

    override suspend fun moveSong(playlistId: String, fromIndex: Int, toIndex: Int) =
        playlistDao.moveTrack(playlistId, fromIndex, toIndex)
}

private fun String.cleanPlaylistName(): String = trim().takeIf(String::isNotEmpty)
    ?: throw IllegalArgumentException("Playlist name cannot be empty")
