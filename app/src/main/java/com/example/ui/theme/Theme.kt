package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AvOttColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepEmerald,
    onPrimaryContainer = GoldLight,
    secondary = EmeraldGlow,
    onSecondary = ObsidianBlack,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = SoftWhite,
    tertiary = GoldLight,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = SoftWhite,
    surface = DarkSurface,
    onSurface = SoftWhite,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = MutedText,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = ErrorCrimson,
    onError = SoftWhite
)

private val AvOttShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AVOTTTheme(content: @Composable () -> Unit) {
    // Strictly preserve AV OTT Obsidian / Emerald / Champagne Gold branding (no dynamic wallpaper override)
    MaterialTheme(
        colorScheme = AvOttColorScheme,
        typography = AvOttTypography,
        shapes = AvOttShapes,
        content = content
    )
}
