package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Reactive global Dark / Light glass theme controller persisted in SharedPreferences.
 * Initialized synchronously before setContent so frame 1 always renders with the saved theme
 * and zero DataStore lock contention at startup.
 */
object PohThemeState {
    private const val PREFS_NAME = "poh_theme_prefs"
    private const val KEY_IS_DARK = "poh_is_dark_mode_v1"

    var isDark by mutableStateOf(true)
        private set

    fun init(context: Context) {
        val saved = runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_IS_DARK, true)
        }.getOrDefault(true)
        isDark = saved
    }

    fun setDarkMode(context: Context, dark: Boolean) {
        isDark = dark
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_IS_DARK, dark)
                .apply()
        }
    }

    fun toggle(context: Context) {
        setDarkMode(context, !isDark)
    }

    internal fun setDarkModeForTest(dark: Boolean) {
        isDark = dark
    }
}

// ============================================================================
// Dark Glass Palette (Signature POH Order Dark Charcoal + Luminous Mint)
// ============================================================================
private val DarkPohCharcoalBg = Color(0xFF0B1210)
private val DarkPohCharcoalDeep = Color(0xFF070D0B)
private val DarkPohSurfaceElevated = Color(0xFF111C19)
private val DarkPohGlassFill = Color(0xCC13221E)
private val DarkPohGlassFillLight = Color(0xB8182C27)
private val DarkPohGlassNavFill = Color(0xE60F1D1A)
private val DarkPohCardGradientTop = Color(0xD4142622)
private val DarkPohCardGradientBottom = Color(0xC20E1B18)
private val DarkPohGlassInset = Color(0x8A0A1513)
private val DarkPohInputBgFocused = Color(0xAA0E1C19)
private val DarkPohInputBgUnfocused = Color(0x8A0E1C19)
private val DarkPohSwitchOffTrack = Color(0xFF1A2A26)
private val DarkPohMapCanvasBg = Color(0xFF0A1916)
private val DarkPohSnackbarBg = Color(0xEE112824)
private val DarkPohNeutralPillBg = Color(0x24FFFFFF)

private val DarkPohTealPrimary = Color(0xFF0D9488)
private val DarkPohTealAccent = Color(0xFF14B8A6)
private val DarkPohMint = Color(0xFF5EEAD4)
private val DarkPohMintSoft = Color(0xFF99F6E4)

private val DarkPohBorderGlass = Color(0x2E5EEAD4)
private val DarkPohBorderSubtle = Color(0x1AFFFFFF)

private val DarkPohTextPrimary = Color(0xFFF0FDF9)
private val DarkPohTextSecondary = Color(0xFF9FB5AE)
private val DarkPohTextMuted = Color(0xFF6B847C)

private val DarkPohSuccess = Color(0xFF10B981)
private val DarkPohSuccessBg = Color(0x2610B981)
private val DarkPohWarning = Color(0xFFF59E0B)
private val DarkPohWarningBg = Color(0x26F59E0B)
private val DarkPohDanger = Color(0xFFF43F5E)
private val DarkPohDangerBg = Color(0x26F43F5E)
private val DarkPohInfo = Color(0xFF38BDF8)
private val DarkPohInfoBg = Color(0x2638BDF8)
private val DarkPohPurple = Color(0xFFA78BFA)
private val DarkPohPurpleBg = Color(0x26A78BFA)

// ============================================================================
// Light Glass Palette (Frosted Alabaster-Mint + Deep Teal Contrast)
// ============================================================================
private val LightPohCharcoalBg = Color(0xFFF1F7F5)
private val LightPohCharcoalDeep = Color(0xFFFFFFFF)
private val LightPohSurfaceElevated = Color(0xFFFFFFFF)
private val LightPohGlassFill = Color(0xEBFFFFFF)
private val LightPohGlassFillLight = Color(0xF2E6F2EE)
private val LightPohGlassNavFill = Color(0xF5FFFFFF)
private val LightPohCardGradientTop = Color(0xFAFFFFFF)
private val LightPohCardGradientBottom = Color(0xEDF3FAF7)
private val LightPohGlassInset = Color(0xFFE3EFEA)
private val LightPohInputBgFocused = Color(0xFFFFFFFF)
private val LightPohInputBgUnfocused = Color(0xE6EAF4F0)
private val LightPohSwitchOffTrack = Color(0xFFCBDAD5)
private val LightPohMapCanvasBg = Color(0xFFDEF0EB)
private val LightPohSnackbarBg = Color(0xFAFFFFFF)
private val LightPohNeutralPillBg = Color(0x160F2924)

private val LightPohTealPrimary = Color(0xFF0D9488)
private val LightPohTealAccent = Color(0xFF0F766E)
private val LightPohMint = Color(0xFF0D9488)
private val LightPohMintSoft = Color(0xFF0F766E)

private val LightPohBorderGlass = Color(0x3B0D9488)
private val LightPohBorderSubtle = Color(0x1F0F2924)

private val LightPohTextPrimary = Color(0xFF0C1F1C)
private val LightPohTextSecondary = Color(0xFF415D56)
private val LightPohTextMuted = Color(0xFF637E77)

private val LightPohSuccess = Color(0xFF059669)
private val LightPohSuccessBg = Color(0x1F059669)
private val LightPohWarning = Color(0xFFD97706)
private val LightPohWarningBg = Color(0x22D97706)
private val LightPohDanger = Color(0xFFE11D48)
private val LightPohDangerBg = Color(0x1EE11D48)
private val LightPohInfo = Color(0xFF0284C7)
private val LightPohInfoBg = Color(0x1F0284C7)
private val LightPohPurple = Color(0xFF7C3AED)
private val LightPohPurpleBg = Color(0x1E7C3AED)

// ============================================================================
// Reactive Semantic Design Tokens (Automatically adapt to Dark / Light Mode)
// ============================================================================
val PohCharcoalBg: Color get() = if (PohThemeState.isDark) DarkPohCharcoalBg else LightPohCharcoalBg
val PohCharcoalDeep: Color get() = if (PohThemeState.isDark) DarkPohCharcoalDeep else LightPohCharcoalDeep
val PohSurfaceElevated: Color get() = if (PohThemeState.isDark) DarkPohSurfaceElevated else LightPohSurfaceElevated
val PohGlassFill: Color get() = if (PohThemeState.isDark) DarkPohGlassFill else LightPohGlassFill
val PohGlassFillLight: Color get() = if (PohThemeState.isDark) DarkPohGlassFillLight else LightPohGlassFillLight
val PohGlassNavFill: Color get() = if (PohThemeState.isDark) DarkPohGlassNavFill else LightPohGlassNavFill
val PohCardGradientTop: Color get() = if (PohThemeState.isDark) DarkPohCardGradientTop else LightPohCardGradientTop
val PohCardGradientBottom: Color get() = if (PohThemeState.isDark) DarkPohCardGradientBottom else LightPohCardGradientBottom
val PohGlassInset: Color get() = if (PohThemeState.isDark) DarkPohGlassInset else LightPohGlassInset
val PohInputBgFocused: Color get() = if (PohThemeState.isDark) DarkPohInputBgFocused else LightPohInputBgFocused
val PohInputBgUnfocused: Color get() = if (PohThemeState.isDark) DarkPohInputBgUnfocused else LightPohInputBgUnfocused
val PohSwitchOffTrack: Color get() = if (PohThemeState.isDark) DarkPohSwitchOffTrack else LightPohSwitchOffTrack
val PohMapCanvasBg: Color get() = if (PohThemeState.isDark) DarkPohMapCanvasBg else LightPohMapCanvasBg
val PohSnackbarBg: Color get() = if (PohThemeState.isDark) DarkPohSnackbarBg else LightPohSnackbarBg
val PohNeutralPillBg: Color get() = if (PohThemeState.isDark) DarkPohNeutralPillBg else LightPohNeutralPillBg
val PohOnAccent: Color = Color.White

val PohTealPrimary: Color get() = if (PohThemeState.isDark) DarkPohTealPrimary else LightPohTealPrimary
val PohTealAccent: Color get() = if (PohThemeState.isDark) DarkPohTealAccent else LightPohTealAccent
val PohMint: Color get() = if (PohThemeState.isDark) DarkPohMint else LightPohMint
val PohMintSoft: Color get() = if (PohThemeState.isDark) DarkPohMintSoft else LightPohMintSoft

val PohBorderGlass: Color get() = if (PohThemeState.isDark) DarkPohBorderGlass else LightPohBorderGlass
val PohBorderSubtle: Color get() = if (PohThemeState.isDark) DarkPohBorderSubtle else LightPohBorderSubtle

val PohTextPrimary: Color get() = if (PohThemeState.isDark) DarkPohTextPrimary else LightPohTextPrimary
val PohTextSecondary: Color get() = if (PohThemeState.isDark) DarkPohTextSecondary else LightPohTextSecondary
val PohTextMuted: Color get() = if (PohThemeState.isDark) DarkPohTextMuted else LightPohTextMuted

val PohSuccess: Color get() = if (PohThemeState.isDark) DarkPohSuccess else LightPohSuccess
val PohSuccessBg: Color get() = if (PohThemeState.isDark) DarkPohSuccessBg else LightPohSuccessBg
val PohWarning: Color get() = if (PohThemeState.isDark) DarkPohWarning else LightPohWarning
val PohWarningBg: Color get() = if (PohThemeState.isDark) DarkPohWarningBg else LightPohWarningBg
val PohDanger: Color get() = if (PohThemeState.isDark) DarkPohDanger else LightPohDanger
val PohDangerBg: Color get() = if (PohThemeState.isDark) DarkPohDangerBg else LightPohDangerBg
val PohInfo: Color get() = if (PohThemeState.isDark) DarkPohInfo else LightPohInfo
val PohInfoBg: Color get() = if (PohThemeState.isDark) DarkPohInfoBg else LightPohInfoBg
val PohPurple: Color get() = if (PohThemeState.isDark) DarkPohPurple else LightPohPurple
val PohPurpleBg: Color get() = if (PohThemeState.isDark) DarkPohPurpleBg else LightPohPurpleBg
