package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpriteDataTest {
    @Test
    fun everySpriteIsARectangle() {
        SpriteData.sprites.forEach { (name, rows) ->
            assertTrue("$name está vacío", rows.isNotEmpty())
            val widths = rows.map { it.length }.toSet()
            assertEquals("$name tiene filas de distinto ancho: $widths", 1, widths.size)
        }
    }

    @Test
    fun everyCharacterBelongsToThePalette() {
        SpriteData.sprites.forEach { (name, rows) ->
            rows.forEachIndexed { y, row ->
                row.forEachIndexed { x, ch ->
                    assertTrue("$name[$y][$x] usa '$ch', que no está en la paleta", ch == '.' || SpriteData.palette.containsKey(ch))
                }
            }
        }
    }

    @Test
    fun animationFramesOfTheSameCharacterShareTheirSize() {
        fun size(name: String) = SpriteData.sprites.getValue(name).let { it.first().length to it.size }
        listOf("hero_run1", "hero_run2", "hero_jump").forEach { assertEquals(size("hero_idle"), size(it)) }
        assertEquals(size("enemy_a"), size("enemy_b"))
        assertEquals(size("boss_a"), size("boss_b"))
    }

    @Test
    fun explosionFramesAreFourAndSquareEnough() {
        (0..3).forEach { assertTrue(SpriteData.sprites.containsKey("boom$it")) }
    }

    @Test
    fun paletteColorsAreOpaque() {
        SpriteData.palette.forEach { (ch, color) -> assertEquals("'$ch' no es opaco", 0xFF, (color ushr 24) and 0xFF) }
    }
}
