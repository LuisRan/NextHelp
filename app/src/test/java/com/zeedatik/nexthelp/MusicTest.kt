package com.zeedatik.nexthelp

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MusicTest {
    @Test
    fun everyThemeHasEightBars() {
        MusicThemes.forEach { assertEquals(8, it.chords.size) }
    }

    @Test
    fun aStepIsASixteenthNote() {
        // 120 ppm: una negra dura 0.5 s y una semicorchea 0.125 s.
        assertEquals((SAMPLE_RATE * 0.125).toInt(), stepSamples(120))
    }

    @Test
    fun eachLoopHasExactlyTheLengthOfItsBars() {
        MusicThemes.indices.forEach { theme ->
            assertEquals(loopSamples(MusicThemes[theme]), buildMusic(theme).size)
        }
    }

    @Test
    fun tempoGrowsFromTheStreetToTheBoss() {
        assertTrue(MusicThemes[0].bpm < MusicThemes[1].bpm)
        assertTrue(MusicThemes[1].bpm < MusicThemes[2].bpm)
    }

    @Test
    fun everyThemeIsLoudAndNeverClips() {
        MusicThemes.indices.forEach { theme ->
            val pcm = buildMusic(theme)
            val peak = pcm.maxOf { abs(it.toInt()) }
            val clipped = pcm.count { abs(it.toInt()) >= 32767 }.toDouble() / pcm.size

            assertTrue("tema $theme muy bajo (pico $peak)", peak > 12000)
            assertTrue("tema $theme recorta ${clipped * 100}%", clipped == 0.0)
        }
    }

    @Test
    fun theMusicIsDeterministic() {
        MusicThemes.indices.forEach { assertArrayEquals(buildMusic(it), buildMusic(it)) }
    }

    @Test
    fun theThemesAreDifferentFromEachOther() {
        val a = buildMusic(0)
        val b = buildMusic(1)

        assertTrue(a.size != b.size || !a.contentEquals(b))
    }

    @Test
    fun anUnknownThemeFallsBackToAValidOne() {
        assertEquals(buildMusic(MusicThemes.lastIndex).size, buildMusic(99).size)
    }

    @Test
    fun theLoopSeamHasNoClick() {
        // Los sonidos que cruzan el final se enrollan al inicio, así que el salto entre la última y la primera muestra es pequeño.
        MusicThemes.indices.forEach { theme ->
            val pcm = buildMusic(theme)
            val seam = abs(pcm.first().toInt() - pcm.last().toInt())

            assertTrue("tema $theme: salto de $seam en el empalme", seam < 12000)
        }
    }

    @Test
    fun theMusicThemeFollowsTheStage() {
        assertEquals(0, musicThemeFor(ArcadeState(level = 1)))
        assertEquals(1, musicThemeFor(ArcadeState(level = 2)))
        assertEquals(1, musicThemeFor(ArcadeState(level = 3, bossSpawned = false)))
        assertEquals(2, musicThemeFor(ArcadeState(level = 3, bossSpawned = true)))
    }
}
