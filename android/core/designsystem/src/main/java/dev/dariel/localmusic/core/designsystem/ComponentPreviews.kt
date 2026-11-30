package dev.dariel.localmusic.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.dariel.localmusic.core.model.AlbumKey
import dev.dariel.localmusic.core.model.Song
import dev.dariel.localmusic.core.model.SongId

private val previewSong = Song(
    id = SongId("external_primary", 1),
    contentUri = "content://media/external/audio/media/1",
    title = "A Very Long Local Song Title That Still Ellipsizes",
    artistName = "Local Artist",
    albumKey = AlbumKey("external_primary", 1),
    albumName = "Orange Skies",
    durationMs = 215_000,
    trackNumber = 1,
    dateAddedSeconds = 1,
)

@Preview(name = "Components light", showBackground = true, widthDp = 390)
@Preview(name = "Components light 200%", showBackground = true, widthDp = 390, fontScale = 2f)
@Composable
private fun ComponentPreview() {
    LocalMusicTheme {
        Column {
            OrangeAppBar("Local Music", {})
            LibraryTabs(0, listOf("Songs", "Artists", "Albums", "Playlists"), {})
            SongRow(previewSong, {})
            MiniPlayer(previewSong, isPlaying = true, onOpen = {}, onPlayPause = {})
        }
    }
}

