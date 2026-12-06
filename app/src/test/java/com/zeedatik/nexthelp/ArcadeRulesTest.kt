package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcadeRulesTest {
    @Test
    fun jumpWorksFromTheGround() {
        val result = startJump(ArcadeState(running = true, jump = 0f))

        assertEquals(JUMP_IMPULSE, result.jump, 0f)
    }

    @Test
    fun jumpIsIgnoredWhileInTheAir() {
        val airborne = ArcadeState(running = true, jump = .1f)

        assertFalse(canJump(airborne))
        assertEquals(airborne, startJump(airborne))
    }

    @Test
    fun jumpIsIgnoredWhenTheGameIsNotRunning() {
        val idle = ArcadeState(running = false)

        assertEquals(idle, startJump(idle))
    }

    @Test
    fun eachWeaponCreatesItsOwnProjectiles() {
        assertEquals(1, bulletsForWeapon(0, .2f).size)
        assertEquals(3, bulletsForWeapon(1, .2f).size)
        assertEquals(2, bulletsForWeapon(2, .2f).single().weapon)
        assertEquals(.2f, bulletsForWeapon(3, .2f).single().blastRadius, 0f)
    }

    @Test
    fun fireAddsProjectilesBelowTheLimit() {
        val result = fire(ArcadeState(running = true, weapon = 1))

        assertEquals(3, result.bullets.size)
    }

    @Test
    fun fireIsRejectedAtTheProjectileLimit() {
        val full = ArcadeState(running = true, weapon = 0, bullets = List(MAX_ACTIVE_BULLETS) { PixelBullet(.5f, .64f) })

        val result = fire(full)

        assertEquals(MAX_ACTIVE_BULLETS, result.bullets.size)
        assertTrue(result.message.contains("Recargando"))
    }

    @Test
    fun shotgunCountsThreeAgainstTheLimit() {
        val almostFull = ArcadeState(running = true, weapon = 1, bullets = List(MAX_ACTIVE_BULLETS - 2) { PixelBullet(.5f, .64f) })

        assertEquals(almostFull.bullets.size, fire(almostFull).bullets.size)
    }

    @Test
    fun fireDoesNothingWhenNotRunning() {
        val idle = ArcadeState(running = false)

        assertEquals(idle, fire(idle))
    }

    @Test
    fun bulletsAdvanceByTheirSpeed() {
        val result = advanceBullets(listOf(PixelBullet(x = .30f, y = .76f, speed = .05f)))

        assertEquals(.35f, result.single().x, 0.0001f)
    }

    @Test
    fun bulletsDisappearBeyondTheirRange() {
        val result = advanceBullets(listOf(PixelBullet(x = BULLET_MAX_X - .01f, y = .76f, speed = .05f)))

        assertTrue(result.isEmpty())
    }
}
