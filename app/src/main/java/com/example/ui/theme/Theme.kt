package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.GraphicsQuality

private val ColorAlphaBorder = GlassBorder.copy(alpha = 0.5f)

private val NeonArcadeColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = TextOnNeon,
    primaryContainer = ElevatedSlate,
    onPrimaryContainer = NeonCyan,
    secondary = NeonMagenta,
    onSecondary = TextPrimary,
    secondaryContainer = HighSlate,
    onSecondaryContainer = NeonMagenta,
    tertiary = AcidMint,
    onTertiary = TextOnNeon,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = NightIndigo,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = ColorAlphaBorder,
    error = CoralAlert,
    onError = TextPrimary
)

private val ArcadeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArcadeTheme(
    graphicsQuality: GraphicsQuality = GraphicsQuality.BALANCED,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalGraphicsQuality provides graphicsQuality) {
        MaterialTheme(
            colorScheme = NeonArcadeColorScheme,
            typography = ArcadeTypography,
            shapes = ArcadeShapes,
            content = content
        )
    }
}

val LocalGraphicsQuality = staticCompositionLocalOf { GraphicsQuality.BALANCED }
