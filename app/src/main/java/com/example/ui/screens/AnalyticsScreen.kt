package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnalyticsDashboardState
import com.example.data.BacktestSplitMode
import com.example.data.CbtPerformanceChartEngine
import com.example.data.DailyBriefing
import com.example.data.DomainAnalyticsSummary
import com.example.data.ForecastHorizon
import com.example.data.ForecastStudioState
import com.example.data.HistoricalComparisonStats
import com.example.data.SyllabusTopic
import com.example.data.TopicBarSortMode
import com.example.data.TopicStatus
import com.example.ui.components.BannerSeverity
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.InteractiveCbtTrendChartCard
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.NonWrappingPill
import com.example.ui.components.QuickJumpBar
import com.example.ui.components.QuickJumpItem
import com.example.ui.components.StructuredStudyText
import com.example.ui.components.SubtleRecoveryBanner
import com.example.ui.components.TopicCategoryAverageBarChartCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.viewmodel.AiTaskState
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AnalyticsScreen(
    topics: List<SyllabusTopic>,
    analytics: AnalyticsDashboardState,
    forecastState: ForecastStudioState,
    forecastAiState: AiTaskState,
    todayBriefing: DailyBriefing?,
    reportAiState: AiTaskState,
    liveReportText: String,
    liveReportProvider: String,
    onGenerateTrendReport: () -> Unit,
    onSelectForecastCohort: (String) -> Unit,
    onSelectForecastHorizon: (ForecastHorizon) -> Unit,
    onSelectBacktestSplit: (BacktestSplitMode) -> Unit,
    onSaveBacktestSnapshot: () -> Unit,
    onGenerateAiForecastBrief: () -> Unit,
    onDrillWeakDomain: (String) -> Unit,
    onDrillPredictedDomain: (String, String) -> Unit,
    onReviewLearnTab: () -> Unit,
    onOpenTrendExplorer: () -> Unit = {},
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onAutoHeal: () -> Unit = {}
) {
    val adaptive = LocalAdaptiveSpacing.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var activeMode by remember { mutableIntStateOf(0) } // 0 = Performance Dashboard, 1 = Forecast Studio (5Y/3Y/2Y/1Y & 2026-27)
    var chartMetric by remember { mutableIntStateOf(0) } // 0 = Accuracy %, 1 = Net Score, 2 = Negative Loss
    var topicSortMode by remember { mutableStateOf(TopicBarSortMode.HIGHEST_FIRST) }
    var forecastFocusMode by remember { mutableStateOf(false) }
    var matrixExpanded by remember { mutableStateOf(false) }
    var breakdownExpanded by remember { mutableStateOf(false) }
    var aiReportExpanded by remember { mutableStateOf(false) }
    var exportExpanded by remember { mutableStateOf(false) }
    val forecastExpanded = remember {
        mutableStateMapOf(
            "chart" to true,
            "backtest" to true,
            "ai_brief" to true
        )
    }

    val visualDashboard = remember(analytics.chronologicalMocks, analytics.domainSummaries, topicSortMode) {
        CbtPerformanceChartEngine.buildDashboardData(
            chronologicalMocks = analytics.chronologicalMocks,
            domainSummaries = analytics.domainSummaries,
            sortMode = topicSortMode
        )
    }

    val coveredTopics = topics.count { it.status == TopicStatus.COVERED.code }
    val displayReport = liveReportText.ifBlank { todayBriefing?.trendReport.orEmpty() }
    val reportProviderBadge = liveReportProvider.ifBlank { todayBriefing?.aiProviderUsed.orEmpty() }

    val forecastJumpItems = remember(
        forecastState.projectedScore != null,
        forecastState.domainTrends.size,
        forecastState.backtest != null
    ) {
        buildList {
            // Item 0 = Header+Switcher, Item 1 = QuickJumpBar, Item 2 = Dataset Controls
            var idx = 2
            add(QuickJumpItem("dataset", "Dataset", idx++))
            if (forecastState.projectedScore != null) add(QuickJumpItem("score", "Score", idx++))
            if (forecastState.domainTrends.isNotEmpty()) add(QuickJumpItem("chart", "5Y Chart", idx++))
            if (forecastState.backtest != null) add(QuickJumpItem("backtest", "Backtest", idx++))
            add(QuickJumpItem("domains", "Domains", idx++))
            idx += forecastState.domainTrends.size
            add(QuickJumpItem("ai_brief", "AI Brief", idx))
        }
    }
    val activeForecastJumpId by remember(forecastJumpItems) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            forecastJumpItems.lastOrNull { it.targetIndex <= firstIdx }?.id ?: "dataset"
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = adaptive.screenPaddingH, vertical = adaptive.screenPaddingV),
        verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
    ) {
        // 1. Header + Segmented Mode Switcher (Performance | Forecast Studio)
        item(key = "analytics_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    Text(
                        text = if (activeMode == 0) "Comprehensive Analytics" else "Forecast Studio (5Y–1Y → 2026–27)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (activeMode == 0) {
                            "Historical self-comparison, multi-metric trends & subject mastery matrix"
                        } else {
                            "Multi-interval train/test validation & next-period PSU exam predictor"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing)
                ) {
                    FilterChip(
                        selected = activeMode == 0,
                        onClick = { activeMode = 0 },
                        label = {
                            Text(
                                text = "Performance",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("analytics_mode_performance")
                    )
                    FilterChip(
                        selected = activeMode == 1,
                        onClick = { activeMode = 1 },
                        label = {
                            Text(
                                text = "Forecast 5Y→26",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("analytics_mode_forecast")
                    )
                }
            }
        }

        if (activeMode == 1) {
            item(key = "fc_quick_jump") {
                QuickJumpBar(
                    items = forecastJumpItems,
                    activeId = activeForecastJumpId,
                    focusModeActive = forecastFocusMode,
                    focusActiveLabel = "Expand All",
                    focusInactiveLabel = "Focus Charts",
                    onToggleFocusMode = {
                        val next = !forecastFocusMode
                        forecastFocusMode = next
                        if (next) {
                            forecastExpanded["chart"] = true
                            forecastExpanded["backtest"] = false
                            forecastExpanded["ai_brief"] = false
                        } else {
                            forecastExpanded["chart"] = true
                            forecastExpanded["backtest"] = true
                            forecastExpanded["ai_brief"] = true
                        }
                    },
                    onSelect = { item ->
                        if (forecastExpanded.containsKey(item.id)) {
                            forecastExpanded[item.id] = true
                        }
                        scope.launch {
                            listState.animateScrollToItem(item.targetIndex)
                        }
                    },
                    testTagPrefix = "forecast_jump"
                )
            }
            forecastStudioItems(
                state = forecastState,
                forecastAiState = forecastAiState,
                expandedSections = forecastExpanded,
                onToggleSection = { key ->
                    forecastExpanded[key] = !(forecastExpanded[key] ?: true)
                },
                onSelectCohort = onSelectForecastCohort,
                onSelectHorizon = onSelectForecastHorizon,
                onSelectSplit = onSelectBacktestSplit,
                onSaveBacktestSnapshot = onSaveBacktestSnapshot,
                onGenerateAiBrief = onGenerateAiForecastBrief,
                onDrillPredictedDomain = onDrillPredictedDomain,
                onAutoHeal = onAutoHeal
            )
            item { Spacer(Modifier.height(16.dp)) }
            return@LazyColumn
        }

        // 2. Full-Screen CBT Score Trend Explorer Launcher + Top KPI Row
        item(key = "open_fullscreen_trend_launcher") {
            FilledTonalButton(
                onClick = onOpenTrendExplorer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_fullscreen_trend_explorer_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ShowChart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Open Full-Screen CBT Score Trend Graph (${analytics.totalMocks} mocks)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiTile(
                    label = "Avg Accuracy",
                    value = "${String.format(Locale.US, "%.1f", analytics.overallAvgAccuracy)}%",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                KpiTile(
                    label = "Mocks Logged",
                    value = "${analytics.totalMocks}",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                KpiTile(
                    label = "Neg Loss",
                    value = "-${String.format(Locale.US, "%.2f", analytics.totalNegativeLoss)}",
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // 3. Historical Self-Comparison Card
        item {
            HistoricalComparisonCard(
                historical = analytics.historical,
                coveredTopics = coveredTopics,
                totalTopics = topics.size
            )
        }

        // 4A. Interactive CBT Performance Trend Over Time Chart (Smooth Bézier + 3-Mock Rolling Avg + Scrub Inspector)
        item(key = "cbt_interactive_trend_chart") {
            InteractiveCbtTrendChartCard(
                dashboard = visualDashboard,
                metricMode = chartMetric,
                onSelectMetricMode = { chartMetric = it }
            )
        }

        // 4B. Average Scores Per Topic Category Bar Chart Dashboard
        item(key = "topic_category_avg_bar_chart") {
            TopicCategoryAverageBarChartCard(
                categoryBars = visualDashboard.categoryBars,
                sortMode = topicSortMode,
                onSelectSortMode = { topicSortMode = it },
                onDrillCategory = onDrillWeakDomain
            )
        }

        // 5. Collapsible Automated Strengths vs. Weaknesses Matrix
        item(key = "analytics_matrix_accordion") {
            ExpandableVisualCard(
                title = "Strengths & Weaknesses Matrix",
                subtitle = "Drill weak domains or review lessons in one tap",
                badgeText = "${analytics.strengths.size}S · ${analytics.weaknesses.size}W",
                badgeColor = if (analytics.weaknesses.isNotEmpty()) MaterialTheme.colorScheme.error else EmeraldSuccess,
                icon = Icons.Filled.CheckCircle,
                expanded = matrixExpanded,
                onToggle = { matrixExpanded = !matrixExpanded },
                testTag = "analytics_expand_matrix"
            ) {
                StrengthsWeaknessesMatrixCard(
                    strengths = analytics.strengths,
                    developing = analytics.developing,
                    weaknesses = analytics.weaknesses,
                    onDrillWeakDomain = onDrillWeakDomain,
                    onReviewLearnTab = onReviewLearnTab
                )
            }
        }

        // 6. Collapsible Subject-by-Subject Score Breakdown with Historical Delta
        item(key = "analytics_breakdown_accordion") {
            ExpandableVisualCard(
                title = "Subject Score Breakdown & Growth",
                subtitle = "First vs. latest accuracy & negative penalty by domain",
                badgeText = "${analytics.domainSummaries.size} domains",
                icon = Icons.AutoMirrored.Filled.CompareArrows,
                expanded = breakdownExpanded,
                onToggle = { breakdownExpanded = !breakdownExpanded },
                testTag = "analytics_expand_breakdown"
            ) {
                if (analytics.domainSummaries.isEmpty()) {
                    Text(
                        text = "No subject mocks recorded yet. Complete CBT drills to unlock domain accuracy, net scores, and improvement deltas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        analytics.domainSummaries.forEach { summary ->
                            DomainBreakdownRow(summary = summary)
                        }
                    }
                }
            }
        }

        // 7. Collapsible Streaming Dual-AI Improvement Trend Report
        item(key = "analytics_ai_report_accordion") {
            val providerLabel = when (reportProviderBadge) {
                "NVIDIA_NIM" -> "NVIDIA"
                "OFFLINE_HEALED" -> "Offline Coach"
                "" -> "Dual-AI"
                else -> "Gemini"
            }
            ExpandableVisualCard(
                title = "AI Trend & Strategy Report",
                subtitle = "Negative-marking leak diagnosis & PSU HR GD/PI coaching",
                badgeText = providerLabel,
                icon = Icons.Filled.AutoAwesome,
                expanded = aiReportExpanded || reportAiState is AiTaskState.Loading || displayReport.isNotBlank(),
                onToggle = { aiReportExpanded = !aiReportExpanded },
                testTag = "analytics_expand_ai_report"
            ) {
                Button(
                    onClick = onGenerateTrendReport,
                    enabled = reportAiState !is AiTaskState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_ai_trend_report_btn")
                ) {
                    if (reportAiState is AiTaskState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Analyzing Historical Deltas…")
                    } else {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Dual-AI Improvement Report")
                    }
                }

                if (reportAiState is AiTaskState.Error) {
                    SubtleRecoveryBanner(
                        visible = true,
                        message = reportAiState.message,
                        severity = BannerSeverity.OFFLINE_FALLBACK,
                        title = "Trend Report Recovery",
                        retryLabel = "Retry Report",
                        onRetry = onGenerateTrendReport,
                        onAutoHeal = onAutoHeal,
                        testTagPrefix = "analytics_report_recovery"
                    )
                }

                if (displayReport.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StructuredStudyText(
                            rawText = displayReport,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }

        // 8. Collapsible Export Progress Over Time (PDF & CSV)
        item(key = "analytics_export_accordion") {
            ExpandableVisualCard(
                title = "Export Progress Reports",
                subtitle = "Shareable PDF progress dossier or CSV mock history",
                badgeText = "PDF / CSV",
                badgeColor = MaterialTheme.colorScheme.secondary,
                icon = Icons.Filled.PictureAsPdf,
                iconTint = MaterialTheme.colorScheme.secondary,
                expanded = exportExpanded,
                onToggle = { exportExpanded = !exportExpanded },
                testTag = "analytics_expand_export"
            ) {
                Text(
                    text = "Export a formatted PDF progress dossier (with locked exam, XP/level, historical deltas & AI strategy) or CSV spreadsheets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onExportPdf,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_report_btn")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export PDF")
                    }
                    OutlinedButton(
                        onClick = onExportCsv,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_csv_data_btn")
                    ) {
                        Icon(Icons.Filled.TableChart, contentDescription = "Export CSV", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun HistoricalComparisonCard(
    historical: HistoricalComparisonStats,
    coveredTopics: Int,
    totalTopics: Int
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Historical Self-Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                NonWrappingPill(
                    text = historical.comparisonLabel,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (historical.hasComparison) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DeltaMetricChip(
                        label = "Accuracy",
                        currentVal = "${String.format(Locale.US, "%.1f", historical.recentAvgAccuracy)}%",
                        delta = historical.accuracyDelta,
                        suffix = "%",
                        higherIsBetter = true,
                        modifier = Modifier.weight(1f)
                    )
                    DeltaMetricChip(
                        label = "Avg Net",
                        currentVal = String.format(Locale.US, "%.2f", historical.recentAvgNetScore),
                        delta = historical.netScoreDelta,
                        suffix = "",
                        higherIsBetter = true,
                        modifier = Modifier.weight(1f)
                    )
                    DeltaMetricChip(
                        label = "Avg Neg",
                        currentVal = "-${String.format(Locale.US, "%.2f", historical.recentAvgNegLoss)}",
                        delta = historical.negLossDelta,
                        suffix = "",
                        higherIsBetter = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    text = "Log at least 2 mocks to unlock automatic week-over-week & recent-vs-earlier delta comparisons.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComparisonSummaryMiniTile(
                    label = "Personal Best",
                    value = "${String.format(Locale.US, "%.1f", historical.personalBestAccuracy)}%",
                    accent = EmeraldSuccess,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                ComparisonSummaryMiniTile(
                    label = "Week XP",
                    value = "${historical.thisWeekXp} XP",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                ComparisonSummaryMiniTile(
                    label = "Syllabus",
                    value = "$coveredTopics / $totalTopics",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun DeltaMetricChip(
    label: String,
    currentVal: String,
    delta: Double,
    suffix: String,
    higherIsBetter: Boolean,
    modifier: Modifier = Modifier
) {
    val improved = if (higherIsBetter) delta >= 0.0 else delta <= 0.0
    val deltaColor = if (improved) EmeraldSuccess else MaterialTheme.colorScheme.error
    val sign = if (delta >= 0) "+" else ""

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
            Text(currentVal, style = MonoMetricMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "$sign${String.format(Locale.US, "%.1f", delta)}$suffix",
                style = MonoLabelSmall,
                color = deltaColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StrengthsWeaknessesMatrixCard(
    strengths: List<DomainAnalyticsSummary>,
    developing: List<DomainAnalyticsSummary>,
    weaknesses: List<DomainAnalyticsSummary>,
    onDrillWeakDomain: (String) -> Unit,
    onReviewLearnTab: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Strengths vs. Weaknesses Matrix",
                style = MaterialTheme.typography.titleMedium
            )

            if (strengths.isEmpty() && developing.isEmpty() && weaknesses.isEmpty()) {
                Text(
                    text = "Complete CBT mocks across domains to automatically classify Strengths (≥75%), Developing (55–74%), and Priority Weaknesses (<55%).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Priority Weaknesses (< 55%)
                if (weaknesses.isNotEmpty()) {
                    Text(
                        text = "Priority Weaknesses (< 55%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    weaknesses.forEach { w ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Filled.WarningAmber,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = w.domain,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", w.avgAccuracy)}%",
                                        style = MonoMetricMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = { onDrillWeakDomain(w.domain) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Fix with AI Drill", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = onReviewLearnTab,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Visual Lesson", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                // Developing (55 - 74%)
                if (developing.isNotEmpty()) {
                    Text(
                        text = "Developing (55% – 74%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    developing.forEach { d ->
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(d.domain, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", d.avgAccuracy)}% (${d.mockCount} mocks)",
                                    style = MonoLabelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }

                // Strengths (>= 75%)
                if (strengths.isNotEmpty()) {
                    Text(
                        text = "Exam-Ready Strengths (≥ 75%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess
                    )
                    strengths.forEach { s ->
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.domain, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", s.avgAccuracy)}%",
                                    style = MonoMetricMedium,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DomainBreakdownRow(summary: DomainAnalyticsSummary) {
    val barColor = when {
        summary.avgAccuracy >= 75.0 -> EmeraldSuccess
        summary.avgAccuracy >= 55.0 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error
    }
    val deltaSign = if (summary.deltaAccuracy >= 0) "+" else ""

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = summary.domain,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${String.format(Locale.US, "%.1f", summary.avgAccuracy)}% ($deltaSign${String.format(Locale.US, "%.1f", summary.deltaAccuracy)}%)",
                style = MonoLabelSmall,
                color = barColor
            )
        }
        LinearProgressIndicator(
            progress = { (summary.avgAccuracy / 100.0).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(
            text = "${summary.mockCount} mocks • Avg Net ${String.format(Locale.US, "%.2f", summary.avgNetScore)} • Neg -${String.format(Locale.US, "%.2f", summary.totalNegativeLoss)} • Syllabus ${summary.coveredTopics}/${summary.totalTopics}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ComparisonSummaryMiniTile(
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
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KpiTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MonoMetricLarge,
                color = accent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
