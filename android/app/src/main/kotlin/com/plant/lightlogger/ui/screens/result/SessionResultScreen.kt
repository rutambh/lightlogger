package com.plant.lightlogger.ui.screens.result

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.core.displayName
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.core.formatSessionTime
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.SessionStats
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppHeadingText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.AppPillButton
import com.plant.lightlogger.ui.components.AppTonalPillButton
import com.plant.lightlogger.ui.components.CategoryBadge
import com.plant.lightlogger.ui.components.ChartSeries
import com.plant.lightlogger.ui.components.LuxCurveChart
import com.plant.lightlogger.ui.components.MeadowBadge
import com.plant.lightlogger.ui.components.ProLockBadge
import com.plant.lightlogger.ui.components.ProUpgradeDialog
import com.plant.lightlogger.ui.components.StatPill
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SessionResultScreen(
    spot: Spot?,
    session: Session,
    stats: SessionStats,
    thresholds: LightThresholds,
    onExportPdf: () -> Result<File>,
    onLogAgain: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val meadow = LocalMeadowColors.current
    val typography = LocalMeadowTypography.current
    val reflow = LocalDensity.current.fontScale > 1.3f
    val cardShape = RoundedCornerShape(24.dp)
    val timestamp = remember(session.startTimeMs) { formatSessionTime(session) }
    val title = session.displayName(spot?.name)
    var showProUpgrade by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = meadow.inkSecondary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = typography.screenTitle,
                        color = meadow.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AppLabelText(timestamp, color = meadow.inkMuted)
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, meadow.borderCard, cardShape),
                shape = cardShape,
                color = meadow.card,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (reflow) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CategoryBadge(stats.category)
                            if (session.isPartial) {
                                MeadowBadge("Partial session", amber = true)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CategoryBadge(stats.category)
                            if (session.isPartial) {
                                MeadowBadge("Partial session", amber = true)
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "MEDIAN LIGHT",
                            style = typography.overline,
                            color = meadow.inkSecondary,
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = formatLux(stats.medianLux),
                                style = typography.luxLarge,
                                color = meadow.inkPrimary,
                            )
                            Text(
                                text = "lx",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = meadow.inkMuted,
                                modifier = Modifier.padding(bottom = 5.dp),
                            )
                        }
                    }

                    LuxCurveChart(
                        seriesList = listOf(
                            ChartSeries(
                                label = title,
                                samples = session.samples,
                                color = meadow.chartStroke,
                            )
                        ),
                        thresholds = thresholds,
                        height = 176.dp,
                    )

                    if (stats.saturatedCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = meadow.badgeAmberBg,
                            contentColor = meadow.badgeAmberInk,
                        ) {
                            AppBodyText(
                                text = "${stats.saturatedCount} reading(s) hit the sensor maximum — real brightness may be higher.",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = meadow.badgeAmberInk,
                            )
                        }
                    }

                    if (reflow) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ResultStat("Peak", "${formatLux(stats.peakLux)} lx")
                            ResultStat("Average", "${formatLux(stats.averageLux)} lx")
                            ResultStat("Active light", String.format(Locale.US, "%.1f h", stats.lightHours))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ResultStat("Peak", "${formatLux(stats.peakLux)} lx", Modifier.weight(1f))
                            ResultStat("Avg", "${formatLux(stats.averageLux)} lx", Modifier.weight(1f))
                            ResultStat("Active", String.format(Locale.US, "%.1f h", stats.lightHours), Modifier.weight(1f))
                        }
                    }

                    if (EditionFlags.canExportPdf) {
                        AppPillButton(
                            text = "Export PDF",
                            onClick = {
                                onExportPdf().onSuccess { file ->
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file,
                                    )
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Export Session PDF"))
                                }
                            },
                            icon = Icons.Filled.Share,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        OutlinedButton(
                            onClick = { showProUpgrade = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, meadow.ctaOutlineBorder),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = meadow.ctaOutlineInk,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Export PDF",
                                style = MaterialTheme.typography.labelLarge,
                                color = meadow.ctaOutlineInk,
                            )
                            Spacer(Modifier.width(8.dp))
                            ProLockBadge()
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, meadow.borderCard, cardShape),
                shape = cardShape,
                color = meadow.card,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppHeadingText(
                        "Light intensity breakdown",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    ZoneRow("Dim / Low", "< ${thresholds.lowMax.roundToInt()} lx", stats.breakdown.lowMinutes, meadow.badgeAmberInk)
                    ZoneRow(
                        "Moderate",
                        "${thresholds.lowMax.roundToInt()}–${thresholds.mediumMax.roundToInt()} lx",
                        stats.breakdown.mediumMinutes,
                        meadow.badgeMeadowInk,
                    )
                    ZoneRow(
                        "Bright",
                        "${thresholds.mediumMax.roundToInt()}–${thresholds.brightMax.roundToInt()} lx",
                        stats.breakdown.brightMinutes,
                        meadow.badgeMeadowInk,
                    )
                    ZoneRow(
                        "Intense / Direct",
                        "> ${thresholds.brightMax.roundToInt()} lx",
                        stats.breakdown.intenseMinutes,
                        meadow.badgeAmberInk,
                    )
                }
            }
        }

        item {
            AppTonalPillButton(
                text = "Log Again",
                onClick = onLogAgain,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showProUpgrade) {
        ProUpgradeDialog(
            title = "PDF Report Export",
            body = "Exporting full multi-page PDF reports with charts and sample tables is a Pro feature. Upgrade to Pro to unlock PDF export, unlimited spots, and log comparison.",
            onDismiss = { showProUpgrade = false },
            onUpgrade = {
                showProUpgrade = false
                EditionFlags.openProStore(context)
            },
        )
    }
}

@Composable
private fun ResultStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = meadow.pillNeutral,
        contentColor = meadow.inkPrimary,
    ) {
        StatPill(label = label, value = value)
    }
}

@Composable
private fun ZoneRow(label: String, range: String, minutes: Double, dotColor: androidx.compose.ui.graphics.Color) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
            AppBodyText(label, style = MaterialTheme.typography.bodyMedium, color = meadow.inkPrimary)
            AppLabelText(range, color = meadow.inkMuted)
        }
        Text(
            text = String.format(Locale.US, "%.1f min", minutes),
            style = type.monoBody,
            color = meadow.inkPrimary,
        )
    }
}
