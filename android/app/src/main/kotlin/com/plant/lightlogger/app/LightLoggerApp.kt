package com.plant.lightlogger.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.plant.lightlogger.data.LightLoggerRepository
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.sensor.AmbientLightMonitor
import com.plant.lightlogger.ui.components.AppCriticalText
import com.plant.lightlogger.ui.components.AppHeadingText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.BrandMark
import com.plant.lightlogger.ui.screens.compare.CompareScreen
import com.plant.lightlogger.ui.screens.history.HistoryScreen
import com.plant.lightlogger.ui.screens.logging.LiveLoggingScreen
import com.plant.lightlogger.ui.screens.logging.SessionConfig
import com.plant.lightlogger.ui.screens.logging.SessionSetupSheet
import com.plant.lightlogger.ui.screens.result.SessionResultScreen
import com.plant.lightlogger.ui.screens.settings.DisclaimerScreen
import com.plant.lightlogger.ui.screens.settings.SettingsScreen
import com.plant.lightlogger.ui.screens.spots.SpotsScreen
import com.plant.lightlogger.ui.theme.LocalMeadowColors

private enum class TopTab(val label: String, val icon: ImageVector) {
    Spots("Spots", Icons.Filled.WbSunny),
    History("History", Icons.Filled.History),
    Settings("Settings", Icons.Filled.Settings),
}

@Composable
fun LightLoggerApp(
    repository: LightLoggerRepository,
    monitor: AmbientLightMonitor,
) {
    val meadow = LocalMeadowColors.current

    val spots by repository.spots.collectAsState()
    val sessions by repository.sessions.collectAsState()
    val thresholds by repository.thresholds.collectAsState()
    val themeMode by repository.themeMode.collectAsState()

    var currentTab by remember { mutableStateOf(TopTab.Spots) }
    var setupForSpot by remember { mutableStateOf<Spot?>(null) }
    var showSetupSheet by remember { mutableStateOf(false) }
    var activeLoggingConfig by remember { mutableStateOf<SessionConfig?>(null) }
    var activeResult by remember { mutableStateOf<Pair<Spot?, Session>?>(null) }
    var compareSessions by remember { mutableStateOf<List<Session>?>(null) }
    var selectedSessionIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showDisclaimer by remember { mutableStateOf(false) }
    var showCancelLoggingConfirm by remember { mutableStateOf(false) }

    val inLogging = activeLoggingConfig != null
    val inCompare = !inLogging && compareSessions != null
    val inResult = !inLogging && !inCompare && activeResult != null
    val inDisclaimer = !inLogging && !inCompare && !inResult && showDisclaimer
    val showChrome = !inLogging && !inCompare && !inResult && !inDisclaimer

    // Back always steps one page back instead of closing the app.
    BackHandler(enabled = inLogging) { showCancelLoggingConfirm = true }
    BackHandler(enabled = inCompare) {
        compareSessions = null
        selectedSessionIds = emptySet()
    }
    BackHandler(enabled = inResult) { activeResult = null }
    BackHandler(enabled = inDisclaimer) { showDisclaimer = false }
    BackHandler(enabled = showChrome && !showSetupSheet && currentTab != TopTab.Spots) {
        currentTab = TopTab.Spots
    }

    LaunchedEffect(currentTab) {
        if (currentTab != TopTab.History) {
            selectedSessionIds = emptySet()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                selectedSessionIds = emptySet()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val sessionsBySpot = remember(sessions) { sessions.groupBy { it.spotId } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(meadow.canvas),
    ) {
        // Measure the real width available to the app, so phones, tablets, foldables,
        // split-screen and freeform windows all switch at the same 600dp breakpoint.
        val isMediumOrWide = maxWidth >= 600.dp
        val loggingConfig = activeLoggingConfig
        if (loggingConfig != null) {
            LiveLoggingScreen(
                config = loggingConfig,
                thresholds = thresholds,
                monitor = monitor,
                onFinishSession = { samples, startMs, endMs, isPartial ->
                    val targetSpot = loggingConfig.spot
                        ?: spots.firstOrNull()
                        ?: repository.createSpot("Quick Check", "").getOrNull()
                    if (targetSpot != null) {
                        val saved = repository.saveSession(
                            spotId = targetSpot.id,
                            startTimeMs = startMs,
                            endTimeMs = endMs,
                            intervalSeconds = loggingConfig.intervalSeconds,
                            isPartial = isPartial,
                            rawSamples = samples,
                            label = if (loggingConfig.spot == null) "Quick 30s check" else "",
                            plannedDurationMinutes = loggingConfig.durationMinutes,
                        )
                        activeResult = targetSpot to saved
                    }
                    activeLoggingConfig = null
                },
            )
        } else {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                containerColor = meadow.canvas,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!isMediumOrWide && showChrome) {
                        MeadowNavBar(
                            currentTab = currentTab,
                            onSelect = { currentTab = it },
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isMediumOrWide && showChrome) {
                        MeadowNavRail(
                            currentTab = currentTab,
                            onSelect = { currentTab = it },
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val resultPair = activeResult
                        val comparePair = compareSessions
                        when {
                            inDisclaimer -> DisclaimerScreen(
                                onBack = { showDisclaimer = false },
                            )

                            comparePair != null && comparePair.size == 2 -> CompareScreen(
                                first = comparePair[0],
                                second = comparePair[1],
                                spots = spots,
                                thresholds = thresholds,
                                analyze = { repository.analyzeSession(it) },
                                onBack = {
                                    compareSessions = null
                                    selectedSessionIds = emptySet()
                                },
                            )

                            resultPair != null -> {
                                val (spot, session) = resultPair
                                val stats = remember(session, thresholds) { repository.analyzeSession(session) }
                                SessionResultScreen(
                                    spot = spot,
                                    session = session,
                                    stats = stats,
                                    thresholds = thresholds,
                                    onExportPdf = { repository.exportSessionPdf(session) },
                                    onLogAgain = {
                                        setupForSpot = spot
                                        showSetupSheet = true
                                    },
                                    onBack = { activeResult = null },
                                )
                            }

                            else -> when (currentTab) {
                                TopTab.Spots -> SpotsScreen(
                                    spots = spots,
                                    sessionsBySpot = sessionsBySpot,
                                    thresholds = thresholds,
                                    monitor = monitor,
                                    onCreateSpot = { n, note -> repository.createSpot(n, note) },
                                    onUpdateSpot = { id, n, note -> repository.updateSpot(id, n, note) },
                                    onDeleteSpot = { id -> repository.deleteSpot(id) },
                                    onOpenSpotResult = { sp, sess -> activeResult = sp to sess },
                                    onStartLoggingForSpot = { sp ->
                                        setupForSpot = sp
                                        showSetupSheet = true
                                    },
                                    onQuickCheck = {
                                        activeLoggingConfig = SessionConfig(
                                            spot = null,
                                            durationMinutes = -1,
                                            intervalSeconds = 5,
                                        )
                                    },
                                )

                                TopTab.History -> HistoryScreen(
                                    spots = spots,
                                    sessions = sessions,
                                    thresholds = thresholds,
                                    selectedIds = selectedSessionIds,
                                    onSelectionChange = { selectedSessionIds = it },
                                    onOpenSession = { sp, sess -> activeResult = sp to sess },
                                    onUpdateSession = { id, label, note ->
                                        repository.updateSession(id, label, note)
                                    },
                                    onDeleteSession = { id ->
                                        repository.deleteSession(id)
                                        selectedSessionIds = selectedSessionIds - id
                                    },
                                    onCompare = { first, second -> compareSessions = listOf(first, second) },
                                    onGoToSpots = { currentTab = TopTab.Spots },
                                )

                                TopTab.Settings -> SettingsScreen(
                                    themeMode = themeMode,
                                    onThemeModeChange = { repository.setThemeMode(it) },
                                    onDeleteAllData = { repository.deleteAllData() },
                                    onOpenDisclaimer = { showDisclaimer = true },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSetupSheet) {
        SessionSetupSheet(
            spot = setupForSpot,
            onDismiss = { showSetupSheet = false },
            onBeginSession = { cfg ->
                showSetupSheet = false
                activeLoggingConfig = cfg
            },
        )
    }

    if (showCancelLoggingConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelLoggingConfirm = false },
            containerColor = meadow.card,
            shape = RoundedCornerShape(24.dp),
            title = { AppHeadingText("Stop logging?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                AppCriticalText("This check will be discarded and nothing will be saved. Your existing logs are not affected.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelLoggingConfirm = false
                        activeLoggingConfig = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    AppLabelText("Discard check")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCancelLoggingConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    AppLabelText("Keep logging", color = meadow.inkSecondary)
                }
            },
        )
    }
}

@Composable
private fun MeadowNavBar(
    currentTab: TopTab,
    onSelect: (TopTab) -> Unit,
) {
    val meadow = LocalMeadowColors.current
    Surface(color = meadow.navBackground) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(meadow.borderCard),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                TopTab.entries.forEach { tab ->
                    MeadowNavItem(
                        tab = tab,
                        selected = currentTab == tab,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MeadowNavRail(
    currentTab: TopTab,
    onSelect: (TopTab) -> Unit,
) {
    val meadow = LocalMeadowColors.current
    Surface(color = meadow.surface, modifier = Modifier.fillMaxHeight().width(92.dp)) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .selectableGroup()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BrandMark(modifier = Modifier.size(26.dp), color = meadow.onCtaTonal)
            Spacer(Modifier.height(14.dp))
            TopTab.entries.forEach { tab ->
                MeadowNavItem(
                    tab = tab,
                    selected = currentTab == tab,
                    onClick = { onSelect(tab) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MeadowNavItem(
    tab: TopTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    val tint = if (selected) meadow.onCtaTonal else meadow.inkMuted
    val icon = tab.icon

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .semantics(mergeDescendants = true) {}
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) meadow.pill else androidx.compose.ui.graphics.Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
