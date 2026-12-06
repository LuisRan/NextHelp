package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcadeEffectsTest {
    @Test
    fun explosionsAgeOneStepAtATime() {
        val result = advanceExplosions(listOf(Explosion(.5f, age = 2)))

        assertEquals(3, result.single().age)
    }

    @Test
    fun explosionsDisappearAfterTheirLastFrame() {
        val last = Explosion(.5f, age = EXPLOSION_TICKS - 1)

        assertTrue(advanceExplosions(listOf(last)).isEmpty())
    }

    @Test
    fun explosionFramesCoverTheFourSprites() {
        assertEquals(0, explosionFrame(0))
        assertEquals(1, explosionFrame(2))
        assertEquals(2, explosionFrame(4))
        assertEquals(3, explosionFrame(7))
        assertEquals(3, explosionFrame(99))
    }

    @Test
    fun heroIdlesWhenTheGameIsNotRunning() {
        assertEquals("hero_idle", heroSprite(running = false, jump = 0f, distance = 3f))
    }

    @Test
    fun heroUsesTheJumpFrameInTheAir() {
        assertEquals("hero_jump", heroSprite(running = true, jump = .1f, distance = 3f))
    }

    @Test
    fun heroAlternatesRunFramesOnTheGround() {
        val first = heroSprite(true, 0f, 0f)
        val second = heroSprite(true, 0f, RUN_FRAME_SECONDS + 0.01f)

        assertEquals("hero_run1", first)
        assertEquals("hero_run2", second)
    }

    @Test
    fun enemiesDoNotAllWalkInSync() {
        val a = enemySprite(1f, x = .5f)
        val b = enemySprite(1f, x = .5f + 1f / 12f)

        assertNotEquals(a, b)
    }

    @Test
    fun enemyFrameIsValidEvenAtNegativeDistance() {
        assertTrue(enemySprite(0f, x = -2f) in setOf("enemy_a", "enemy_b"))
    }

    @Test
    fun bossAlternatesItsTwoFrames() {
        assertEquals("boss_a", bossSprite(0f))
        assertEquals("boss_b", bossSprite(0.41f))
    }

    @Test
    fun everyWeaponHasABulletSprite() {
        (0..3).forEach { assertTrue(SpriteData.sprites.containsKey(bulletSprite(it))) }
    }

    @Test
    fun everySpriteUsedByTheAnimationExists() {
        val used = listOf(
            heroSprite(false, 0f, 0f), heroSprite(true, .1f, 0f), heroSprite(true, 0f, 0f), heroSprite(true, 0f, .13f),
            enemySprite(0f, 0f), enemySprite(.2f, 0f), bossSprite(0f), bossSprite(.5f)
        )
        used.forEach { assertTrue("$it no existe", SpriteData.sprites.containsKey(it)) }
    }
}
