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
import dev.dariel.localmusic.core.model.Playlist
import dev.dariel.localmusic.core.model.Song

@Composable
fun LibraryRoute(
    section: AppSection,
    onSelectSection: (AppSection) -> Unit,
    onSearch: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit = {},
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
        onOpenAlbum = onOpenAlbum, onOpenArtist = onOpenArtist, onOpenPlaylist = onOpenPlaylist,
        onCreatePlaylist = viewModel::createPlaylist, onRenamePlaylist = viewModel::renamePlaylist,
        onDeletePlaylist = viewModel::deletePlaylist, modifier = modifier,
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
    onPlaySong: (List<Song>, Song) -> Unit,
    onToggleFavorite: (Song) -> Unit = {},
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit = {},
    onCreatePlaylist: (String) -> Unit = {},
    onRenamePlaylist: (String, String) -> Unit = { _, _ -> },
    onDeletePlaylist: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var filterName by rememberSaveable { mutableStateOf(SongFilter.All.name) }
    val filter = SongFilter.valueOf(filterName)
    val songs = if (filter == SongFilter.Favorites) state.snapshot.songs.filter { it.id in state.favoriteIds } else state.snapshot.songs
    var showCreatePlaylist by rememberSaveable { mutableStateOf(false) }
    var playlistForMenu by remember { mutableStateOf<Playlist?>(null) }
    var playlistToRename by remember { mutableStateOf<Playlist?>(null) }
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }

    Box(modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                LocalMusicTopBar(section.label, onSearch = onSearch)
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
                section != AppSection.Playlists && state.snapshot.songs.isEmpty() -> MessageState(
                    "No local music found", "Add audio to this device, then scan again.", "Scan again", onRefresh,
                )
                section == AppSection.Songs -> LazyColumn {
                    items(songs, key = { it.id.value }) { song ->
                        SongRow(
                            song = song,
                            onClick = { onPlaySong(songs, song) },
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
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(state.snapshot.playlists, key = { it.id }) { playlist ->
                        Box {
                            PlaylistRow(
                                playlist = playlist,
                                onClick = { onOpenPlaylist(playlist.id) },
                                onMore = { playlistForMenu = playlist },
                            )
                            DropdownMenu(
                                expanded = playlistForMenu?.id == playlist.id,
                                onDismissRequest = { playlistForMenu = null },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Rename") },
                                    onClick = { playlistForMenu = null; playlistToRename = playlist },
                                    leadingIcon = { Icon(Icons.Default.Edit, null) },
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete") },
                                    onClick = { playlistForMenu = null; playlistToDelete = playlist },
                                    leadingIcon = { Icon(Icons.Default.Delete, null) },
                                )
                            }
                        }
                    }
                    if (state.snapshot.playlists.isEmpty()) item {
                        MessageState("No playlists yet", "Create a playlist for your local music.", "Create playlist") { showCreatePlaylist = true }
                    }
                }
                }
            }
            if (section == AppSection.Playlists && state.permissionState == AudioPermissionState.Granted) {
                FloatingActionButton(
                    onClick = { showCreatePlaylist = true },
                    containerColor = BrandOrange,
                    contentColor = Color.White,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                ) { Icon(Icons.Default.Add, "Create playlist") }
            }
    }

    if (showCreatePlaylist) PlaylistNameDialog(
        title = "New playlist",
        initialName = "",
        confirmLabel = "Create",
        onDismiss = { showCreatePlaylist = false },
        onConfirm = { name -> onCreatePlaylist(name); showCreatePlaylist = false },
    )
    playlistToRename?.let { playlist ->
        PlaylistNameDialog(
            title = "Rename playlist",
            initialName = playlist.name,
            confirmLabel = "Save",
            onDismiss = { playlistToRename = null },
            onConfirm = { name -> onRenamePlaylist(playlist.id, name); playlistToRename = null },
        )
    }
    playlistToDelete?.let { playlist ->
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            title = { Text("Delete playlist?") },
            text = { Text("${playlist.name} will be removed. Music files stay on your device.") },
            confirmButton = {
                TextButton(onClick = { onDeletePlaylist(playlist.id); playlistToDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { playlistToDelete = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun PlaylistNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Playlist name") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim()) }, enabled = name.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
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
