package dev.dariel.localmusic.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.dariel.localmusic.core.datastore.SettingsRepository
import dev.dariel.localmusic.core.designsystem.*
import dev.dariel.localmusic.core.media.LibraryRepository
import dev.dariel.localmusic.core.media.search
import dev.dariel.localmusic.core.model.LibrarySnapshot
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.player.PlaybackController
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LibraryDetailViewModel @Inject constructor(
    repository: LibraryRepository,
    private val playbackController: PlaybackController,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val library = repository.library.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibrarySnapshot.Empty)
    val searchHistory = settingsRepository.searchHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun play(queue: List<Song>, song: Song) = playbackController.play(queue, queue.indexOf(song).coerceAtLeast(0))
    fun rememberSearch(value: String) = viewModelScope.launch { settingsRepository.addSearchHistory(value) }
    fun removeSearch(value: String) = viewModelScope.launch { settingsRepository.removeSearchHistory(value) }
    fun clearSearches() = viewModelScope.launch { settingsRepository.clearSearchHistory() }
}

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenAlbum: (String) -> Unit = {},
    onOpenArtist: (String) -> Unit = {},
    viewModel: LibraryDetailViewModel = hiltViewModel(),
) {
    val library by viewModel.library.collectAsStateWithLifecycle()
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val results = remember(library, query) {
        val matches = library.search(query)
        buildList {
            matches.songs.forEach { song -> add(LocalSearchResult(song.title, "${song.artistName} - Song", song.artworkUri, song = song)) }
            matches.albums.forEach { album -> add(LocalSearchResult(album.title, "${album.artistName} - Album", album.artworkUri, albumKey = "${album.key.volumeName}:${album.key.mediaStoreAlbumId}")) }
            matches.artists.forEach { artist -> add(LocalSearchResult(artist.displayName, "Artist - ${artist.songs.size} songs", artist.albums.firstOrNull()?.artworkUri, artistKey = artist.key)) }
            matches.playlists.forEach { playlist -> add(LocalSearchResult(playlist.name, "Playlist - ${playlist.songs.size} songs", playlist.songs.firstOrNull()?.artworkUri, playlistSongs = playlist.songs)) }
        }
    }
    Column(Modifier.fillMaxSize().background(Color.Black).statusBarsPadding().padding(horizontal = 16.dp)) {
        TextField(
            value = query, onValueChange = { query = it }, singleLine = true, shape = RoundedCornerShape(32.dp),
            placeholder = { Text("Artists, Songs, Albums and More", color = Color(0xFF929298)) },
            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = Color(0xFF929298)) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Clear, "Clear search", tint = Color.White) } },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF202023), unfocusedContainerColor = Color(0xFF202023),
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 16.dp),
        )
        if (query.isBlank()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recent searches", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = viewModel::clearSearches, enabled = history.isNotEmpty()) { Text("Clear", color = Color.White) }
            }
            LazyColumn {
                items(history, key = { it }) { value ->
                    val song = library.songs.firstOrNull { it.title == value }
                    SearchResultRow(value, song?.let { "${it.artistName} - Song" } ?: "Recent search", song?.artworkUri, { query = value }) { viewModel.removeSearch(value) }
                }
            }
        } else if (results.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No local results for \"$query\"", color = Color(0xFF929298)) }
        } else LazyColumn {
            items(results, key = { "${it.title}:${it.subtitle}:${it.albumKey}:${it.artistKey}" }) { result ->
                SearchResultRow(result.title, result.subtitle, result.artworkUri, onClick = {
                    viewModel.rememberSearch(result.title)
                    when {
                        result.song != null -> viewModel.play(library.songs, result.song)
                        result.albumKey != null -> onOpenAlbum(result.albumKey)
                        result.artistKey != null -> onOpenArtist(result.artistKey)
                        result.playlistSongs.isNotEmpty() -> viewModel.play(result.playlistSongs, result.playlistSongs.first())
                    }
                })
            }
        }
    }
}

private data class LocalSearchResult(
    val title: String,
    val subtitle: String,
    val artworkUri: String?,
    val song: Song? = null,
    val albumKey: String? = null,
    val artistKey: String? = null,
    val playlistSongs: List<Song> = emptyList(),
)

@Composable
private fun SearchResultRow(title: String, subtitle: String, artworkUri: String?, onClick: () -> Unit, onRemove: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().height(76.dp).clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        MediaArtwork(artworkUri, "Artwork for $title", Modifier.size(56.dp), RoundedCornerShape(10.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Color(0xFF929298), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        onRemove?.let { IconButton(onClick = it) { Icon(Icons.Default.Close, "Remove $title", tint = Color(0xFF929298)) } }
    }
}

@Composable
fun AlbumDetailScreen(key: String, onBack: () -> Unit, viewModel: LibraryDetailViewModel = hiltViewModel()) {
    val library by viewModel.library.collectAsStateWithLifecycle()
    val album = library.albums.firstOrNull { "${it.key.volumeName}:${it.key.mediaStoreAlbumId}" == key }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BackTopBar(album?.title ?: "Album", onBack)
        LazyColumn {
            item {
                Box(Modifier.fillMaxWidth().height(250.dp)) {
                    MediaArtwork(album?.artworkUri, "Artwork for ${album?.title ?: "album"}", Modifier.matchParentSize(), RoundedCornerShape(0.dp))
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .72f)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(20.dp, 20.dp, 84.dp, 20.dp)) {
                        Text(album?.title ?: "Unknown album", color = Color.White, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(album?.artistName.orEmpty(), color = Color.White.copy(alpha = .84f))
                    }
                    FloatingActionButton(
                        onClick = { album?.songs?.firstOrNull()?.let { viewModel.play(album.songs, it) } },
                        containerColor = BrandOrange, contentColor = Color.White,
                        modifier = Modifier.align(Alignment.BottomEnd).offset(y = 28.dp).padding(end = 18.dp),
                    ) { Icon(Icons.Default.PlayArrow, "Play album") }
                }
                Spacer(Modifier.height(32.dp))
            }
            items(album?.songs.orEmpty(), key = { it.id.value }) { song ->
                SongRow(song, { viewModel.play(album?.songs.orEmpty(), song) }, index = album?.songs?.indexOf(song)?.plus(1))
            }
        }
    }
}

@Composable
fun ArtistDetailScreen(key: String, onBack: () -> Unit, viewModel: LibraryDetailViewModel = hiltViewModel()) {
    val library by viewModel.library.collectAsStateWithLifecycle()
    val artist = library.artists.firstOrNull { it.key == key }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BackTopBar(artist?.displayName ?: "Artist", onBack)
        LazyColumn {
            item {
                Box(Modifier.fillMaxWidth().height(210.dp)) {
                    MediaArtwork(artist?.albums?.firstOrNull()?.artworkUri, "Artwork for ${artist?.displayName ?: "artist"}", Modifier.matchParentSize(), RoundedCornerShape(0.dp))
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .76f)))))
                    Text(artist?.displayName ?: "Unknown artist", Modifier.align(Alignment.BottomStart).padding(20.dp), color = Color.White, style = MaterialTheme.typography.headlineSmall)
                    FloatingActionButton(
                        onClick = { artist?.songs?.firstOrNull()?.let { viewModel.play(artist.songs.shuffled(), it) } },
                        containerColor = BrandOrange, contentColor = Color.White, modifier = Modifier.align(Alignment.BottomEnd).offset(y = 28.dp).padding(end = 18.dp),
                    ) { Icon(Icons.Default.Shuffle, "Shuffle artist") }
                }
                Spacer(Modifier.height(32.dp))
                Text("Songs", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.titleLarge)
            }
            items(artist?.songs.orEmpty(), key = { it.id.value }) { song -> SongRow(song, { viewModel.play(artist?.songs.orEmpty(), song) }) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        expandedHeight = 56.dp,
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White,
        ),
    )
}

