package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SaraDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF004D5A),
    onPrimaryContainer = ElectricCyan,
    secondary = NeonViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF321975),
    onSecondaryContainer = Color(0xFFD0BCFF),
    tertiary = GlowingAmber,
    onTertiary = Color.Black,
    background = DarkVoidBackground,
    onBackground = TextPrimaryWhite,
    surface = DarkSurfaceGlass,
    onSurface = TextPrimaryWhite,
    surfaceVariant = DarkSurfaceCard,
    onSurfaceVariant = TextSecondarySilver,
    outline = AccentBorder
)

@Composable
fun SaraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SaraDarkColorScheme,
        typography = Typography,
        content = content
    )
}

