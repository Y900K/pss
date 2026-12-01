package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CbtTrendPoint
import com.example.data.CbtVisualDashboardData
import com.example.data.TopicBarSortMode
import com.example.data.TopicCategoryBarDatum
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Interactive native Jetpack Compose CBT Mock Exam Performance Trend chart over time
 * with smooth Bézier curve, area fill, 75% cutoff benchmark, optional 3-mock rolling average,
 * and tap/drag crosshair tooltip inspection.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveCbtTrendChartCard(
    dashboard: CbtVisualDashboardData,
    metricMode: Int,
    onSelectMetricMode: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpacing.current
    var showRollingAvg by remember { mutableStateOf(true) }
    var inspectedIndex by remember(dashboard.trendPoints.size, metricMode) {
        mutableIntStateOf((dashboard.trendPoints.lastIndex).coerceAtLeast(0))
    }

    val lineColor = when (metricMode) {
        0 -> MaterialTheme.colorScheme.primary
        1 -> EmeraldSuccess
        else -> MaterialTheme.colorScheme.error
    }
    val rollingColor = MaterialTheme.colorScheme.tertiary
    val cutoffColor = EmeraldSuccess
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val crosshairColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cbt_performance_trend_card")
    ) {
        Column(
            modifier = Modifier.padding(adaptive.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = "CBT mock performance trend",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "CBT Performance Trend Over Time",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap or scrub chart points to inspect each mock",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (dashboard.trendPoints.size >= 2) {
                    val improving = dashboard.trendSlopePct >= 0.0
                    val slopeColor = if (improving) EmeraldSuccess else MaterialTheme.colorScheme.error
                    val sign = if (improving) "+" else ""
                    Surface(
                        color = slopeColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$sign${String.format(Locale.US, "%.1f", dashboard.trendSlopePct)}%",
                            style = MonoLabelSmall,
                            fontWeight = FontWeight.Bold,
                            color = slopeColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Metric & Overlay Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = metricMode == 0,
                    onClick = { onSelectMetricMode(0) },
                    label = { Text("Accuracy %") },
                    modifier = Modifier.testTag("chart_metric_accuracy")
                )
                FilterChip(
                    selected = metricMode == 1,
                    onClick = { onSelectMetricMode(1) },
                    label = { Text("Net Score") },
                    modifier = Modifier.testTag("chart_metric_net")
                )
                FilterChip(
                    selected = metricMode == 2,
                    onClick = { onSelectMetricMode(2) },
                    label = { Text("Neg Loss") },
                    modifier = Modifier.testTag("chart_metric_negative")
                )
                if (metricMode != 2) {
                    FilterChip(
                        selected = showRollingAvg,
                        onClick = { showRollingAvg = !showRollingAvg },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ShowChart,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text("3-Mock Avg") },
                        modifier = Modifier.testTag("chart_toggle_rolling_avg")
                    )
                }
            }

            if (dashboard.trendPoints.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Complete or log CBT mocks in the Practice tab to plot your interactive accuracy, net score, rolling average, and negative-marking trend curves over time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                val points = dashboard.trendPoints
                val safeIdx = inspectedIndex.coerceIn(0, points.lastIndex)
                val activePoint = points[safeIdx]

                // Interactive Tooltip Banner for the selected point
                TrendPointInspectorBanner(
                    point = activePoint,
                    metricMode = metricMode,
                    accentColor = lineColor
                )

                val values = points.map { pt ->
                    when (metricMode) {
                        0 -> pt.accuracyPct.toFloat()
                        1 -> pt.netScore.toFloat()
                        else -> pt.negativePenalty.toFloat()
                    }
                }
                val rollingValues = points.map { pt ->
                    when (metricMode) {
                        0 -> pt.rollingAvgAccuracyPct.toFloat()
                        1 -> pt.rollingAvgNetScore.toFloat()
                        else -> pt.negativePenalty.toFloat()
                    }
                }

                val minVal = if (metricMode == 0) 0f else (values.minOrNull() ?: 0f).coerceAtMost(0f)
                val maxVal = if (metricMode == 0) {
                    100f
                } else {
                    ((values.maxOrNull() ?: 10f) * 1.15f).coerceAtLeast(minVal + 2f)
                }
                val midVal = (minVal + maxVal) / 2f
                val unitSuffix = if (metricMode == 0) "%" else ""

                // Main Interactive Canvas Plot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(adaptive.chartHeight + 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Y-Axis Scale Ticks
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(42.dp)
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("${maxVal.roundToInt()}$unitSuffix", style = MonoLabelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (metricMode == 0) {
                            Text("75%", style = MonoLabelSmall, color = cutoffColor)
                        }
                        Text("${midVal.roundToInt()}$unitSuffix", style = MonoLabelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${minVal.roundToInt()}$unitSuffix", style = MonoLabelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(Modifier.width(6.dp))

                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .pointerInput(points.size) {
                                detectTapGestures { offset ->
                                    if (points.size <= 1) {
                                        inspectedIndex = 0
                                    } else {
                                        val leftPad = 12.dp.toPx()
                                        val rightPad = 14.dp.toPx()
                                        val w = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                        val frac = ((offset.x - leftPad) / w).coerceIn(0f, 1f)
                                        inspectedIndex = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                                    }
                                }
                            }
                            .pointerInput(points.size) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    if (points.size > 1) {
                                        val leftPad = 12.dp.toPx()
                                        val rightPad = 14.dp.toPx()
                                        val w = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                        val frac = ((change.position.x - leftPad) / w).coerceIn(0f, 1f)
                                        inspectedIndex = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                                    }
                                }
                            }
                            .testTag("cbt_trend_canvas")
                    ) {
                        val leftPad = 12.dp.toPx()
                        val rightPad = 14.dp.toPx()
                        val topPad = 14.dp.toPx()
                        val bottomPad = 14.dp.toPx()
                        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                        // Horizontal gridlines
                        for (i in 0..3) {
                            val y = topPad + chartH * (i / 3f)
                            drawLine(
                                color = gridColor.copy(alpha = 0.75f),
                                start = Offset(leftPad, y),
                                end = Offset(size.width - rightPad, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // 75% Safe Merit Cutoff dashed line (Accuracy mode)
                        if (metricMode == 0) {
                            val y75 = topPad + chartH * (1f - 0.75f)
                            drawLine(
                                color = cutoffColor.copy(alpha = 0.65f),
                                start = Offset(leftPad, y75),
                                end = Offset(size.width - rightPad, y75),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            )
                        }

                        fun mapToOffsets(series: List<Float>): List<Offset> = series.mapIndexed { idx, v ->
                            val x = if (series.size == 1) {
                                leftPad + chartW / 2f
                            } else {
                                leftPad + (idx.toFloat() / (series.size - 1)) * chartW
                            }
                            val norm = ((v - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                            val y = topPad + chartH * (1f - norm)
                            Offset(x, y)
                        }

                        val mainOffsets = mapToOffsets(values)
                        val rollingOffsets = mapToOffsets(rollingValues)

                        // Smooth cubic Bézier curve for main series + gradient area fill
                        if (mainOffsets.size >= 2) {
                            val smoothPath = buildSmoothBezierPath(mainOffsets)
                            val areaPath = Path().apply {
                                addPath(smoothPath)
                                lineTo(mainOffsets.last().x, topPad + chartH)
                                lineTo(mainOffsets.first().x, topPad + chartH)
                                close()
                            }
                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                                    startY = topPad,
                                    endY = topPad + chartH
                                )
                            )
                            drawPath(
                                path = smoothPath,
                                color = lineColor,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            // Optional 3-Mock Rolling Average dashed curve
                            if (showRollingAvg && metricMode != 2 && rollingOffsets.size >= 2) {
                                val rollingPath = buildSmoothBezierPath(rollingOffsets)
                                drawPath(
                                    path = rollingPath,
                                    color = rollingColor,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                            }
                        }

                        // Vertical crosshair line at inspected index
                        val activeOffset = mainOffsets[safeIdx]
                        drawLine(
                            color = crosshairColor,
                            start = Offset(activeOffset.x, topPad),
                            end = Offset(activeOffset.x, topPad + chartH),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Data point nodes
                        mainOffsets.forEachIndexed { idx, pt ->
                            val isSelected = idx == safeIdx
                            if (isSelected) {
                                drawCircle(color = lineColor.copy(alpha = 0.24f), radius = 11.dp.toPx(), center = pt)
                                drawCircle(color = lineColor, radius = 6.dp.toPx(), center = pt)
                                drawCircle(color = Color.White, radius = 2.8.dp.toPx(), center = pt)
                            } else {
                                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
                                drawCircle(color = Color.White, radius = 1.8.dp.toPx(), center = pt)
                            }
                        }
                    }
                }

                // X-Axis Date Labels Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = points.first().shortDateLabel,
                        style = MonoLabelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (points.size >= 3) {
                        Text(
                            text = points[points.size / 2].shortDateLabel,
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = points.last().shortDateLabel,
                        style = MonoLabelSmall,
                        color = lineColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Legend Row
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LegendDotItem(
                        color = lineColor,
                        label = when (metricMode) {
                            0 -> "Mock Accuracy"
                            1 -> "Net Score"
                            else -> "Neg Loss"
                        }
                    )
                    if (showRollingAvg && metricMode != 2) {
                        LegendDotItem(color = rollingColor, label = "3-Mock Rolling Avg")
                    }
                    if (metricMode == 0) {
                        LegendDotItem(color = cutoffColor, label = "75% Merit Cutoff")
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendPointInspectorBanner(
    point: CbtTrendPoint,
    metricMode: Int,
    accentColor: Color
) {
    val metricValueStr = when (metricMode) {
        0 -> "${String.format(Locale.US, "%.1f", point.accuracyPct)}%"
        1 -> "${String.format(Locale.US, "%.2f", point.netScore)} pts"
        else -> "-${String.format(Locale.US, "%.2f", point.negativePenalty)} neg"
    }
    val rollingStr = when (metricMode) {
        0 -> "3-Mock Avg: ${String.format(Locale.US, "%.1f", point.rollingAvgAccuracyPct)}%"
        1 -> "3-Mock Avg: ${String.format(Locale.US, "%.2f", point.rollingAvgNetScore)}"
        else -> "Wrong: ${point.wrongCount}"
    }

    Surface(
        color = accentColor.copy(alpha = 0.09f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cbt_trend_inspector_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${point.title} • ${point.dateKey}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${point.domain} • ${point.correctCount}✓ ${point.wrongCount}✗ ${point.skippedCount}– • $rollingStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = metricValueStr,
                style = MonoMetricMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

/**
 * Visual Bar Chart Dashboard plotting Average Scores per Topic Category across all
 * tested HR & PSU syllabus domains with interactive selection, 75% benchmark reference line,
 * metric switcher (Avg Accuracy % vs Avg Net Score), sort controls, and one-tap Drill CTA.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicCategoryAverageBarChartCard(
    categoryBars: List<TopicCategoryBarDatum>,
    sortMode: TopicBarSortMode,
    onSelectSortMode: (TopicBarSortMode) -> Unit,
    onDrillCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpacing.current
    var barMetric by remember { mutableIntStateOf(0) } // 0 = Avg Accuracy %, 1 = Avg Net Score
    var selectedDomain by remember(categoryBars) {
        mutableStateOf(categoryBars.firstOrNull()?.domain)
    }

    val selectedDatum = remember(categoryBars, selectedDomain) {
        categoryBars.firstOrNull { it.domain == selectedDomain } ?: categoryBars.firstOrNull()
    }

    val maxNet = remember(categoryBars) {
        (categoryBars.maxOfOrNull { it.avgNetScore } ?: 10.0).coerceAtLeast(1.0)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("topic_category_avg_bar_chart_card")
    ) {
        Column(
            modifier = Modifier.padding(adaptive.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = "Average scores per topic category",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Average Score by Topic Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap any topic bar to inspect score breakdown & drill",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (categoryBars.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${categoryBars.size} topics",
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Metric + Sort Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = barMetric == 0,
                    onClick = { barMetric = 0 },
                    label = { Text("Avg Accuracy %") },
                    modifier = Modifier.testTag("category_bar_metric_acc")
                )
                FilterChip(
                    selected = barMetric == 1,
                    onClick = { barMetric = 1 },
                    label = { Text("Avg Net Score") },
                    modifier = Modifier.testTag("category_bar_metric_net")
                )
                TopicBarSortMode.entries.forEach { mode ->
                    FilterChip(
                        selected = sortMode == mode,
                        onClick = { onSelectSortMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("category_bar_sort_${mode.code.lowercase()}")
                    )
                }
            }

            if (categoryBars.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No topic category mock averages yet. Finish a CBT drill in any HR, Labour Code, Marketing, or Aptitude topic to generate category comparison bars.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                // Visual Horizontal Bar Chart with 75% Cutoff Reference Line
                val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                val cutoffLineColor = EmeraldSuccess.copy(alpha = 0.65f)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryBars.forEach { datum ->
                        val isSelected = selectedDatum?.domain == datum.domain
                        val fraction = if (barMetric == 0) {
                            (datum.avgAccuracyPct / 100.0).toFloat().coerceIn(0.03f, 1f)
                        } else {
                            (datum.avgNetScore / maxNet).toFloat().coerceIn(0.04f, 1f)
                        }
                        val barColor = when (datum.tierTag) {
                            "STRONG" -> EmeraldSuccess
                            "DEVELOPING" -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.error
                        }
                        val valueLabel = if (barMetric == 0) {
                            "${String.format(Locale.US, "%.1f", datum.avgAccuracyPct)}%"
                        } else {
                            String.format(Locale.US, "%.1f", datum.avgNetScore)
                        }

                        Surface(
                            color = if (isSelected) barColor.copy(alpha = 0.09f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            border = if (isSelected) BorderStroke(1.dp, barColor.copy(alpha = 0.4f)) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedDomain = datum.domain }
                                .testTag("category_bar_row_${datum.shortLabel.lowercase().replace(" ", "_")}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = datum.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "$valueLabel  (${datum.mockCount}m)",
                                        style = MonoLabelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = barColor
                                    )
                                }

                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                ) {
                                    val corner = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                                    // Background track
                                    drawRoundRect(
                                        color = trackColor,
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = corner
                                    )
                                    // Value bar
                                    drawRoundRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(barColor.copy(alpha = 0.78f), barColor)
                                        ),
                                        topLeft = Offset.Zero,
                                        size = Size(width = size.width * fraction, height = size.height),
                                        cornerRadius = corner
                                    )
                                    // 75% cutoff benchmark line in Accuracy mode
                                    if (barMetric == 0) {
                                        val x75 = size.width * 0.75f
                                        drawLine(
                                            color = cutoffLineColor,
                                            start = Offset(x75, 0f),
                                            end = Offset(x75, size.height),
                                            strokeWidth = 2.dp.toPx()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Scale Legend for Accuracy Mode
                if (barMetric == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0%", style = MonoLabelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("50%", style = MonoLabelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("75% Cutoff", style = MonoLabelSmall, color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                        Text("100%", style = MonoLabelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Selected Category Detail Tooltip & One-Tap Drill CTA
                if (selectedDatum != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val deltaSign = if (selectedDatum.deltaAccuracyPct >= 0.0) "+" else ""
                    val deltaColor = if (selectedDatum.deltaAccuracyPct >= 0.0) EmeraldSuccess else MaterialTheme.colorScheme.error
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("selected_category_insight_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.TouchApp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "SELECTED CATEGORY",
                                            style = MonoLabelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = selectedDatum.domain,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "$deltaSign${String.format(Locale.US, "%.1f", selectedDatum.deltaAccuracyPct)}% Δ",
                                    style = MonoMetricMedium,
                                    color = deltaColor
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Avg Accuracy: ${String.format(Locale.US, "%.1f", selectedDatum.avgAccuracyPct)}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Avg Net: ${String.format(Locale.US, "%.2f", selectedDatum.avgNetScore)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Neg Loss: -${String.format(Locale.US, "%.2f", selectedDatum.totalNegativeLoss)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            FilledTonalButton(
                                onClick = { onDrillCategory(selectedDatum.domain) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .testTag("drill_selected_category_btn")
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Launch Targeted CBT Drill: ${selectedDatum.shortLabel}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun buildSmoothBezierPath(offsets: List<Offset>): Path {
    return Path().apply {
        if (offsets.isEmpty()) return@apply
        moveTo(offsets.first().x, offsets.first().y)
        for (i in 0 until offsets.lastIndex) {
            val p0 = offsets[i]
            val p1 = offsets[i + 1]
            val midX = (p0.x + p1.x) / 2f
            cubicTo(
                midX, p0.y,
                midX, p1.y,
                p1.x, p1.y
            )
        }
    }
}
