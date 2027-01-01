package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TacticalDarkScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DarkInk,
    primaryContainer = ElectricCyanDark,
    onPrimaryContainer = ChalkWhite,
    secondary = WarmAmber,
    onSecondary = DarkInk,
    secondaryContainer = WarmAmberDark,
    onSecondaryContainer = WarmAmber,
    tertiary = VividOrange,
    onTertiary = DarkInk,
    tertiaryContainer = VividOrangeDark,
    onTertiaryContainer = VividOrange,
    background = ObsidianBg,
    onBackground = ChalkWhite,
    surface = TacticalSurface,
    onSurface = ChalkWhite,
    surfaceVariant = TacticalElevated,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianBg,
    surfaceContainer = TacticalSurface,
    surfaceContainerHigh = TacticalElevated,
    surfaceContainerHighest = TacticalSurfaceHigh,
    outline = TacticalBorder,
    outlineVariant = TacticalBorderBright,
    error = VividOrange,
    onError = DarkInk
)

private val AdvisorShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MatchMastersAdvisorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkScheme,
        typography = AdvisorTypography,
        shapes = AdvisorShapes,
        content = content
    )
}
