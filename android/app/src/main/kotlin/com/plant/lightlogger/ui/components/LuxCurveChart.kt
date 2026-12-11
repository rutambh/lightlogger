package com.plant.lightlogger.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.plant.lightlogger.core.chartAxisTimestamps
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

private data class CachedSeriesDraw(
    val color: Color,
    val singlePoint: Offset?,
    val linePath: Path?,
    val fillPath: Path?,
    val fillBrush: Brush?,
)

private data class CachedTextDraw(
    val layout: TextLayoutResult,
    val topLeft: Offset,
)

private data class CachedDotDraw(
    val color: Color,
    val center: Offset,
    val radius: Float,
)

/**
 * Area sparkline that mirrors the reference "juice" chart: dashed gridlines, a glowing
 * meadow curve, gradient fill, mono axis labels and an amber peak marker.
 * Uses [drawWithCache] so scrolling History/Spots never re-measures text or rebuilds paths per frame.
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

    val allSamples = remember(seriesList) { seriesList.flatMap { it.samples } }
    val peakSample = remember(allSamples) { allSamples.maxByOrNull { it.lux } }
    val peakLux = peakSample?.lux ?: 500.0
    val maxLux = max(peakLux * 1.22, 600.0)
    val firstSeries = remember(seriesList) { seriesList.firstOrNull { it.samples.isNotEmpty() } }

    val summary = remember(peakSample, allSamples, thresholds) {
        if (peakSample == null) {
            "Light intensity curve, no samples yet"
        } else {
            val avg = allSamples.map { it.lux }.average().roundToInt()
            "Light intensity curve. Average ${formatLux(avg.toDouble())} lux, peak ${formatLux(peakLux)} lux. " +
                "Bands: low under ${thresholds.lowMax.roundToInt()}, moderate under " +
                "${thresholds.mediumMax.roundToInt()}, bright under ${thresholds.brightMax.roundToInt()} lux."
        }
    }

    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = summary }
            .drawWithCache {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }

                val timedSeries = seriesList.filter {
                    val s = it.samples
                    s.isNotEmpty() && s.first().timestampMs > 0L && s.last().timestampMs > s.first().timestampMs
                }
                val isMultiSeries = seriesList.size > 1
                val xAxisRowCount = if (isMultiSeries) timedSeries.size.coerceAtLeast(1) else 1
                val rowHeightPx = 15.dp.toPx()

                val axisLabelStyle = type.axis.copy(color = meadow.inkMuted)
                val yLabelLayouts = listOf(maxLux, maxLux / 2.0, 0.0).map {
                    textMeasurer.measure(formatLuxAxis(it), axisLabelStyle)
                }
                val leftGutter = max(34.dp.toPx(), yLabelLayouts.maxOf { it.size.width } + 7.dp.toPx())
                val rightGutter = 2.dp.toPx()
                val topGutter = 8.dp.toPx()
                val bottomGutter = if (xAxisRowCount > 1) (xAxisRowCount * rowHeightPx) + 8.dp.toPx() else 18.dp.toPx()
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

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()), 0f)
                val gridYs = listOf(topGutter, topGutter + plotH * 0.5f, topGutter + plotH)
                val yLabels = listOf(
                    yLabelLayouts[0] to topGutter,
                    yLabelLayouts[1] to topGutter + plotH * 0.5f,
                    yLabelLayouts[2] to topGutter + plotH,
                ).map { (layout, y) ->
                    CachedTextDraw(
                        layout = layout,
                        topLeft = Offset(
                            x = leftGutter - 7.dp.toPx() - layout.size.width,
                            y = y - layout.size.height / 2f,
                        ),
                    )
                }

                val xTexts = mutableListOf<CachedTextDraw>()
                val xRowDots = mutableListOf<CachedDotDraw>()

                if (isMultiSeries) {
                    timedSeries.forEachIndexed { rowIdx, series ->
                        val samples = series.samples
                        val start = samples.first().timestampMs
                        val end = samples.last().timestampMs
                        val includeSeconds = end - start <= 5L * 60_000L
                        val ticks = chartAxisTimestamps(start, end)
                        val fractions = ticks.indices.map { it / (ticks.size - 1).toFloat() }
                        val labels = ticks.map { formatClock(it, includeSeconds) }
                        val seriesAxisStyle = type.axis.copy(color = series.color)
                        val layouts = labels.map { textMeasurer.measure(it, seriesAxisStyle) }
                        val requiredWidth = layouts.sumOf { it.size.width } + 12.dp.toPx()
                        val visibleIndices = if (requiredWidth <= plotW) listOf(0, 1, 2, 3) else listOf(0, 3)
                        val rowTop = topGutter + plotH + 6.dp.toPx() + rowIdx * rowHeightPx
                        val sampleHeight = layouts.firstOrNull()?.size?.height ?: 12

                        xRowDots += CachedDotDraw(
                            color = series.color,
                            center = Offset(leftGutter - 7.dp.toPx(), rowTop + sampleHeight / 2f),
                            radius = 2.8.dp.toPx(),
                        )

                        visibleIndices.forEach { index ->
                            val layout = layouts[index]
                            val centerX = leftGutter + plotW * fractions[index]
                            val x = when (index) {
                                0 -> centerX
                                3 -> centerX - layout.size.width
                                else -> centerX - layout.size.width / 2f
                            }
                            xTexts += CachedTextDraw(layout, Offset(x, rowTop))
                        }
                    }
                } else if (firstSeries != null && firstSeries.samples.isNotEmpty()) {
                    val samples = firstSeries.samples
                    val start = samples.first().timestampMs
                    val end = samples.last().timestampMs
                    if (start > 0L && end > start) {
                        val includeSeconds = end - start <= 5L * 60_000L
                        val ticks = chartAxisTimestamps(start, end)
                        val fractions = ticks.indices.map { it / (ticks.size - 1).toFloat() }
                        val labels = ticks.map { formatClock(it, includeSeconds) }
                        val layouts = labels.map { textMeasurer.measure(it, axisLabelStyle) }
                        val requiredWidth = layouts.sumOf { it.size.width } + 12.dp.toPx()
                        val visibleIndices = if (requiredWidth <= plotW) listOf(0, 1, 2, 3) else listOf(0, 3)
                        visibleIndices.forEach { index ->
                            val layout = layouts[index]
                            val centerX = leftGutter + plotW * fractions[index]
                            val x = when (index) {
                                0 -> centerX
                                3 -> centerX - layout.size.width
                                else -> centerX - layout.size.width / 2f
                            }
                            xTexts += CachedTextDraw(layout, Offset(x, h - layout.size.height))
                        }
                    }
                }

                val cachedSeries = seriesList.mapNotNull { series ->
                    val points = series.samples
                    if (points.isEmpty()) return@mapNotNull null
                    val coords = points.mapIndexed { index, sample ->
                        Offset(xFor(index, points.size), yFor(sample.lux))
                    }
                    if (coords.size == 1) {
                        CachedSeriesDraw(series.color, coords.first(), null, null, null)
                    } else {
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
                        val fillBrush = Brush.verticalGradient(
                            colors = listOf(
                                series.color.copy(alpha = 0.28f),
                                series.color.copy(alpha = 0.0f),
                            ),
                            startY = topGutter,
                            endY = topGutter + plotH,
                        )
                        CachedSeriesDraw(series.color, null, linePath, fillPath, fillBrush)
                    }
                }

                val peakDots = mutableListOf<CachedDotDraw>()
                if (isMultiSeries) {
                    seriesList.forEach { series ->
                        if (series.samples.size > 1) {
                            val peakIndex = series.samples.indices.maxByOrNull { series.samples[it].lux } ?: -1
                            if (peakIndex >= 0) {
                                peakDots += CachedDotDraw(
                                    color = series.color,
                                    center = Offset(
                                        x = xFor(peakIndex, series.samples.size),
                                        y = yFor(series.samples[peakIndex].lux),
                                    ),
                                    radius = 3.8.dp.toPx(),
                                )
                            }
                        }
                    }
                } else if (firstSeries != null && firstSeries.samples.size > 1) {
                    val peakIndex = firstSeries.samples.indices.maxByOrNull { firstSeries.samples[it].lux } ?: -1
                    if (peakIndex >= 0) {
                        peakDots += CachedDotDraw(
                            color = meadow.solarAmber,
                            center = Offset(
                                x = xFor(peakIndex, firstSeries.samples.size),
                                y = yFor(firstSeries.samples[peakIndex].lux),
                            ),
                            radius = 4.dp.toPx(),
                        )
                    }
                }

                val gridStrokePx = 1.dp.toPx()
                val glowStroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val lineStroke = Stroke(width = 2.25.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val ringStroke = Stroke(width = 1.5.dp.toPx())
                val singleOuterR = 9.dp.toPx()
                val singleInnerR = 4.dp.toPx()

                onDrawBehind {
                    if (showBands) {
                        gridYs.forEach { y ->
                            drawLine(
                                color = meadow.chartGrid,
                                start = Offset(leftGutter, y),
                                end = Offset(w - rightGutter, y),
                                strokeWidth = gridStrokePx,
                                pathEffect = dashEffect,
                            )
                        }
                        yLabels.forEach { drawText(it.layout, topLeft = it.topLeft) }
                    }

                    xRowDots.forEach { drawCircle(color = it.color, radius = it.radius, center = it.center) }
                    xTexts.forEach { drawText(it.layout, topLeft = it.topLeft) }

                    cachedSeries.forEach { s ->
                        if (s.singlePoint != null) {
                            drawCircle(color = s.color.copy(alpha = 0.22f), radius = singleOuterR, center = s.singlePoint)
                            drawCircle(color = s.color, radius = singleInnerR, center = s.singlePoint)
                        } else if (s.linePath != null && s.fillPath != null && s.fillBrush != null) {
                            drawPath(path = s.fillPath, brush = s.fillBrush)
                            drawPath(path = s.linePath, color = s.color.copy(alpha = 0.22f), style = glowStroke)
                            drawPath(path = s.linePath, color = s.color, style = lineStroke)
                        }
                    }

                    peakDots.forEach { dot ->
                        drawCircle(color = dot.color.copy(alpha = 0.24f), radius = dot.radius * 2f, center = dot.center)
                        drawCircle(color = dot.color, radius = dot.radius, center = dot.center)
                        drawCircle(color = backgroundColor, radius = dot.radius, center = dot.center, style = ringStroke)
                    }
                }
            },
    )
}

private fun formatLuxAxis(value: Double): String = when {
    value >= 10000 -> "${(value / 1000.0).roundToInt()}k"
    else -> value.roundToInt().toString()
}

private fun formatClock(timestampMs: Long, includeSeconds: Boolean): String =
    SimpleDateFormat(if (includeSeconds) "HH:mm:ss" else "HH:mm", Locale.US).format(Date(timestampMs))
