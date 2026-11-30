package dev.dariel.localmusic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.dariel.localmusic.core.designsystem.LocalMusicTheme
import dev.dariel.localmusic.core.model.AudioPermissionState
import dev.dariel.localmusic.feature.library.LibraryScreen
import dev.dariel.localmusic.feature.library.LibraryUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PermissionStateTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun deniedState_explainsAccessAndInvokesRetry() {
        var requested = false
        composeRule.setContent {
            LocalMusicTheme {
                LibraryScreen(
                    state = LibraryUiState(permissionState = AudioPermissionState.Denied),
                    onRequestPermission = { requested = true },
                    onRefresh = {},
                    onSearch = {},
                    onPlaySong = {},
                    onOpenAlbum = {},
                    onOpenArtist = {},
                )
            }
        }
        composeRule.onNodeWithText("Allow music access").assertIsDisplayed()
        composeRule.onNodeWithText("Allow access").performClick()
        assertTrue(requested)
    }
}

