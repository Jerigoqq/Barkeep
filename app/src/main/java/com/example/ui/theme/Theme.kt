package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BarkeepDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepAmber,
    onPrimaryContainer = ChampagneGold,
    secondary = AmberGlow,
    onSecondary = ObsidianBlack,
    secondaryContainer = ColorTokens.AmberContainer,
    onSecondaryContainer = IvoryText,
    tertiary = WarmBronze,
    onTertiary = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = ObsidianElevated,
    onSurface = IvoryText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianElevated,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardHigh,
    outline = GlassBorder,
    outlineVariant = GoldBorder,
    error = CrimsonAlert,
    onError = IvoryText
)

private object ColorTokens {
    val AmberContainer = androidx.compose.ui.graphics.Color(0xFF33220B)
}

val BarkeepShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BarkeepTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BarkeepDarkColorScheme,
        typography = BarkeepTypography,
        shapes = BarkeepShapes,
        content = content
    )
}
