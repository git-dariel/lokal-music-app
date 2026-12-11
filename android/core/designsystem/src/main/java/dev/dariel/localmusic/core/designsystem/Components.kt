package dev.dariel.localmusic.core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import dev.dariel.localmusic.core.model.Album as MusicAlbum
import dev.dariel.localmusic.core.model.Artist
import dev.dariel.localmusic.core.model.Playlist
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId
import java.text.Normalizer
import java.util.Locale

enum class AppSection(val label: String, val icon: ImageVector) {
    Songs("Songs", Icons.Default.LibraryMusic), Albums("Albums", Icons.Default.Album),
    Artists("Artists", Icons.Default.People), Playlists("Playlists", Icons.Default.PlaylistPlay),
    Settings("Settings", Icons.Default.Settings),
}

enum class SongFilter(val label: String) { All("All"), Favorites("Favorites") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalMusicTopBar(title: String, onSearch: (() -> Unit)? = null) {
    TopAppBar(
        expandedHeight = 56.dp,
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        actions = { onSearch?.let { IconButton(onClick = it) { Icon(Icons.Default.Search, "Search local music") } } },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White,
            navigationIconContentColor = Color.White, actionIconContentColor = Color.White,
        ),
    )
}

@Composable
fun OrangeAppBar(title: String, onSearch: () -> Unit) = LocalMusicTopBar(title, onSearch = onSearch)

@Composable
fun ContextTabRow(selectedIndex: Int, labels: List<String>, onSelect: (Int) -> Unit) {
    TabRow(selectedTabIndex = selectedIndex, containerColor = MaterialTheme.colorScheme.surface, contentColor = BrandOrangeAccessible, divider = {}) {
        labels.forEachIndexed { index, label ->
            Tab(
                selected = selectedIndex == index, onClick = { onSelect(index) }, text = { Text(label, maxLines = 1) },
                selectedContentColor = BrandOrangeAccessible, unselectedContentColor = MutedInk,
            )
        }
    }
}

@Composable
fun LibraryTabs(selectedIndex: Int, labels: List<String>, onSelect: (Int) -> Unit) = ContextTabRow(selectedIndex, labels, onSelect)

@Composable
fun LocalMusicBottomBar(selected: AppSection, onSelect: (AppSection) -> Unit) {
    val showLabels = LocalDensity.current.fontScale < 1.5f
    Column(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(38.dp))
                .background(Color(0xF2131316)).border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(38.dp))
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically,
        ) {
            AppSection.entries.forEach { section ->
                val active = section == selected
                val itemColor by animateColorAsState(
                    targetValue = if (active) Color(0xFF3A403D) else Color.Transparent,
                    animationSpec = tween(durationMillis = 180),
                    label = "bottom navigation selection",
                )
                val iconSize by animateDpAsState(
                    targetValue = if (active) 28.dp else 24.dp,
                    animationSpec = tween(durationMillis = 180),
                    label = "bottom navigation icon size",
                )
                Column(
                    Modifier.weight(1f).fillMaxHeight().padding(horizontal = 1.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(34.dp)).background(itemColor)
                        .clickable { onSelect(section) }
                        .semantics { this.selected = active }
                        .padding(vertical = if (showLabels) 6.dp else 0.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        section.icon,
                        section.label,
                        tint = if (active) Color.White else Color(0xFF9A9A9F),
                        modifier = Modifier.size(iconSize),
                    )
                    if (showLabels) Text(
                        section.label,
                        color = if (active) Color.White else Color(0xFF9A9A9F),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun MediaArtwork(
    uri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(4.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    errorContent: (@Composable () -> Unit)? = null,
) {
    var loadFailed by remember(uri) { mutableStateOf(false) }
    Box(
        modifier.clip(shape).background(containerColor).semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        if (uri.isNullOrBlank() || loadFailed) {
            if (errorContent != null) errorContent() else Icon(Icons.Default.Album, null, tint = BrandOrange, modifier = Modifier.size(32.dp))
        } else {
            AsyncImage(
                model = uri,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                onSuccess = { loadFailed = false },
                onError = { loadFailed = true },
            )
        }
    }
}

@Composable
fun ArtworkPlaceholder(modifier: Modifier = Modifier, description: String = "No album artwork") = MediaArtwork(null, description, modifier)

@Composable
fun SongRow(
    song: Song,
    onClick: () -> Unit,
    onMore: (() -> Unit)? = null,
    index: Int? = null,
    isFavorite: Boolean? = null,
    onFavorite: (() -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().height(64.dp).clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        index?.let { Text(it.toString(), Modifier.width(28.dp), color = MutedInk, style = MaterialTheme.typography.bodyMedium) }
        MediaArtwork(song.artworkUri, "Artwork for ${song.title}", Modifier.size(46.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${song.artistName} · ${song.albumName}", style = MaterialTheme.typography.bodyMedium, color = MutedInk,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        if (onFavorite != null) IconButton(onClick = onFavorite) {
            Icon(
                if (isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                if (isFavorite == true) "Remove ${song.title} from favorites" else "Add ${song.title} to favorites",
                tint = if (isFavorite == true) BrandOrangeAccessible else MutedInk,
            )
        } else if (onMore != null) IconButton(onClick = onMore) {
            Icon(Icons.Default.MoreVert, "More options for ${song.title}", tint = MutedInk)
        }
    }
}

@Composable
fun AlbumGridTile(album: MusicAlbum, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clickable(onClick = onClick)) {
        MediaArtwork(album.artworkUri, "Artwork for ${album.title}", Modifier.fillMaxWidth().aspectRatio(1f))
        Text(album.title, Modifier.padding(top = 7.dp), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(album.artistName, color = MutedInk, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ArtistRow(artist: Artist, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(64.dp).clickable(onClick = onClick).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        MediaArtwork(artist.albums.firstOrNull()?.artworkUri, "Artwork for ${artist.displayName}", Modifier.size(46.dp), CircleShape)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(artist.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${artist.songs.size} songs · ${artist.albums.size} albums", color = MutedInk, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(Icons.Default.MoreVert, "Artist options for ${artist.displayName}", tint = MutedInk)
    }
}

@Composable
fun PlaylistRow(playlist: Playlist, onClick: () -> Unit, onMore: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().height(64.dp).clickable(onClick = onClick).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).background(BrandOrange.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.PlaylistPlay, null, tint = BrandOrangeAccessible)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(playlist.name, style = MaterialTheme.typography.titleMedium)
            Text("${playlist.songs.size} songs", color = MutedInk, style = MaterialTheme.typography.bodyMedium)
        }
        if (onMore != null) {
            IconButton(onClick = onMore) {
                Icon(Icons.Default.MoreVert, "Playlist options for ${playlist.name}", tint = MutedInk)
            }
        } else {
            Icon(Icons.Default.MoreVert, "Playlist options for ${playlist.name}", tint = MutedInk)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongSelectionSheet(
    songs: List<Song>,
    existingSongIds: Set<SongId>,
    onDismiss: () -> Unit,
    onAdd: (List<Song>) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(emptySet<SongId>()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visibleSongs = remember(songs, query) {
        if (query.isBlank()) songs else songs.filter { song ->
            listOf(song.title, song.artistName, song.albumName).any { it.matchesPickerQuery(query) }
        }
    }
    val selectedSongs = remember(songs, selectedIds) { songs.filter { it.id in selectedIds } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(.94f),
    ) {
        Column(Modifier.fillMaxSize()) {
            Text("Add songs", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            PickerSearchField(query, { query = it }, "Search songs")
            when {
                songs.isEmpty() -> PickerEmptyState("No local songs available")
                visibleSongs.isEmpty() -> PickerEmptyState("No songs match your search")
                else -> LazyColumn(Modifier.weight(1f)) {
                    items(visibleSongs, key = { it.id.value }) { song ->
                        val alreadyAdded = song.id in existingSongIds
                        val selected = alreadyAdded || song.id in selectedIds
                        ListItem(
                            headlineContent = { Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = {
                                Text(
                                    if (alreadyAdded) "Already added" else "${song.artistName} · ${song.albumName}",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            leadingContent = { MediaArtwork(song.artworkUri, "Artwork for ${song.title}", Modifier.size(48.dp), RoundedCornerShape(10.dp)) },
                            trailingContent = { Checkbox(checked = selected, onCheckedChange = null, enabled = !alreadyAdded) },
                            modifier = Modifier.clickable(enabled = !alreadyAdded) {
                                selectedIds = selectedIds.toggle(song.id)
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }
            PickerConfirmationBar(
                label = if (selectedSongs.isEmpty()) "Add songs" else "Add ${selectedSongs.size} ${if (selectedSongs.size == 1) "song" else "songs"}",
                enabled = selectedSongs.isNotEmpty(),
                onCancel = onDismiss,
                onConfirm = { onAdd(selectedSongs) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistSelectionSheet(
    playlists: List<Playlist>,
    song: Song,
    onDismiss: () -> Unit,
    onAdd: (Set<String>) -> Unit,
    onCreatePlaylist: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(emptySet<String>()) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visiblePlaylists = remember(playlists, query) {
        if (query.isBlank()) playlists else playlists.filter { it.name.matchesPickerQuery(query) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        sheetState = sheetState,
        modifier = Modifier.fillMaxHeight(.94f),
    ) {
        Column(Modifier.fillMaxSize()) {
            Text("Add to playlist", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            PickerSearchField(query, { query = it }, "Search playlists")
            ListItem(
                headlineContent = { Text("New playlist") },
                supportingContent = { Text("Create a playlist and add this song") },
                leadingContent = { Icon(Icons.Default.Add, null, tint = BrandOrangeAccessible) },
                modifier = Modifier.clickable { showCreateDialog = true },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
            HorizontalDivider()
            if (visiblePlaylists.isEmpty()) {
                PickerEmptyState(if (playlists.isEmpty()) "No playlists yet" else "No playlists match your search")
            } else {
                LazyColumn(Modifier.weight(1f)) {
                    items(visiblePlaylists, key = { it.id }) { playlist ->
                        val alreadyAdded = playlist.songs.any { it.id == song.id }
                        val selected = alreadyAdded || playlist.id in selectedIds
                        ListItem(
                            headlineContent = { Text(playlist.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text(if (alreadyAdded) "Already added" else "${playlist.songs.size} songs") },
                            leadingContent = {
                                Box(Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(BrandOrange.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.PlaylistPlay, null, tint = BrandOrangeAccessible)
                                }
                            },
                            trailingContent = { Checkbox(checked = selected, onCheckedChange = null, enabled = !alreadyAdded) },
                            modifier = Modifier.clickable(enabled = !alreadyAdded) {
                                selectedIds = selectedIds.toggle(playlist.id)
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }
            PickerConfirmationBar(
                label = if (selectedIds.isEmpty()) "Add to playlists" else "Add to ${selectedIds.size} ${if (selectedIds.size == 1) "playlist" else "playlists"}",
                enabled = selectedIds.isNotEmpty(),
                onCancel = onDismiss,
                onConfirm = { onAdd(selectedIds) },
            )
        }
    }

    if (showCreateDialog) {
        var name by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New playlist") },
            text = { OutlinedTextField(name, { name = it }, label = { Text("Playlist name") }, singleLine = true) },
            confirmButton = {
                TextButton(
                    onClick = { onCreatePlaylist(name.trim()); showCreateDialog = false },
                    enabled = name.isNotBlank(),
                ) { Text("Create and add") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun PickerSearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        trailingIcon = {
            if (value.isNotEmpty()) IconButton(onClick = { onValueChange("") }) { Icon(Icons.Default.Close, "Clear search") }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
    )
}

@Composable
private fun ColumnScope.PickerEmptyState(message: String) {
    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Text(message, color = MutedInk, modifier = Modifier.padding(24.dp))
    }
}

@Composable
private fun PickerConfirmationBar(
    label: String,
    enabled: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Surface(tonalElevation = 4.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
        ) {
            TextButton(onClick = onCancel) { Text("Cancel") }
            Button(onClick = onConfirm, enabled = enabled) { Text(label) }
        }
    }
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value

private fun String.matchesPickerQuery(query: String): Boolean = query.toPickerSearchKey() in toPickerSearchKey()

private fun String.toPickerSearchKey(): String = Normalizer.normalize(this, Normalizer.Form.NFKD)
    .replace("\\p{M}+".toRegex(), "")
    .lowercase(Locale.ROOT)
    .trim()

@Composable
fun MiniPlayer(song: Song, isPlaying: Boolean, onOpen: () -> Unit, onPlayPause: () -> Unit, onNext: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 3.dp).height(72.dp)
            .clip(RoundedCornerShape(36.dp)).background(Color(0xF2131316))
            .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(36.dp))
            .clickable(onClick = onOpen).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MediaArtwork(song.artworkUri, "Artwork for ${song.title}", Modifier.size(54.dp), RoundedCornerShape(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artistName, color = Color(0xFF9A9A9F), style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onPlayPause) {
            Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Pause" else "Play", tint = Color.White)
        }
        IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, "Next", tint = Color.White) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinimalSeekBar(positionMs: Long, durationMs: Long, onSeek: (Long) -> Unit, modifier: Modifier = Modifier) {
    val safeDuration = durationMs.coerceAtLeast(0)
    val progress = if (safeDuration > 0) (positionMs.toFloat() / safeDuration).coerceIn(0f, 1f) else 0f
    val sliderState = remember { SliderState(value = progress) }
    LaunchedEffect(progress) { sliderState.value = progress }
    Slider(
        state = sliderState,
        onValueChange = { value: Float -> if (safeDuration > 0) onSeek((value * safeDuration).toLong()) },
        enabled = safeDuration > 0,
        modifier = modifier.fillMaxWidth().height(36.dp).semantics { contentDescription = "Playback position" },
        colors = SliderDefaults.colors(
            thumbColor = BrandOrange,
            activeTrackColor = BrandOrange,
            inactiveTrackColor = Hairline,
            disabledThumbColor = MutedInk.copy(alpha = .4f),
            disabledActiveTrackColor = Hairline,
            disabledInactiveTrackColor = Hairline,
        ),
        thumb = { _ ->
            Box(Modifier.size(14.dp).clip(CircleShape).background(BrandOrange))
        },
        track = { sliderState: SliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(4.dp),
                colors = SliderDefaults.colors(activeTrackColor = BrandOrange, inactiveTrackColor = Hairline),
                thumbTrackGapSize = 0.dp,
                drawStopIndicator = null,
            )
        },
    )
}

@Composable
fun PlaybackTransport(
    isPlaying: Boolean,
    enabled: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious, enabled = enabled) { Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(34.dp), tint = contentColor) }
        Spacer(Modifier.width(22.dp))
        Box(Modifier.size(58.dp).clip(CircleShape).background(BrandOrange), contentAlignment = Alignment.Center) {
            IconButton(onClick = onPlayPause, enabled = enabled) {
                Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlaying) "Pause" else "Play", tint = Color.White, modifier = Modifier.size(36.dp))
            }
        }
        Spacer(Modifier.width(22.dp))
        IconButton(onClick = onNext, enabled = enabled) { Icon(Icons.Default.SkipNext, "Next", Modifier.size(34.dp), tint = contentColor) }
    }
}
