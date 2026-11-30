package dev.dariel.localmusic.feature.library

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.dariel.localmusic.core.designsystem.*
import dev.dariel.localmusic.core.model.AudioPermissionState
import dev.dariel.localmusic.core.model.Song
import kotlinx.coroutines.launch

@Composable
fun LibraryRoute(
    section: AppSection,
    onSelectSection: (AppSection) -> Unit,
    onSearch: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.updatePermission(activity?.shouldShowRequestPermissionRationale(viewModel.requiredPermission) == true)
    }
    LibraryScreen(
        state = state, section = section, onSelectSection = onSelectSection,
        onRequestPermission = { launcher.launch(viewModel.requiredPermission) }, onRefresh = viewModel::refresh,
        onSearch = onSearch, onPlaySong = viewModel::play, onToggleFavorite = viewModel::toggleFavorite,
        onOpenAlbum = onOpenAlbum, onOpenArtist = onOpenArtist, modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    section: AppSection = AppSection.Songs,
    onSelectSection: (AppSection) -> Unit = {},
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: () -> Unit,
    onPlaySong: (Song) -> Unit,
    onToggleFavorite: (Song) -> Unit = {},
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var filterName by rememberSaveable { mutableStateOf(SongFilter.All.name) }
    val filter = SongFilter.valueOf(filterName)
    val songs = if (filter == SongFilter.Favorites) state.snapshot.songs.filter { it.id in state.favoriteIds } else state.snapshot.songs

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Local Music", Modifier.padding(20.dp), style = MaterialTheme.typography.titleLarge, color = BrandOrangeAccessible)
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text("Scan music") }, selected = false, icon = { Icon(Icons.Default.Refresh, null) },
                    onClick = { onRefresh(); scope.launch { drawerState.close() } },
                )
                NavigationDrawerItem(
                    label = { Text("Permission help") }, selected = false, icon = { Icon(Icons.Default.Lock, null) },
                    onClick = { onRequestPermission(); scope.launch { drawerState.close() } },
                )
                NavigationDrawerItem(
                    label = { Text("About") }, selected = section == AppSection.Settings, icon = { Icon(Icons.Default.Info, null) },
                    onClick = { onSelectSection(AppSection.Settings); scope.launch { drawerState.close() } },
                )
            }
        },
    ) {
        Column(modifier.fillMaxSize()) {
            LocalMusicTopBar(section.label, onMenu = { scope.launch { drawerState.open() } }, onSearch = onSearch)
            if (section == AppSection.Songs) {
                ContextTabRow(filter.ordinal, SongFilter.entries.map { it.label }) { filterName = SongFilter.entries[it].name }
            }
            if (section == AppSection.Settings) {
                SettingsContent(state, onRefresh, onRequestPermission)
            } else when {
                state.permissionState != AudioPermissionState.Granted -> PermissionState(
                    state.permissionState == AudioPermissionState.NeedsRationale, onRequestPermission,
                )
                state.snapshot.isScanning -> CenterState { CircularProgressIndicator(color = BrandOrangeAccessible) }
                state.snapshot.errorMessage != null -> MessageState(
                    "Couldn’t scan your music", state.snapshot.errorMessage.orEmpty(), "Try again", onRefresh,
                )
                section == AppSection.Songs && songs.isEmpty() && filter == SongFilter.Favorites -> MessageState(
                    "No favorites yet", "Tap the heart on a track to keep it here.", "Show all songs", { filterName = SongFilter.All.name },
                )
                state.snapshot.songs.isEmpty() -> MessageState(
                    "No local music found", "Add audio to this device, then scan again.", "Scan again", onRefresh,
                )
                section == AppSection.Songs -> LazyColumn {
                    items(songs, key = { it.id.value }) { song ->
                        SongRow(
                            song = song,
                            onClick = { onPlaySong(song) },
                            isFavorite = song.id in state.favoriteIds,
                            onFavorite = { onToggleFavorite(song) },
                        )
                    }
                }
                section == AppSection.Albums -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(144.dp), contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    items(state.snapshot.albums, key = { "${it.key.volumeName}:${it.key.mediaStoreAlbumId}" }) { album ->
                        AlbumGridTile(album, { onOpenAlbum("${album.key.volumeName}:${album.key.mediaStoreAlbumId}") })
                    }
                }
                section == AppSection.Artists -> LazyColumn {
                    items(state.snapshot.artists, key = { it.key }) { ArtistRow(it) { onOpenArtist(it.key) } }
                }
                else -> LazyColumn {
                    items(state.snapshot.playlists, key = { it.id }) { PlaylistRow(it) {} }
                    if (state.snapshot.playlists.isEmpty()) item {
                        MessageState("No playlists yet", "Create and organize playlists in a later library step.", "Scan music", onRefresh)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(state: LibraryUiState, onRefresh: () -> Unit, onPermission: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Your offline library", style = MaterialTheme.typography.titleLarge) }
        item { Text("${state.snapshot.songs.size} songs · ${state.snapshot.albums.size} albums · ${state.snapshot.artists.size} artists", color = MutedInk) }
        item { Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = BrandOrangeAccessible, contentColor = Color.White)) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Scan music") } }
        item { HorizontalDivider() }
        item { Text("Music access", style = MaterialTheme.typography.titleMedium) }
        item { Text(if (state.permissionState == AudioPermissionState.Granted) "Allowed" else "Permission needed", color = MutedInk) }
        if (state.permissionState != AudioPermissionState.Granted) item { OutlinedButton(onClick = onPermission) { Text("Open permission request") } }
        item { HorizontalDivider() }
        item { Text("About Local Music", style = MaterialTheme.typography.titleMedium) }
        item { Text("Private, offline playback for audio stored on this device. No account and no upload.", color = MutedInk) }
        item { Text("Open-source licenses", color = BrandOrangeAccessible) }
    }
}

@Composable
private fun PermissionState(showRationale: Boolean, onRequestPermission: () -> Unit) = MessageState(
    "Allow music access",
    if (showRationale) "Local Music needs access to show and play audio stored on this device. Nothing is uploaded."
    else "Grant audio access to build your private, offline library.",
    "Allow access", onRequestPermission,
)

@Composable
private fun MessageState(title: String, message: String, actionLabel: String, onAction: () -> Unit) {
    CenterState {
        Icon(Icons.Default.LibraryMusic, null, tint = BrandOrangeAccessible, modifier = Modifier.size(44.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(message, color = MutedInk, textAlign = TextAlign.Center)
        Button(onClick = onAction, colors = ButtonDefaults.buttonColors(containerColor = BrandOrangeAccessible, contentColor = Color.White)) { Text(actionLabel) }
    }
}

@Composable
private fun CenterState(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}
