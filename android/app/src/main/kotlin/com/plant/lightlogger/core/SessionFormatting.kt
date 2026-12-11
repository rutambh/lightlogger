package com.plant.lightlogger.core

import com.plant.lightlogger.domain.model.Session
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Human name for a log: its custom label, the spot name, or the quick-check default. */
internal fun Session.displayName(spotName: String?): String =
    label.ifBlank { spotName?.takeIf { it.isNotBlank() } ?: "Quick 30s check" }

/** Timestamp with start and end time shown on History and Compare cards. */
internal fun formatSessionTime(session: Session): String {
    val startMs = session.samples.firstOrNull()?.timestampMs ?: session.startTimeMs
    val endMs = session.samples.lastOrNull()?.timestampMs ?: session.endTimeMs
    val includeSeconds = (endMs - startMs) <= 5L * 60_000L
    val datePart = SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date(startMs))
    val timeFmt = SimpleDateFormat(if (includeSeconds) "HH:mm:ss" else "HH:mm", Locale.getDefault())
    return "$datePart · ${timeFmt.format(Date(startMs))} – ${timeFmt.format(Date(endMs))}"
}

/**
 * Evenly spaced timestamps for the chart's x-axis. Kept in Long integer math:
 * converting epoch millis to Float (as `start + span * fraction` would) quantizes
 * every 30-second tick to the same value, so all labels render identical.
 */
internal fun chartAxisTimestamps(startMs: Long, endMs: Long, steps: Int = 3): List<Long> {
    if (steps <= 0 || endMs <= startMs) return listOf(startMs)
    val span = endMs - startMs
    return (0..steps).map { index -> startMs + span * index / steps }
}
