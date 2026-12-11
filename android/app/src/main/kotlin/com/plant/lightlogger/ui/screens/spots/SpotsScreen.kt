package com.plant.lightlogger.ui.screens.spots

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.domain.model.LightCategory
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.sensor.AmbientLightMonitor
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppHeadingText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.AppOutlinePillButton
import com.plant.lightlogger.ui.components.AppPillButton
import com.plant.lightlogger.ui.components.AppTonalPillButton
import com.plant.lightlogger.ui.components.CategoryBadge
import com.plant.lightlogger.ui.components.ChartSeries
import com.plant.lightlogger.ui.components.HeaderRow
import com.plant.lightlogger.ui.components.LuxCurveChart
import com.plant.lightlogger.ui.components.ReflowActionGroup
import com.plant.lightlogger.ui.components.StatCapsule
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography
import kotlin.math.log10

@Composable
fun SpotsScreen(
    spots: List<Spot>,
    sessionsBySpot: Map<String, List<Session>>,
    thresholds: LightThresholds,
    monitor: AmbientLightMonitor,
    onCreateSpot: (String, String) -> Unit,
    onUpdateSpot: (String, String, String) -> Unit,
    onDeleteSpot: (String) -> Unit,
    onOpenSpotResult: (Spot, Session) -> Unit,
    onStartLoggingForSpot: (Spot) -> Unit,
    onQuickCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    val liveLux by monitor.currentLux.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSpot by remember { mutableStateOf<Spot?>(null) }
    var showProLimitDialog by remember { mutableStateOf(false) }

    DisposableEffect(monitor) {
        monitor.start()
        onDispose { monitor.stop() }
    }

    val liveCategory = remember(liveLux, thresholds) {
        val lx = liveLux.toDouble()
        when {
            lx < thresholds.lowMax -> LightCategory.Low
            lx < thresholds.mediumMax -> LightCategory.Medium
            lx < thresholds.brightMax -> LightCategory.BrightIndirect
            else -> LightCategory.Direct
        }
    }

    val addSpot = {
        if (!EditionFlags.isPro && spots.size >= EditionFlags.maxSpots) {
            showProLimitDialog = true
        } else {
            showAddDialog = true
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeaderRow(
                title = "Light Logger",
                modifier = Modifier.padding(horizontal = 2.dp),
                trailing = {
                    AppTonalPillButton(
                        text = "Add Spot",
                        onClick = addSpot,
                        icon = Icons.Filled.Add,
                    )
                },
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            LiveSensorCard(
                liveLux = liveLux,
                category = liveCategory,
                hasSensor = monitor.capabilities.hasLightSensor,
                onQuickCheck = onQuickCheck,
            )
        }

        if (spots.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptySpotsCard(onAddSpot = { showAddDialog = true })
            }
        } else {
            items(spots, key = { it.id }) { spot ->
                val latest = sessionsBySpot[spot.id]?.firstOrNull()
                SpotCard(
                    spot = spot,
                    latestSession = latest,
                    thresholds = thresholds,
                    onOpenResult = { latest?.let { onOpenSpotResult(spot, it) } },
                    onStartLogging = { onStartLoggingForSpot(spot) },
                    onQuickCheck = onQuickCheck,
                    onEdit = { editingSpot = spot },
                    onDelete = { onDeleteSpot(spot.id) },
                )
            }
        }
    }

    if (showAddDialog) {
        SpotEditorDialog(
            title = "New Light Spot",
            initialName = "",
            initialNote = "",
            onDismiss = { showAddDialog = false },
            onConfirm = { n, note ->
                onCreateSpot(n, note)
                showAddDialog = false
            },
        )
    }

    editingSpot?.let { spot ->
        SpotEditorDialog(
            title = "Edit Spot",
            initialName = spot.name,
            initialNote = spot.note,
            onDismiss = { editingSpot = null },
            onConfirm = { n, note ->
                onUpdateSpot(spot.id, n, note)
                editingSpot = null
            },
        )
    }

    if (showProLimitDialog) {
        val installed = EditionFlags.isProInstalled(context)
        AlertDialog(
            onDismissRequest = { showProLimitDialog = false },
            containerColor = meadow.card,
            shape = RoundedCornerShape(24.dp),
            title = { AppHeadingText("Unlimited Spots in Pro") },
            text = {
                AppBodyText(
                    "Lite supports 1 saved spot and keeps the 2 most recent logs. Upgrade to Pro for unlimited spots, ${EditionFlags.historyLimit} logs in History, and CSV export."
                )
            },
            confirmButton = {
                AppPillButton(
                    text = if (installed) "Open Pro" else "Get Pro",
                    onClick = {
                        showProLimitDialog = false
                        EditionFlags.openProOrStore(context)
                    },
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showProLimitDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    AppLabelText("Not Now", color = meadow.inkSecondary)
                }
            },
        )
    }
}

@Composable
private fun LiveSensorCard(
    liveLux: Float,
    category: LightCategory,
    hasSensor: Boolean,
    onQuickCheck: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val reflow = LocalDensity.current.fontScale > 1.3f
    val normProgress = if (liveLux <= 1f) 0.02f else (log10(liveLux.toDouble()) / 4.5).toFloat().coerceIn(0.04f, 1f)
    val pulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "dotAlpha",
    )
    val luxText = remember(liveLux) { formatLux(liveLux) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(meadow.card)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = meadow.sensorGlow,
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.92f, size.height * 0.96f),
                        radius = size.width * 1.18f,
                    ),
                )
            }
            .border(1.dp, meadow.borderSubtle, RoundedCornerShape(24.dp))
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (reflow) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(meadow.ctaPrimary),
                        )
                        Text(
                            text = "LIVE AMBIENT SENSOR",
                            style = type.overline,
                            color = meadow.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    CategoryBadge(category)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(meadow.ctaPrimary),
                        )
                        Text(
                            text = "LIVE AMBIENT SENSOR",
                            style = type.overline,
                            color = meadow.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    CategoryBadge(category)
                }
            }

            if (hasSensor) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = luxText,
                        style = type.luxHero,
                        color = meadow.inkPrimary,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = "lx",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = meadow.inkMuted,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(meadow.meterTrack),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(normProgress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF2E5E18),
                                            Color(0xFF9CD67D),
                                            meadow.solarAmber,
                                        ),
                                    ),
                                ),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        listOf("0", "500", "2k", "10k+").forEach { label ->
                            Text(text = label, style = type.axis, color = meadow.inkMuted)
                        }
                    }
                }
            } else {
                AppBodyText(
                    text = "No ambient light sensor detected on this device.",
                    color = meadow.inkPrimary,
                )
            }

            AppPillButton(
                text = "Quick 30s Check",
                onClick = onQuickCheck,
                icon = Icons.Filled.Timer,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EmptySpotsCard(onAddSpot: () -> Unit) {
    val meadow = LocalMeadowColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, meadow.borderCard, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = meadow.card,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppHeadingText("Log any light source", style = MaterialTheme.typography.headlineSmall)
            AppBodyText(
                "Save a location (desk, window, studio, lamp, or outdoor spot) and record how light intensity changes over time.",
                color = meadow.inkSecondary,
            )
            AppPillButton(
                text = "Add First Spot",
                onClick = onAddSpot,
                icon = Icons.Filled.Add,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SpotCard(
    spot: Spot,
    latestSession: Session?,
    thresholds: LightThresholds,
    onOpenResult: () -> Unit,
    onStartLogging: () -> Unit,
    onQuickCheck: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val reflow = LocalDensity.current.fontScale > 1.3f
    val shape = RoundedCornerShape(24.dp)

    Card(
        onClick = { if (latestSession != null) onOpenResult() else onStartLogging() },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = meadow.card),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, meadow.borderCard, shape),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (reflow) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(spot.name, style = type.cardTitle, color = meadow.inkPrimary)
                    latestSession?.let { CategoryBadge(it.category) }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = spot.name,
                        style = type.cardTitle,
                        color = meadow.inkPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(10.dp))
                    latestSession?.let { CategoryBadge(it.category) }
                }
            }

            if (spot.note.isNotBlank()) {
                AppBodyText(
                    text = spot.note,
                    color = meadow.inkSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (latestSession != null && latestSession.samples.isNotEmpty()) {
                LuxCurveChart(
                    seriesList = listOf(
                        ChartSeries(
                            label = spot.name,
                            samples = latestSession.samples,
                            color = meadow.chartStroke,
                        )
                    ),
                    thresholds = thresholds,
                    height = 132.dp,
                    backgroundColor = meadow.card,
                )
                val peak = latestSession.samples.maxOf { it.lux }
                val avg = latestSession.samples.map { it.lux }.average()
                val sampleCount = latestSession.samples.size
                if (reflow) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatCapsule("Peak", "${formatLux(peak)} lx", Modifier.fillMaxWidth())
                        StatCapsule("Avg", "${formatLux(avg)} lx", Modifier.fillMaxWidth())
                        StatCapsule("Points", "$sampleCount", Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatCapsule("Peak", "${formatLux(peak)} lx", Modifier.weight(1f))
                        StatCapsule("Avg", "${formatLux(avg)} lx", Modifier.weight(1f))
                        StatCapsule("Points", "$sampleCount", Modifier.weight(1f))
                    }
                }
            } else {
                AppBodyText(
                    text = "No sessions logged yet. Tap Start to begin recording light levels.",
                    color = meadow.inkSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            ReflowActionGroup(
                modifier = Modifier.fillMaxWidth(),
                rowContent = {
                    AppTonalPillButton(
                        text = "Start",
                        onClick = onStartLogging,
                        icon = Icons.Filled.PlayArrow,
                        modifier = Modifier.weight(1f),
                    )
                    AppOutlinePillButton(
                        text = "30s Check",
                        onClick = onQuickCheck,
                        icon = Icons.Filled.Timer,
                        modifier = Modifier.weight(1f),
                    )
                },
                columnContent = {
                    AppTonalPillButton(
                        text = "Start",
                        onClick = onStartLogging,
                        icon = Icons.Filled.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AppOutlinePillButton(
                        text = "30s Check",
                        onClick = onQuickCheck,
                        icon = Icons.Filled.Timer,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onEdit, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit spot ${spot.name}", tint = meadow.inkMuted)
                }
                IconButton(onClick = onDelete, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete spot ${spot.name}", tint = meadow.inkMuted)
                }
            }
        }
    }
}

@Composable
private fun SpotEditorDialog(
    title: String,
    initialName: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    val meadow = LocalMeadowColors.current
    var name by remember { mutableStateOf(initialName) }
    var note by remember { mutableStateOf(initialNote) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = meadow.ctaPrimary,
        unfocusedBorderColor = meadow.borderCard,
        focusedLabelColor = meadow.ctaPrimary,
        unfocusedLabelColor = meadow.inkSecondary,
        cursorColor = meadow.ctaPrimary,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = meadow.card,
        shape = RoundedCornerShape(24.dp),
        title = { AppHeadingText(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { AppLabelText("Spot name") },
                    placeholder = { AppBodyText("e.g. Desk, Studio, Window, Lamp", style = MaterialTheme.typography.bodyMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { AppLabelText("Note (optional)") },
                    placeholder = { AppBodyText("Light source, angle, or distance", style = MaterialTheme.typography.bodyMedium) },
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            AppPillButton(
                text = "Save",
                onClick = { if (name.isNotBlank()) onConfirm(name, note) },
                enabled = name.isNotBlank(),
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                AppLabelText("Cancel", color = meadow.inkSecondary)
            }
        },
    )
}
