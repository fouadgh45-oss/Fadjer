package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FajrDarkColorScheme = darkColorScheme(
    primary = SacredGold,
    onPrimary = MidnightObsidian,
    primaryContainer = GoldWash,
    onPrimaryContainer = WarmDawnGold,
    secondary = EmeraldDawn,
    onSecondary = MidnightObsidian,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = SoftIvory,
    tertiary = WarmDawnGold,
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = SoftIvory,
    surface = MidnightNavy,
    onSurface = SoftIvory,
    surfaceVariant = DeepSlateNavy,
    onSurfaceVariant = MoonlightText,
    surfaceContainerLowest = MidnightObsidian,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = DeepSlateNavy,
    surfaceContainerHigh = ElevatedNavy,
    surfaceContainerHighest = SoftNavyBorder,
    outline = SoftNavyBorder,
    outlineVariant = DeepSlateNavy,
    error = DawnRoseError,
    onError = MidnightObsidian
)

private val FajrLightColorScheme = lightColorScheme(
    primary = DawnGoldDark,
    onPrimary = DawnCard,
    primaryContainer = DawnGoldContainer,
    onPrimaryContainer = DawnInk,
    secondary = EmeraldDawn,
    onSecondary = DawnCard,
    secondaryContainer = DawnSand,
    onSecondaryContainer = DawnInk,
    tertiary = SacredGold,
    onTertiary = DawnInk,
    background = DawnPaper,
    onBackground = DawnInk,
    surface = DawnCard,
    onSurface = DawnInk,
    surfaceVariant = DawnSand,
    onSurfaceVariant = DawnInkSecondary,
    surfaceContainerLowest = DawnCard,
    surfaceContainerLow = DawnPaper,
    surfaceContainer = DawnSand,
    surfaceContainerHigh = DawnSand,
    surfaceContainerHighest = DawnGoldContainer,
    outline = DawnInkSecondary.copy(alpha = 0.25f),
    outlineVariant = DawnSand,
    error = DawnRoseError,
    onError = DawnCard
)

val FajrShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun QumtLilFajrTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FajrDarkColorScheme else FajrLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FajrTypography,
        shapes = FajrShapes,
        content = content
    )
}
