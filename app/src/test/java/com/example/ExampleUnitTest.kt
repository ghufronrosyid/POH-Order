package com.example

import com.example.ui.icons.PohIcons
import com.example.ui.theme.PohBorderGlass
import com.example.ui.theme.PohBorderSubtle
import com.example.ui.theme.PohCardGradientBottom
import com.example.ui.theme.PohCardGradientTop
import com.example.ui.theme.PohCharcoalBg
import com.example.ui.theme.PohCharcoalDeep
import com.example.ui.theme.PohDanger
import com.example.ui.theme.PohGlassFill
import com.example.ui.theme.PohGlassInset
import com.example.ui.theme.PohInputBgFocused
import com.example.ui.theme.PohMapCanvasBg
import com.example.ui.theme.PohMint
import com.example.ui.theme.PohNeutralPillBg
import com.example.ui.theme.PohOnAccent
import com.example.ui.theme.PohSnackbarBg
import com.example.ui.theme.PohSurfaceElevated
import com.example.ui.theme.PohSwitchOffTrack
import com.example.ui.theme.PohTextPrimary
import com.example.ui.theme.PohTextSecondary
import com.example.ui.theme.PohThemeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun themeTokens_switchBetweenDarkAndLightWithoutError() {
        PohThemeState.setDarkModeForTest(true)
        val darkBg = PohCharcoalBg
        val darkText = PohTextPrimary
        val darkCardTop = PohCardGradientTop
        val darkMint = PohMint
        val darkInput = PohInputBgFocused

        PohThemeState.setDarkModeForTest(false)
        val lightBg = PohCharcoalBg
        val lightText = PohTextPrimary
        val lightCardTop = PohCardGradientTop
        val lightMint = PohMint
        val lightInput = PohInputBgFocused

        assertNotEquals(darkBg, lightBg)
        assertNotEquals(darkText, lightText)
        assertNotEquals(darkCardTop, lightCardTop)
        assertNotEquals(darkMint, lightMint)
        assertNotEquals(darkInput, lightInput)
        assertNotNull(PohCharcoalDeep)
        assertNotNull(PohSurfaceElevated)
        assertNotNull(PohGlassFill)
        assertNotNull(PohCardGradientBottom)
        assertNotNull(PohGlassInset)
        assertNotNull(PohSwitchOffTrack)
        assertNotNull(PohMapCanvasBg)
        assertNotNull(PohSnackbarBg)
        assertNotNull(PohNeutralPillBg)
        assertNotNull(PohBorderGlass)
        assertNotNull(PohBorderSubtle)
        assertNotNull(PohTextSecondary)
        assertNotNull(PohDanger)
        assertNotNull(PohOnAccent)

        // Restore default dark mode
        PohThemeState.setDarkModeForTest(true)
    }

    @Test
    fun themeToggleIcons_buildCleanly() {
        assertNotNull(PohIcons.Sun)
        assertNotNull(PohIcons.Moon)
        assertNotNull(PohIcons.Home)
        assertNotNull(PohIcons.Bell)
    }
}
