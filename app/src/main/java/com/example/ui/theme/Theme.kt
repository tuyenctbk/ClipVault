package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val OledColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OledBlack,
    primaryContainer = Color(0xFF00363A),
    onPrimaryContainer = ElectricCyan,
    secondary = NeonMint,
    onSecondary = OledBlack,
    secondaryContainer = Color(0xFF003816),
    onSecondaryContainer = NeonMint,
    tertiary = AmberPin,
    onTertiary = OledBlack,
    tertiaryContainer = Color(0xFF3E2700),
    onTertiaryContainer = AmberPin,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = OledBlack,
    onSurface = TextPrimary,
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = CardBackground,
    outline = CardBorder,
    outlineVariant = Color(0x33FFFFFF),
    error = CoralRed,
    onError = OledBlack
)

@Composable
fun ClipVaultTheme(
    darkTheme: Boolean = true, // Force OLED dark mode for ClipVault
    content: @Composable () -> Unit
) {
    val colorScheme = OledColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = OledBlack.toArgb()
            window.navigationBarColor = OledBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
