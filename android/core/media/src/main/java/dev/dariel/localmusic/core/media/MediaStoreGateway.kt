package dev.dariel.localmusic.core.media

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface MediaStoreGateway {
    suspend fun readSongs(): List<Song>
}

@Singleton
class AndroidMediaStoreGateway @Inject constructor(
    @ApplicationContext private val context: Context,
) : MediaStoreGateway {
    private val resolver: ContentResolver = context.contentResolver
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    override suspend fun readSongs(): List<Song> = withContext(ioDispatcher) {
        externalVolumes().flatMap(::queryVolume)
            .distinctBy { it.id }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    }

    private fun externalVolumes(): Set<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.getExternalVolumeNames(context).ifEmpty { setOf(MediaStore.VOLUME_EXTERNAL) }
    } else {
        setOf(MediaStore.VOLUME_EXTERNAL)
    }

    private fun queryVolume(volumeName: String): List<Song> {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(volumeName)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE,
        )
        val songs = mutableListOf<Song>()
        resolver.query(
            collection,
            projection,
            "${MediaStore.Audio.Media.IS_MUSIC} != 0",
            null,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val trackColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val dateAddedColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            while (cursor.moveToNext()) {
                val mediaId = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val uri = ContentUris.withAppendedId(collection, mediaId)
                songs += Song(
                    id = SongId(volumeName, mediaId),
                    contentUri = uri.toString(),
                    title = cleanMediaMetadata(cursor.getString(titleColumn), "Unknown title"),
                    artistName = cleanMediaMetadata(cursor.getString(artistColumn), "Unknown artist"),
                    albumKey = AlbumKey(volumeName, albumId),
                    albumName = cleanMediaMetadata(cursor.getString(albumColumn), "Unknown album"),
                    durationMs = cursor.getLong(durationColumn).coerceAtLeast(0),
                    trackNumber = cursor.getInt(trackColumn).coerceAtLeast(0) % 1000,
                    dateAddedSeconds = cursor.getLong(dateAddedColumn),
                    artworkUri = ContentUris.withAppendedId(ALBUM_ART_URI, albumId).toString(),
                    mimeType = cursor.getString(mimeColumn),
                )
            }
        }
        return songs
    }

    companion object {
        private val ALBUM_ART_URI = android.net.Uri.parse("content://media/external/audio/albumart")
    }
}

internal fun cleanMediaMetadata(value: String?, fallback: String): String =
    value?.trim()?.takeIf { it.isNotEmpty() && it != MediaStore.UNKNOWN_STRING } ?: fallback

