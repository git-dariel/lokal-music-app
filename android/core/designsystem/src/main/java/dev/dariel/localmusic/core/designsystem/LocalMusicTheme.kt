package dev.dariel.localmusic.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val BrandOrange = Color(0xFFFF5722)
val BrandOrangeAccessible = Color(0xFFD84315)
val BrandOrangeAccent = Color(0xFFFF6D00)
val Ink = Color(0xFF171717)
val MutedInk = Color(0xFF6D6D6D)
val Hairline = Color(0xFFE8E8E8)

object LocalMusicSpacing {
    val xSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val xLarge = 24.dp
}

private val LightColors = lightColorScheme(
    primary = BrandOrangeAccessible,
    onPrimary = Color.White,
    primaryContainer = BrandOrange,
    onPrimaryContainer = Color.White,
    secondary = BrandOrangeAccent,
    onSecondary = Color.White,
    background = Color(0xFFFAFAFA),
    onBackground = Ink,
    surface = Color.White,
    surfaceVariant = Color(0xFFF3F3F3),
    onSurface = Ink,
    onSurfaceVariant = MutedInk,
    outlineVariant = Hairline,
)

private val DarkColors = darkColorScheme(
    primary = BrandOrange,
    onPrimary = Color.White,
    primaryContainer = BrandOrangeAccessible,
    onPrimaryContainer = Color.White,
    secondary = BrandOrangeAccent,
    onSecondary = Color.Black,
    background = Color(0xFF09090B),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF141416),
    surfaceVariant = Color(0xFF242428),
    onSurface = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outlineVariant = Color(0xFF34343A),
)

@Composable
fun LocalMusicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = LocalMusicTypography,
        content = content,
    )
}

