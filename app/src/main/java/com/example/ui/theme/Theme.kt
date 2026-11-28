package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PohDarkColorScheme = darkColorScheme(
    primary = PohTealAccent,
    onPrimary = PohCharcoalDeep,
    primaryContainer = PohTealPrimary,
    onPrimaryContainer = PohTextPrimary,
    secondary = PohMint,
    onSecondary = PohCharcoalDeep,
    secondaryContainer = PohGlassFillLight,
    onSecondaryContainer = PohMintSoft,
    tertiary = PohInfo,
    onTertiary = PohCharcoalDeep,
    background = PohCharcoalBg,
    onBackground = PohTextPrimary,
    surface = PohSurfaceElevated,
    onSurface = PohTextPrimary,
    surfaceVariant = PohGlassFill,
    onSurfaceVariant = PohTextSecondary,
    outline = PohBorderGlass,
    outlineVariant = PohBorderSubtle,
    error = PohDanger,
    onError = Color.White,
    errorContainer = PohDangerBg,
    onErrorContainer = PohDanger
)

private val PohShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun PohOrderTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PohDarkColorScheme,
        typography = PohTypography,
        shapes = PohShapes,
        content = content
    )
}
