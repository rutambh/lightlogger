package com.plant.lightlogger.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartAxisTimestampsTest {

    @Test
    fun thirtySecondAxisHasDistinctTicks() {
        val start = 1_764_000_000_000L
        val ticks = chartAxisTimestamps(start, start + 30_000L)

        assertEquals(4, ticks.size)
        assertEquals(listOf(start, start + 10_000L, start + 20_000L, start + 30_000L), ticks)
        assertEquals(4, ticks.toSet().size)
    }

    @Test
    fun longerSpanIsEvenlySpacedAndEndsAtEnd() {
        val start = 1_764_000_000_000L
        val end = start + 12L * 60L * 60_000L
        val ticks = chartAxisTimestamps(start, end)

        assertEquals(start, ticks.first())
        assertEquals(end, ticks.last())
        assertTrue(ticks.zipWithNext().all { (a, b) -> b > a })
    }

    @Test
    fun instantSpanCollapsesToOneTick() {
        assertEquals(listOf(5L), chartAxisTimestamps(5L, 5L))
        assertEquals(listOf(9L), chartAxisTimestamps(9L, 1L))
    }
}
