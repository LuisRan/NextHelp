package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcadePauseTest {
    @Test
    fun pausingARunningGameStopsItAndKeepsItUnfinished() {
        val paused = togglePause(ArcadeState(running = true, score = 40))

        assertFalse(paused.running)
        assertTrue(paused.paused)
        assertFalse(paused.finished)
        assertEquals(40, paused.score)
    }

    @Test
    fun togglingAPausedGameResumesIt() {
        val resumed = togglePause(togglePause(ArcadeState(running = true)))

        assertTrue(resumed.running)
        assertFalse(resumed.paused)
    }

    @Test
    fun finishedOrRiddleStatesCannotBePaused() {
        val finished = ArcadeState(finished = true)
        val riddle = ArcadeState(riddle = true)

        assertEquals(finished, togglePause(finished))
        assertEquals(riddle, togglePause(riddle))
    }

    @Test
    fun gameThatHasNotStartedIsNotPaused() {
        val idle = ArcadeState()

        assertEquals(idle, togglePause(idle))
    }

    @Test
    fun backgroundingOnlyPausesARunningGame() {
        val idle = ArcadeState()
        val alreadyPaused = togglePause(ArcadeState(running = true))

        assertEquals(idle, pauseIfRunning(idle))
        assertEquals(alreadyPaused, pauseIfRunning(alreadyPaused))
        assertTrue(pauseIfRunning(ArcadeState(running = true)).paused)
    }
}
