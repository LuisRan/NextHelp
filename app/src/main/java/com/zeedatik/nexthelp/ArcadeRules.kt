package com.zeedatik.nexthelp

/** Máximo de proyectiles activos en pantalla. La escopeta cuenta 3 y la granada 1. */
internal const val MAX_ACTIVE_BULLETS = 6

/** Impulso inicial del salto; el motor lo reduce en cada paso hasta volver a 0. */
internal const val JUMP_IMPULSE = .24f

/** Solo se puede saltar con la partida en curso y con el héroe en el suelo. */
internal fun canJump(state: ArcadeState): Boolean = state.running && state.jump <= 0f

internal fun startJump(state: ArcadeState): ArcadeState =
    if (canJump(state)) state.copy(jump = JUMP_IMPULSE) else state

/** Proyectiles que genera un disparo del arma indicada desde la posición del héroe. */
internal fun bulletsForWeapon(weapon: Int, playerX: Float): List<PixelBullet> = when (weapon) {
    1 -> listOf(
        PixelBullet(playerX + .12f, .64f, .06f, weapon = 1),
        PixelBullet(playerX + .12f, .68f, .06f, weapon = 1),
        PixelBullet(playerX + .12f, .60f, .06f, weapon = 1)
    )
    2 -> listOf(PixelBullet(playerX + .12f, .64f, .13f, weapon = 2))
    3 -> listOf(PixelBullet(playerX + .12f, .64f, .045f, blastRadius = .2f, weapon = 3))
    else -> listOf(PixelBullet(playerX + .12f, .64f, .075f, weapon = 0))
}

/** Dispara el arma actual; si se rebasa el límite de proyectiles activos, no dispara y avisa. */
internal fun fire(state: ArcadeState): ArcadeState {
    if (!state.running) return state
    val shot = bulletsForWeapon(state.weapon, state.playerX)
    if (state.bullets.size + shot.size > MAX_ACTIVE_BULLETS) {
        return state.copy(message = "Recargando: demasiados disparos en el aire.")
    }
    return state.copy(bullets = state.bullets + shot)
}
