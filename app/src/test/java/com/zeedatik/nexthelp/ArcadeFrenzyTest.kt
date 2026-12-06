package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ArcadeFrenzyTest {
    // ── Combo ────────────────────────────────────────────────────────────────

    @Test
    fun theFirstKillStartsTheComboWithoutBonus() {
        val r = applyCombo(combo = 1, timer = 0f, killed = 1, gained = 10, dt = .05f)

        assertEquals(1, r.combo)
        assertEquals(COMBO_WINDOW_SECONDS, r.timer, 0f)
        assertEquals(0, r.bonus)
    }

    @Test
    fun chainingKillsInsideTheWindowRaisesTheComboAndAddsBonus() {
        val r = applyCombo(combo = 2, timer = 1f, killed = 1, gained = 10, dt = .05f)

        assertEquals(3, r.combo)
        assertEquals(20, r.bonus)
    }

    @Test
    fun comboNeverPassesTheMaximum() {
        val r = applyCombo(combo = MAX_COMBO, timer = 1f, killed = 3, gained = 30, dt = .05f)

        assertEquals(MAX_COMBO, r.combo)
        assertEquals(30 * (MAX_COMBO - 1), r.bonus)
    }

    @Test
    fun severalKillsInOneStepCountTogether() {
        val r = applyCombo(combo = 1, timer = 1f, killed = 2, gained = 20, dt = .05f)

        assertEquals(3, r.combo)
        assertEquals(40, r.bonus)
    }

    @Test
    fun theTimerCountsDownWhenNothingDies() {
        val r = applyCombo(combo = 3, timer = 1f, killed = 0, gained = 0, dt = .05f)

        assertEquals(.95f, r.timer, 0.0001f)
        assertEquals(3, r.combo)
        assertEquals(0, r.bonus)
    }

    @Test
    fun theComboResetsWhenTheWindowExpires() {
        val r = applyCombo(combo = 4, timer = .03f, killed = 0, gained = 0, dt = .05f)

        assertEquals(0f, r.timer, 0f)
        assertEquals(1, r.combo)
    }

    // ── Enemigos ─────────────────────────────────────────────────────────────

    @Test
    fun runnersAreFasterAndTanksSlowerThanNormalEnemies() {
        assertTrue(enemySpeed(ENEMY_RUNNER, 1) > enemySpeed(ENEMY_NORMAL, 1))
        assertTrue(enemySpeed(ENEMY_TANK, 1) < enemySpeed(ENEMY_NORMAL, 1))
    }

    @Test
    fun enemiesGetFasterEachCycle() {
        assertTrue(enemySpeed(ENEMY_NORMAL, 3) > enemySpeed(ENEMY_NORMAL, 1))
    }

    @Test
    fun tanksTakeThreeHitsAndRunnersOne() {
        assertEquals(3, enemyHp(ENEMY_TANK, 1, 0.9f))
        assertEquals(1, enemyHp(ENEMY_RUNNER, 9, 0.0f))
    }

    @Test
    fun normalEnemiesOnlyGetExtraLifeInHighCyclesAndOnALowRoll() {
        assertEquals(1, enemyHp(ENEMY_NORMAL, 4, 0.1f))
        assertEquals(2, enemyHp(ENEMY_NORMAL, 5, 0.1f))
        assertEquals(1, enemyHp(ENEMY_NORMAL, 5, 0.5f))
    }

    @Test
    fun theFirstStageOnlySpawnsNormalEnemiesAndRunners() {
        assertEquals(ENEMY_RUNNER, pickEnemyType(0.05f, level = 1, cycle = 1))
        assertEquals(ENEMY_NORMAL, pickEnemyType(0.5f, level = 1, cycle = 1))
        assertEquals(ENEMY_NORMAL, pickEnemyType(0.99f, level = 1, cycle = 1))
    }

    @Test
    fun tanksAppearFromTheSecondStage() {
        assertEquals(ENEMY_TANK, pickEnemyType(0.99f, level = 2, cycle = 1))
    }

    @Test
    fun spawnIntervalShrinksButHasAFloor() {
        assertTrue(spawnInterval(3) < spawnInterval(1))
        assertEquals(.45f, spawnInterval(60), 0f)
    }

    // ── Disparo automático ───────────────────────────────────────────────────

    @Test
    fun theFastestWeaponIsThePistolAndTheSlowestTheGrenade() {
        assertTrue(fireIntervalMs(0) < fireIntervalMs(2))
        assertTrue(fireIntervalMs(2) < fireIntervalMs(1))
        assertTrue(fireIntervalMs(1) < fireIntervalMs(3))
    }

    // ── Impacto ──────────────────────────────────────────────────────────────

    @Test
    fun takingDamageShakesTheScreenHard() {
        assertEquals(8, nextShake(0, emptyList(), hit = true))
    }

    @Test
    fun killingABossShakesEvenHarder() {
        assertEquals(12, nextShake(0, listOf(PixelEnemy(.7f, boss = true)), hit = false))
    }

    @Test
    fun anyKillGivesAShortShake() {
        assertEquals(3, nextShake(0, listOf(PixelEnemy(.7f)), hit = false))
    }

    @Test
    fun theShakeFadesOneStepAtATime() {
        assertEquals(4, nextShake(5, emptyList(), hit = false))
        assertEquals(0, nextShake(0, emptyList(), hit = false))
    }

    @Test
    fun noShakeMeansNoOffset() {
        assertEquals(0f to 0f, shakeOffset(0, 12f))
    }

    @Test
    fun theOffsetStaysInsideItsAmplitude() {
        for (d in 0..200) {
            val (dx, dy) = shakeOffset(12, d / 10f)
            assertTrue(abs(dx) <= 3.5f + 0.001f && abs(dy) <= 3.5f + 0.001f)
        }
    }

    @Test
    fun theHeroBlinksOnlyWhileInvulnerable() {
        assertTrue(heroVisible(0))
        assertFalse(heroVisible(3))
        assertTrue(heroVisible(6))
    }

    // ── Vida de los enemigos ─────────────────────────────────────────────────

    @Test
    fun anEnemyWithTwoLifeSurvivesOneBullet() {
        val result = resolveShots(listOf(PixelEnemy(x = .5f, hp = 2)), listOf(PixelBullet(.5f, .76f)), initialScore = 0)

        assertEquals(1, result.enemies.single().hp)
        assertEquals(0, result.score)
        assertTrue(result.kills.isEmpty())
    }

    @Test
    fun aTankDiesOnTheThirdBullet() {
        var enemies = listOf(PixelEnemy(x = .5f, hp = 3, type = ENEMY_TANK))
        var score = 0
        repeat(3) {
            val result = resolveShots(enemies, listOf(PixelBullet(.5f, .76f)), score)
            enemies = result.enemies
            score = result.score
        }

        assertTrue(enemies.isEmpty())
        assertEquals(10, score)
    }

    @Test
    fun aGrenadeDoesTwoDamageToATank() {
        val tank = PixelEnemy(x = .6f, hp = 3, type = ENEMY_TANK)
        val result = resolveShots(listOf(tank), listOf(PixelBullet(.6f, .76f, blastRadius = .2f, weapon = 3)), initialScore = 0)

        assertEquals(1, result.enemies.single().hp)
    }

    @Test
    fun killsListEveryDestroyedEnemy() {
        val enemies = listOf(PixelEnemy(.5f), PixelEnemy(.55f))
        val result = resolveShots(enemies, listOf(PixelBullet(.5f, .76f, blastRadius = .2f, weapon = 3)), initialScore = 0)

        assertEquals(2, result.kills.size)
        assertEquals(20, result.score)
    }

    @Test
    fun everyEnemyTypeHasItsWalkingSprites() {
        listOf(ENEMY_NORMAL, ENEMY_RUNNER, ENEMY_TANK).forEach { type ->
            listOf(0f, .2f).forEach { assertTrue(SpriteData.sprites.containsKey(enemySprite(it, 0f, type))) }
        }
    }
}
