package com.plant.lightlogger.domain.model

enum class LightCategory {
    Low,
    Medium,
    BrightIndirect,
    Direct,
}

data class LightThresholds(
    val lowMax: Double = 500.0,
    val mediumMax: Double = 2500.0,
    val brightMax: Double = 10000.0,
    val lightHourMinLux: Double = 500.0,
)

data class Spot(
    val id: String,
    val name: String,
    val note: String,
    val createdAtMs: Long,
)

data class Sample(
    val id: String,
    val sessionId: String,
    val timestampMs: Long,
    val lux: Double,
    val isSaturated: Boolean,
)

/**
 * The recording window a log belongs to. Logs are only ever compared with logs of
 * the same type, so a 30-second check is never measured against a 4-hour session.
 */
enum class LogType(val durationMinutes: Int?, val label: String) {
    Quick30s(-1, "30s"),
    OneHour(60, "1 hr"),
    FourHours(240, "4 hrs"),
    TwelveHours(720, "12 hrs"),
    Manual(0, "Manual"),
    ;

    companion object {
        /** Display order used by the History duration tabs. */
        val historyOrder: List<LogType> = listOf(Quick30s, OneHour, FourHours, TwelveHours, Manual)

        fun fromDurationMinutes(minutes: Int?): LogType? =
            minutes?.let { value -> entries.firstOrNull { it.durationMinutes == value } }
    }
}

data class Session(
    val id: String,
    val spotId: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val intervalSeconds: Int,
    val isPartial: Boolean,
    val category: LightCategory,
    val samples: List<Sample>,
    val label: String = "",
    val note: String = "",
    val plannedDurationMinutes: Int? = null,
) {
    /**
     * Logs written before the duration field existed are classified from their
     * recorded span, so the History tabs still work after an upgrade.
     */
    val logType: LogType
        get() {
            LogType.fromDurationMinutes(plannedDurationMinutes)?.let { return it }
            val spanMs = (endTimeMs - startTimeMs).coerceAtLeast(0L)
            return when {
                spanMs <= 90_000L -> LogType.Quick30s
                spanMs <= 70L * 60_000L -> LogType.OneHour
                spanMs <= 5L * 60L * 60_000L -> LogType.FourHours
                spanMs <= 13L * 60L * 60_000L -> LogType.TwelveHours
                else -> LogType.Manual
            }
        }
}

data class ZoneBreakdown(
    val lowMinutes: Double,
    val mediumMinutes: Double,
    val brightMinutes: Double,
    val intenseMinutes: Double,
)

data class SessionStats(
    val medianLux: Double,
    val peakLux: Double,
    val averageLux: Double,
    val lightHours: Double,
    val saturatedCount: Int,
    val category: LightCategory,
    val breakdown: ZoneBreakdown,
)
