package com.plant.lightlogger.ui.screens.compare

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.plant.lightlogger.core.displayName
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.core.formatSessionTime
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.SessionStats
import com.plant.lightlogger.domain.model.Spot
import com.plant.lightlogger.ui.components.AppBodyText
import com.plant.lightlogger.ui.components.AppLabelText
import com.plant.lightlogger.ui.components.CategoryBadge
import com.plant.lightlogger.ui.components.ChartSeries
import com.plant.lightlogger.ui.components.LuxCurveChart
import com.plant.lightlogger.ui.components.StatCapsule
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Side-by-side overlay of exactly the two logs selected on the History screen.
 */
@Composable
fun CompareScreen(
    first: Session,
    second: Session,
    spots: List<Spot>,
    thresholds: LightThresholds,
    analyze: (Session) -> SessionStats,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    val typography = LocalMeadowTypography.current
    val reflow = LocalDensity.current.fontScale > 1.3f
    val cardShape = RoundedCornerShape(24.dp)
    val spotsById = remember(spots) { spots.associateBy { it.id } }
    val firstName = first.displayName(spotsById[first.spotId]?.name)
    val secondName = second.displayName(spotsById[second.spotId]?.name)
    val firstColor = meadow.chartStroke
    val secondColor = meadow.solarAmber
    val firstStats = remember(first.id, thresholds) { analyze(first) }
    val secondStats = remember(second.id, thresholds) { analyze(second) }

    val peakDifference = firstStats.peakLux.roundToInt() - secondStats.peakLux.roundToInt()
    val firstIsBrighter = peakDifference > 0
    val secondIsBrighter = peakDifference < 0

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
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to history",
                        tint = meadow.inkSecondary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Compare logs",
                        style = typography.screenTitle,
                        color = meadow.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AppLabelText("Two light curves overlaid on one chart", color = meadow.inkMuted)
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
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    LuxCurveChart(
                        seriesList = listOf(
                            ChartSeries(firstName, first.samples, firstColor),
                            ChartSeries(secondName, second.samples, secondColor),
                        ),
                        thresholds = thresholds,
                        height = 246.dp,
                        backgroundColor = meadow.card,
                    )

                    Text(
                        text = "Difference",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = meadow.inkMuted,
                    )

                    DeltaSummaryRow(
                        firstStats = firstStats,
                        secondStats = secondStats,
                        firstColor = firstColor,
                        secondColor = secondColor,
                        reflow = reflow,
                    )
                }
            }
        }

        item {
            CompareLogCard(
                name = firstName,
                session = first,
                stats = firstStats,
                color = firstColor,
                isBrighterPeak = firstIsBrighter,
                reflow = reflow,
            )
        }

        item {
            CompareLogCard(
                name = secondName,
                session = second,
                stats = secondStats,
                color = secondColor,
                isBrighterPeak = secondIsBrighter,
                reflow = reflow,
            )
        }
    }
}

@Composable
private fun DeltaSummaryRow(
    firstStats: SessionStats,
    secondStats: SessionStats,
    firstColor: Color,
    secondColor: Color,
    reflow: Boolean,
) {
    val deltas = listOf(
        Triple("Peak", firstStats.peakLux, secondStats.peakLux),
        Triple("Avg", firstStats.averageLux, secondStats.averageLux),
        Triple("Median", firstStats.medianLux, secondStats.medianLux),
    )
    if (reflow) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            deltas.forEach { (label, a, b) ->
                DeltaCapsule(label, a, b, firstColor, secondColor, Modifier.fillMaxWidth())
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            deltas.forEach { (label, a, b) ->
                DeltaCapsule(label, a, b, firstColor, secondColor, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DeltaCapsule(
    label: String,
    firstVal: Double,
    secondVal: Double,
    firstColor: Color,
    secondColor: Color,
    modifier: Modifier = Modifier,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val diff = (firstVal - secondVal).roundToInt()
    val dotColor = when {
        diff > 0 -> firstColor
        diff < 0 -> secondColor
        else -> meadow.inkMuted
    }
    val valueText = if (diff == 0) "Same" else "${formatLux(abs(diff).toDouble())} lx"

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = meadow.pillNeutral,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = meadow.inkMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (diff != 0) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(dotColor, CircleShape),
                    )
                }
                Text(
                    text = valueText,
                    style = type.stat,
                    color = meadow.inkPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
            }
        }
    }
}

@Composable
private fun CompareLogCard(
    name: String,
    session: Session,
    stats: SessionStats,
    color: Color,
    isBrighterPeak: Boolean,
    reflow: Boolean,
) {
    val meadow = LocalMeadowColors.current
    val typography = LocalMeadowTypography.current
    val cardShape = RoundedCornerShape(24.dp)
    val borderColor = if (isBrighterPeak) color else meadow.borderCard
    val borderWidth = if (isBrighterPeak) 1.5.dp else 1.dp
    val containerColor = if (isBrighterPeak) color.copy(alpha = if (meadow.isDark) 0.10f else 0.06f) else meadow.card

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(borderWidth, borderColor, cardShape),
        shape = cardShape,
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (isBrighterPeak) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = color.copy(alpha = 0.16f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Brighter peak",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = color,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color, CircleShape),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = typography.cardTitle,
                        color = meadow.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AppBodyText(
                        text = formatSessionTime(session),
                        color = meadow.inkMuted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(Modifier.width(10.dp))
                CategoryBadge(stats.category)
            }

            if (session.note.isNotBlank()) {
                AppBodyText(
                    text = session.note,
                    color = meadow.inkSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (reflow) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatCapsule("Peak", "${formatLux(stats.peakLux)} lx", Modifier.fillMaxWidth())
                    StatCapsule("Average", "${formatLux(stats.averageLux)} lx", Modifier.fillMaxWidth())
                    StatCapsule("Median", "${formatLux(stats.medianLux)} lx", Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatCapsule("Peak", "${formatLux(stats.peakLux)} lx", Modifier.weight(1f))
                    StatCapsule("Avg", "${formatLux(stats.averageLux)} lx", Modifier.weight(1f))
                    StatCapsule("Median", "${formatLux(stats.medianLux)} lx", Modifier.weight(1f))
                }
            }
        }
    }
}
