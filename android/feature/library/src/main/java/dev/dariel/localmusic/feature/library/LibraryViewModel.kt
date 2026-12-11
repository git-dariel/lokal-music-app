package dev.dariel.localmusic.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.dariel.localmusic.core.database.FavoriteDao
import dev.dariel.localmusic.core.database.FavoriteEntity
import dev.dariel.localmusic.core.media.AudioPermissionManager
import dev.dariel.localmusic.core.media.LibraryRepository
import dev.dariel.localmusic.core.media.PlaylistRepository
import dev.dariel.localmusic.core.model.AudioPermissionState
import dev.dariel.localmusic.core.model.LibrarySnapshot
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import dev.dariel.localmusic.core.player.PlaybackController
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val permissionState: AudioPermissionState = AudioPermissionState.Denied,
    val snapshot: LibrarySnapshot = LibrarySnapshot.Empty,
    val favoriteIds: Set<SongId> = emptySet(),
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val permissionManager: AudioPermissionManager,
    private val libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController,
    private val favoriteDao: FavoriteDao,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    val requiredPermission: String get() = permissionManager.requiredPermission

    val state: StateFlow<LibraryUiState> = combine(
        permissionManager.state,
        libraryRepository.library,
        favoriteDao.observeFavorites(),
    ) { permission, library, favorites ->
        LibraryUiState(permission, library, favorites.mapTo(mutableSetOf()) { SongId(it.volumeName, it.mediaStoreId) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    init {
        permissionManager.refresh()
        viewModelScope.launch {
            permissionManager.state.collect { permission ->
                if (permission == AudioPermissionState.Granted) refresh()
            }
        }
    }

    fun updatePermission(shouldShowRationale: Boolean) = permissionManager.refresh(shouldShowRationale)

    fun refresh() {
        viewModelScope.launch { runCatching { libraryRepository.refresh() } }
    }

    fun play(queue: List<Song>, song: Song) = playbackController.play(queue, queue.indexOf(song))

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            if (song.id in state.value.favoriteIds) favoriteDao.remove(song.id.volumeName, song.id.mediaStoreId)
            else favoriteDao.add(FavoriteEntity(song.id.volumeName, song.id.mediaStoreId, song.contentUri, System.currentTimeMillis()))
        }
    }

    fun createPlaylist(name: String) = viewModelScope.launch {
        runCatching { playlistRepository.create(name) }
    }

    fun renamePlaylist(playlistId: String, name: String) = viewModelScope.launch {
        runCatching { playlistRepository.rename(playlistId, name) }
    }

    fun deletePlaylist(playlistId: String) = viewModelScope.launch {
        playlistRepository.delete(playlistId)
    }
}

