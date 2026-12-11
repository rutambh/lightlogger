package com.plant.lightlogger.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.core.displayName
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.core.formatSessionTime
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.LogType
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppCriticalText
import com.plant.lightlogger.ui.components.AppHeadingText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.AppPillButton
import com.plant.lightlogger.ui.components.CategoryBadge
import com.plant.lightlogger.ui.components.ChartSeries
import com.plant.lightlogger.ui.components.HeaderRow
import com.plant.lightlogger.ui.components.LuxCurveChart
import com.plant.lightlogger.ui.components.ProLockBadge
import com.plant.lightlogger.ui.components.ProUpgradeDialog
import com.plant.lightlogger.ui.components.StatCapsule
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography

/**
 * Archive of every logged light check. Two logs can be selected for the side-by-side
 * comparison page. Lite keeps the two most recent logs, Pro the twenty most recent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    spots: List<Spot>,
    sessions: List<Session>,
    thresholds: LightThresholds,
    selectedIds: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    onOpenSession: (Spot?, Session) -> Unit,
    onUpdateSession: (String, String, String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onCompare: (Session, Session) -> Unit,
    onGoToSpots: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    val spotsById = remember(spots) { spots.associateBy { it.id } }
    val baseSessions = remember(sessions) {
        sessions.sortedByDescending { it.startTimeMs }.take(EditionFlags.historyLimit)
    }
    val availableTypes = remember(baseSessions) {
        LogType.historyOrder.filter { type -> baseSessions.any { it.logType == type } }
    }
    var activeType by remember { mutableStateOf<LogType?>(null) }
    LaunchedEffect(availableTypes) {
        if (activeType != null && activeType !in availableTypes) activeType = null
    }
    val visibleSessions = remember(baseSessions, activeType) {
        if (activeType == null) baseSessions else baseSessions.filter { it.logType == activeType }
    }
    val visibleIds = remember(visibleSessions) { visibleSessions.map { it.id }.toSet() }
    LaunchedEffect(visibleIds) {
        val pruned = selectedIds intersect visibleIds
        if (pruned != selectedIds) onSelectionChange(pruned)
    }
    val selectedSessions = visibleSessions.filter { it.id in selectedIds }
    val selectedType = baseSessions.firstOrNull { it.id in selectedIds }?.logType
    var editingSession by remember { mutableStateOf<Session?>(null) }
    var pendingDelete by remember { mutableStateOf<Session?>(null) }
    var showCompareProDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val toggleSelection: (String) -> Unit = { id ->
        if (!EditionFlags.canCompare) {
            showCompareProDialog = true
        } else {
            val target = baseSessions.firstOrNull { it.id == id }
            if (target != null) {
                val next = selectedIds.toMutableSet()
                next.retainAll(visibleIds)
                if (id in next) {
                    next.remove(id)
                } else if (next.size < 2) {
                    val firstType = baseSessions.firstOrNull { it.id in next }?.logType
                    if (firstType == null || firstType == target.logType) next.add(id)
                }
                onSelectionChange(next)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderRow(title = "History")
                    AppBodyText(
                        text = "Every logged light check with its own curve. Pick two logs of the same duration to compare them side by side.",
                        color = meadow.inkSecondary,
                    )
                    AppLabelText(
                        text = if (EditionFlags.isPro) {
                            "Showing the ${EditionFlags.historyLimit} most recent logs."
                        } else {
                            "Lite keeps the 2 most recent logs."
                        },
                        color = meadow.inkMuted,
                    )
                    if (availableTypes.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HistoryTypeChip(
                                label = "All",
                                selected = activeType == null,
                                onClick = { activeType = null },
                            )
                            availableTypes.forEach { type ->
                                HistoryTypeChip(
                                    label = type.label,
                                    selected = activeType == type,
                                    onClick = { activeType = type },
                                )
                            }
                        }
                    }
                }
            }

            if (visibleSessions.isEmpty()) {
                item {
                    EmptyHistoryCard(onGoToSpots = onGoToSpots)
                }
            } else {
                items(visibleSessions, key = { it.id }) { session ->
                    val spot = spotsById[session.spotId]
                    HistoryCard(
                        session = session,
                        spot = spot,
                        thresholds = thresholds,
                        selected = session.id in selectedIds,
                        selectionEnabled = selectedSessions.size < 2 &&
                            (selectedType == null || selectedType == session.logType),
                        onToggleSelect = { toggleSelection(session.id) },
                        onOpen = { onOpenSession(spot, session) },
                        onEdit = { editingSession = session },
                        onDelete = { pendingDelete = session },
                    )
                }
            }
        }

        if (visibleSessions.size >= 2) {
            CompareActionBar(
                selectedCount = selectedSessions.size,
                selectedType = selectedType,
                activeType = activeType,
                isLocked = !EditionFlags.canCompare,
                onVerticalDrag = { delta -> listState.dispatchRawDelta(-delta) },
                onCompare = {
                    if (!EditionFlags.canCompare) {
                        showCompareProDialog = true
                    } else if (selectedSessions.size == 2) {
                        val first = selectedSessions[0]
                        val second = selectedSessions[1]
                        if (first.logType == second.logType) onCompare(first, second)
                    }
                },
            )
        }
    }

    if (showCompareProDialog) {
        ProUpgradeDialog(
            title = "Compare Logs",
            body = "Side-by-side light curve comparison is a Pro feature. Upgrade to Pro to compare sessions, unlock unlimited spots, and export PDF reports.",
            onDismiss = { showCompareProDialog = false },
            onUpgrade = {
                showCompareProDialog = false
                EditionFlags.openProStore(context)
            },
        )
    }

    editingSession?.let { session ->
        SessionEditorDialog(
            initialLabel = session.displayName(spotsById[session.spotId]?.name),
            initialNote = session.note,
            onDismiss = { editingSession = null },
            onConfirm = { label, note ->
                onUpdateSession(session.id, label, note)
                editingSession = null
            },
        )
    }

    pendingDelete?.let { session ->
        val label = session.displayName(spotsById[session.spotId]?.name)
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = meadow.card,
            shape = RoundedCornerShape(24.dp),
            title = { AppHeadingText("Delete this log?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                AppCriticalText(
                    "\"$label\" from ${formatSessionTime(session)} will be permanently removed. This cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSession(session.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    AppLabelText("Delete log")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    AppLabelText("Cancel", color = meadow.inkSecondary)
                }
            },
        )
    }
}

@Composable
private fun HistoryCard(
    session: Session,
    spot: Spot?,
    thresholds: LightThresholds,
    selected: Boolean,
    selectionEnabled: Boolean,
    onToggleSelect: () -> Unit,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val reflow = LocalDensity.current.fontScale > 1.3f
    val shape = RoundedCornerShape(24.dp)
    val title = remember(session.id, session.label, spot?.name) { session.displayName(spot?.name) }
    val timeText = remember(session.id, session.startTimeMs, session.endTimeMs, session.samples.size) {
        formatSessionTime(session)
    }
    val peak = remember(session.id, session.samples.size) { session.samples.maxOfOrNull { it.lux } ?: 0.0 }
    val average = remember(session.id, session.samples.size) {
        if (session.samples.isEmpty()) 0.0 else session.samples.map { it.lux }.average()
    }

    Card(
        onClick = onOpen,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = meadow.card),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) meadow.badgeMeadowBorder else meadow.borderCard,
                shape = shape,
            ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = type.cardTitle,
                    color = meadow.inkPrimary,
                    softWrap = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppBodyText(
                        text = timeText,
                        modifier = Modifier.weight(1f),
                        color = meadow.inkMuted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(Modifier.width(8.dp))
                    CategoryBadge(session.category)
                }
            }

            if (session.note.isNotBlank()) {
                AppBodyText(
                    text = session.note,
                    color = meadow.inkSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (session.samples.isNotEmpty()) {
                LuxCurveChart(
                    seriesList = listOf(
                        ChartSeries(
                            label = title,
                            samples = session.samples,
                            color = meadow.chartStroke,
                        )
                    ),
                    thresholds = thresholds,
                    height = 132.dp,
                    backgroundColor = meadow.card,
                )

                if (reflow) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatCapsule("Peak", "${formatLux(peak)} lx", Modifier.fillMaxWidth())
                        StatCapsule("Avg", "${formatLux(average)} lx", Modifier.fillMaxWidth())
                        StatCapsule("Points", "${session.samples.size}", Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatCapsule("Peak", "${formatLux(peak)} lx", Modifier.weight(1f))
                        StatCapsule("Avg", "${formatLux(average)} lx", Modifier.weight(1f))
                        StatCapsule("Points", "${session.samples.size}", Modifier.weight(1f))
                    }
                }
            } else {
                AppBodyText(
                    text = "No samples were recorded in this log.",
                    color = meadow.inkSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompareSelectionChip(
                    selected = selected,
                    enabled = if (EditionFlags.canCompare) (selectionEnabled || selected) else true,
                    isLocked = !EditionFlags.canCompare,
                    onClick = onToggleSelect,
                )
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit log $title",
                        tint = meadow.inkMuted,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete log $title",
                        tint = meadow.inkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryTypeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            AppLabelText(
                text = label,
                color = if (selected) meadow.onCtaTonal else meadow.inkSecondary,
            )
        },
        modifier = Modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = meadow.pillNeutral,
            labelColor = meadow.inkSecondary,
            selectedContainerColor = meadow.ctaTonal,
            selectedLabelColor = meadow.onCtaTonal,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = meadow.borderCard,
            selectedBorderColor = meadow.badgeMeadowBorder,
        ),
    )
}

@Composable
private fun CompareSelectionChip(
    selected: Boolean,
    enabled: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    val iconTint = when {
        !enabled -> meadow.inkMuted.copy(alpha = 0.5f)
        selected -> meadow.onCtaTonal
        else -> meadow.inkSecondary
    }
    FilterChip(
        selected = selected,
        enabled = enabled,
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AppLabelText(
                    text = if (selected) "Selected" else "Compare",
                    color = if (selected) meadow.onCtaTonal else meadow.inkSecondary,
                )
                if (isLocked) {
                    ProLockBadge()
                }
            }
        },
        leadingIcon = {
            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
        },
        modifier = Modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(999.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = meadow.pillNeutral,
            labelColor = meadow.inkSecondary,
            disabledContainerColor = meadow.pillNeutral,
            disabledLabelColor = meadow.inkMuted.copy(alpha = 0.6f),
            selectedContainerColor = meadow.ctaTonal,
            selectedLabelColor = meadow.onCtaTonal,
            disabledSelectedContainerColor = meadow.ctaTonal,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = meadow.borderCard,
            selectedBorderColor = meadow.badgeMeadowBorder,
            disabledBorderColor = meadow.borderSubtle,
            disabledSelectedBorderColor = meadow.badgeMeadowBorder,
        ),
    )
}

@Composable
private fun CompareActionBar(
    selectedCount: Int,
    selectedType: LogType?,
    activeType: LogType?,
    isLocked: Boolean,
    onVerticalDrag: (Float) -> Unit,
    onCompare: () -> Unit,
) {
    val meadow = LocalMeadowColors.current
    Surface(
        color = meadow.navBackground,
        modifier = Modifier
            .fillMaxWidth()
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> onVerticalDrag(delta) },
            ),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(meadow.borderCard),
            )
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isLocked) {
                    AppLabelText(
                        text = "Side-by-side log comparison is available in Pro",
                        color = meadow.inkMuted,
                    )
                    OutlinedButton(
                        onClick = onCompare,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, meadow.ctaOutlineBorder),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = meadow.ctaOutlineInk,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Compare selected logs",
                            style = MaterialTheme.typography.labelLarge,
                            color = meadow.ctaOutlineInk,
                        )
                        Spacer(Modifier.width(8.dp))
                        ProLockBadge()
                    }
                } else {
                    AppLabelText(
                        text = when (selectedCount) {
                            0 -> if (activeType != null) {
                                "Select two ${activeType.label} logs to compare"
                            } else {
                                "Select two logs of the same duration"
                            }
                            1 -> "1 ${selectedType?.label ?: ""} log selected - choose another ${selectedType?.label ?: ""} log"
                            else -> "2 ${selectedType?.label ?: ""} logs selected - ready to compare"
                        },
                        color = if (selectedCount == 2) meadow.onCtaTonal else meadow.inkMuted,
                    )
                    AppPillButton(
                        text = "Compare selected logs",
                        onClick = onCompare,
                        enabled = selectedCount == 2,
                        icon = Icons.AutoMirrored.Filled.CompareArrows,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(onGoToSpots: () -> Unit) {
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
            AppHeadingText("No logs yet", style = MaterialTheme.typography.headlineSmall)
            AppBodyText(
                text = "Run a 30-second quick check or start a session from a spot. Every saved log appears here with its light curve.",
                color = meadow.inkSecondary,
            )
            AppPillButton(
                text = "Go to Spots",
                onClick = onGoToSpots,
                icon = Icons.Filled.WbSunny,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SessionEditorDialog(
    initialLabel: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    val meadow = LocalMeadowColors.current
    var label by remember { mutableStateOf(initialLabel) }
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
        title = { AppHeadingText("Edit log", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { AppLabelText("Log name") },
                    placeholder = { AppBodyText("e.g. Morning window check", style = MaterialTheme.typography.bodyMedium) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { AppLabelText("Note (optional)") },
                    placeholder = { AppBodyText("Sky, blind position, lamp setup", style = MaterialTheme.typography.bodyMedium) },
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            AppPillButton(
                text = "Save",
                onClick = { if (label.isNotBlank()) onConfirm(label, note) },
                enabled = label.isNotBlank(),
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

