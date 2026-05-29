package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DeepSlateColorScheme = lightColorScheme(
    primary = StudyIndigo,
    secondary = BreakTeal,
    tertiary = AttentionRose,
    background = NavyDarkBackground,
    surface = CardNavyDark,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = BorderNavyDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderNavyDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Sleek light interface default
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DeepSlateColorScheme,
        typography = Typography,
        content = content
    )
}
