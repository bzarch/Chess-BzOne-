package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GlassVisualConfig(
    val reduceTransparency: Boolean = false,
    val highContrast: Boolean = false,
    val reduceAnimations: Boolean = false,
    val largeText: Boolean = false,
    val primaryAccent: Color = GrandmasterAccent,
    val secondaryAccent: Color = GrandmasterAccentDim,
)

val LocalGlassConfig = staticCompositionLocalOf { GlassVisualConfig() }

val BzoneShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

private fun bzoneColorScheme(highContrast: Boolean) = darkColorScheme(
    primary = GrandmasterAccent,
    onPrimary = GrandmasterBg,
    primaryContainer = GrandmasterSurfaceSecondary,
    onPrimaryContainer = GrandmasterTextPrimary,
    secondary = GrandmasterAccentDim,
    onSecondary = GrandmasterBg,
    secondaryContainer = GrandmasterSurfaceSecondary,
    onSecondaryContainer = GrandmasterTextSecondary,
    tertiary = EmeraldWin,
    onTertiary = GrandmasterBg,
    background = GrandmasterBg,
    onBackground = if (highContrast) Color.White else GrandmasterTextPrimary,
    surface = if (highContrast) HighContrastSurface else GrandmasterSurface,
    onSurface = if (highContrast) Color.White else GrandmasterTextPrimary,
    surfaceVariant = if (highContrast) Color(0xFF2B2A24) else GrandmasterSurfaceSecondary,
    onSurfaceVariant = if (highContrast) Color(0xFFF3EBDD) else GrandmasterTextSecondary,
    outline = if (highContrast) HighContrastBorder else GrandmasterDivider,
    outlineVariant = if (highContrast) Color(0x88F3EBDD) else GlassBorderSubtle,
    error = CrimsonCheck,
    onError = GrandmasterBg,
    errorContainer = CrimsonDeep,
    onErrorContainer = Color(0xFFF5D8D6),
)

@Composable
fun BzoneChessTheme(
    glassConfig: GlassVisualConfig = GlassVisualConfig(),
    content: @Composable () -> Unit
) {
    val scale = if (glassConfig.largeText) 1.15f else 1.0f
    CompositionLocalProvider(LocalGlassConfig provides glassConfig) {
        MaterialTheme(
            colorScheme = bzoneColorScheme(glassConfig.highContrast),
            typography = buildBzoneTypography(scale),
            shapes = BzoneShapes,
            content = content
        )
    }
}
