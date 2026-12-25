package com.astrovision.ar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SpaceBg = Color(0xFF050816)
val SpaceSurface = Color(0xFF0F172A)
val SpaceCard = Color(0xFF162039)
val StarCyan = Color(0xFF38BDF8)
val StarGold = Color(0xFFFDE047)
val NightRedPrimary = Color(0xFFEF4444)
val NightRedSurface = Color(0xFF1B0707)

private val SpaceColors = darkColorScheme(
    primary = StarCyan,
    onPrimary = Color(0xFF020617),
    secondary = Color(0xFFA78BFA),
    background = SpaceBg,
    surface = SpaceSurface,
    surfaceVariant = SpaceCard,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

private val RedNightColors = darkColorScheme(
    primary = NightRedPrimary,
    onPrimary = Color.Black,
    secondary = Color(0xFF991B1B),
    background = Color(0xFF090202),
    surface = NightRedSurface,
    surfaceVariant = Color(0xFF280B0B),
    onBackground = Color(0xFFFCA5A5),
    onSurface = Color(0xFFFCA5A5),
    onSurfaceVariant = Color(0xFFB91C1C),
    outline = Color(0xFF450A0A)
)

@Composable
fun AstroVisionTheme(
    nightVisionRed: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (nightVisionRed) RedNightColors else SpaceColors,
        content = content
    )
}
