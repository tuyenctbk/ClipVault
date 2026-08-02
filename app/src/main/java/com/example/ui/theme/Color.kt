package com.example.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

// Mutable states for dynamic themes
val oledBlackState = mutableStateOf(Color(0xFF000000))
val darkSurfaceState = mutableStateOf(Color(0xFF0A0A0A))
val cardBackgroundState = mutableStateOf(Color(0xFF121212))
val cardBorderState = mutableStateOf(Color(0x1AFFFFFF))
val textPrimaryState = mutableStateOf(Color(0xFFF0F4F8))
val textSecondaryState = mutableStateOf(Color(0xFF9E9E9E))
val textMutedState = mutableStateOf(Color(0xFF616161))
val buttonContentColorState = mutableStateOf(Color(0xFF000000))

// Dynamic accents states
val electricCyanState = mutableStateOf(Color(0xFF00E5FF))
val electricCyanDimState = mutableStateOf(Color(0xFF00B0FF))
val neonMintState = mutableStateOf(Color(0xFF00E676))
val amberPinState = mutableStateOf(Color(0xFFFFB300))
val coralRedState = mutableStateOf(Color(0xFFFF5252))

// Dynamic categories states
val tagLinkColorState = mutableStateOf(Color(0xFF40C4FF))
val tagColorColorState = mutableStateOf(Color(0xFFFF4081))
val tagCodeColorState = mutableStateOf(Color(0xFF7C4DFF))
val tagEmailColorState = mutableStateOf(Color(0xFF00E676))
val tagPhoneColorState = mutableStateOf(Color(0xFFFF9100))
val tagJsonColorState = mutableStateOf(Color(0xFFEEFF41))
val tagImageColorState = mutableStateOf(Color(0xFFE040FB))
val tagTextColorState = mutableStateOf(Color(0xFFB0BEC5))

// Dynamic properties with custom getters
val OledBlack: Color get() = oledBlackState.value
val DarkSurface: Color get() = darkSurfaceState.value
val CardBackground: Color get() = cardBackgroundState.value
val CardBorder: Color get() = cardBorderState.value
val TextPrimary: Color get() = textPrimaryState.value
val TextSecondary: Color get() = textSecondaryState.value
val TextMuted: Color get() = textMutedState.value
val ButtonContentColor: Color get() = buttonContentColorState.value

val ElectricCyan: Color get() = electricCyanState.value
val ElectricCyanDim: Color get() = electricCyanDimState.value
val NeonMint: Color get() = neonMintState.value
val AmberPin: Color get() = amberPinState.value
val CoralRed: Color get() = coralRedState.value

val TagLinkColor: Color get() = tagLinkColorState.value
val TagColorColor: Color get() = tagColorColorState.value
val TagCodeColor: Color get() = tagCodeColorState.value
val TagEmailColor: Color get() = tagEmailColorState.value
val TagPhoneColor: Color get() = tagPhoneColorState.value
val TagJsonColor: Color get() = tagJsonColorState.value
val TagImageColor: Color get() = tagImageColorState.value
val TagTextColor: Color get() = tagTextColorState.value

// Raw static constants for constructing theme definitions
val RawOledBlack = Color(0xFF000000)
val RawDarkSurface = Color(0xFF0A0A0A)
val RawCardBackground = Color(0xFF121212)
val RawCardBorder = Color(0x1AFFFFFF)
val RawTextPrimary = Color(0xFFF0F4F8)
val RawTextSecondary = Color(0xFF9E9E9E)
val RawTextMuted = Color(0xFF616161)

val RawElectricCyan = Color(0xFF00E5FF)
val RawElectricCyanDim = Color(0xFF00B0FF)
val RawNeonMint = Color(0xFF00E676)
val RawAmberPin = Color(0xFFFFB300)
val RawCoralRed = Color(0xFFFF5252)
