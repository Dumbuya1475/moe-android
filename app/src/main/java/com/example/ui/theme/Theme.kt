package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MoeLightColorScheme = lightColorScheme(
    primary = MoeNavy,
    onPrimary = Color.White,
    primaryContainer = MoeIndigoSoft,
    onPrimaryContainer = MoeNavy,
    secondary = MoeTeal,
    onSecondary = Color.White,
    secondaryContainer = MoeTealSoft,
    onSecondaryContainer = MoeNavyDeep,
    tertiary = MoeGold,
    onTertiary = MoeInkDark,
    tertiaryContainer = MoeGoldSoft,
    onTertiaryContainer = MoeInkDark,
    background = MoeSurfaceLight,
    onBackground = MoeInkDark,
    surface = Color.White,
    onSurface = MoeInkDark,
    surfaceVariant = MoeBackdropMid,
    onSurfaceVariant = MoeInkMuted,
    error = MoeErrorRed,
    onError = Color.White,
)

private val MoeDarkColorScheme = darkColorScheme(
    primary = MoeGold,
    onPrimary = MoeNavyDeep,
    primaryContainer = MoeNavy,
    onPrimaryContainer = Color.White,
    secondary = MoeTeal,
    onSecondary = MoeNavyDeep,
    secondaryContainer = MoeNavyContainer,
    onSecondaryContainer = Color.White,
    tertiary = MoeCoral,
    onTertiary = Color.White,
    background = Color(0xFF071A2C),
    onBackground = Color.White,
    surface = Color(0xFF0C243A),
    onSurface = Color.White,
    surfaceVariant = MoeNavyContainer,
    onSurfaceVariant = MoeTextMutedOnNavy,
    error = MoeErrorRedOnNavy,
    onError = MoeNavyDeep,
)

val MoeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun MoeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MoeDarkColorScheme else MoeLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MoeTypography,
        shapes = MoeShapes,
        content = content,
    )
}
