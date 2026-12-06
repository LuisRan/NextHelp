package com.zeedatik.nexthelp

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ChiptuneSynthTest {
    private fun signChanges(samples: FloatArray, from: Int = 0, to: Int = samples.size): Int {
        var count = 0
        for (i in from + 1 until to) if ((samples[i] >= 0f) != (samples[i - 1] >= 0f)) count++
        return count
    }

    @Test
    fun midiNotesMatchTheTuningStandard() {
        assertEquals(440.0, midiFrequency(69), 0.001)
        assertEquals(880.0, midiFrequency(81), 0.001)
        assertEquals(220.0, midiFrequency(57), 0.001)
        assertEquals(261.63, midiFrequency(60), 0.01)
    }

    @Test
    fun theToneHasTheRequestedLength() {
        assertEquals(SAMPLE_RATE / 2, renderTone(Wave.Square, 440.0, 440.0, 0.5, 1f).size)
    }

    @Test
    fun squareTriangleAndSineOscillateAtTheRequestedPitch() {
        listOf(Wave.Square, Wave.Triangle, Wave.Sine).forEach { wave ->
            val tone = renderTone(wave, 440.0, 440.0, 1.0, 1f, decayPower = 0.0)

            // Dos cambios de signo por periodo: 440 Hz durante 1 s son unos 880.
            assertEquals("$wave", 880.0, signChanges(tone).toDouble(), 3.0)
        }
    }

    @Test
    fun theOutputNeverExceedsTheVolume() {
        val tone = renderTone(Wave.Square, 300.0, 3000.0, 0.3, 0.4f)

        assertTrue(tone.maxOf { abs(it) } <= 0.4f + 1e-6f)
        assertTrue(tone.maxOf { abs(it) } > 0.2f)
    }

    @Test
    fun theEnvelopeStartsAtZeroAndFades() {
        val tone = renderTone(Wave.Square, 440.0, 440.0, 0.5, 1f, decayPower = 1.5)
        val half = tone.size / 2

        assertTrue(abs(tone[0]) < 0.1f)
        assertTrue(tone.take(half).sumOf { abs(it).toDouble() } > tone.drop(half).sumOf { abs(it).toDouble() })
    }

    @Test
    fun anUpwardSweepRaisesThePitch() {
        val tone = renderTone(Wave.Square, 300.0, 3000.0, 0.4, 1f, decayPower = 0.0)
        val q = tone.size / 4

        assertTrue(signChanges(tone, 3 * q, tone.size) > 2 * signChanges(tone, 0, q))
    }

    @Test
    fun noiseIsDeterministicForTheSameSeed() {
        val a = renderTone(Wave.Noise, 0.0, 0.0, 0.2, 1f, seed = 7)
        val b = renderTone(Wave.Noise, 0.0, 0.0, 0.2, 1f, seed = 7)

        assertArrayEquals(a, b, 0f)
    }

    @Test
    fun differentSeedsGiveDifferentNoise() {
        val a = renderTone(Wave.Noise, 0.0, 0.0, 0.2, 1f, seed = 7)
        val b = renderTone(Wave.Noise, 0.0, 0.0, 0.2, 1f, seed = 8)

        assertFalse(a.contentEquals(b))
    }

    @Test
    fun noiseIsNotSilentAndChangesSign() {
        val noise = renderTone(Wave.Noise, 0.0, 0.0, 0.2, 1f, decayPower = 0.0)

        assertTrue(signChanges(noise) > 100)
    }

    @Test
    fun pcmConversionClipsInsteadOfOverflowing() {
        val pcm = toPcm(floatArrayOf(2f, -2f, 0f, 0.5f))

        assertEquals(32767, pcm[0].toInt())
        assertEquals(-32767, pcm[1].toInt())
        assertEquals(0, pcm[2].toInt())
        assertEquals(16383, pcm[3].toInt())
    }

    @Test
    fun mixingWrapsAroundTheEndOfTheBuffer() {
        val target = FloatArray(4)

        mixInto(target, floatArrayOf(1f, 2f, 3f), offset = 3)

        assertArrayEquals(floatArrayOf(2f, 3f, 0f, 1f), target, 0f)
    }

    @Test
    fun mixingSumsOverlappingVoices() {
        val target = floatArrayOf(1f, 1f)

        mixInto(target, floatArrayOf(0.5f, 0.25f), offset = 0)

        assertArrayEquals(floatArrayOf(1.5f, 1.25f), target, 0f)
    }

    @Test
    fun softClipNeverExceedsFullScale() {
        val out = softClip(floatArrayOf(0f, 0.5f, 1f, 3f, -3f, 10f))

        assertTrue(out.all { abs(it) <= 1f })
        assertTrue(out[2] < 0.9f)
    }

    @Test
    fun softClipKeepsTheSignAndIsMonotonic() {
        val out = softClip(floatArrayOf(-2f, -1f, -0.2f, 0f, 0.2f, 1f, 2f))

        assertEquals(listOf(-1, -1, -1, 0, 1, 1, 1), out.map { Math.signum(it).toInt() })
        assertTrue(out.toList() == out.sorted())
    }

    @Test
    fun softClipIsAlmostTransparentForQuietSounds() {
        val out = softClip(floatArrayOf(0.05f))

        assertEquals(0.05f * 1.1f, out[0], 0.001f)
    }
}
