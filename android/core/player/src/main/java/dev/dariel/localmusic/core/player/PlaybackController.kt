package dev.dariel.localmusic.core.player

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.dariel.localmusic.core.datastore.SettingsRepository
import dev.dariel.localmusic.core.media.LibraryRepository
import dev.dariel.localmusic.core.model.PlaybackSnapshot
import dev.dariel.localmusic.core.model.PlaybackState
import dev.dariel.localmusic.core.model.MediaAvailability
import dev.dariel.localmusic.core.model.RepeatMode
import dev.dariel.localmusic.core.model.Song
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

interface PlaybackController {
    val state: StateFlow<PlaybackState>
    fun play(queue: List<Song>, startIndex: Int)
    fun playPause()
    fun next()
    fun previous()
    fun seekTo(positionMs: Long)
    fun playNext(song: Song)
    fun addToQueue(song: Song)
    fun moveQueueItem(fromIndex: Int, toIndex: Int)
    fun removeQueueItem(index: Int)
    fun clearQueue()
    fun setShuffle(enabled: Boolean)
    fun setRepeatMode(mode: RepeatMode)
}

@Singleton
class Media3PlaybackController @Inject constructor(
    @ApplicationContext context: Context,
    private val settingsRepository: SettingsRepository,
    private val libraryRepository: LibraryRepository,
) : PlaybackController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val controllerReady = CompletableDeferred<MediaController>()
    private val mutableState = MutableStateFlow(PlaybackState())
    override val state = mutableState.asStateFlow()
    private var queue: List<Song> = emptyList()
    private val failedSongIds = mutableSetOf<String>()

    init {
        val token = SessionToken(context, ComponentName(context, LocalMusicPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { controller ->
                    controller.addListener(playerListener)
                    controllerReady.complete(controller)
                    updateState(controller)
                    restoreSnapshot(controller)
                }.onFailure { error ->
                    mutableState.value = mutableState.value.copy(errorMessage = error.message ?: "Player unavailable")
                }
            },
            ContextCompat.getMainExecutor(context),
        )
        scope.launch {
            while (true) {
                delay(POSITION_UPDATE_MS)
                if (controllerReady.isCompleted) updateState(controllerReady.await())
            }
        }
    }

    override fun play(queue: List<Song>, startIndex: Int) {
        val selection = PlayableQueue.resolve(queue, startIndex) ?: return
        scope.launch {
            val controller = controllerReady.await()
            this@Media3PlaybackController.queue = selection.songs
            failedSongIds.clear()
            controller.setMediaItems(selection.songs.map { it.toMediaItem() }, selection.startIndex, 0)
            controller.prepare()
            controller.play()
            updateState(controller)
        }
    }

    override fun playPause() = withController { controller ->
        if (controller.isPlaying) controller.pause() else controller.play()
    }

    override fun next() = withController { it.seekToNextMediaItem() }
    override fun previous() = withController { it.seekToPreviousMediaItem() }
    override fun seekTo(positionMs: Long) = withController { it.seekTo(positionMs.coerceAtLeast(0)) }
    override fun playNext(song: Song) = withController { controller ->
        if (queue.isEmpty()) {
            queue = listOf(song)
            controller.setMediaItem(song.toMediaItem())
            controller.prepare()
            controller.play()
        } else {
            val insertionIndex = (controller.currentMediaItemIndex + 1).coerceIn(0, queue.size)
            queue = QueueEditor.insert(queue, insertionIndex, song)
            controller.addMediaItem(insertionIndex, song.toMediaItem())
        }
    }

    override fun addToQueue(song: Song) = withController { controller ->
        if (queue.isEmpty()) {
            queue = listOf(song)
            controller.setMediaItem(song.toMediaItem())
            controller.prepare()
        } else {
            queue = QueueEditor.insert(queue, queue.size, song)
            controller.addMediaItem(song.toMediaItem())
        }
    }

    override fun moveQueueItem(fromIndex: Int, toIndex: Int) = withController { controller ->
        val updated = QueueEditor.move(queue, fromIndex, toIndex)
        if (updated !== queue) {
            queue = updated
            controller.moveMediaItem(fromIndex, toIndex)
        }
    }

    override fun removeQueueItem(index: Int) = withController { controller ->
        val updated = QueueEditor.remove(queue, index)
        if (updated !== queue) {
            queue = updated
            controller.removeMediaItem(index)
        }
    }

    override fun clearQueue() = withController { controller ->
        queue = emptyList()
        controller.clearMediaItems()
    }
    override fun setShuffle(enabled: Boolean) = withController { it.shuffleModeEnabled = enabled }
    override fun setRepeatMode(mode: RepeatMode) = withController {
        it.repeatMode = when (mode) {
            RepeatMode.Off -> Player.REPEAT_MODE_OFF
            RepeatMode.All -> Player.REPEAT_MODE_ALL
            RepeatMode.One -> Player.REPEAT_MODE_ONE
        }
    }

    private fun withController(block: (MediaController) -> Unit) {
        scope.launch {
            val controller = controllerReady.await()
            block(controller)
            updateState(controller)
        }
    }

    private fun restoreSnapshot(controller: MediaController) {
        scope.launch {
            val snapshot = settingsRepository.playbackSnapshot.first() ?: return@launch
            val songsById = libraryRepository.library.first { it.songs.isNotEmpty() }.songs.associateBy { it.id }
            val restoredQueue = snapshot.queueIds.mapNotNull(songsById::get)
            if (restoredQueue.isEmpty()) return@launch
            val restoredCurrentId = snapshot.queueIds.getOrNull(snapshot.currentIndex)
            val restoredIndex = restoredQueue.indexOfFirst { it.id == restoredCurrentId }
                .takeIf { it >= 0 }
                ?: snapshot.currentIndex.coerceIn(restoredQueue.indices)
            queue = restoredQueue
            controller.setMediaItems(
                restoredQueue.map { it.toMediaItem() },
                restoredIndex,
                snapshot.positionMs,
            )
            controller.shuffleModeEnabled = snapshot.shuffleEnabled
            controller.repeatMode = snapshot.repeatMode.toPlayerRepeatMode()
            controller.prepare()
            controller.pause()
            updateState(controller)
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            updateState(player)
            saveSnapshot(player)
        }

        override fun onPlayerError(error: PlaybackException) {
            mutableState.value = mutableState.value.copy(errorMessage = "Unable to play this track")
            withController { controller ->
                controller.currentMediaItem?.mediaId?.let(failedSongIds::add)
                val nextIndex = RecoverySelector.nextPlayableIndex(
                    queue = queue,
                    currentIndex = controller.currentMediaItemIndex,
                    failedMediaIds = failedSongIds,
                )
                if (nextIndex != null) {
                    controller.seekTo(nextIndex, 0)
                    controller.prepare()
                    controller.play()
                } else {
                    controller.pause()
                }
            }
        }
    }

    private fun updateState(player: Player) {
        mutableState.value = PlaybackState(
            queue = queue,
            currentIndex = player.currentMediaItemIndex.takeIf { it >= 0 } ?: -1,
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0),
            durationMs = player.duration.takeIf { it > 0 } ?: 0,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode.toDomainRepeatMode(),
            errorMessage = mutableState.value.errorMessage,
        )
    }

    private fun saveSnapshot(player: Player) {
        val snapshot = PlaybackSnapshot(
            queueIds = queue.map { it.id },
            currentIndex = player.currentMediaItemIndex,
            positionMs = player.currentPosition.coerceAtLeast(0),
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode.toDomainRepeatMode(),
        )
        scope.launch(Dispatchers.IO) {
            settingsRepository.savePlaybackSnapshot(snapshot)
        }
    }

    private fun Song.toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(id.value)
        .setUri(contentUri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artistName)
                .setAlbumTitle(albumName)
                .setArtworkUri(artworkUri?.let(android.net.Uri::parse))
                .build(),
        )
        .build()

    private fun Int.toDomainRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.All
        Player.REPEAT_MODE_ONE -> RepeatMode.One
        else -> RepeatMode.Off
    }

    private fun RepeatMode.toPlayerRepeatMode(): Int = when (this) {
        RepeatMode.Off -> Player.REPEAT_MODE_OFF
        RepeatMode.All -> Player.REPEAT_MODE_ALL
        RepeatMode.One -> Player.REPEAT_MODE_ONE
    }

    companion object { private const val POSITION_UPDATE_MS = 500L }
}

internal data class PlayableQueueSelection(val songs: List<Song>, val startIndex: Int)

internal object PlayableQueue {
    fun resolve(queue: List<Song>, startIndex: Int): PlayableQueueSelection? {
        val selectedSong = queue.getOrNull(startIndex) ?: return null
        if (selectedSong.availability != MediaAvailability.Available) return null
        val playableSongs = queue.filter { it.availability == MediaAvailability.Available }
        val playableStartIndex = playableSongs.indexOfFirst { it.id == selectedSong.id }
        if (playableSongs.isEmpty() || playableStartIndex < 0) return null
        return PlayableQueueSelection(playableSongs, playableStartIndex)
    }
}

internal object QueueEditor {
    fun insert(queue: List<Song>, index: Int, song: Song): List<Song> =
        queue.toMutableList().apply { add(index.coerceIn(0, size), song) }

    fun move(queue: List<Song>, fromIndex: Int, toIndex: Int): List<Song> {
        if (fromIndex !in queue.indices || toIndex !in queue.indices || fromIndex == toIndex) return queue
        return queue.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
    }

    fun remove(queue: List<Song>, index: Int): List<Song> {
        if (index !in queue.indices) return queue
        return queue.toMutableList().apply { removeAt(index) }
    }
}

internal object RecoverySelector {
    fun nextPlayableIndex(
        queue: List<Song>,
        currentIndex: Int,
        failedMediaIds: Set<String>,
    ): Int? {
        if (queue.isEmpty()) return null
        return (1..queue.size)
            .map { offset -> (currentIndex + offset).floorMod(queue.size) }
            .firstOrNull { index -> queue[index].id.value !in failedMediaIds }
    }

    private fun Int.floorMod(divisor: Int): Int = ((this % divisor) + divisor) % divisor
}

