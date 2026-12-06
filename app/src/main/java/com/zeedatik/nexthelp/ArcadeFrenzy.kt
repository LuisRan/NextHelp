package com.zeedatik.nexthelp

import kotlin.math.cos
import kotlin.math.sin

internal const val ENEMY_NORMAL = 0
internal const val ENEMY_RUNNER = 1
internal const val ENEMY_TANK = 2

/** Tiempo (s) para encadenar la siguiente muerte sin romper el combo. */
internal const val COMBO_WINDOW_SECONDS = 2f
internal const val MAX_COMBO = 5

/** Pasos del motor (50 ms) de invulnerabilidad tras recibir daño: 1.2 s. */
internal const val INVULN_TICKS = 24

internal data class ComboResult(val combo: Int, val timer: Float, val bonus: Int)

/**
 * Actualiza el combo en un paso del motor. [killed] enemigos destruidos y [gained] puntos base ganados:
 * encadenar una muerte dentro de la ventana sube el combo (máximo [MAX_COMBO]) y el bono es
 * `gained × (combo − 1)`. Sin muertes el temporizador baja y, al llegar a 0, el combo vuelve a 1.
 */
internal fun applyCombo(combo: Int, timer: Float, killed: Int, gained: Int, dt: Float): ComboResult {
    if (killed <= 0) {
        val left = (timer - dt).coerceAtLeast(0f)
        return ComboResult(if (left == 0f) 1 else combo, left, 0)
    }
    val next = if (timer > 0f) (combo + killed).coerceAtMost(MAX_COMBO) else killed.coerceAtMost(MAX_COMBO)
    return ComboResult(next, COMBO_WINDOW_SECONDS, gained * (next - 1))
}

/** Velocidad horizontal por paso del motor: el corredor casi duplica la normal y el blindado la reduce. */
internal fun enemySpeed(type: Int, cycle: Int): Float {
    val base = .012f + cycle * .0014f
    return when (type) {
        ENEMY_RUNNER -> base * 1.9f
        ENEMY_TANK -> base * .65f
        else -> base
    }
}

/** Vida inicial: el blindado aguanta 3 impactos; en ciclos altos algunos normales aguantan 2 ([bonusRoll] < 0.3). */
internal fun enemyHp(type: Int, cycle: Int, bonusRoll: Float): Int = when (type) {
    ENEMY_TANK -> 3
    ENEMY_RUNNER -> 1
    else -> 1 + if (cycle > 4 && bonusRoll < .3f) 1 else 0
}

/** Tipo de enemigo a generar según una tirada de 0 a 1; los corredores y blindados aparecen más con el nivel y el ciclo. */
internal fun pickEnemyType(roll: Float, level: Int, cycle: Int): Int {
    val runner = (.12f + .06f * (level - 1) + .02f * (cycle - 1)).coerceAtMost(.4f)
    val tank = if (level >= 2 || cycle >= 2) (.08f + .03f * (level - 1)).coerceAtMost(.25f) else 0f
    return when {
        roll < runner -> ENEMY_RUNNER
        roll > 1f - tank -> ENEMY_TANK
        else -> ENEMY_NORMAL
    }
}

/** Segundos entre apariciones de enemigos: más cortos con cada ciclo, con un mínimo. */
internal fun spawnInterval(cycle: Int): Float = (1.2f / (1f + (cycle - 1) * .18f)).coerceAtLeast(.45f)

/** Cadencia del disparo automático al mantener pulsado, por arma (0 pistola, 1 escopeta, 2 rayo, 3 granada). */
internal fun fireIntervalMs(weapon: Int): Long = when (weapon) {
    1 -> 350L
    2 -> 200L
    3 -> 650L
    else -> 130L
}

/** Pasos de temblor de pantalla tras este paso: bajan de uno en uno; daño y muertes lo reinician. */
internal fun nextShake(current: Int, killed: List<PixelEnemy>, hit: Boolean): Int {
    val decayed = (current - 1).coerceAtLeast(0)
    return when {
        hit -> maxOf(decayed, 8)
        killed.any { it.boss } -> maxOf(decayed, 12)
        killed.isNotEmpty() -> maxOf(decayed, 3)
        else -> decayed
    }
}

/** Desplazamiento (en píxeles virtuales) del temblor; es 0 cuando no hay temblor. */
internal fun shakeOffset(shake: Int, distance: Float): Pair<Float, Float> {
    if (shake <= 0) return 0f to 0f
    val amplitude = shake.coerceAtMost(10) * .35f
    return sin(distance * 97f) * amplitude to cos(distance * 131f) * amplitude
}

/** El héroe parpadea mientras es invulnerable. */
internal fun heroVisible(invuln: Int): Boolean = invuln <= 0 || (invuln / 3) % 2 == 0
