package com.jhonnyb.recoveroo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

private val LightMaterialScheme = lightColorScheme(
    primary = LightAppPalette.primary,
    onPrimary = LightAppPalette.onPrimary,
    secondary = LightAppPalette.secondary,
    onSecondary = Color.White,
    secondaryContainer = LightAppPalette.secondarySoft,
    onSecondaryContainer = LightAppPalette.secondary,
    background = LightAppPalette.canvas,
    onBackground = LightAppPalette.textPrimary,
    surface = LightAppPalette.surface,
    onSurface = LightAppPalette.textPrimary,
    surfaceVariant = LightAppPalette.surfaceVariant,
    onSurfaceVariant = LightAppPalette.textMuted,
    outline = LightAppPalette.border,
)

private val DarkMaterialScheme = darkColorScheme(
    primary = DarkAppPalette.primary,
    onPrimary = DarkAppPalette.onPrimary,
    secondary = DarkAppPalette.secondary,
    onSecondary = DarkAppPalette.onPrimary,
    secondaryContainer = DarkAppPalette.secondarySoft,
    onSecondaryContainer = DarkAppPalette.secondary,
    background = DarkAppPalette.canvas,
    onBackground = DarkAppPalette.textPrimary,
    surface = DarkAppPalette.surface,
    onSurface = DarkAppPalette.textPrimary,
    surfaceVariant = DarkAppPalette.surfaceVariant,
    onSurfaceVariant = DarkAppPalette.textMuted,
    outline = DarkAppPalette.border,
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette: AppPalette = if (darkTheme) DarkAppPalette else LightAppPalette
    val colorScheme: ColorScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(),
            shapes = AppShapes,
            content = content,
        )
    }
}
