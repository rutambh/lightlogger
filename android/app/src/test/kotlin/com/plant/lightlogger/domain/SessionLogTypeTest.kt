package com.plant.lightlogger.domain

import com.plant.lightlogger.domain.model.LightCategory
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.LogType
import com.plant.lightlogger.domain.model.Sample
import com.plant.lightlogger.domain.model.Session
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionLogTypeTest {

    @Test
    fun plannedDurationMapsToLogType() {
        assertEquals(LogType.Quick30s, session(planned = -1).logType)
        assertEquals(LogType.Manual, session(planned = 0).logType)
        assertEquals(LogType.OneHour, session(planned = 60).logType)
        assertEquals(LogType.FourHours, session(planned = 240).logType)
        assertEquals(LogType.TwelveHours, session(planned = 720).logType)
    }

    @Test
    fun legacySessionInfersTypeFromRecordedSpan() {
        assertEquals(LogType.Quick30s, session(planned = null, spanMs = 30_000L).logType)
        assertEquals(LogType.OneHour, session(planned = null, spanMs = 60L * 60_000L).logType)
        assertEquals(LogType.FourHours, session(planned = null, spanMs = 4L * 60L * 60_000L).logType)
        assertEquals(LogType.TwelveHours, session(planned = null, spanMs = 12L * 60L * 60_000L).logType)
    }

    private fun session(planned: Int?, spanMs: Long = 30_000L) = Session(
        id = "s1",
        spotId = "p1",
        startTimeMs = 1_000L,
        endTimeMs = 1_000L + spanMs,
        intervalSeconds = 5,
        isPartial = false,
        category = LightCategory.Low,
        samples = emptyList(),
        plannedDurationMinutes = planned,
    )
}

class SessionAnalyzerTest {

    private val thresholds = LightThresholds(lowMax = 500.0, mediumMax = 2500.0, brightMax = 10_000.0)

    @Test
    fun computesPeakAverageMedianAndCategory() {
        val samples = listOf(100.0, 300.0, 800.0, 4000.0).mapIndexed { index, lux ->
            Sample(
                id = "s$index",
                sessionId = "sess",
                timestampMs = index * 60_000L,
                lux = lux,
                isSaturated = false,
            )
        }

        val stats = SessionAnalyzer.analyze(samples, intervalSeconds = 60, thresholds = thresholds)

        assertEquals(4000.0, stats.peakLux, 0.001)
        assertEquals(1300.0, stats.averageLux, 0.001)
        assertEquals(550.0, stats.medianLux, 0.001)
        assertEquals(LightCategory.Medium, stats.category)
        assertEquals(4.0, stats.breakdown.lowMinutes + stats.breakdown.mediumMinutes +
            stats.breakdown.brightMinutes + stats.breakdown.intenseMinutes, 0.001)
    }

    @Test
    fun emptySessionIsLowWithZeroStats() {
        val stats = SessionAnalyzer.analyze(emptyList(), intervalSeconds = 60, thresholds = thresholds)
        assertEquals(0.0, stats.peakLux, 0.001)
        assertEquals(LightCategory.Low, stats.category)
    }
}
