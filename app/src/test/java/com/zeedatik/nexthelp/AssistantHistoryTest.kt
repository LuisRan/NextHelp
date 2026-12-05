package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantHistoryTest {
    private fun line(n: Int) = ChatLine("pregunta $n", "respuesta $n", "fuente")

    @Test
    fun newestLineGoesFirst() {
        val result = addToHistory(listOf(line(1)), line(2))

        assertEquals(listOf(line(2), line(1)), result)
    }

    @Test
    fun historyKeepsOnlyTheLastTwenty() {
        var history = emptyList<ChatLine>()
        for (n in 1..25) history = addToHistory(history, line(n))

        assertEquals(MAX_HISTORY, history.size)
        assertEquals(line(25), history.first())
        assertEquals(line(6), history.last())
    }

    @Test
    fun customLimitIsRespected() {
        val result = addToHistory(listOf(line(1), line(2)), line(3), max = 2)

        assertEquals(listOf(line(3), line(1)), result)
    }

    @Test
    fun emptyHistoryAcceptsTheFirstLine() {
        assertEquals(listOf(line(1)), addToHistory(emptyList(), line(1)))
    }
}
