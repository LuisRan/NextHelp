package com.zeedatik.nexthelp

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SfxTest {
    private fun seconds(pcm: ShortArray) = pcm.size.toDouble() / SAMPLE_RATE
    private fun peak(pcm: ShortArray) = pcm.maxOf { abs(it.toInt()) }

    @Test
    fun everyEventHasAnAudibleSound() {
        SoundEvent.entries.forEach { event ->
            val pcm = Sfx.forEvent(event)

            assertTrue("$event está vacío", pcm.isNotEmpty())
            assertTrue("$event es casi inaudible", peak(pcm) > 3000)
        }
    }

    @Test
    fun noEffectLastsMoreThanAboutASecond() {
        SoundEvent.entries.forEach { assertTrue("$it dura demasiado", seconds(Sfx.forEvent(it)) <= 1.2) }
    }

    @Test
    fun shotsAreShortSoTheyCanBeSpammed() {
        listOf(SoundEvent.ShootPistol, SoundEvent.ShootShotgun, SoundEvent.ShootRay, SoundEvent.ShootGrenade).forEach {
            assertTrue("$it dura ${seconds(Sfx.forEvent(it))} s", seconds(Sfx.forEvent(it)) <= 0.3)
        }
    }

    @Test
    fun theBossExplosionIsLongerThanTheNormalOne() {
        assertTrue(Sfx.forEvent(SoundEvent.BigExplosion).size > Sfx.forEvent(SoundEvent.Explosion).size)
    }

    @Test
    fun noEffectClipsHard() {
        SoundEvent.entries.forEach { event ->
            val pcm = Sfx.forEvent(event)

            assertTrue("$event recorta", pcm.none { abs(it.toInt()) >= 32767 })
        }
    }

    @Test
    fun effectsAreDeterministic() {
        SoundEvent.entries.forEach { assertArrayEquals("$it", Sfx.forEvent(it), Sfx.forEvent(it)) }
    }

    @Test
    fun eachWeaponMapsToItsOwnShot() {
        assertEquals(SoundEvent.ShootPistol, shootEvent(0))
        assertEquals(SoundEvent.ShootShotgun, shootEvent(1))
        assertEquals(SoundEvent.ShootRay, shootEvent(2))
        assertEquals(SoundEvent.ShootGrenade, shootEvent(3))
        assertEquals(SoundEvent.ShootPistol, shootEvent(99))
    }
}
