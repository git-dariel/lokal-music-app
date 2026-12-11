package dev.dariel.localmusic.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @androidx.room.PrimaryKey val id: String,
    val name: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "position"],
    foreignKeys = [ForeignKey(
        entity = PlaylistEntity::class,
        parentColumns = ["id"],
        childColumns = ["playlistId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("playlistId"), Index(value = ["volumeName", "mediaStoreId"])],
)
data class PlaylistTrackEntity(
    val playlistId: String,
    val position: Int,
    val volumeName: String,
    val mediaStoreId: Long,
    val contentUri: String,
    val addedAtEpochMs: Long,
)

@Entity(tableName = "favorites", primaryKeys = ["volumeName", "mediaStoreId"])
data class FavoriteEntity(
    val volumeName: String,
    val mediaStoreId: Long,
    val contentUri: String,
    val createdAtEpochMs: Long,
)

data class PlaylistWithTracks(
    @androidx.room.Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "playlistId",
    )
    val tracks: List<PlaylistTrackEntity>,
)

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY name COLLATE NOCASE")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Transaction
    @Query("SELECT * FROM playlists ORDER BY name COLLATE NOCASE")
    fun observePlaylistsWithTracks(): Flow<List<PlaylistWithTracks>>

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position")
    fun observeTracks(playlistId: String): Flow<List<PlaylistTrackEntity>>

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY position")
    suspend fun getTracks(playlistId: String): List<PlaylistTrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: PlaylistEntity)

    @Query("UPDATE playlists SET name = :name, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: String, name: String, updatedAtEpochMs: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<PlaylistTrackEntity>)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun deleteTracks(playlistId: String)

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: String)

    @Transaction
    suspend fun replaceTracks(playlistId: String, tracks: List<PlaylistTrackEntity>) {
        deleteTracks(playlistId)
        if (tracks.isNotEmpty()) insertTracks(tracks)
    }

    @Transaction
    suspend fun appendTrack(track: PlaylistTrackEntity) {
        appendUniqueTracks(track.playlistId, listOf(track))
    }

    @Transaction
    suspend fun appendUniqueTracks(playlistId: String, newTracks: List<PlaylistTrackEntity>): Int {
        if (newTracks.isEmpty()) return 0
        val tracks = getTracks(playlistId)
        val existingIds = tracks.mapTo(mutableSetOf()) { it.volumeName to it.mediaStoreId }
        val additions = newTracks.filter { existingIds.add(it.volumeName to it.mediaStoreId) }
        if (additions.isEmpty()) return 0
        replaceTracks(
            playlistId,
            tracks + additions.mapIndexed { index, track ->
                track.copy(playlistId = playlistId, position = tracks.size + index)
            },
        )
        return additions.size
    }

    @Transaction
    suspend fun removeFirstTrack(playlistId: String, volumeName: String, mediaStoreId: Long) {
        val tracks = getTracks(playlistId).toMutableList()
        val index = tracks.indexOfFirst { it.volumeName == volumeName && it.mediaStoreId == mediaStoreId }
        if (index < 0) return
        tracks.removeAt(index)
        replaceTracks(playlistId, tracks.reindexed())
    }

    @Transaction
    suspend fun moveTrack(playlistId: String, fromIndex: Int, toIndex: Int) {
        val tracks = getTracks(playlistId).toMutableList()
        if (fromIndex !in tracks.indices || toIndex !in tracks.indices || fromIndex == toIndex) return
        tracks.add(toIndex, tracks.removeAt(fromIndex))
        replaceTracks(playlistId, tracks.reindexed())
    }

    private fun List<PlaylistTrackEntity>.reindexed(): List<PlaylistTrackEntity> =
        mapIndexed { index, track -> track.copy(position = index) }
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAtEpochMs DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE volumeName = :volumeName AND mediaStoreId = :mediaStoreId")
    suspend fun remove(volumeName: String, mediaStoreId: Long)
}

@Database(
    entities = [PlaylistEntity::class, PlaylistTrackEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class LocalMusicDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
}

