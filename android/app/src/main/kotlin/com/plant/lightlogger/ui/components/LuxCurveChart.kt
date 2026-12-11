package com.plant.lightlogger.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Sample
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.LocalMeadowTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class ChartSeries(
    val label: String,
    val samples: List<Sample>,
    val color: Color,
)

/**
 * Area sparkline that mirrors the reference "juice" chart: dashed gridlines, a glowing
 * meadow curve, gradient fill, mono axis labels and an amber peak marker.
 */
@Composable
fun LuxCurveChart(
    seriesList: List<ChartSeries>,
    thresholds: LightThresholds,
    modifier: Modifier = Modifier,
    height: Dp = 132.dp,
    showBands: Boolean = true,
    backgroundColor: Color = LocalMeadowColors.current.card,
) {
    val meadow = LocalMeadowColors.current
    val type = LocalMeadowTypography.current
    val textMeasurer = rememberTextMeasurer()

    val allSamples = seriesList.flatMap { it.samples }
    val peakSample = allSamples.maxByOrNull { it.lux }
    val peakLux = peakSample?.lux ?: 500.0
    val maxLux = max(peakLux * 1.22, 600.0)
    val firstSeries = seriesList.firstOrNull { it.samples.isNotEmpty() }

    val summary = if (peakSample == null) {
        "Light intensity curve, no samples yet"
    } else {
        val avg = allSamples.map { it.lux }.average().roundToInt()
        "Light intensity curve. Average ${formatLux(avg.toDouble())} lux, peak ${formatLux(peakLux)} lux. " +
            "Bands: low under ${thresholds.lowMax.roundToInt()}, moderate under " +
            "${thresholds.mediumMax.roundToInt()}, bright under ${thresholds.brightMax.roundToInt()} lux."
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = summary },
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val axisLabelStyle = type.axis.copy(color = meadow.inkMuted)
        val yLabelLayouts = listOf(maxLux, maxLux / 2.0, 0.0).map {
            textMeasurer.measure(formatLuxAxis(it), axisLabelStyle)
        }
        val leftGutter = max(34.dp.toPx(), yLabelLayouts.maxOf { it.size.width } + 7.dp.toPx())
        val rightGutter = 2.dp.toPx()
        val topGutter = 8.dp.toPx()
        val bottomGutter = 18.dp.toPx()
        val plotW = (w - leftGutter - rightGutter).coerceAtLeast(1f)
        val plotH = (h - topGutter - bottomGutter).coerceAtLeast(1f)

        fun yFor(lux: Double): Float {
            val norm = (lux / maxLux).coerceIn(0.0, 1.0)
            return topGutter + plotH - (norm.toFloat() * plotH)
        }

        fun xFor(index: Int, count: Int): Float {
            if (count <= 1) return leftGutter + plotW * 0.5f
            return leftGutter + (index.toFloat() / (count - 1)) * plotW
        }

        if (showBands) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()), 0f)
            listOf(topGutter, topGutter + plotH * 0.5f, topGutter + plotH).forEach { y ->
                drawLine(
                    color = meadow.chartGrid,
                    start = Offset(leftGutter, y),
                    end = Offset(w - rightGutter, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash,
                )
            }

            listOf(
                yLabelLayouts[0] to topGutter,
                yLabelLayouts[1] to topGutter + plotH * 0.5f,
                yLabelLayouts[2] to topGutter + plotH,
            ).forEach { (layout, y) ->
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        x = leftGutter - 7.dp.toPx() - layout.size.width,
                        y = y - layout.size.height / 2f,
                    ),
                )
            }
        }

        // X axis labels, spread at quarters like the reference.
        if (firstSeries != null && firstSeries.samples.isNotEmpty()) {
            val samples = firstSeries.samples
            val start = samples.first().timestampMs
            val end = samples.last().timestampMs
            if (start > 0L && end > start) {
                // Short checks (30 s quick logs) need seconds or every tick reads the same.
                val includeSeconds = end - start <= 5L * 60_000L
                val fractions = listOf(0f, 1f / 3f, 2f / 3f, 1f)
                val labels = fractions.map { frac ->
                    formatClock((start + (end - start) * frac).toLong(), includeSeconds)
                }
                val layouts = labels.map { textMeasurer.measure(it, axisLabelStyle) }
                val requiredWidth = layouts.sumOf { it.size.width } + 12.dp.toPx()
                val visibleIndices = if (requiredWidth <= plotW) {
                    listOf(0, 1, 2, 3)
                } else {
                    listOf(0, 3)
                }
                visibleIndices.forEach { index ->
                    val layout = layouts[index]
                    val centerX = leftGutter + plotW * fractions[index]
                    val x = when (index) {
                        0 -> centerX
                        3 -> centerX - layout.size.width
                        else -> centerX - layout.size.width / 2f
                    }
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(x, h - layout.size.height),
                    )
                }
            }
        }

        seriesList.forEach { series ->
            val points = series.samples
            if (points.isEmpty()) return@forEach

            val coords = points.mapIndexed { index, sample ->
                Offset(xFor(index, points.size), yFor(sample.lux))
            }

            if (coords.size == 1) {
                drawCircle(color = series.color.copy(alpha = 0.22f), radius = 9.dp.toPx(), center = coords.first())
                drawCircle(color = series.color, radius = 4.dp.toPx(), center = coords.first())
                return@forEach
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val previous = coords[i - 1]
                    val current = coords[i]
                    val midX = (previous.x + current.x) * 0.5f
                    cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, topGutter + plotH)
                lineTo(coords.first().x, topGutter + plotH)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        series.color.copy(alpha = 0.28f),
                        series.color.copy(alpha = 0.0f),
                    ),
                    startY = topGutter,
                    endY = topGutter + plotH,
                ),
            )

            // Soft glow under the stroke, approximating the reference drop-shadow.
            drawPath(
                path = linePath,
                color = series.color.copy(alpha = 0.22f),
                style = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            drawPath(
                path = linePath,
                color = series.color,
                style = Stroke(
                    width = 2.25.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Amber peak marker for the first series (the reference's "peak" badge on the chart).
        if (firstSeries != null && firstSeries.samples.size > 1) {
            val peakIndex = firstSeries.samples.indices.maxByOrNull { firstSeries.samples[it].lux } ?: -1
            if (peakIndex >= 0) {
                val peakPoint = Offset(
                    x = xFor(peakIndex, firstSeries.samples.size),
                    y = yFor(firstSeries.samples[peakIndex].lux),
                )
                drawCircle(
                    color = meadow.solarAmber.copy(alpha = 0.24f),
                    radius = 8.dp.toPx(),
                    center = peakPoint,
                )
                drawCircle(
                    color = meadow.solarAmber,
                    radius = 4.dp.toPx(),
                    center = peakPoint,
                )
                drawCircle(
                    color = backgroundColor,
                    radius = 4.dp.toPx(),
                    center = peakPoint,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
    }
}

private fun formatLuxAxis(value: Double): String = when {
    value >= 10000 -> "${(value / 1000.0).roundToInt()}k"
    else -> value.roundToInt().toString()
}

private fun formatClock(timestampMs: Long, includeSeconds: Boolean): String =
    SimpleDateFormat(if (includeSeconds) "HH:mm:ss" else "HH:mm", Locale.US).format(Date(timestampMs))
