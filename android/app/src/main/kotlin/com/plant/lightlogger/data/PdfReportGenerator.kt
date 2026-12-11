package com.plant.lightlogger.data

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.plant.lightlogger.R
import com.plant.lightlogger.core.EditionFlags
import com.plant.lightlogger.core.chartAxisTimestamps
import com.plant.lightlogger.core.displayName
import com.plant.lightlogger.core.formatLux
import com.plant.lightlogger.domain.model.LightCategory
import com.plant.lightlogger.domain.model.LightThresholds
import com.plant.lightlogger.domain.model.Sample
import com.plant.lightlogger.domain.model.Session
import com.plant.lightlogger.domain.model.SessionStats
import com.plant.lightlogger.domain.model.Spot
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Renders a multi-page A4 PDF session report using Android's native [PdfDocument] API.
 */
object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    private val COLOR_MEADOW = Color.rgb(46, 94, 24)       // #2E5E18
    private val COLOR_MEADOW_SOFT = Color.rgb(241, 247, 236) // #F1F7EC
    private val COLOR_AMBER = Color.rgb(174, 128, 22)      // #AE8016
    private val COLOR_AMBER_SOFT = Color.rgb(253, 245, 226) // #FDF5E2
    private val COLOR_INK = Color.rgb(32, 37, 30)          // #20251E
    private val COLOR_INK_SECONDARY = Color.rgb(93, 99, 90) // #5D635A
    private val COLOR_INK_MUTED = Color.rgb(122, 128, 120) // #7A8078
    private val COLOR_CARD_BG = Color.rgb(249, 250, 247)   // #F9FAF7
    private val COLOR_BORDER = Color.rgb(225, 229, 221)    // #E1E5DD
    private val COLOR_ZEBRA = Color.rgb(246, 248, 244)     // #F6F8F4

    fun generate(
        context: Context,
        session: Session,
        spot: Spot?,
        stats: SessionStats,
        thresholds: LightThresholds,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "light_session_${session.id}.pdf")

        val rowsPerTablePage = 32
        val sampleCount = session.samples.size
        val tablePages = if (sampleCount == 0) 0 else ((sampleCount + rowsPerTablePage - 1) / rowsPerTablePage)
        val totalPages = 1 + tablePages

        val document = PdfDocument()
        try {
            // Page 1: Executive Summary, Chart & Zone Breakdown
            val page1Info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page1 = document.startPage(page1Info)
            drawSummaryPage(
                canvas = page1.canvas,
                context = context,
                session = session,
                spot = spot,
                stats = stats,
                thresholds = thresholds,
                totalPages = totalPages,
            )
            document.finishPage(page1)

            // Pages 2..N: Paginated Sample Readings Table
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
            for (p in 0 until tablePages) {
                val pageNum = p + 2
                val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                val page = document.startPage(info)
                val fromIdx = p * rowsPerTablePage
                val toIdx = minOf(fromIdx + rowsPerTablePage, sampleCount)
                drawSamplesPage(
                    canvas = page.canvas,
                    session = session,
                    spot = spot,
                    thresholds = thresholds,
                    samples = session.samples.subList(fromIdx, toIdx),
                    startIndex = fromIdx + 1,
                    timeFormat = timeFormat,
                    pageNum = pageNum,
                    totalPages = totalPages,
                )
                document.finishPage(page)
            }

            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
        return file
    }

    private fun drawSummaryPage(
        canvas: Canvas,
        context: Context,
        session: Session,
        spot: Spot?,
        stats: SessionStats,
        thresholds: LightThresholds,
        totalPages: Int,
    ) {
        var y = MARGIN

        // 1. Header Banner
        y = drawHeader(canvas, context, y)
        y += 14f

        // 2. Session Overview Card
        y = drawOverviewCard(canvas, session, spot, stats, y)
        y += 14f

        // 3. Key Metrics Strip (Median, Peak, Average, Active Light)
        y = drawMetricsRow(canvas, stats, y)
        y += 14f

        // 4. Vector Lux Intensity Curve
        y = drawChartCard(canvas, session, stats, y)
        y += 14f

        // 5. Light Intensity Zone Breakdown
        drawBreakdownCard(canvas, stats, thresholds, y)

        // 6. Footer
        drawFooter(canvas, 1, totalPages)
    }

    private fun drawHeader(canvas: Canvas, context: Context, startY: Float): Float {
        val logoSize = 34f
        val logoBitmap = runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.ic_brand_logo)
        }.getOrNull()

        if (logoBitmap != null) {
            val dest = RectF(MARGIN, startY, MARGIN + logoSize, startY + logoSize)
            val clipPath = Path().apply { addRoundRect(dest, 7f, 7f, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(logoBitmap, null, dest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
            logoBitmap.recycle()
        }

        val textX = if (logoBitmap != null) MARGIN + logoSize + 10f else MARGIN
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MEADOW
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        val appTitle = if (EditionFlags.isPro) "Light Logger Pro" else "Light Logger"
        canvas.drawText(appTitle, textX, startY + 14f, titlePaint)
        canvas.drawText("AMBIENT LIGHT SESSION REPORT", textX, startY + 27f, subtitlePaint)

        // Right side: generated date + Pro pill
        val dateStr = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date())
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8.5f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Generated $dateStr", PAGE_WIDTH - MARGIN, startY + 13f, rightPaint)

        if (EditionFlags.isPro) {
            val pillW = 66f
            val pillH = 16f
            val pillRect = RectF(PAGE_WIDTH - MARGIN - pillW, startY + 18f, PAGE_WIDTH - MARGIN, startY + 18f + pillH)
            canvas.drawRoundRect(pillRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_MEADOW_SOFT })
            val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_MEADOW
                textSize = 7.5f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("PRO REPORT", pillRect.centerX(), pillRect.centerY() + 2.8f, pillTextPaint)
        }

        val ruleY = startY + logoSize + 10f
        canvas.drawLine(
            MARGIN,
            ruleY,
            PAGE_WIDTH - MARGIN,
            ruleY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_MEADOW
                strokeWidth = 1.5f
            },
        )
        return ruleY
    }

    private fun drawOverviewCard(
        canvas: Canvas,
        session: Session,
        spot: Spot?,
        stats: SessionStats,
        startY: Float,
    ): Float {
        val hasNote = session.note.isNotBlank()
        val cardH = if (hasNote) 114f else 92f
        val rect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + cardH)
        drawCard(canvas, rect)

        val pad = 14f
        val title = session.displayName(spot?.name)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 15f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(truncateText(title, titlePaint, CONTENT_WIDTH - 140f), MARGIN + pad, startY + 23f, titlePaint)

        // Category badge on top-right
        val isAmber = stats.category == LightCategory.Low || stats.category == LightCategory.Direct
        val badgeBg = if (isAmber) COLOR_AMBER_SOFT else COLOR_MEADOW_SOFT
        val badgeInk = if (isAmber) COLOR_AMBER else COLOR_MEADOW
        val badgeText = when (stats.category) {
            LightCategory.Low -> "DIM / LOW"
            LightCategory.Medium -> "MODERATE"
            LightCategory.BrightIndirect -> "BRIGHT"
            LightCategory.Direct -> "INTENSE / DIRECT"
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = badgeInk
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val badgeW = max(84f, badgePaint.measureText(badgeText) + 20f)
        val badgeRect = RectF(PAGE_WIDTH - MARGIN - pad - badgeW, startY + 10f, PAGE_WIDTH - MARGIN - pad, startY + 27f)
        canvas.drawRoundRect(badgeRect, 8.5f, 8.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeBg })
        canvas.drawText(badgeText, badgeRect.centerX(), badgeRect.centerY() + 2.8f, badgePaint)

        // Metadata 3-column grid
        val recordedDate = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.US).format(Date(session.startTimeMs))
        val endTime = SimpleDateFormat("HH:mm", Locale.US).format(Date(session.endTimeMs))
        val durationMin = ((session.endTimeMs - session.startTimeMs) / 60_000.0).coerceAtLeast(0.0)
        val durationStr = if (durationMin < 1.0) "${((session.endTimeMs - session.startTimeMs) / 1000L).coerceAtLeast(1L)}s"
        else String.format(Locale.US, "%.1f min", durationMin)
        val statusStr = when {
            stats.saturatedCount > 0 -> "${stats.saturatedCount} saturated"
            session.isPartial -> "Partial log"
            else -> "Complete"
        }

        val colW = (CONTENT_WIDTH - pad * 2) / 3f
        val row1Y = startY + 46f
        val row2Y = startY + 72f
        drawMetaItem(canvas, "RECORDED", "$recordedDate – $endTime", MARGIN + pad, row1Y)
        drawMetaItem(canvas, "DURATION", durationStr, MARGIN + pad + colW, row1Y)
        drawMetaItem(canvas, "INTERVAL", "${session.intervalSeconds}s", MARGIN + pad + colW * 2, row1Y)

        val minLux = session.samples.minOfOrNull { it.lux } ?: 0.0
        drawMetaItem(canvas, "SAMPLES", "${session.samples.size} readings", MARGIN + pad, row2Y)
        drawMetaItem(canvas, "SENSOR STATUS", statusStr, MARGIN + pad + colW, row2Y)
        drawMetaItem(canvas, "MIN LUX", "${formatLux(minLux)} lx", MARGIN + pad + colW * 2, row2Y)

        if (hasNote) {
            val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_SECONDARY
                textSize = 9f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            }
            canvas.drawText(
                truncateText("Note: ${session.note}", notePaint, CONTENT_WIDTH - pad * 2),
                MARGIN + pad,
                startY + 99f,
                notePaint,
            )
        }

        return startY + cardH
    }

    private fun drawMetaItem(canvas: Canvas, label: String, value: String, x: Float, y: Float) {
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 7.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(label, x, y, labelPaint)
        canvas.drawText(value, x, y + 12f, valPaint)
    }

    private fun drawMetricsRow(canvas: Canvas, stats: SessionStats, startY: Float): Float {
        val gap = 10f
        val tileW = (CONTENT_WIDTH - gap * 3) / 4f
        val tileH = 62f

        val items = listOf(
            Triple("MEDIAN LUX", "${formatLux(stats.medianLux)} lx", COLOR_MEADOW),
            Triple("PEAK LUX", "${formatLux(stats.peakLux)} lx", COLOR_AMBER),
            Triple("AVERAGE LUX", "${formatLux(stats.averageLux)} lx", COLOR_INK),
            Triple("ACTIVE LIGHT", String.format(Locale.US, "%.1f hrs", stats.lightHours), COLOR_INK),
        )

        items.forEachIndexed { idx, (label, value, accent) ->
            val x = MARGIN + idx * (tileW + gap)
            val rect = RectF(x, startY, x + tileW, startY + tileH)
            drawCard(canvas, rect, bgColor = if (idx == 0) COLOR_MEADOW_SOFT else COLOR_CARD_BG)

            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 7.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.06f
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 15f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            canvas.drawText(label, x + 12f, startY + 20f, labelPaint)
            canvas.drawText(value, x + 12f, startY + 44f, valPaint)
        }
        return startY + tileH
    }

    private fun drawChartCard(
        canvas: Canvas,
        session: Session,
        stats: SessionStats,
        startY: Float,
    ): Float {
        val cardH = 228f
        val rect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + cardH)
        drawCard(canvas, rect, bgColor = Color.WHITE)

        val pad = 16f
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 12f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("Light Intensity Over Time", MARGIN + pad, startY + 22f, headingPaint)

        val samples = session.samples
        if (samples.isEmpty()) {
            val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 10f
            }
            canvas.drawText("No samples recorded in this session.", MARGIN + pad, startY + 110f, emptyPaint)
            return startY + cardH
        }

        val leftGutter = 44f
        val plotLeft = MARGIN + pad + leftGutter
        val plotRight = PAGE_WIDTH - MARGIN - pad
        val plotTop = startY + 40f
        val plotBottom = startY + cardH - 30f
        val plotW = (plotRight - plotLeft).coerceAtLeast(1f)
        val plotH = (plotBottom - plotTop).coerceAtLeast(1f)

        val maxLux = max(stats.peakLux * 1.2, 600.0)
        fun yFor(lux: Double): Float {
            val norm = (lux / maxLux).coerceIn(0.0, 1.0)
            return plotBottom - (norm.toFloat() * plotH)
        }
        fun xFor(idx: Int): Float {
            if (samples.size <= 1) return plotLeft + plotW * 0.5f
            return plotLeft + (idx.toFloat() / (samples.size - 1)) * plotW
        }

        // Dashed horizontal gridlines & Y labels
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
        }
        val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        listOf(maxLux, maxLux / 2.0, 0.0).forEach { v ->
            val gy = yFor(v)
            canvas.drawLine(plotLeft, gy, plotRight, gy, gridPaint)
            val label = if (v >= 10000) "${(v / 1000.0).roundToInt()}k" else v.roundToInt().toString()
            canvas.drawText(label, plotLeft - 6f, gy + 3f, axisPaint)
        }

        // X-axis timestamps
        val startMs = samples.first().timestampMs
        val endMs = samples.last().timestampMs
        if (startMs > 0L && endMs > startMs) {
            val includeSec = endMs - startMs <= 5L * 60_000L
            val fmt = SimpleDateFormat(if (includeSec) "HH:mm:ss" else "HH:mm", Locale.US)
            val ticks = chartAxisTimestamps(startMs, endMs)
            val xAxisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK_MUTED
                textSize = 8f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            ticks.forEachIndexed { idx, ts ->
                val frac = idx / (ticks.size - 1).toFloat()
                val tx = plotLeft + plotW * frac
                xAxisPaint.textAlign = when (idx) {
                    0 -> Paint.Align.LEFT
                    ticks.lastIndex -> Paint.Align.RIGHT
                    else -> Paint.Align.CENTER
                }
                canvas.drawText(fmt.format(Date(ts)), tx, plotBottom + 14f, xAxisPaint)
            }
        }

        // Curve path + gradient fill
        if (samples.size == 1) {
            val cx = xFor(0)
            val cy = yFor(samples[0].lux)
            canvas.drawCircle(cx, cy, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_MEADOW })
        } else {
            val linePath = Path().apply {
                moveTo(xFor(0), yFor(samples[0].lux))
                for (i in 1 until samples.size) {
                    val px = xFor(i - 1)
                    val py = yFor(samples[i - 1].lux)
                    val cx = xFor(i)
                    val cy = yFor(samples[i].lux)
                    val midX = (px + cx) * 0.5f
                    cubicTo(midX, py, midX, cy, cx, cy)
                }
            }
            val fillPath = Path(linePath).apply {
                lineTo(xFor(samples.lastIndex), plotBottom)
                lineTo(xFor(0), plotBottom)
                close()
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = LinearGradient(
                    0f,
                    plotTop,
                    0f,
                    plotBottom,
                    Color.argb(65, 46, 94, 24),
                    Color.argb(0, 46, 94, 24),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawPath(fillPath, fillPaint)

            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = COLOR_MEADOW
                strokeWidth = 2f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(linePath, strokePaint)

            // Peak dot + callout
            val peakIdx = samples.indices.maxByOrNull { samples[it].lux } ?: 0
            val px = xFor(peakIdx)
            val py = yFor(samples[peakIdx].lux)
            canvas.drawCircle(px, py, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 174, 128, 22) })
            canvas.drawCircle(px, py, 3.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_AMBER })
        }

        return startY + cardH
    }

    private fun drawBreakdownCard(
        canvas: Canvas,
        stats: SessionStats,
        thresholds: LightThresholds,
        startY: Float,
    ): Float {
        val cardH = 160f
        val rect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + cardH)
        drawCard(canvas, rect)

        val pad = 16f
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 12f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("Light Intensity Zone Breakdown", MARGIN + pad, startY + 22f, headingPaint)

        val totalMin = (stats.breakdown.lowMinutes + stats.breakdown.mediumMinutes +
            stats.breakdown.brightMinutes + stats.breakdown.intenseMinutes).coerceAtLeast(0.001)

        data class ZoneItem(val name: String, val range: String, val minutes: Double, val color: Int)
        val zones = listOf(
            ZoneItem("Dim / Low", "< ${thresholds.lowMax.roundToInt()} lx", stats.breakdown.lowMinutes, COLOR_AMBER),
            ZoneItem("Moderate", "${thresholds.lowMax.roundToInt()}–${thresholds.mediumMax.roundToInt()} lx", stats.breakdown.mediumMinutes, COLOR_MEADOW),
            ZoneItem("Bright", "${thresholds.mediumMax.roundToInt()}–${thresholds.brightMax.roundToInt()} lx", stats.breakdown.brightMinutes, COLOR_MEADOW),
            ZoneItem("Intense / Direct", "> ${thresholds.brightMax.roundToInt()} lx", stats.breakdown.intenseMinutes, COLOR_AMBER),
        )

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rangePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 9f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val barLeft = MARGIN + pad + 185f
        val barRight = PAGE_WIDTH - MARGIN - pad - 88f
        val barW = (barRight - barLeft).coerceAtLeast(40f)

        zones.forEachIndexed { idx, z ->
            val rowY = startY + 46f + idx * 27f
            val pct = (z.minutes / totalMin).toFloat().coerceIn(0f, 1f)
            canvas.drawText(z.name, MARGIN + pad, rowY, namePaint)
            canvas.drawText(z.range, MARGIN + pad + 92f, rowY, rangePaint)

            val trackRect = RectF(barLeft, rowY - 7f, barLeft + barW, rowY - 1f)
            canvas.drawRoundRect(trackRect, 3f, 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BORDER })
            if (pct > 0f) {
                val fillW = max(6f, barW * pct)
                val fillRect = RectF(barLeft, rowY - 7f, barLeft + fillW, rowY - 1f)
                canvas.drawRoundRect(fillRect, 3f, 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = z.color })
            }

            val minsFormatted = String.format(Locale.US, "%.1f m (%d%%)", z.minutes, (pct * 100f).roundToInt())
            canvas.drawText(minsFormatted, PAGE_WIDTH - MARGIN - pad, rowY, valPaint)
        }

        return startY + cardH
    }

    private fun drawSamplesPage(
        canvas: Canvas,
        session: Session,
        spot: Spot?,
        thresholds: LightThresholds,
        samples: List<Sample>,
        startIndex: Int,
        timeFormat: SimpleDateFormat,
        pageNum: Int,
        totalPages: Int,
    ) {
        var y = MARGIN
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8.5f
        }
        canvas.drawText("Sample Readings — ${session.displayName(spot?.name)}", MARGIN, y + 14f, headingPaint)
        canvas.drawText("${session.samples.size} total readings · ${session.intervalSeconds}s interval", MARGIN, y + 27f, subPaint)
        y += 38f

        // Table Header
        val headerH = 22f
        val headerRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + headerH)
        canvas.drawRoundRect(headerRect, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_MEADOW_SOFT })

        val col1 = MARGIN + 12f
        val col2 = MARGIN + 58f
        val col3 = MARGIN + 180f
        val col4 = MARGIN + 290f
        val col5 = MARGIN + 415f

        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MEADOW
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val thY = y + 14f
        canvas.drawText("#", col1, thY, thPaint)
        canvas.drawText("TIMESTAMP", col2, thY, thPaint)
        canvas.drawText("LUX", col3, thY, thPaint)
        canvas.drawText("ZONE", col4, thY, thPaint)
        canvas.drawText("STATUS", col5, thY, thPaint)
        y += headerH + 4f

        val rowH = 22f
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_SECONDARY
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        samples.forEachIndexed { idx, sample ->
            if (idx % 2 == 1) {
                val rowRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH)
                canvas.drawRoundRect(rowRect, 4f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ZEBRA })
            }
            val textY = y + 14f
            val zone = when {
                sample.lux < thresholds.lowMax -> "Dim / Low"
                sample.lux < thresholds.mediumMax -> "Moderate"
                sample.lux < thresholds.brightMax -> "Bright"
                else -> "Intense / Direct"
            }
            val status = if (sample.isSaturated) "Saturated" else "Normal"

            canvas.drawText("${startIndex + idx}", col1, textY, monoPaint)
            canvas.drawText(timeFormat.format(Date(sample.timestampMs)), col2, textY, monoPaint)
            canvas.drawText("${formatLux(sample.lux)} lx", col3, textY, monoPaint)
            canvas.drawText(zone, col4, textY, cellPaint)
            canvas.drawText(
                status,
                col5,
                textY,
                if (sample.isSaturated) {
                    Paint(cellPaint).apply { color = COLOR_AMBER; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
                } else {
                    cellPaint
                },
            )
            y += rowH
        }

        drawFooter(canvas, pageNum, totalPages)
    }

    private fun drawCard(canvas: Canvas, rect: RectF, bgColor: Int = COLOR_CARD_BG) {
        canvas.drawRoundRect(rect, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
        canvas.drawRoundRect(
            rect,
            10f,
            10f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = COLOR_BORDER
                strokeWidth = 1f
            },
        )
    }

    private fun drawFooter(canvas: Canvas, pageNum: Int, totalPages: Int) {
        val footerY = PAGE_HEIGHT - 24f
        canvas.drawLine(
            MARGIN,
            footerY - 12f,
            PAGE_WIDTH - MARGIN,
            footerY - 12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_BORDER
                strokeWidth = 0.8f
            },
        )
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 7.5f
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK_MUTED
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "Light Logger · 100% Offline · Relative ambient light sensor reading (not a PAR/PPFD meter)",
            MARGIN,
            footerY,
            leftPaint,
        )
        canvas.drawText("Page $pageNum of $totalPages", PAGE_WIDTH - MARGIN, footerY, rightPaint)
    }

    private fun truncateText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        val ellipsis = "…"
        var end = text.length
        while (end > 0 && paint.measureText(text.substring(0, end) + ellipsis) > maxWidth) {
            end--
        }
        return if (end <= 0) ellipsis else text.substring(0, end) + ellipsis
    }
}
