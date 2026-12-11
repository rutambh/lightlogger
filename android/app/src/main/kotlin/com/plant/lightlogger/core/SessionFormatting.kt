package com.plant.lightlogger.core

import com.plant.lightlogger.domain.model.Session
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Human name for a log: its custom label, the spot name, or the quick-check default. */
internal fun Session.displayName(spotName: String?): String =
    label.ifBlank { spotName?.takeIf { it.isNotBlank() } ?: "Quick 30s check" }

/** Timestamp shown on History and Compare cards, e.g. `Thu 10 Dec · 10:15`. */
internal fun formatSessionTime(session: Session): String =
    SimpleDateFormat("EEE d MMM · HH:mm", Locale.getDefault()).format(Date(session.startTimeMs))
