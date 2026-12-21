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
    val primaryAccent: Color = ElectricCyan,
    val secondaryAccent: Color = RoyalViolet,
)

val LocalGlassConfig = staticCompositionLocalOf { GlassVisualConfig() }

val BzoneShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private fun bzoneColorScheme(highContrast: Boolean) = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFF0A3242),
    onPrimaryContainer = CyanGlow,
    secondary = RoyalViolet,
    onSecondary = PearlWhite,
    secondaryContainer = Color(0xFF281A4D),
    onSecondaryContainer = VioletSoft,
    tertiary = EmeraldWin,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = if (highContrast) Color.White else PearlWhite,
    surface = if (highContrast) HighContrastSurface else DeepNavy,
    onSurface = if (highContrast) Color.White else PearlWhite,
    surfaceVariant = if (highContrast) Color(0xFF162238) else SlateGlassSurface,
    onSurfaceVariant = if (highContrast) Color(0xFFE5EDF8) else SoftSilver,
    outline = if (highContrast) HighContrastBorder else GlassBorderLight,
    outlineVariant = if (highContrast) Color(0x88FFFFFF) else GlassBorderSubtle,
    error = CrimsonCheck,
    onError = ObsidianBlack,
    errorContainer = CrimsonDeep,
    onErrorContainer = Color(0xFFFFD8DE),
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
