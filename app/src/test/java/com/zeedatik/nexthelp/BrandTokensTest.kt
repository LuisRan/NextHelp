package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandTokensTest {
    private val aa = 4.5

    @Test
    fun contrastOfBlackOnWhiteIsTwentyOne() {
        assertEquals(21.0, contrastRatio(0xFF000000, 0xFFFFFFFF), 0.01)
    }

    @Test
    fun contrastIsSymmetric() {
        assertEquals(contrastRatio(0xFF1E2026, 0xFFF8F6EF), contrastRatio(0xFFF8F6EF, 0xFF1E2026), 0.0001)
    }

    @Test
    fun lightInkOnGroundMeetsAAAndMatchesTheKit() {
        // El kit documenta 15.1:1 para el carbón sobre marfil.
        assertEquals(15.1, contrastRatio(LightPalette.ink, LightPalette.ground), 0.2)
    }

    @Test
    fun lightTextPairsMeetAA() {
        val p = LightPalette
        assertTrue(contrastRatio(p.ink, p.ground) >= aa)
        assertTrue(contrastRatio(p.ink, p.groundRaised) >= aa)
        assertTrue(contrastRatio(p.inkSoft, p.ground) >= aa)
        assertTrue(contrastRatio(p.inkSoft, p.groundRaised) >= aa)
        assertTrue(contrastRatio(p.onAction, p.action) >= aa)
        assertTrue(contrastRatio(p.onAction, p.actionHover) >= aa)
        assertTrue(contrastRatio(p.onField, p.field) >= aa)
        assertTrue(contrastRatio(p.onFieldSoft, p.field) >= aa)
        assertTrue(contrastRatio(p.onFieldSoft, p.fieldDeep) >= aa)
    }

    @Test
    fun paletteHasNoAccentColor() {
        // Todos los colores son neutros cálidos o carbón: el canal azul nunca supera al rojo por más de 0x14.
        val p = LightPalette
        listOf(p.ground, p.groundRaised, p.ink, p.inkSoft, p.actionHover, p.fieldDeep, p.onFieldSoft).forEach { c ->
            val r = ((c shr 16) and 0xFF).toInt()
            val b = (c and 0xFF).toInt()
            assertTrue("0x${c.toString(16)} se aleja del gris", b - r <= 0x14 && r - b <= 0x14 || r <= 0x30)
        }
    }

    // ── Modo oscuro ──────────────────────────────────────────────────────────

    @Test
    fun darkTextPairsMeetAA() {
        val p = DarkPalette
        assertTrue(contrastRatio(p.ink, p.ground) >= aa)
        assertTrue(contrastRatio(p.ink, p.groundRaised) >= aa)
        assertTrue(contrastRatio(p.inkSoft, p.ground) >= aa)
        assertTrue(contrastRatio(p.inkSoft, p.groundRaised) >= aa)
        assertTrue(contrastRatio(p.onAction, p.action) >= aa)
        assertTrue(contrastRatio(p.onAction, p.actionHover) >= aa)
        assertTrue(contrastRatio(p.onField, p.field) >= aa)
        assertTrue(contrastRatio(p.onFieldSoft, p.field) >= aa)
        assertTrue(contrastRatio(p.onFieldSoft, p.fieldDeep) >= aa)
    }

    @Test
    fun darkPaletteHasNoAccentColor() {
        val p = DarkPalette
        listOf(p.ground, p.groundRaised, p.ink, p.inkSoft, p.actionHover, p.fieldDeep, p.onFieldSoft).forEach { c ->
            val r = ((c shr 16) and 0xFF).toInt()
            val b = (c and 0xFF).toInt()
            assertTrue("0x${c.toString(16)} se aleja del gris", b - r <= 0x14 && r - b <= 0x14 || r <= 0x30)
        }
    }

    @Test
    fun darkPaletteInvertsTheLightOne() {
        assertEquals(LightPalette.ground, DarkPalette.ink)
        assertEquals(LightPalette.ink, DarkPalette.ground)
        assertEquals(LightPalette.onField, DarkPalette.field)
    }

    @Test
    fun systemModeFollowsTheDevice() {
        assertTrue(resolveDark(ThemeMode.System, systemDark = true))
        assertTrue(!resolveDark(ThemeMode.System, systemDark = false))
    }

    @Test
    fun explicitModesIgnoreTheDevice() {
        assertTrue(!resolveDark(ThemeMode.Light, systemDark = true))
        assertTrue(resolveDark(ThemeMode.Dark, systemDark = false))
    }

    @Test
    fun savedThemeNameIsReadBack() {
        ThemeMode.entries.forEach { assertEquals(it, ThemeMode.fromName(it.name)) }
    }

    @Test
    fun missingOrUnknownThemeNameFallsBackToSystem() {
        assertEquals(ThemeMode.System, ThemeMode.fromName(null))
        assertEquals(ThemeMode.System, ThemeMode.fromName(""))
        assertEquals(ThemeMode.System, ThemeMode.fromName("dark"))
    }
}
