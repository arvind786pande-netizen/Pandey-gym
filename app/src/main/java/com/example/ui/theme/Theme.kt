package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PandeyDarkColorScheme = darkColorScheme(
    primary = EmberOrange,
    onPrimary = Color.White,
    primaryContainer = EmberOrangeContainer,
    onPrimaryContainer = EmberGlow,
    secondary = ChampionshipGold,
    onSecondary = Color(0xFF1A1400),
    secondaryContainer = GoldContainer,
    onSecondaryContainer = ChampionshipGold,
    tertiary = EmeraldOpen,
    onTertiary = Color(0xFF002112),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldOpen,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = GraphiteCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = Color(0xFF2D323E),
    outline = SteelBorder,
    outlineVariant = Color(0xFF232732),
    error = CrimsonClosed,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonClosed,
)

val PandeyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PandeyGymTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PandeyDarkColorScheme,
        typography = PandeyTypography,
        shapes = PandeyShapes,
        content = content,
    )
}
