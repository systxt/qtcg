package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RedAndBlackColorScheme = darkColorScheme(
    primary = RacingRed,
    onPrimary = Color.White,
    primaryContainer = DeepRed,
    onPrimaryContainer = Color(0xFFFFE4E6),
    secondary = CrimsonRed,
    onSecondary = Color.White,
    secondaryContainer = DarkBurgundy,
    onSecondaryContainer = Color(0xFFFFD1D6),
    tertiary = BrightRed,
    onTertiary = Color.White,
    background = PitchDark,
    onBackground = TextWhite,
    surface = SurfaceDark,
    onSurface = TextWhite,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextGray,
    outline = SurfaceBorder
)

@Composable
fun AutoTcgTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RedAndBlackColorScheme,
        typography = Typography,
        content = content
    )
}
