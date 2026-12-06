package com.zeedatik.nexthelp

import kotlin.math.floor

/** Explosión en pantalla: [x] es la posición horizontal del enemigo destruido (0..1), [age] los pasos transcurridos. */
internal data class Explosion(val x: Float, val age: Int = 0, val big: Boolean = false)

/** Una explosión dura 8 pasos del motor (0.4 s) y recorre 4 cuadros de animación. */
internal const val EXPLOSION_TICKS = 8

internal fun advanceExplosions(explosions: List<Explosion>): List<Explosion> =
    explosions.map { it.copy(age = it.age + 1) }.filter { it.age < EXPLOSION_TICKS }

internal fun explosionFrame(age: Int): Int = (age / 2).coerceIn(0, 3)

/** Segundos que dura cada cuadro del ciclo de carrera. */
internal const val RUN_FRAME_SECONDS = 0.12f

/** Cuadro del héroe: reposo si el juego no corre, salto en el aire y alternancia de carrera en el suelo. */
internal fun heroSprite(running: Boolean, jump: Float, distance: Float): String = when {
    !running -> "hero_idle"
    jump > 0f -> "hero_jump"
    floor(distance / RUN_FRAME_SECONDS).toInt() % 2 == 0 -> "hero_run1"
    else -> "hero_run2"
}

/** Cuadro de un enemigo: camina alternando pasos; [x] desfasa a cada uno para que no marchen al unísono. */
internal fun enemySprite(distance: Float, x: Float, type: Int = ENEMY_NORMAL): String {
    val phase = floor(distance / 0.18f + x * 12f).toInt()
    val prefix = when (type) { ENEMY_RUNNER -> "enemy_runner_"; ENEMY_TANK -> "enemy_tank_"; else -> "enemy_" }
    return prefix + if (Math.floorMod(phase, 2) == 0) "a" else "b"
}

internal fun bossSprite(distance: Float): String =
    if (floor(distance / 0.4f).toInt() % 2 == 0) "boss_a" else "boss_b"

/** Sprite del proyectil según el arma que lo disparó (0 pistola, 1 escopeta, 2 rayo, 3 granada). */
internal fun bulletSprite(weapon: Int): String = when (weapon) {
    1 -> "bullet_pellet"
    2 -> "bullet_ray"
    3 -> "grenade"
    else -> "bullet_pistol"
}
