package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val OledColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = RawOledBlack,
    primaryContainer = Color(0xFF00363A),
    onPrimaryContainer = ElectricCyan,
    secondary = NeonMint,
    onSecondary = RawOledBlack,
    secondaryContainer = Color(0xFF003816),
    onSecondaryContainer = NeonMint,
    tertiary = AmberPin,
    onTertiary = RawOledBlack,
    tertiaryContainer = Color(0xFF3E2700),
    onTertiaryContainer = AmberPin,
    background = RawOledBlack,
    onBackground = RawTextPrimary,
    surface = RawOledBlack,
    onSurface = RawTextPrimary,
    surfaceVariant = RawCardBackground,
    onSurfaceVariant = RawTextSecondary,
    surfaceContainer = RawDarkSurface,
    surfaceContainerHigh = RawCardBackground,
    outline = RawCardBorder,
    outlineVariant = Color(0x33FFFFFF),
    error = CoralRed,
    onError = RawOledBlack
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF007791),             // Rich Deep Teal
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F7FA),
    onPrimaryContainer = Color(0xFF004D61),
    secondary = Color(0xFF1B5E20),           // Forest Green
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8F5E9),
    onSecondaryContainer = Color(0xFF0A3A0E),
    tertiary = Color(0xFFC2410C),            // Rust Orange
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFBE9E7),
    onTertiaryContainer = Color(0xFF8C2300),
    background = Color(0xFFF9FAFB),          // Clean soft background
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),             // Pure white cards
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF374151),
    outline = Color(0xFFD1D5DB),
    outlineVariant = Color(0xFF9CA3AF),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun ClipVaultTheme(
    themeMode: String = "SYSTEM",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    // Update dynamic colors states
    if (darkTheme) {
        oledBlackState.value = RawOledBlack
        darkSurfaceState.value = RawDarkSurface
        cardBackgroundState.value = RawCardBackground
        cardBorderState.value = RawCardBorder
        textPrimaryState.value = RawTextPrimary
        textSecondaryState.value = RawTextSecondary
        textMutedState.value = RawTextMuted
        buttonContentColorState.value = Color(0xFF000000)

        electricCyanState.value = RawElectricCyan
        electricCyanDimState.value = RawElectricCyanDim
        neonMintState.value = RawNeonMint
        amberPinState.value = RawAmberPin
        coralRedState.value = RawCoralRed

        tagLinkColorState.value = Color(0xFF38BDF8)
        tagColorColorState.value = Color(0xFFF43F5E)
        tagCodeColorState.value = Color(0xFFA78BFA)
        tagEmailColorState.value = Color(0xFF34D399)
        tagPhoneColorState.value = Color(0xFFFB923C)
        tagJsonColorState.value = Color(0xFFFACC15)
        tagImageColorState.value = Color(0xFFE879F9)
        tagTextColorState.value = Color(0xFF94A3B8)
    } else {
        oledBlackState.value = Color(0xFFF9FAFB)
        darkSurfaceState.value = Color(0xFFF3F4F6)
        cardBackgroundState.value = Color(0xFFFFFFFF)
        cardBorderState.value = Color(0xFFE5E7EB)
        textPrimaryState.value = Color(0xFF111827)
        textSecondaryState.value = Color(0xFF4B5563)
        textMutedState.value = Color(0xFF9CA3AF)
        buttonContentColorState.value = Color(0xFFFFFFFF)

        electricCyanState.value = Color(0xFF007791)
        electricCyanDimState.value = Color(0xFF005F73)
        neonMintState.value = Color(0xFF1B5E20)
        amberPinState.value = Color(0xFFC2410C)
        coralRedState.value = Color(0xFFB91C1C)

        tagLinkColorState.value = Color(0xFF0284C7)
        tagColorColorState.value = Color(0xFFBE123C)
        tagCodeColorState.value = Color(0xFF6D28D9)
        tagEmailColorState.value = Color(0xFF15803D)
        tagPhoneColorState.value = Color(0xFFC2410C)
        tagJsonColorState.value = Color(0xFFA16207)
        tagImageColorState.value = Color(0xFF86198F)
        tagTextColorState.value = Color(0xFF334155)
    }

    val colorScheme = if (darkTheme) OledColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val statusBarColor = if (darkTheme) RawOledBlack else Color(0xFFF8F9FA)
            val navigationBarColor = if (darkTheme) RawOledBlack else Color(0xFFF8F9FA)
            
            window.statusBarColor = statusBarColor.toArgb()
            window.navigationBarColor = navigationBarColor.toArgb()
            
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
