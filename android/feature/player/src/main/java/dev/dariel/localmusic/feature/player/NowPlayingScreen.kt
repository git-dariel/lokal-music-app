package dev.dariel.localmusic.feature.player

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.dariel.localmusic.core.database.FavoriteDao
import dev.dariel.localmusic.core.database.FavoriteEntity
import dev.dariel.localmusic.core.designsystem.*
import dev.dariel.localmusic.core.model.PlaybackState
import dev.dariel.localmusic.core.model.LibrarySnapshot
import dev.dariel.localmusic.core.model.Playlist
import dev.dariel.localmusic.core.model.RepeatMode
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.player.PlaybackController
import dev.dariel.localmusic.core.media.LibraryRepository
import dev.dariel.localmusic.core.media.PlaylistRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    val controller: PlaybackController,
    private val favoriteDao: FavoriteDao,
    libraryRepository: LibraryRepository,
    private val playlistRepository: PlaylistRepository,
) : ViewModel() {
    val favorites = favoriteDao.observeFavorites().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val library = libraryRepository.library.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibrarySnapshot.Empty)

    fun toggleFavorite(song: Song) = viewModelScope.launch {
        val exists = favorites.value.any { it.volumeName == song.id.volumeName && it.mediaStoreId == song.id.mediaStoreId }
        if (exists) favoriteDao.remove(song.id.volumeName, song.id.mediaStoreId)
        else favoriteDao.add(FavoriteEntity(song.id.volumeName, song.id.mediaStoreId, song.contentUri, System.currentTimeMillis()))
    }

    fun addToPlaylists(playlistIds: Set<String>, song: Song, onResult: (Result<Int>) -> Unit) = viewModelScope.launch {
        onResult(runCatching { playlistIds.sumOf { playlistRepository.addSongs(it, listOf(song)) } })
    }

    fun createPlaylistAndAdd(name: String, song: Song, onResult: (Result<Int>) -> Unit) = viewModelScope.launch {
        onResult(runCatching {
            val playlistId = playlistRepository.create(name)
            playlistRepository.addSongs(playlistId, listOf(song))
        })
    }
}

@Composable
fun NowPlayingRoute(onBack: () -> Unit, viewModel: NowPlayingViewModel = hiltViewModel()) {
    val state by viewModel.controller.state.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    val song = state.currentSong
    NowPlayingScreen(
        state = state,
        onBack = onBack,
        controller = viewModel.controller,
        isFavorite = song != null && favorites.any { it.volumeName == song.id.volumeName && it.mediaStoreId == song.id.mediaStoreId },
        onToggleFavorite = { song?.let(viewModel::toggleFavorite) },
        playlists = library.playlists,
        onAddToPlaylists = { playlistIds, onResult ->
            song?.let { viewModel.addToPlaylists(playlistIds, it, onResult) }
                ?: onResult(Result.failure(IllegalStateException("No song is playing")))
        },
        onCreatePlaylistAndAdd = { name, onResult ->
            song?.let { viewModel.createPlaylistAndAdd(name, it, onResult) }
                ?: onResult(Result.failure(IllegalStateException("No song is playing")))
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    state: PlaybackState,
    onBack: () -> Unit,
    controller: PlaybackController,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    playlists: List<Playlist> = emptyList(),
    onAddToPlaylists: (Set<String>, (Result<Int>) -> Unit) -> Unit = { _, _ -> },
    onCreatePlaylistAndAdd: (String, (Result<Int>) -> Unit) -> Unit = { _, _ -> },
) {
    val song = state.currentSong
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(AudioManager::class.java) }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volume by remember { mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume) }
    var showQueue by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var dragDistance by remember { mutableFloatStateOf(0f) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(
        Modifier.fillMaxSize().background(Color(0xFF111113)).pointerInput(Unit) {
            detectVerticalDragGestures(
                onDragStart = { dragDistance = 0f },
                onVerticalDrag = { _, amount -> dragDistance = (dragDistance + amount).coerceAtLeast(0f) },
                onDragEnd = { if (dragDistance > 120f) onBack() },
            )
        },
    ) {
        if (song?.artworkUri != null) {
            MediaArtwork(
                song.artworkUri,
                "",
                Modifier.matchParentSize().graphicsLayer(scaleX = 1.25f, scaleY = 1.25f).blur(46.dp).alpha(.62f),
                RoundedCornerShape(0.dp),
                containerColor = Color.Transparent,
                errorContent = { Box(Modifier.fillMaxSize().background(Color(0xFF111113))) },
            )
        } else {
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0xFF34343B), Color(0xFF111113), Color.Black))))
        }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Black.copy(.12f), Color.Black.copy(.32f), Color.Black.copy(.82f)))))

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.padding(top = 8.dp).width(42.dp).height(5.dp).clip(CircleShape).background(Color.White.copy(.75f)))
            Text("Playing from Local Music", color = Color.White.copy(.88f), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 14.dp))
            Spacer(Modifier.height(18.dp))
            VinylOrArtwork(song, state.isPlaying, Modifier.fillMaxWidth().weight(1f).aspectRatio(1f))
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(song?.title ?: "Nothing playing", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song?.artistName.orEmpty(), color = Color.White.copy(.68f), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onToggleFavorite, enabled = song != null) {
                    Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, if (isFavorite) "Remove favorite" else "Favorite", tint = Color.White)
                }
                Box {
                    IconButton(onClick = { showMenu = true }) { Icon(Icons.Default.MoreHoriz, "Playback options", tint = Color.White) }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (state.shuffleEnabled) "Turn shuffle off" else "Shuffle") },
                            onClick = { controller.setShuffle(!state.shuffleEnabled); showMenu = false },
                            leadingIcon = { Icon(Icons.Default.Shuffle, null) },
                        )
                        DropdownMenuItem(
                            text = { Text("Repeat: ${state.repeatMode.name}") },
                            onClick = {
                                controller.setRepeatMode(when (state.repeatMode) {
                                    RepeatMode.Off -> RepeatMode.All
                                    RepeatMode.All -> RepeatMode.One
                                    RepeatMode.One -> RepeatMode.Off
                                }); showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Default.Repeat, null) },
                        )
                        DropdownMenuItem(
                            text = { Text("Add to playlist") },
                            enabled = song != null,
                            onClick = { showMenu = false; showPlaylistPicker = true },
                            leadingIcon = { Icon(Icons.Default.PlaylistAdd, null) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            MinimalSeekBar(state.positionMs, state.durationMs, controller::seekTo)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(state.positionMs), color = Color.White.copy(.78f), style = MaterialTheme.typography.labelMedium)
                Text("-${formatTime((state.durationMs - state.positionMs).coerceAtLeast(0))}", color = Color.White.copy(.78f), style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(18.dp))
            PlaybackTransport(
                isPlaying = state.isPlaying, enabled = song != null, onPrevious = controller::previous,
                onPlayPause = controller::playPause, onNext = controller::next,
                contentColor = Color.White,
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeDown, "Lower volume", tint = Color.White.copy(.8f))
                MinimalVolumeSlider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVolume).toInt(), 0)
                    },
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                )
                Icon(Icons.Default.VolumeUp, "Raise volume", tint = Color.White.copy(.8f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                PlayerUtility(Icons.Default.Speaker, "Audio output") {
                    context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                PlayerUtility(Icons.Default.QueueMusic, "Queue") { showQueue = true }
            }
            Text("This device", color = Color.White.copy(.55f), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp, bottom = 8.dp))
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }

    if (showQueue) ModalBottomSheet(onDismissRequest = { showQueue = false }, containerColor = Color(0xFF1C1C1F)) {
        Text("Up next", color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
            itemsIndexed(state.queue, key = { _, item -> item.id.value }) { index, item ->
                ListItem(
                    headlineContent = { Text(item.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(item.artistName, color = Color.White.copy(.58f)) },
                    leadingContent = { MediaArtwork(item.artworkUri, "", Modifier.size(46.dp)) },
                    trailingContent = { if (index == state.currentIndex) Icon(Icons.Default.GraphicEq, "Playing", tint = Color.White) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                )
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }

    if (showPlaylistPicker && song != null) {
        PlaylistSelectionSheet(
            playlists = playlists,
            song = song,
            onDismiss = { showPlaylistPicker = false },
            onAdd = { playlistIds ->
                onAddToPlaylists(playlistIds) { result ->
                    result.onSuccess { count ->
                        showPlaylistPicker = false
                        scope.launch { snackbarHostState.showSnackbar("Added to $count ${if (count == 1) "playlist" else "playlists"}") }
                    }.onFailure {
                        scope.launch { snackbarHostState.showSnackbar("Couldn’t add to playlists. Try again.") }
                    }
                }
            },
            onCreatePlaylist = { name ->
                onCreatePlaylistAndAdd(name) { result ->
                    result.onSuccess {
                        showPlaylistPicker = false
                        scope.launch { snackbarHostState.showSnackbar("Playlist created and song added") }
                    }.onFailure {
                        scope.launch { snackbarHostState.showSnackbar("Couldn’t create playlist. Try again.") }
                    }
                }
            },
        )
    }
}

@Composable
private fun VinylOrArtwork(song: Song?, isPlaying: Boolean, modifier: Modifier = Modifier) {
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            rotation.animateTo(rotation.value + 360f, tween(12_000, easing = LinearEasing))
        }
    }
    MediaArtwork(
        uri = song?.artworkUri,
        contentDescription = song?.let { "Artwork for ${it.title}" } ?: "No track artwork",
        modifier = modifier.clip(RoundedCornerShape(18.dp)),
        containerColor = Color.Transparent,
        errorContent = { VinylDisc(rotation.value) },
    )
}

@Composable
private fun VinylDisc(rotation: Float) {
    Canvas(Modifier.fillMaxSize(.82f).graphicsLayer(rotationZ = rotation)) {
        drawCircle(Color(0xFF09090A))
        repeat(7) { ring ->
            drawCircle(
                Color.White.copy(alpha = .055f),
                radius = size.minDimension * (.18f + ring * .045f),
                style = Stroke(2f),
            )
        }
        drawCircle(BrandOrange.copy(alpha = .85f), radius = size.minDimension * .16f)
        drawCircle(Color(0xFF101012), radius = size.minDimension * .035f)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MinimalVolumeSlider(value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    val sliderState = remember { SliderState(value = value.coerceIn(0f, 1f)) }
    LaunchedEffect(value) { sliderState.value = value.coerceIn(0f, 1f) }
    Slider(
        state = sliderState,
        onValueChange = onValueChange,
        modifier = modifier.height(36.dp),
        thumb = { Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White)) },
        track = { state ->
            SliderDefaults.Track(
                sliderState = state,
                modifier = Modifier.height(4.dp),
                colors = SliderDefaults.colors(activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(.28f)),
                thumbTrackGapSize = 0.dp,
                drawStopIndicator = null,
            )
        },
    )
}

@Composable
private fun PlayerUtility(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) { Icon(icon, label, tint = Color.White.copy(.82f)) }
        Text(label, color = Color.White.copy(.58f), style = MaterialTheme.typography.labelMedium)
    }
}

private fun formatTime(valueMs: Long): String {
    val seconds = valueMs.coerceAtLeast(0) / 1_000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
