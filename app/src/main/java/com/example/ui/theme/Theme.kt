package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private fun buildPohDarkColorScheme() = darkColorScheme(
    primary = Color(0xFF22C55E),
    onPrimary = Color(0xFF03100B),
    primaryContainer = Color(0xFF16A34A),
    onPrimaryContainer = Color(0xFFF0FDF9),
    secondary = Color(0xFF86EFAC),
    onSecondary = Color(0xFF03100B),
    secondaryContainer = Color(0x7A1D5C43),
    onSecondaryContainer = Color(0xFFBBF7D0),
    tertiary = Color(0xFF4ADE80),
    onTertiary = Color(0xFF03100B),
    background = Color(0xFF061711),
    onBackground = Color(0xFFF0FDF9),
    surface = Color(0xB8123528),
    onSurface = Color(0xFFF0FDF9),
    surfaceVariant = Color(0x8A174536),
    onSurfaceVariant = Color(0xFFB7D8C4),
    outline = Color(0x6686EFAC),
    outlineVariant = Color(0x33BBF7D0),
    error = Color(0xFFF43F5E),
    onError = Color.White,
    errorContainer = Color(0x26F43F5E),
    onErrorContainer = Color(0xFFF43F5E)
)

private fun buildPohLightColorScheme() = lightColorScheme(
    primary = Color(0xFF16A34A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBBF7D0),
    onPrimaryContainer = Color(0xFF0C1F1C),
    secondary = Color(0xFF15803D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF166534),
    tertiary = Color(0xFF22C55E),
    onTertiary = Color.White,
    background = Color(0xFFE7F7EC),
    onBackground = Color(0xFF0C1F1C),
    surface = Color(0xD9FFFFFF),
    onSurface = Color(0xFF0C1F1C),
    surfaceVariant = Color(0xA8DFF7E6),
    onSurfaceVariant = Color(0xFF415D56),
    outline = Color(0x6622C55E),
    outlineVariant = Color(0x3316602D),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0x1EE11D48),
    onErrorContainer = Color(0xFFE11D48)
)

private val PohDarkColorScheme = buildPohDarkColorScheme()
private val PohLightColorScheme = buildPohLightColorScheme()

private val PohShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun PohOrderTheme(
    darkTheme: Boolean = PohThemeState.isDark,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) PohDarkColorScheme else PohLightColorScheme,
        typography = PohTypography,
        shapes = PohShapes,
        content = content
    )
}
