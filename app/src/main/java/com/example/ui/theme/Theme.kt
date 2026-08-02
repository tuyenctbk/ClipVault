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
    primary = Color(0xFF00838F),             // Deep Teal / Cyan
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F7FA),    // Light Cyan container
    onPrimaryContainer = Color(0xFF006064),
    secondary = Color(0xFF2E7D32),           // Forest Green
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8F5E9),
    onSecondaryContainer = Color(0xFF1B5E20),
    tertiary = Color(0xFFD84315),            // Rust/Amber Orange
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFBE9E7),
    onTertiaryContainer = Color(0xFFD84315),
    background = Color(0xFFF8F9FA),          // Off-white / Clean background
    onBackground = Color(0xFF111827),        // Deep Grey/Black
    surface = Color(0xFFFFFFFF),             // Pure white cards
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),      // Light neutral container
    onSurfaceVariant = Color(0xFF4B5563),    // Medium gray text
    outline = Color(0xFFE5E7EB),             // Light border
    outlineVariant = Color(0xFFD1D5DB),
    error = Color(0xFFC62828),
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

        electricCyanState.value = RawElectricCyan
        electricCyanDimState.value = RawElectricCyanDim
        neonMintState.value = RawNeonMint
        amberPinState.value = RawAmberPin
        coralRedState.value = RawCoralRed

        tagLinkColorState.value = Color(0xFF40C4FF)
        tagColorColorState.value = Color(0xFFFF4081)
        tagCodeColorState.value = Color(0xFF7C4DFF)
        tagEmailColorState.value = Color(0xFF00E676)
        tagPhoneColorState.value = Color(0xFFFF9100)
        tagJsonColorState.value = Color(0xFFEEFF41)
        tagImageColorState.value = Color(0xFFE040FB)
        tagTextColorState.value = Color(0xFFB0BEC5)
    } else {
        oledBlackState.value = Color(0xFFF8F9FA)
        darkSurfaceState.value = Color(0xFFF0F2F5)
        cardBackgroundState.value = Color(0xFFFFFFFF)
        cardBorderState.value = Color(0xFFE5E7EB)
        textPrimaryState.value = Color(0xFF111827)
        textSecondaryState.value = Color(0xFF4B5563)
        textMutedState.value = Color(0xFF9CA3AF)

        electricCyanState.value = Color(0xFF00838F) // Deep Teal / Cyan
        electricCyanDimState.value = Color(0xFF006064)
        neonMintState.value = Color(0xFF2E7D32) // Forest Green
        amberPinState.value = Color(0xFFD84315) // Rust Orange
        coralRedState.value = Color(0xFFC62828) // Deep Red

        tagLinkColorState.value = Color(0xFF0288D1)
        tagColorColorState.value = Color(0xFFC2185B)
        tagCodeColorState.value = Color(0xFF512DA8)
        tagEmailColorState.value = Color(0xFF388E3C)
        tagPhoneColorState.value = Color(0xFFF57C00)
        tagJsonColorState.value = Color(0xFFAFB42B)
        tagImageColorState.value = Color(0xFFC51162)
        tagTextColorState.value = Color(0xFF455A64)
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
