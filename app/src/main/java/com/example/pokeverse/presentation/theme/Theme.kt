package com.example.pokeverse.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0A0D1A)
val PanelDark = Color(0xFF161B30)
val PanelBorder = Color(0xFF272F50)
val NeonYellow = Color(0xFFFFD447)
val NeonPink = Color(0xFFFF4081)
val ElectricBlue = Color(0xFF00E5FF)
val MutedText = Color(0xFF9AA3BD)
val SurfaceCard = Color(0xFF1E243C)

private val DarkColorScheme = darkColorScheme(
    primary = NeonYellow,
    secondary = NeonPink,
    tertiary = ElectricBlue,
    background = BgDark,
    surface = PanelDark,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun PokeVerseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
