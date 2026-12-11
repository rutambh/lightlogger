package com.plant.lightlogger.domain

import com.plant.lightlogger.domain.model.LightCategory
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Sample
import com.plant.lightlogger.domain.model.SessionStats
import com.plant.lightlogger.domain.model.ZoneBreakdown

/**
 * Pure statistics for a recorded light session. Kept free of Android and storage
 * concerns so it can be reasoned about (and tested) on its own.
 */
object SessionAnalyzer {

    fun analyze(
        samples: List<Sample>,
        intervalSeconds: Int,
        thresholds: LightThresholds,
    ): SessionStats {
        if (samples.isEmpty()) {
            return SessionStats(0.0, 0.0, 0.0, 0.0, 0, LightCategory.Low, ZoneBreakdown(0.0, 0.0, 0.0, 0.0))
        }
        val peak = samples.maxOf { it.lux }
        val avg = samples.map { it.lux }.average()
        val sat = samples.count { it.isSaturated }
        val lightCount = samples.count { it.lux >= thresholds.lightHourMinLux }

        var lowCnt = 0
        var medCnt = 0
        var brightCnt = 0
        var intenseCnt = 0
        samples.forEach { s ->
            when {
                s.lux < thresholds.lowMax -> lowCnt++
                s.lux < thresholds.mediumMax -> medCnt++
                s.lux < thresholds.brightMax -> brightCnt++
                else -> intenseCnt++
            }
        }
        val minsPerSample = intervalSeconds / 60.0
        val breakdown = ZoneBreakdown(
            lowMinutes = lowCnt * minsPerSample,
            mediumMinutes = medCnt * minsPerSample,
            brightMinutes = brightCnt * minsPerSample,
            intenseMinutes = intenseCnt * minsPerSample,
        )

        val active = samples.filter { it.lux >= 10.0 }.map { it.lux }.sorted()
        val target = if (active.isNotEmpty()) active else samples.map { it.lux }.sorted()
        val mid = target.size / 2
        val median = if (target.size % 2 == 1) target[mid] else (target[mid - 1] + target[mid]) * 0.5
        val hours = (lightCount * intervalSeconds) / 3600.0
        val category = when {
            median < thresholds.lowMax -> LightCategory.Low
            median < thresholds.mediumMax -> LightCategory.Medium
            median < thresholds.brightMax -> LightCategory.BrightIndirect
            else -> LightCategory.Direct
        }
        return SessionStats(median, peak, avg, hours, sat, category, breakdown)
    }
}
