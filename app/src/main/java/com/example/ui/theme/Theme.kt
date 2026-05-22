package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Default brand dark scheme (Forest green base, Leaf green primary)
val DarkColorScheme = darkColorScheme(
    primary = LeafGreen,
    secondary = SunsetOrange,
    tertiary = GoldYellow,
    background = DarkBackground,
    surface = SurfaceDark,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = WarmCream,
    onSurface = WarmCream,
    surfaceVariant = Charcoal,
    onSurfaceVariant = MutedCream,
    outline = ForestGreen
)

// Standard dark theme is optimized for music apps
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark mode for premium music client feel
    dynamicColor: Boolean = false, // Disable Android dynamic colors to preserve African aesthetic
    content: @Composable () -> Unit
) {
    // We enforce DarkColorScheme to preserve the branding across the streaming experience,
    // reflecting the green, orange, gold, and dark tones of the beautiful circle logo.
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
