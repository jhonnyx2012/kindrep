package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val primary: Color,
    val primarySoft: Color,
    val onPrimary: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val figureBody: Color,
    val figureBack: Color,
    val figureOutline: Color,
    val figureShadow: Color,
    val matFill: Color,
)

val LightAppPalette = AppPalette(
    isDark = false,
    canvas = Color(0xFFF5F7F6),
    surface = Color(0xFFEBF0EE),
    surfaceVariant = Color(0xFFE1EAE7),
    border = Color(0xFFD5E0DD),
    primary = Color(0xFF2B6B6E),
    primarySoft = Color(0xFFD7ECEC),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFDC8866),
    secondarySoft = Color(0xFFF5E1D8),
    textPrimary = Color(0xFF1C2526),
    textMuted = Color(0xFF546465),
    figureBody = Color(0xFF8A9696),
    figureBack = Color(0xFFB2BCBC),
    figureOutline = Color(0xFF738080),
    figureShadow = Color(0x1A1C2526),
    matFill = Color(0x472B6B6E),
)

val DarkAppPalette = AppPalette(
    isDark = true,
    canvas = Color(0xFF1D2627),
    surface = Color(0xFF2A3537),
    surfaceVariant = Color(0xFF354245),
    border = Color(0xFF3E4E50),
    primary = Color(0xFF7BC2C4),
    primarySoft = Color(0xFF213B3D),
    onPrimary = Color(0xFF122021),
    secondary = Color(0xFFE8A082),
    secondarySoft = Color(0xFF44322B),
    textPrimary = Color(0xFFF2F6F5),
    textMuted = Color(0xFFA3B4B5),
    figureBody = Color(0xFFCFD7D7),
    figureBack = Color(0xFF869494),
    figureOutline = Color(0xFF556666),
    figureShadow = Color(0x38121A1B),
    matFill = Color(0x577BC2C4),
)

val LocalAppPalette = staticCompositionLocalOf { LightAppPalette }
