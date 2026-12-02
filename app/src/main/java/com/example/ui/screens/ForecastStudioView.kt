package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BacktestSplitMode
import com.example.data.BacktestValidationResult
import com.example.data.ForecastHorizon
import com.example.data.ForecastStudioState
import com.example.data.IntervalDomainTrend
import com.example.data.MultiIntervalForecastEngine
import com.example.data.ProjectedScoreEstimate
import com.example.ui.components.BannerSeverity
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.NonWrappingPill
import com.example.ui.components.StructuredStudyText
import com.example.ui.components.SubtleRecoveryBanner
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.viewmodel.AiTaskState
import java.util.Locale

/**
 * Renders the Multi-Interval (5Y / 3Y / 2Y / 1Y) Historical Train/Test Validator
 * and 2026–27 Next-Period Predictor directly inside the Analytics LazyColumn.
 */
fun LazyListScope.forecastStudioItems(
    state: ForecastStudioState,
    forecastAiState: AiTaskState,
    expandedSections: Map<String, Boolean>,
    onToggleSection: (String) -> Unit,
    onSelectCohort: (String) -> Unit,
    onSelectHorizon: (ForecastHorizon) -> Unit,
    onSelectSplit: (BacktestSplitMode) -> Unit,
    onSaveBacktestSnapshot: () -> Unit,
    onGenerateAiBrief: () -> Unit,
    onDrillPredictedDomain: (String, String) -> Unit,
    onAutoHeal: () -> Unit = {}
) {
    // 1. PSU Exam Cohort Selector + Multi-Interval Window Selector (5Y / 3Y / 2Y / 1Y / 2026–27)
    item(key = "fc_controls") {
        val adaptive = LocalAdaptiveSpacing.current
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(adaptive.cardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Timeline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Multi-Interval PSU Forecast Studio",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Compare 5Y, 3Y, 2Y, 1Y cycles & forecast 2026–27",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "Select PSU HR Exam Dataset",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    MultiIntervalForecastEngine.supportedExamOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = state.selectedCohortKey == key,
                            onClick = { onSelectCohort(key) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("forecast_exam_$key")
                        )
                    }
                }

                Text(
                    text = "Historical Interval & Next-Period View",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ForecastHorizon.entries.forEach { h ->
                        FilterChip(
                            selected = state.selectedHorizon == h,
                            onClick = { onSelectHorizon(h) },
                            label = { Text(h.label) },
                            modifier = Modifier.testTag("forecast_horizon_${h.code}")
                        )
                    }
                }

                if (state.difficultyEvolutionNote.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.difficultyEvolutionNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(11.dp)
                        )
                    }
                }
            }
        }
    }

    // 2. Personal 2026–27 Projected Score & High-ROI Action Card
    state.projectedScore?.let { proj ->
        item(key = "fc_projected_score") {
            ProjectedScoreCard(
                examLabel = state.selectedExamLabel,
                estimate = proj,
                onDrillDomain = { dom ->
                    onDrillPredictedDomain(dom, "2026–27 High-ROI Forecast Drill")
                }
            )
        }
    }

    // 3. Multi-Series Historical Weightage Trajectory Chart (2021 -> 2025 -> 2026–27 Forecast)
    if (state.domainTrends.isNotEmpty()) {
        item(key = "fc_multi_line_chart") {
            ExpandableVisualCard(
                title = "5Y Weightage Trajectory → 2026–27",
                subtitle = "Solid: 2021–2025 Historical • Dashed: Predicted (${state.selectedHorizon.label})",
                badgeText = "CHART",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                expanded = expandedSections["chart"] ?: true,
                onToggle = { onToggleSection("chart") },
                testTag = "expand_forecast_chart"
            ) {
                HistoricalTrajectoryChartBody(
                    trends = state.domainTrends.take(4),
                    selectedHorizon = state.selectedHorizon
                )
            }
        }
    }

    // 4. Walk-Forward Train/Test Validation Engine (4Y->1Y, 3Y->1Y, 2Y->1Y)
    state.backtest?.let { bt ->
        item(key = "fc_backtest") {
            ExpandableVisualCard(
                title = "Train/Test Walk-Forward Validator",
                subtitle = "MAE ${String.format(Locale.US, "%.2f", bt.maePercent)}% • Top-5 Hit ${String.format(Locale.US, "%.0f", bt.top5HitRatePct)}%",
                badgeText = bt.confidenceGrade.replace(" CALIBRATION", ""),
                badgeColor = EmeraldSuccess,
                icon = Icons.Filled.Science,
                expanded = expandedSections["backtest"] ?: true,
                onToggle = { onToggleSection("backtest") },
                testTag = "expand_forecast_backtest"
            ) {
                WalkForwardBacktestBody(
                    result = bt,
                    savedSnapshotsCount = state.savedSnapshotsCount,
                    onSelectSplit = onSelectSplit,
                    onSaveSnapshot = onSaveBacktestSnapshot
                )
            }
        }
    }

    // 5. Domain-by-Domain 2026–27 Weightage & Focus Themes
    item(key = "fc_domains_header") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2026–27 Predicted Section Weightages",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            NonWrappingPill(
                text = state.selectedHorizon.code,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }

    state.domainTrends.forEach { trend ->
        item(key = "fc_dom_${trend.domain}") {
            DomainForecastCard(
                trend = trend,
                horizon = state.selectedHorizon,
                onDrill = {
                    val focus = trend.key2026FocusThemes.firstOrNull() ?: "2026–27 Predicted Topics"
                    onDrillPredictedDomain(trend.domain, focus)
                }
            )
        }
    }

    // 6. Dual-AI 2026–27 Predictive Brief (Gemini -> NVIDIA -> Deterministic Offline Healed)
    item(key = "fc_ai_brief") {
        val providerBadge = when (state.aiForecastProvider) {
            "NVIDIA_NIM" -> "NVIDIA"
            "OFFLINE_HEALED" -> "Offline Healed"
            "" -> null
            else -> "Gemini"
        }
        ExpandableVisualCard(
            title = "2026–27 Predictive Action Brief",
            subtitle = "Synthesizes 5Y→1Y trend slopes, backtest errors & live mock deltas",
            badgeText = providerBadge,
            icon = Icons.Filled.AutoAwesome,
            expanded = expandedSections["ai_brief"] ?: true,
            onToggle = { onToggleSection("ai_brief") },
            testTag = "expand_forecast_ai_brief"
        ) {
            Text(
                text = "Combines 5Y→1Y trend slopes, walk-forward backtest errors, and your live mock scores into a 2026–27 prep brief (with automatic offline self-healing fallback).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onGenerateAiBrief,
                enabled = forecastAiState !is AiTaskState.Loading,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_2026_forecast_brief_btn")
            ) {
                if (forecastAiState is AiTaskState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Forecasting 2026–27 Strategy…")
                } else {
                    Icon(Icons.Filled.Insights, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate 2026–27 Predictive Brief")
                }
            }
            if (forecastAiState is AiTaskState.Error) {
                SubtleRecoveryBanner(
                    visible = true,
                    message = forecastAiState.message,
                    severity = BannerSeverity.OFFLINE_FALLBACK,
                    title = "Forecast Brief Recovery",
                    retryLabel = "Retry Brief",
                    onRetry = onGenerateAiBrief,
                    onAutoHeal = onAutoHeal,
                    testTagPrefix = "forecast_brief_recovery"
                )
            }
            if (state.aiForecastBrief.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StructuredStudyText(
                        rawText = state.aiForecastBrief,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectedScoreCard(
    examLabel: String,
    estimate: ProjectedScoreEstimate,
    onDrillDomain: (String) -> Unit
) {
    val adaptive = LocalAdaptiveSpacing.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "2026–27 PROJECTED CBT READINESS",
                        style = MonoLabelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = examLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "${String.format(Locale.US, "%.1f", estimate.projectedScore)} / ${estimate.maxScore}",
                    style = MonoMetricLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Safe Cutoff: ${estimate.safeCutoffScore}",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Blended Acc: ${String.format(Locale.US, "%.1f", estimate.projectedAccuracyPct)}%",
                    style = MonoLabelSmall,
                    color = EmeraldSuccess
                )
            }

            Text(
                text = estimate.readinessVerdict,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (estimate.topRoiDomains.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Highest-ROI Predicted Domains to Boost Next:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    estimate.topRoiDomains.forEach { dom ->
                        FilledTonalButton(
                            onClick = { onDrillDomain(dom) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Drill ${dom.take(18)}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoricalTrajectoryChartBody(
    trends: List<IntervalDomainTrend>,
    selectedHorizon: ForecastHorizon
) {
    val adaptive = LocalAdaptiveSpacing.current
    val seriesColors = listOf(
        MaterialTheme.colorScheme.primary,
        EmeraldSuccess,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary
    )
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    var visibleDomainNames by remember(trends) {
        mutableStateOf(trends.map { it.domain }.toSet())
    }
    val activeTrends = remember(trends, visibleDomainNames) {
        trends.filter { it.domain in visibleDomainNames }.ifEmpty { trends }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Interactive domain series filter pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (visibleDomainNames.size < trends.size) {
                FilterChip(
                    selected = false,
                    onClick = { visibleDomainNames = trends.map { it.domain }.toSet() },
                    label = { Text("All (${trends.size})", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("chart_series_all")
                )
            }
            trends.forEachIndexed { idx, t ->
                val isSelected = t.domain in visibleDomainNames
                val col = seriesColors[idx % seriesColors.size]
                val shortDomain = t.domain.split("&", " ").firstOrNull()?.take(14) ?: t.domain.take(14)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        visibleDomainNames = if (isSelected && visibleDomainNames.size > 1) {
                            visibleDomainNames - t.domain
                        } else {
                            visibleDomainNames + t.domain
                        }
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) col else col.copy(alpha = 0.35f))
                        )
                    },
                    label = {
                        Text(
                            text = "$shortDomain ${String.format(Locale.US, "%.0f", t.predicted2026WeightPct)}%",
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.testTag("chart_series_${idx}")
                )
            }
        }

        val allVals = activeTrends.flatMap { t -> t.annualWeights.map { it.second } + t.predicted2026WeightPct }
        val maxY = ((allVals.maxOrNull() ?: 30.0) * 1.15).coerceAtLeast(15.0).toFloat()
        val midY = maxY / 2f

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(adaptive.chartHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Crisp Y-axis percentage scale ticks
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(34.dp)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${maxY.toInt()}%",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${midY.toInt()}%",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "0%",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(6.dp))
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val leftPad = 8.dp.toPx()
                val rightPad = 12.dp.toPx()
                val topPad = 12.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                for (i in 0..2) {
                    val y = topPad + chartH * (i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(leftPad, y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // 6 X-axis slots: 2021, 2022, 2023, 2024, 2025, 2026-27
                val totalSlots = 6
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                trends.forEachIndexed { idx, trend ->
                    if (trend.domain !in visibleDomainNames) return@forEachIndexed
                    val col = seriesColors[idx % seriesColors.size]
                    val histPts = trend.annualWeights.mapIndexed { i, (_, w) ->
                        val x = leftPad + (i.toFloat() / (totalSlots - 1)) * chartW
                        val y = topPad + chartH * (1f - (w.toFloat() / maxY).coerceIn(0f, 1f))
                        Offset(x, y)
                    }
                    if (histPts.size >= 2) {
                        val path = Path().apply {
                            moveTo(histPts.first().x, histPts.first().y)
                            histPts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = path,
                            color = col,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    histPts.forEach { pt ->
                        drawCircle(color = col, radius = 3.5.dp.toPx(), center = pt)
                    }

                    // Dashed 2025 -> 2026-27 Forecast extension
                    val lastHist = histPts.lastOrNull()
                    if (lastHist != null) {
                        val fx = leftPad + chartW
                        val fy = topPad + chartH * (1f - (trend.predicted2026WeightPct.toFloat() / maxY).coerceIn(0f, 1f))
                        val forecastPt = Offset(fx, fy)
                        drawLine(
                            color = col,
                            start = lastHist,
                            end = forecastPt,
                            strokeWidth = 2.6.dp.toPx(),
                            pathEffect = dashEffect
                        )
                        drawCircle(color = col, radius = 5.dp.toPx(), center = forecastPt)
                        drawCircle(color = Color.White, radius = 2.2.dp.toPx(), center = forecastPt)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("2021", "2022", "2023", "2024", "2025", "2026*").forEach { yr ->
                Text(
                    text = yr,
                    style = MonoLabelSmall,
                    color = if (yr.contains("2026")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (yr.contains("2026")) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun WalkForwardBacktestBody(
    result: BacktestValidationResult,
    savedSnapshotsCount: Int,
    onSelectSplit: (BacktestSplitMode) -> Unit,
    onSaveSnapshot: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                BacktestSplitMode.entries.forEach { split ->
                    FilterChip(
                        selected = result.splitMode == split,
                        onClick = { onSelectSplit(split) },
                        label = { Text(split.label) },
                        modifier = Modifier.testTag("backtest_split_${split.code}")
                    )
                }
            }

            Text(
                text = result.splitMode.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Validation Metrics Strip: MAE %, Top-5 Hit Rate %, Direction Accuracy %
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BacktestMetricPill(
                    label = "MAE Error",
                    value = "${String.format(Locale.US, "%.2f", result.maePercent)}%",
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
                BacktestMetricPill(
                    label = "Top-5 Hit",
                    value = "${String.format(Locale.US, "%.0f", result.top5HitRatePct)}%",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                BacktestMetricPill(
                    label = "Direction",
                    value = "${String.format(Locale.US, "%.0f", result.directionAccuracyPct)}%",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Predicted vs Actual comparison bars (Top 5 domains)
            Text(
                text = "2025 Held-Out Test: Predicted vs. Actual Weightage",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            result.comparisons.take(5).forEach { comp ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = comp.domain,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Pred ${String.format(Locale.US, "%.1f", comp.predictedPct)}% vs Act ${String.format(Locale.US, "%.1f", comp.actualPct)}% (Δ${String.format(Locale.US, "%.1f", comp.absErrorPct)}%)",
                            style = MonoLabelSmall,
                            color = if (comp.absErrorPct <= 1.2) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Predicted bar
                    LinearProgressIndicator(
                        progress = { (comp.predictedPct / 35.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    // Actual bar
                    LinearProgressIndicator(
                        progress = { (comp.actualPct / 35.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EmeraldSuccess,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = onSaveSnapshot,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_backtest_snapshot_btn")
            ) {
                Icon(Icons.Filled.BookmarkAdded, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Validated Backtest Snapshot ($savedSnapshotsCount saved)")
            }
        }
}

@Composable
private fun BacktestMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MonoMetricMedium, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DomainForecastCard(
    trend: IntervalDomainTrend,
    horizon: ForecastHorizon,
    onDrill: () -> Unit
) {
    val momentumColor = when (trend.momentumTag) {
        "SURGING" -> MaterialTheme.colorScheme.error
        "RISING" -> EmeraldSuccess
        "COOLING" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.primary
    }
    val displayWeight = if (horizon == ForecastHorizon.NEXT_2026_27) {
        trend.predicted2026WeightPct
    } else {
        trend.intervalAvgWeightPct
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trend.domain,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${horizon.code}: ${String.format(Locale.US, "%.1f", displayWeight)}% (~${trend.expectedQuestionsInExam} Qs) • 2026–27 Forecast: ${String.format(Locale.US, "%.1f", trend.predicted2026WeightPct)}%",
                        style = MonoLabelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = momentumColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = trend.momentumTag,
                        style = MonoLabelSmall,
                        color = momentumColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            if (trend.key2026FocusThemes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    trend.key2026FocusThemes.take(2).forEach { theme ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = theme,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val accText = trend.userDomainAccuracy?.let {
                    "Your Avg: ${String.format(Locale.US, "%.0f", it)}%"
                } ?: "Untested in mocks yet"
                Text(
                    text = accText,
                    style = MonoLabelSmall,
                    color = if ((trend.userDomainAccuracy ?: 0.0) >= 75.0) EmeraldSuccess else MaterialTheme.colorScheme.tertiary
                )
                FilledTonalButton(
                    onClick = onDrill,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Drill Predicted Topic", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
