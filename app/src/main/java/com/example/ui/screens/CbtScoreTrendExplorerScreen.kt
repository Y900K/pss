package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
import com.example.data.CbtTrendExplorerEngine
import com.example.data.CbtTrendExplorerPoint
import com.example.data.CbtTrendExplorerState
import com.example.data.MockTestRecord
import com.example.data.TrendExamFilter
import com.example.data.TrendMetricMode
import com.example.data.TrendTimeRange
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full-screen CBT Mock Exam Score Trend Explorer powered directly by Room mock_tests
 * via StudyHubViewModel. Draws an interactive Jetpack Compose Canvas Bézier trend graph
 * with 3-mock rolling average, 75% target benchmark, tap/drag scrub crosshair, and
 * synced mock attempt inspection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CbtScoreTrendExplorerScreen(
    mocks: List<MockTestRecord>,
    onStartConcorPyq: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val adaptive = LocalAdaptiveSpacing.current
    var selectedRange by remember { mutableStateOf(TrendTimeRange.ALL) }
    var selectedExam by remember { mutableStateOf(TrendExamFilter.ALL) }
    var selectedMetric by remember { mutableStateOf(TrendMetricMode.ACCURACY) }
    var showRollingAverage by remember { mutableStateOf(true) }
    var showCutoffBenchmark by remember { mutableStateOf(true) }

    val trendState = remember(mocks, selectedRange, selectedExam, selectedMetric) {
        CbtTrendExplorerEngine.build(
            allMocks = mocks,
            timeRange = selectedRange,
            examFilter = selectedExam,
            metricMode = selectedMetric
        )
    }

    var selectedPointIndex by remember { mutableIntStateOf((trendState.points.size - 1).coerceAtLeast(0)) }
    LaunchedEffect(trendState.points.size, selectedRange, selectedExam, selectedMetric) {
        selectedPointIndex = (trendState.points.size - 1).coerceAtLeast(0)
    }

    val activePoint = trendState.points.getOrNull(selectedPointIndex)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = "CBT Mock Score Trend",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Room DB • ${trendState.filteredCount} of ${trendState.totalMocksInDb} mocks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("trend_explorer_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("cbt_score_trend_explorer_screen"),
            contentPadding = PaddingValues(
                horizontal = adaptive.screenPaddingH,
                vertical = adaptive.screenPaddingV
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Compact Filter Strip (Time Range + Exam Cohort + Metric Mode)
            item(key = "trend_filters") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Time Range + Metric
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            TrendTimeRange.entries.forEach { range ->
                                FilterChip(
                                    selected = selectedRange == range,
                                    onClick = { selectedRange = range },
                                    label = { Text(range.label) },
                                    modifier = Modifier.testTag("trend_range_${range.name.lowercase()}")
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            TrendMetricMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = selectedMetric == mode,
                                    onClick = { selectedMetric = mode },
                                    label = { Text(mode.label) },
                                    modifier = Modifier.testTag("trend_metric_${mode.name.lowercase()}")
                                )
                            }
                        }

                        // Exam Cohort + Overlay Toggles
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            TrendExamFilter.entries.forEach { exam ->
                                FilterChip(
                                    selected = selectedExam == exam,
                                    onClick = { selectedExam = exam },
                                    label = { Text(exam.label) },
                                    modifier = Modifier.testTag("trend_exam_${exam.name.lowercase()}")
                                )
                            }
                            FilterChip(
                                selected = showRollingAverage,
                                onClick = { showRollingAverage = !showRollingAverage },
                                label = { Text("3-Mock Avg") },
                                modifier = Modifier.testTag("trend_toggle_rolling_avg")
                            )
                            if (selectedMetric == TrendMetricMode.ACCURACY) {
                                FilterChip(
                                    selected = showCutoffBenchmark,
                                    onClick = { showCutoffBenchmark = !showCutoffBenchmark },
                                    label = { Text("75% Cutoff") },
                                    modifier = Modifier.testTag("trend_toggle_cutoff")
                                )
                            }
                        }
                    }
                }
            }

            if (trendState.points.isEmpty()) {
                // Friendly Empty State
                item(key = "trend_empty_state") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ShowChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (trendState.totalMocksInDb == 0) {
                                    "No CBT Mocks Recorded Yet"
                                } else {
                                    "No Mocks Match This Filter"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (trendState.totalMocksInDb == 0) {
                                    "Complete a CBT quiz or the offline 100-Q CONCOR HR 2026 PYQ paper to plot your live Room score trend over time."
                                } else {
                                    "You have ${trendState.totalMocksInDb} mock(s) in Room, but none fall inside ${selectedRange.label} · ${selectedExam.label}."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (trendState.totalMocksInDb > 0) {
                                FilledTonalButton(
                                    onClick = {
                                        selectedRange = TrendTimeRange.ALL
                                        selectedExam = TrendExamFilter.ALL
                                    },
                                    modifier = Modifier.testTag("trend_reset_filters_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Show All ${trendState.totalMocksInDb} Mocks")
                                }
                            }
                            Button(
                                onClick = onStartConcorPyq,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("trend_empty_start_concor_btn")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Start CONCOR 2026 PYQ Mock")
                            }
                        }
                    }
                }
            } else {
                // 2. KPI Summary Row
                item(key = "trend_kpis") {
                    val unit = selectedMetric.unitSuffix
                    val slopePositiveIsGood = selectedMetric != TrendMetricMode.NEGATIVE_LOSS
                    val slopeGood = if (slopePositiveIsGood) trendState.trendSlope >= 0 else trendState.trendSlope <= 0
                    val slopeColor = if (slopeGood) EmeraldSuccess else MaterialTheme.colorScheme.error
                    val slopePrefix = if (trendState.trendSlope > 0) "+" else ""

                    if (adaptive.isCompactPhone) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TrendKpiCard(
                                    label = "Attempts",
                                    value = "${trendState.filteredCount}",
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                TrendKpiCard(
                                    label = "Average",
                                    value = "${String.format(Locale.US, "%.1f", trendState.avgMetricValue)}$unit",
                                    accent = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TrendKpiCard(
                                    label = if (selectedMetric == TrendMetricMode.NEGATIVE_LOSS) "Lowest" else "Best",
                                    value = "${String.format(Locale.US, "%.1f", trendState.bestMetricValue)}$unit",
                                    accent = EmeraldSuccess,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                                TrendKpiCard(
                                    label = "Trend Δ",
                                    value = "$slopePrefix${String.format(Locale.US, "%.1f", trendState.trendSlope)}$unit",
                                    accent = slopeColor,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrendKpiCard(
                                label = "Attempts",
                                value = "${trendState.filteredCount}",
                                accent = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            TrendKpiCard(
                                label = "Average",
                                value = "${String.format(Locale.US, "%.1f", trendState.avgMetricValue)}$unit",
                                accent = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            TrendKpiCard(
                                label = if (selectedMetric == TrendMetricMode.NEGATIVE_LOSS) "Lowest" else "Best",
                                value = "${String.format(Locale.US, "%.1f", trendState.bestMetricValue)}$unit",
                                accent = EmeraldSuccess,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            TrendKpiCard(
                                label = "Trend Δ",
                                value = "$slopePrefix${String.format(Locale.US, "%.1f", trendState.trendSlope)}$unit",
                                accent = slopeColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                // 3. Interactive Jetpack Compose Canvas Score Trend Graph
                item(key = "trend_canvas_card") {
                    CbtScoreTrendCanvasCard(
                        state = trendState,
                        selectedIndex = selectedPointIndex,
                        showRollingAverage = showRollingAverage,
                        showCutoffBenchmark = showCutoffBenchmark && selectedMetric == TrendMetricMode.ACCURACY,
                        onSelectIndex = { selectedPointIndex = it }
                    )
                }

                // 4. Selected Mock Detail Inspector Card
                if (activePoint != null) {
                    item(key = "trend_selected_inspector") {
                        SelectedMockInspectorCard(
                            point = activePoint,
                            metricMode = selectedMetric
                        )
                    }
                }

                // 5. Filtered Mock History Rows (tap any row to highlight point on Canvas)
                item(key = "trend_history_header") {
                    Text(
                        text = "Mock Timeline (${trendState.points.size}) — tap to inspect on graph",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(
                    items = trendState.points.reversed(),
                    key = { it.mock.id.ifBlank { "pt_${it.index}" } }
                ) { pt ->
                    val isSelected = pt.index == selectedPointIndex
                    MockTimelineRow(
                        point = pt,
                        selected = isSelected,
                        metricMode = selectedMetric,
                        onClick = { selectedPointIndex = pt.index }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TrendKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MonoMetricMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CbtScoreTrendCanvasCard(
    state: CbtTrendExplorerState,
    selectedIndex: Int,
    showRollingAverage: Boolean,
    showCutoffBenchmark: Boolean,
    onSelectIndex: (Int) -> Unit
) {
    val primaryColor = when (state.metricMode) {
        TrendMetricMode.ACCURACY -> MaterialTheme.colorScheme.primary
        TrendMetricMode.NET_SCORE -> EmeraldSuccess
        TrendMetricMode.NEGATIVE_LOSS -> MaterialTheme.colorScheme.error
    }
    val rollingColor = AmberWarning
    val cutoffColor = EmeraldSuccess
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val minY = state.minY
    val maxY = state.maxY
    val ySpan = (maxY - minY).coerceAtLeast(1.0)
    val yTicks = remember(minY, maxY) {
        listOf(
            maxY,
            minY + ySpan * 0.666,
            minY + ySpan * 0.333,
            minY
        )
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cbt_trend_canvas_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.metricMode.label} Over Time",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap or drag graph",
                    style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant
                )
            }

            // Legend Strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendSwatch(color = primaryColor, label = state.metricMode.label)
                if (showRollingAverage) {
                    LegendSwatch(color = rollingColor, label = "3-Mock Avg")
                }
                if (showCutoffBenchmark) {
                    LegendSwatch(color = cutoffColor, label = "75% Cutoff")
                }
            }

            // Y-axis Column + Interactive Canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(235.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(42.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yTicks.forEach { tick ->
                        Text(
                            text = if (state.metricMode == TrendMetricMode.ACCURACY) {
                                "${tick.roundToInt()}%"
                            } else {
                                String.format(Locale.US, "%.0f", tick)
                            },
                            style = MonoLabelSmall,
                            color = onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(state.points) {
                                detectTapGestures { offset ->
                                    val count = state.points.size
                                    if (count <= 0) return@detectTapGestures
                                    val padH = 14.dp.toPx()
                                    val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
                                    val frac = ((offset.x - padH) / usableW).coerceIn(0f, 1f)
                                    val idx = if (count == 1) 0 else (frac * (count - 1)).roundToInt().coerceIn(0, count - 1)
                                    onSelectIndex(idx)
                                }
                            }
                            .pointerInput(state.points) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val count = state.points.size
                                    if (count <= 0) return@detectHorizontalDragGestures
                                    val padH = 14.dp.toPx()
                                    val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
                                    val frac = ((change.position.x - padH) / usableW).coerceIn(0f, 1f)
                                    val idx = if (count == 1) 0 else (frac * (count - 1)).roundToInt().coerceIn(0, count - 1)
                                    onSelectIndex(idx)
                                }
                            }
                            .testTag("cbt_trend_canvas")
                    ) {
                        val padH = 14.dp.toPx()
                        val padV = 14.dp.toPx()
                        val chartW = (size.width - padH * 2f).coerceAtLeast(1f)
                        val chartH = (size.height - padV * 2f).coerceAtLeast(1f)

                        fun yFor(value: Double): Float {
                            val norm = ((value - minY) / ySpan).toFloat().coerceIn(0f, 1f)
                            return padV + chartH * (1f - norm)
                        }

                        fun xFor(index: Int, count: Int): Float {
                            return if (count <= 1) {
                                padH + chartW * 0.5f
                            } else {
                                padH + (index.toFloat() / (count - 1).toFloat()) * chartW
                            }
                        }

                        // Horizontal Gridlines
                        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        for (i in 0..3) {
                            val y = padV + (chartH / 3f) * i
                            drawLine(
                                color = gridColor,
                                start = Offset(padH, y),
                                end = Offset(size.width - padH, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = if (i == 3) null else gridDash
                            )
                        }

                        // 75% Cutoff Target Line (Accuracy mode)
                        if (showCutoffBenchmark) {
                            val cutoffY = yFor(75.0)
                            drawLine(
                                color = cutoffColor.copy(alpha = 0.85f),
                                start = Offset(padH, cutoffY),
                                end = Offset(size.width - padH, cutoffY),
                                strokeWidth = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
                            )
                        }

                        val pts = state.points
                        val count = pts.size
                        val coords = pts.mapIndexed { idx, p ->
                            Offset(xFor(idx, count), yFor(p.metricValue))
                        }

                        // Smooth Cubic Bézier Line + Area Fill
                        if (coords.size >= 2) {
                            val linePath = Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                for (i in 1 until coords.size) {
                                    val prev = coords[i - 1]
                                    val curr = coords[i]
                                    val midX = (prev.x + curr.x) / 2f
                                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                                }
                            }
                            val areaPath = Path().apply {
                                addPath(linePath)
                                lineTo(coords.last().x, padV + chartH)
                                lineTo(coords.first().x, padV + chartH)
                                close()
                            }
                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.28f),
                                        primaryColor.copy(alpha = 0.02f)
                                    ),
                                    startY = padV,
                                    endY = padV + chartH
                                )
                            )
                            drawPath(
                                path = linePath,
                                color = primaryColor,
                                style = Stroke(
                                    width = 3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            // 3-Mock Rolling Average Dashed Curve
                            if (showRollingAverage) {
                                val rollCoords = pts.mapIndexed { idx, p ->
                                    Offset(xFor(idx, count), yFor(p.rollingAvg3))
                                }
                                val rollPath = Path().apply {
                                    moveTo(rollCoords.first().x, rollCoords.first().y)
                                    for (i in 1 until rollCoords.size) {
                                        val prev = rollCoords[i - 1]
                                        val curr = rollCoords[i]
                                        val midX = (prev.x + curr.x) / 2f
                                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                                    }
                                }
                                drawPath(
                                    path = rollPath,
                                    color = rollingColor,
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                    )
                                )
                            }
                        }

                        // Vertical Crosshair at Selected Index
                        val clampedSel = selectedIndex.coerceIn(0, coords.lastIndex)
                        val selOffset = coords[clampedSel]
                        drawLine(
                            color = primaryColor.copy(alpha = 0.45f),
                            start = Offset(selOffset.x, padV),
                            end = Offset(selOffset.x, padV + chartH),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Data Points + Active Halo
                        coords.forEachIndexed { idx, pt ->
                            val isSelected = idx == clampedSel
                            if (isSelected) {
                                drawCircle(
                                    color = primaryColor.copy(alpha = 0.24f),
                                    radius = 11.dp.toPx(),
                                    center = pt
                                )
                            }
                            drawCircle(
                                color = surfaceColor,
                                radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(),
                                center = pt
                            )
                            drawCircle(
                                color = primaryColor,
                                radius = if (isSelected) 4.5.dp.toPx() else 3.2.dp.toPx(),
                                center = pt
                            )
                        }
                    }
                }
            }

            // X-Axis Date Labels
            val pts = state.points
            if (pts.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 50.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val firstLabel = pts.first().shortDateLabel
                    val midLabel = if (pts.size >= 3) pts[pts.size / 2].shortDateLabel else ""
                    val lastLabel = if (pts.size >= 2) pts.last().shortDateLabel else ""
                    Text(firstLabel, style = MonoLabelSmall, color = onSurfaceVariant)
                    if (midLabel.isNotBlank()) {
                        Text(midLabel, style = MonoLabelSmall, color = onSurfaceVariant)
                    }
                    if (lastLabel.isNotBlank()) {
                        Text(lastLabel, style = MonoLabelSmall, color = onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendSwatch(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            color = color,
            shape = RoundedCornerShape(3.dp),
            modifier = Modifier.size(width = 12.dp, height = 4.dp)
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedMockInspectorCard(
    point: CbtTrendExplorerPoint,
    metricMode: TrendMetricMode
) {
    val mock = point.mock
    val mins = (mock.durationSeconds / 60L).coerceAtLeast(1L)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trend_selected_mock_inspector")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECTED MOCK #${point.index + 1} • ${point.shortDateLabel}",
                    style = MonoLabelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${String.format(Locale.US, "%.1f", point.metricValue)}${metricMode.unitSuffix} (3-avg: ${String.format(Locale.US, "%.1f", point.rollingAvg3)})",
                    style = MonoLabelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = mock.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${mock.domain} • ${mock.examBlueprint} • ${mins}m",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Acc: ${String.format(Locale.US, "%.1f", mock.accuracyPercent)}%",
                    style = MonoLabelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Net: ${String.format(Locale.US, "%.2f", mock.netScore)}",
                    style = MonoLabelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldSuccess
                )
                Text(
                    text = "✓${mock.correctCount} ✗${mock.wrongCount} —${mock.skippedCount}",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Neg: -${String.format(Locale.US, "%.2f", mock.negativePenalty)}",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun MockTimelineRow(
    point: CbtTrendExplorerPoint,
    selected: Boolean,
    metricMode: TrendMetricMode,
    onClick: () -> Unit
) {
    val mock = point.mock
    Surface(
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("trend_mock_row_${point.index}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mock.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${point.shortDateLabel} • ${mock.domain} • ✓${mock.correctCount}/${mock.totalQuestions}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${String.format(Locale.US, "%.1f", point.metricValue)}${metricMode.unitSuffix}",
                    style = MonoMetricMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (mock.accuracyPercent >= 75.0) EmeraldSuccess else MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Net ${String.format(Locale.US, "%.1f", mock.netScore)}",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
