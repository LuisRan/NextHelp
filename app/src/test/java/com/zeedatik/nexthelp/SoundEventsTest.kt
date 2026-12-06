package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundEventsTest {
    private val base = ArcadeState(running = true)

    @Test
    fun anIdenticalStateMakesNoSound() {
        assertTrue(soundEvents(base, base).isEmpty())
    }

    @Test
    fun firingPlaysTheSoundOfTheCurrentWeapon() {
        val fired = base.copy(weapon = 1, shotFlash = 2, bullets = listOf(PixelBullet(.4f, .76f)))

        assertEquals(listOf(SoundEvent.ShootShotgun), soundEvents(base.copy(weapon = 1), fired))
    }

    @Test
    fun aRejectedShotMakesNoSound() {
        val rejected = base.copy(message = "Recargando")

        assertTrue(soundEvents(base, rejected).isEmpty())
    }

    @Test
    fun aFreshExplosionPlaysOnceWhileItsAgingDoesNot() {
        val boom = base.copy(explosions = listOf(Explosion(.7f, age = 0)))
        val aging = base.copy(explosions = listOf(Explosion(.7f, age = 1)))

        assertEquals(listOf(SoundEvent.Explosion), soundEvents(base, boom))
        assertTrue(soundEvents(boom, aging).isEmpty())
    }

    @Test
    fun aBossExplosionIsTheBigOne() {
        val boom = base.copy(explosions = listOf(Explosion(.7f, age = 0, big = true)))

        assertEquals(listOf(SoundEvent.BigExplosion), soundEvents(base, boom))
    }

    @Test
    fun losingALifePlaysHurt() {
        assertEquals(listOf(SoundEvent.Hurt), soundEvents(base, base.copy(lives = 2)))
    }

    @Test
    fun theFinalHitPlaysGameOverAndNotHurt() {
        val dead = base.copy(lives = 0, running = false, finished = true)

        assertEquals(listOf(SoundEvent.GameOver), soundEvents(base.copy(lives = 1), dead))
    }

    @Test
    fun startingAJumpPlaysJumpOnlyOnce() {
        val up = base.copy(jump = .24f)
        val rising = base.copy(jump = .20f)

        assertEquals(listOf(SoundEvent.Jump), soundEvents(base, up))
        assertTrue(soundEvents(up, rising).isEmpty())
    }

    @Test
    fun changingWeaponPlaysSwitch() {
        assertEquals(listOf(SoundEvent.Switch), soundEvents(base, base.copy(weapon = 2)))
    }

    @Test
    fun theBossAppearingAndTheNextStageHaveTheirOwnSounds() {
        assertEquals(listOf(SoundEvent.Boss), soundEvents(base, base.copy(bossSpawned = true)))
        assertEquals(listOf(SoundEvent.LevelUp), soundEvents(base, base.copy(level = 2)))
    }

    @Test
    fun comboJinglePlaysFromTheThirdLinkOn() {
        assertTrue(soundEvents(base.copy(combo = 1), base.copy(combo = 2)).isEmpty())
        assertEquals(listOf(SoundEvent.ComboUp), soundEvents(base.copy(combo = 2), base.copy(combo = 3)))
        assertTrue(soundEvents(base.copy(combo = 4), base.copy(combo = 1)).isEmpty())
    }
}
