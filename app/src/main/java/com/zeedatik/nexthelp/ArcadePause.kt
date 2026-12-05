package com.zeedatik.nexthelp

/**
 * Alterna entre partida en curso y pausa.
 * No hace nada si la partida terminó o hay un acertijo abierto, porque en esos
 * estados el juego ya está detenido por otra razón.
 */
internal fun togglePause(state: ArcadeState): ArcadeState = when {
    state.finished || state.riddle -> state
    state.running -> state.copy(running = false, paused = true, message = "Pausa. Pulsa SEGUIR para continuar.")
    state.paused -> state.copy(running = true, paused = false, message = "¡Sigue la cacería!")
    else -> state
}

/** Pausa la partida solo si estaba corriendo; se usa cuando la app pasa a segundo plano. */
internal fun pauseIfRunning(state: ArcadeState): ArcadeState =
    if (state.running) togglePause(state) else state
