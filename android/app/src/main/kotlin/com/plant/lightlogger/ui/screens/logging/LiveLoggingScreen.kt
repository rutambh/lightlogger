package com.plant.lightlogger.ui.screens.logging

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Sample
import com.plant.lightlogger.sensor.AmbientLightMonitor
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppCriticalText
import com.plant.lightlogger.ui.components.AppPillButton
import com.plant.lightlogger.ui.components.ChartSeries
import com.plant.lightlogger.ui.components.LuxCurveChart
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LiveLoggingScreen(
    config: SessionConfig,
    thresholds: LightThresholds,
    monitor: AmbientLightMonitor,
    onFinishSession: (samples: List<Sample>, startMs: Long, endMs: Long, isPartial: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val currentLux by monitor.currentLux.collectAsState()
    val isSaturated by monitor.isSaturated.collectAsState()

    val startMs = remember { System.currentTimeMillis() }
    val samples = remember { mutableStateListOf<Sample>() }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var batteryPct by remember { mutableIntStateOf(monitor.batteryPercent()) }

    val targetSeconds = when (config.durationMinutes) {
        -1 -> 30
        0 -> Int.MAX_VALUE
        else -> config.durationMinutes * 60
    }

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val prevBrightness = window?.attributes?.screenBrightness ?: -1f
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.attributes = window?.attributes?.apply { screenBrightness = 0.01f }
        monitor.start()

        onDispose {
            monitor.stop()
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.attributes = window?.attributes?.apply { screenBrightness = prevBrightness }
        }
    }

    DisposableEffect(Unit) {
        val activity = context as? Activity
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val previousLightStatus = controller?.isAppearanceLightStatusBars ?: false
        val previousLightNav = controller?.isAppearanceLightNavigationBars ?: false
        // The logging canvas is near-black in both themes, so the bars need light icons.
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = previousLightStatus
            controller?.isAppearanceLightNavigationBars = previousLightNav
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
            if (elapsedSeconds % config.intervalSeconds == 0 || elapsedSeconds == targetSeconds) {
                val (avgLux, sat) = monitor.drainIntervalAverage()
                samples.add(
                    Sample(
                        id = "",
                        sessionId = "",
                        timestampMs = System.currentTimeMillis(),
                        lux = avgLux,
                        isSaturated = sat,
                    )
                )
            }
            if (elapsedSeconds % 30 == 0) {
                batteryPct = monitor.batteryPercent()
                if (batteryPct <= 10) {
                    onFinishSession(samples.toList(), startMs, System.currentTimeMillis(), true)
                    break
                }
            }
            if (elapsedSeconds >= targetSeconds) {
                onFinishSession(samples.toList(), startMs, System.currentTimeMillis(), false)
                break
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(meadow.dimLoggingBackground)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = config.spot?.name ?: "Quick 30s Check",
                    style = type.overline,
                    color = meadow.dimLoggingMuted,
                    maxLines = 1,
                )
                AppCriticalText(
                    text = if (config.durationMinutes == -1) {
                        "${(30 - elapsedSeconds).coerceAtLeast(0)}s remaining"
                    } else {
                        formatElapsed(elapsedSeconds)
                    },
                    color = meadow.dimLoggingText,
                    style = type.timer,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppCriticalText(
                        text = formatLux(currentLux),
                        color = meadow.dimLoggingText,
                        style = type.luxLarge,
                    )
                    Text(
                        text = "lx",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = meadow.dimLoggingMuted,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
                AppBodyText(
                    text = "${samples.size} samples recorded · Battery $batteryPct%",
                    color = meadow.dimLoggingMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )

                if (isSaturated) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = meadow.badgeAmberBg,
                        contentColor = meadow.dimLoggingText,
                    ) {
                        AppCriticalText(
                            text = "Sensor max reached (${monitor.capabilities.maxRangeLux.roundToInt()} lx). Brightest light may exceed sensor range.",
                            color = meadow.dimLoggingText,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                if (batteryPct <= 15) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        AppCriticalText(
                            text = "Low battery ($batteryPct%). Please plug in your charger.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (samples.isNotEmpty()) {
                LuxCurveChart(
                    seriesList = listOf(ChartSeries("Live", samples.toList(), meadow.dimLoggingText)),
                    thresholds = thresholds,
                    height = 108.dp,
                    showBands = false,
                    backgroundColor = meadow.dimLoggingBackground,
                )
            } else {
                Spacer(Modifier.height(108.dp))
            }

            AppPillButton(
                text = "Stop & Save",
                onClick = {
                    val (avgLux, sat) = monitor.drainIntervalAverage()
                    if (samples.isEmpty()) {
                        samples.add(Sample("", "", System.currentTimeMillis(), avgLux, sat))
                    }
                    val isPartial = elapsedSeconds < targetSeconds && config.durationMinutes > 0
                    onFinishSession(samples.toList(), startMs, System.currentTimeMillis(), isPartial)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
            )
        }
    }
}

private fun formatElapsed(sec: Int): String {
    val h = sec / 3600
    val m = (sec % 3600) / 60
    val s = sec % 60
    return if (h > 0) String.format(Locale.US, "%dh %02dm %02ds", h, m, s)
    else String.format(Locale.US, "%02dm %02ds", m, s)
}
