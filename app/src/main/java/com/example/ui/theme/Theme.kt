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
    primary = Color(0xFF14B8A6),
    onPrimary = Color(0xFF070D0B),
    primaryContainer = Color(0xFF0D9488),
    onPrimaryContainer = Color(0xFFF0FDF9),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF070D0B),
    secondaryContainer = Color(0xB8182C27),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF070D0B),
    background = Color(0xFF0B1210),
    onBackground = Color(0xFFF0FDF9),
    surface = Color(0xFF111C19),
    onSurface = Color(0xFFF0FDF9),
    surfaceVariant = Color(0xCC13221E),
    onSurfaceVariant = Color(0xFF9FB5AE),
    outline = Color(0x2E5EEAD4),
    outlineVariant = Color(0x1AFFFFFF),
    error = Color(0xFFF43F5E),
    onError = Color.White,
    errorContainer = Color(0x26F43F5E),
    onErrorContainer = Color(0xFFF43F5E)
)

private fun buildPohLightColorScheme() = lightColorScheme(
    primary = Color(0xFF0D9488),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF0C1F1C),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F2EE),
    onSecondaryContainer = Color(0xFF0F766E),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    background = Color(0xFFF1F7F5),
    onBackground = Color(0xFF0C1F1C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0C1F1C),
    surfaceVariant = Color(0xFFE6F2EE),
    onSurfaceVariant = Color(0xFF415D56),
    outline = Color(0x3B0D9488),
    outlineVariant = Color(0x1F0F2924),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0x1EE11D48),
    onErrorContainer = Color(0xFFE11D48)
)

private val PohDarkColorScheme = buildPohDarkColorScheme()
private val PohLightColorScheme = buildPohLightColorScheme()

private val PohShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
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
