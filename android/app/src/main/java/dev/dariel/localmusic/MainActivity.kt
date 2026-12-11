package dev.dariel.localmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.dariel.localmusic.core.datastore.SettingsRepository
import dev.dariel.localmusic.core.datastore.ThemeMode
import dev.dariel.localmusic.core.designsystem.LocalMusicTheme
import dev.dariel.localmusic.core.designsystem.AppSection
import dev.dariel.localmusic.core.designsystem.LocalMusicBottomBar
import dev.dariel.localmusic.core.designsystem.MiniPlayer
import dev.dariel.localmusic.core.player.PlaybackController
import dev.dariel.localmusic.feature.library.AlbumDetailScreen
import dev.dariel.localmusic.feature.library.ArtistDetailScreen
import dev.dariel.localmusic.feature.library.LibraryRoute
import dev.dariel.localmusic.feature.library.PlaylistDetailScreen
import dev.dariel.localmusic.feature.library.SearchScreen
import dev.dariel.localmusic.feature.player.NowPlayingRoute
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            LocalMusicTheme(
                darkTheme = when (themeMode) {
                    ThemeMode.System -> isSystemInDarkTheme()
                    ThemeMode.Light -> false
                    ThemeMode.Dark -> true
                },
            ) {
                LocalMusicApp(viewModel.playbackController)
            }
        }
    }
}

@HiltViewModel
class AppViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    val playbackController: PlaybackController,
) : ViewModel() {
    val themeMode = settingsRepository.themeMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ThemeMode.Dark,
    )
}

@Serializable private data object LibraryRouteDestination
@Serializable private data object SearchRouteDestination
@Serializable private data class AlbumRouteDestination(val key: String)
@Serializable private data class ArtistRouteDestination(val key: String)
@Serializable private data class PlaylistRouteDestination(val id: String)
@Serializable private data object NowPlayingRouteDestination

@Composable
private fun LocalMusicApp(playbackController: PlaybackController) {
    val navController = rememberNavController()
    val playbackState by playbackController.state.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val isNowPlaying = backStackEntry?.destination?.route?.contains("NowPlayingRouteDestination") == true
    var selectedSectionName by rememberSaveable { mutableStateOf(AppSection.Songs.name) }
    val selectedSection = AppSection.valueOf(selectedSectionName)
    val chromeContentPadding = if (playbackState.currentSong == null) 96.dp else 168.dp

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = LibraryRouteDestination,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable<LibraryRouteDestination> {
                PlayerChromeContent(chromeContentPadding) {
                    LibraryRoute(
                        section = selectedSection,
                        onSelectSection = { selectedSectionName = it.name },
                        onSearch = { navController.navigate(SearchRouteDestination) },
                        onOpenAlbum = { navController.navigate(AlbumRouteDestination(it)) },
                        onOpenArtist = { navController.navigate(ArtistRouteDestination(it)) },
                        onOpenPlaylist = { navController.navigate(PlaylistRouteDestination(it)) },
                    )
                }
            }
            composable<SearchRouteDestination> {
                PlayerChromeContent(chromeContentPadding) {
                    SearchScreen(
                        onBack = navController::navigateUp,
                        onOpenAlbum = { navController.navigate(AlbumRouteDestination(it)) },
                        onOpenArtist = { navController.navigate(ArtistRouteDestination(it)) },
                    )
                }
            }
            composable<AlbumRouteDestination> { entry ->
                PlayerChromeContent(chromeContentPadding) {
                    AlbumDetailScreen(entry.toRoute<AlbumRouteDestination>().key, navController::navigateUp)
                }
            }
            composable<ArtistRouteDestination> { entry ->
                PlayerChromeContent(chromeContentPadding) {
                    ArtistDetailScreen(entry.toRoute<ArtistRouteDestination>().key, navController::navigateUp)
                }
            }
            composable<PlaylistRouteDestination> { entry ->
                PlayerChromeContent(chromeContentPadding) {
                    PlaylistDetailScreen(entry.toRoute<PlaylistRouteDestination>().id, navController::navigateUp)
                }
            }
            composable<NowPlayingRouteDestination>(
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
            ) { NowPlayingRoute(navController::navigateUp) }
        }

            AnimatedVisibility(
            visible = !isNowPlaying,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut(),
            ) {
                Column {
                playbackState.currentSong?.let { song ->
                    MiniPlayer(
                        song = song,
                        isPlaying = playbackState.isPlaying,
                        onOpen = { navController.navigate(NowPlayingRouteDestination) },
                        onPlayPause = playbackController::playPause,
                        onNext = playbackController::next,
                    )
                }
                LocalMusicBottomBar(selectedSection) { section ->
                    selectedSectionName = section.name
                    if (backStackEntry?.destination?.route?.contains("LibraryRouteDestination") != true) {
                        navController.navigate(LibraryRouteDestination) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun PlayerChromeContent(bottomPadding: androidx.compose.ui.unit.Dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(bottom = bottomPadding)) { content() }
}

