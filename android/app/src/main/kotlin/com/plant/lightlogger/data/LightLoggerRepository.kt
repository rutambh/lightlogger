package com.plant.lightlogger.data

import android.content.Context
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.domain.SessionAnalyzer
import com.plant.lightlogger.domain.model.LightCategory
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Sample
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.SessionStats
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.domain.model.ThemeMode
import com.plant.lightlogger.domain.model.ZoneBreakdown
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.max

class LightLoggerRepository(private val context: Context) {

    private val storageFile = File(context.filesDir, "light_logger_store.json")

    private val _spots = MutableStateFlow<List<Spot>>(emptyList())
    val spots: StateFlow<List<Spot>> = _spots.asStateFlow()

    private val _sessions = MutableStateFlow<List<Session>>(emptyList())
    val sessions: StateFlow<List<Session>> = _sessions.asStateFlow()

    private val _thresholds = MutableStateFlow(LightThresholds())
    val thresholds: StateFlow<LightThresholds> = _thresholds.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private var seq = 1L

    init {
        loadFromDisk()
    }

    fun createSpot(name: String, note: String): Result<Spot> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Location name cannot be empty"))
        if (!EditionFlags.isPro && _spots.value.size >= EditionFlags.maxSpots) {
            return Result.failure(IllegalStateException("Lite edition supports 1 location. Upgrade to Pro for unlimited locations."))
        }
        val spot = Spot(
            id = "spot_${seq++}",
            name = trimmed,
            note = note.trim(),
            createdAtMs = System.currentTimeMillis(),
        )
        _spots.value = _spots.value + spot
        saveToDisk()
        return Result.success(spot)
    }

    fun updateSpot(spotId: String, name: String, note: String): Result<Spot> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Location name cannot be empty"))
        val updatedList = _spots.value.map {
            if (it.id == spotId) it.copy(name = trimmed, note = note.trim()) else it
        }
        val found = updatedList.firstOrNull { it.id == spotId }
            ?: return Result.failure(NoSuchElementException("Location not found"))
        _spots.value = updatedList
        saveToDisk()
        return Result.success(found)
    }

    fun deleteSpot(spotId: String) {
        _spots.value = _spots.value.filterNot { it.id == spotId }
        _sessions.value = _sessions.value.filterNot { it.spotId == spotId }
        saveToDisk()
    }

    fun saveSession(
        spotId: String,
        startTimeMs: Long,
        endTimeMs: Long,
        intervalSeconds: Int,
        isPartial: Boolean,
        rawSamples: List<Sample>,
        label: String = "",
        note: String = "",
        plannedDurationMinutes: Int? = null,
    ): Session {
        val sessId = "sess_${seq++}"
        val normalized = rawSamples.mapIndexed { idx, s ->
            s.copy(
                id = "${sessId}_s$idx",
                sessionId = sessId,
                lux = max(0.0, s.lux),
            )
        }
        val stats = SessionAnalyzer.analyze(normalized, intervalSeconds, _thresholds.value)
        val session = Session(
            id = sessId,
            spotId = spotId,
            startTimeMs = startTimeMs,
            endTimeMs = endTimeMs,
            intervalSeconds = intervalSeconds,
            isPartial = isPartial,
            category = stats.category,
            samples = normalized,
            label = label.trim(),
            note = note.trim(),
            plannedDurationMinutes = plannedDurationMinutes,
        )
        val updated = listOf(session) + _sessions.value
        _sessions.value = EditionFlags.storedSessionLimit?.let { updated.take(it) } ?: updated
        saveToDisk()
        return session
    }

    fun updateSession(sessionId: String, label: String, note: String): Result<Session> {
        var found: Session? = null
        _sessions.value = _sessions.value.map { session ->
            if (session.id == sessionId) {
                session.copy(label = label.trim(), note = note.trim()).also { found = it }
            } else {
                session
            }
        }
        val updated = found ?: return Result.failure(NoSuchElementException("Log not found"))
        saveToDisk()
        return Result.success(updated)
    }

    fun deleteSession(sessionId: String) {
        _sessions.value = _sessions.value.filterNot { it.id == sessionId }
        saveToDisk()
    }

    fun analyzeSession(session: Session): SessionStats =
        SessionAnalyzer.analyze(session.samples, session.intervalSeconds, _thresholds.value)

    fun exportSessionPdf(session: Session): Result<File> {
        if (!EditionFlags.canExportPdf) {
            return Result.failure(IllegalStateException("Pro edition required for PDF export"))
        }
        return runCatching {
            val spot = _spots.value.firstOrNull { it.id == session.spotId }
            val stats = analyzeSession(session)
            PdfReportGenerator.generate(
                context = context,
                session = session,
                spot = spot,
                stats = stats,
                thresholds = _thresholds.value,
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        if (_themeMode.value != mode) {
            _themeMode.value = mode
            saveToDisk()
        }
    }

    fun deleteAllData() {
        _spots.value = emptyList()
        _sessions.value = emptyList()
        _thresholds.value = LightThresholds()
        seq = 1L
        if (storageFile.exists()) storageFile.delete()
    }

    private fun serializeState(): JSONObject = JSONObject().apply {
        put("seq", seq)
        put("themeMode", _themeMode.value.name)
        put("thresholds", JSONObject().apply {
            put("lowMax", _thresholds.value.lowMax)
            put("mediumMax", _thresholds.value.mediumMax)
            put("brightMax", _thresholds.value.brightMax)
            put("lightHourMinLux", _thresholds.value.lightHourMinLux)
        })
        put("spots", JSONArray().apply {
            _spots.value.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("name", s.name); put("note", s.note); put("createdAtMs", s.createdAtMs)
                })
            }
        })
        put("sessions", JSONArray().apply {
            _sessions.value.forEach { sess ->
                put(JSONObject().apply {
                    put("id", sess.id); put("spotId", sess.spotId)
                    put("startTimeMs", sess.startTimeMs); put("endTimeMs", sess.endTimeMs)
                    put("intervalSeconds", sess.intervalSeconds)
                    put("isPartial", sess.isPartial); put("category", sess.category.name)
                    put("label", sess.label); put("note", sess.note)
                    sess.plannedDurationMinutes?.let { put("plannedDurationMinutes", it) }
                    put("samples", JSONArray().apply {
                        sess.samples.forEach { sm ->
                            put(JSONObject().apply {
                                put("id", sm.id); put("sessionId", sm.sessionId)
                                put("timestampMs", sm.timestampMs); put("lux", sm.lux); put("isSaturated", sm.isSaturated)
                            })
                        }
                    })
                })
            }
        })
    }

    private fun deserializeState(root: JSONObject) {
        seq = root.optLong("seq", 1L)
        _themeMode.value = runCatching {
            ThemeMode.valueOf(root.optString("themeMode", ThemeMode.SYSTEM.name))
        }.getOrDefault(ThemeMode.SYSTEM)
        root.optJSONObject("thresholds")?.let { t ->
            _thresholds.value = LightThresholds(
                lowMax = t.optDouble("lowMax", 500.0),
                mediumMax = t.optDouble("mediumMax", 2500.0),
                brightMax = t.optDouble("brightMax", 10000.0),
                lightHourMinLux = t.optDouble("lightHourMinLux", 500.0),
            )
        }
        val loadedSpots = mutableListOf<Spot>()
        root.optJSONArray("spots")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                loadedSpots += Spot(o.getString("id"), o.getString("name"), o.optString("note", ""), o.optLong("createdAtMs", 0L))
            }
        }
        val loadedSessions = mutableListOf<Session>()
        root.optJSONArray("sessions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val smList = mutableListOf<Sample>()
                o.optJSONArray("samples")?.let { sa ->
                    for (j in 0 until sa.length()) {
                        val so = sa.getJSONObject(j)
                        smList += Sample(so.getString("id"), so.getString("sessionId"), so.getLong("timestampMs"), so.getDouble("lux"), so.optBoolean("isSaturated", false))
                    }
                }
                loadedSessions += Session(
                    id = o.getString("id"),
                    spotId = o.getString("spotId"),
                    startTimeMs = o.getLong("startTimeMs"),
                    endTimeMs = o.getLong("endTimeMs"),
                    intervalSeconds = o.optInt("intervalSeconds", 60),
                    isPartial = o.optBoolean("isPartial", false),
                    category = LightCategory.valueOf(o.optString("category", "Low")),
                    samples = smList,
                    label = o.optString("label", ""),
                    note = o.optString("note", ""),
                    plannedDurationMinutes = if (o.has("plannedDurationMinutes")) {
                        o.optInt("plannedDurationMinutes")
                    } else {
                        null
                    },
                )
            }
        }
        _spots.value = if (EditionFlags.isPro) loadedSpots else loadedSpots.take(EditionFlags.maxSpots)
        _sessions.value = EditionFlags.storedSessionLimit?.let { loadedSessions.take(it) } ?: loadedSessions
    }

    private fun saveToDisk() {
        runCatching {
            val tmp = File(context.filesDir, "light_logger_store.tmp")
            tmp.writeText(serializeState().toString())
            tmp.renameTo(storageFile)
        }
    }

    private fun loadFromDisk() {
        if (!storageFile.exists()) return
        runCatching {
            deserializeState(JSONObject(storageFile.readText()))
        }
    }
}
