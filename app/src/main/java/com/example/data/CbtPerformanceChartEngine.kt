package com.example.data

enum class TopicBarSortMode(val code: String, val label: String) {
    HIGHEST_FIRST("HIGHEST", "Highest Avg"),
    LOWEST_FIRST("LOWEST", "Needs Focus"),
    MOST_PRACTICED("PRACTICED", "Most Mocks")
}

data class CbtTrendPoint(
    val index: Int,
    val mockId: String,
    val title: String,
    val domain: String,
    val dateKey: String,
    val shortDateLabel: String,
    val accuracyPct: Double,
    val netScore: Double,
    val negativePenalty: Double,
    val rollingAvgAccuracyPct: Double,
    val rollingAvgNetScore: Double,
    val correctCount: Long,
    val wrongCount: Long,
    val skippedCount: Long,
    val totalQuestions: Long
)

data class TopicCategoryBarDatum(
    val domain: String,
    val shortLabel: String,
    val avgAccuracyPct: Double,
    val avgNetScore: Double,
    val mockCount: Int,
    val deltaAccuracyPct: Double,
    val totalNegativeLoss: Double,
    val tierTag: String // "STRONG", "DEVELOPING", "WEAK"
)

data class CbtVisualDashboardData(
    val trendPoints: List<CbtTrendPoint> = emptyList(),
    val categoryBars: List<TopicCategoryBarDatum> = emptyList(),
    val overallAvgAccuracyPct: Double = 0.0,
    val overallAvgNetScore: Double = 0.0,
    val bestAccuracyPct: Double = 0.0,
    val trendSlopePct: Double = 0.0,
    val totalMocks: Int = 0,
    val strongCategoriesCount: Int = 0,
    val focusCategoriesCount: Int = 0
)

object CbtPerformanceChartEngine {

    fun shortCategoryLabel(domain: String): String = when {
        domain.contains("Labour Codes", ignoreCase = true) -> "Labour Codes"
        domain.contains("Industrial Relations", ignoreCase = true) -> "IR & Disputes"
        domain.contains("HRM", ignoreCase = true) -> "HRM & SHRM"
        domain.contains("Organizational Behaviour", ignoreCase = true) -> "OB & OD"
        domain.contains("HRD", ignoreCase = true) -> "HRD & Welfare"
        domain.contains("Marketing", ignoreCase = true) -> "Marketing"
        domain.contains("Supply Chain", ignoreCase = true) || domain.contains("Warehousing", ignoreCase = true) -> "SCM & Warehouse"
        domain.contains("Quant", ignoreCase = true) -> "Quant & DI"
        domain.contains("Reasoning", ignoreCase = true) -> "Reasoning"
        domain.contains("English", ignoreCase = true) || domain.contains("Aptitude", ignoreCase = true) -> "Eng & Aptitude"
        domain.contains("General Awareness", ignoreCase = true) -> "PSU GK"
        else -> domain.take(15)
    }

    /**
     * Builds normalized chronological CBT mock performance trend points (with 3-mock rolling
     * averages and trend delta) plus sorted average scores per topic category for chart rendering.
     */
    fun buildDashboardData(
        chronologicalMocks: List<MockTestRecord>,
        domainSummaries: List<DomainAnalyticsSummary>,
        sortMode: TopicBarSortMode = TopicBarSortMode.HIGHEST_FIRST,
        maxTrendPoints: Int = 16
    ): CbtVisualDashboardData {
        val recentMocks = chronologicalMocks.takeLast(maxTrendPoints)

        val trendPoints = recentMocks.mapIndexed { idx, mock ->
            val windowStart = (idx - 2).coerceAtLeast(0)
            val window = recentMocks.subList(windowStart, idx + 1)
            val rollingAcc = window.map { it.accuracyPercent }.average()
            val rollingNet = window.map { it.netScore }.average()
            val shortDate = if (mock.dateKey.length >= 10) mock.dateKey.substring(5) else mock.dateKey.ifBlank { "M${idx + 1}" }

            CbtTrendPoint(
                index = idx,
                mockId = mock.id,
                title = mock.title.ifBlank { "${shortCategoryLabel(mock.domain)} Mock" },
                domain = mock.domain.ifBlank { "General HR" },
                dateKey = mock.dateKey.ifBlank { "Session ${idx + 1}" },
                shortDateLabel = shortDate,
                accuracyPct = mock.accuracyPercent.coerceIn(0.0, 100.0),
                netScore = mock.netScore,
                negativePenalty = mock.negativePenalty.coerceAtLeast(0.0),
                rollingAvgAccuracyPct = rollingAcc.coerceIn(0.0, 100.0),
                rollingAvgNetScore = rollingNet,
                correctCount = mock.correctCount,
                wrongCount = mock.wrongCount,
                skippedCount = mock.skippedCount,
                totalQuestions = mock.totalQuestions
            )
        }

        // Build topic-category averages from domainSummaries (or directly from mocks if summaries empty)
        val rawCategoryBars = if (domainSummaries.isNotEmpty()) {
            domainSummaries.map { s ->
                TopicCategoryBarDatum(
                    domain = s.domain,
                    shortLabel = shortCategoryLabel(s.domain),
                    avgAccuracyPct = s.avgAccuracy.coerceIn(0.0, 100.0),
                    avgNetScore = s.avgNetScore,
                    mockCount = s.mockCount,
                    deltaAccuracyPct = s.deltaAccuracy,
                    totalNegativeLoss = s.totalNegativeLoss,
                    tierTag = classifyTier(s.avgAccuracy)
                )
            }
        } else {
            chronologicalMocks
                .groupBy { it.domain.ifBlank { "General HR" } }
                .map { (domain, list) ->
                    val avgAcc = list.map { it.accuracyPercent }.average()
                    val avgNet = list.map { it.netScore }.average()
                    val delta = if (list.size >= 2) list.last().accuracyPercent - list.first().accuracyPercent else 0.0
                    TopicCategoryBarDatum(
                        domain = domain,
                        shortLabel = shortCategoryLabel(domain),
                        avgAccuracyPct = avgAcc.coerceIn(0.0, 100.0),
                        avgNetScore = avgNet,
                        mockCount = list.size,
                        deltaAccuracyPct = delta,
                        totalNegativeLoss = list.sumOf { it.negativePenalty },
                        tierTag = classifyTier(avgAcc)
                    )
                }
        }

        val sortedBars = when (sortMode) {
            TopicBarSortMode.HIGHEST_FIRST -> rawCategoryBars.sortedByDescending { it.avgAccuracyPct }
            TopicBarSortMode.LOWEST_FIRST -> rawCategoryBars.sortedBy { it.avgAccuracyPct }
            TopicBarSortMode.MOST_PRACTICED -> rawCategoryBars.sortedWith(
                compareByDescending<TopicCategoryBarDatum> { it.mockCount }
                    .thenByDescending { it.avgAccuracyPct }
            )
        }

        val overallAvgAcc = if (chronologicalMocks.isEmpty()) 0.0 else chronologicalMocks.map { it.accuracyPercent }.average()
        val overallAvgNet = if (chronologicalMocks.isEmpty()) 0.0 else chronologicalMocks.map { it.netScore }.average()
        val bestAcc = chronologicalMocks.maxOfOrNull { it.accuracyPercent } ?: 0.0

        val slopePct = if (trendPoints.size >= 2) {
            val split = (trendPoints.size / 2).coerceAtLeast(1)
            val earlier = trendPoints.take(split).map { it.accuracyPct }.average()
            val recent = trendPoints.drop(split).map { it.accuracyPct }.average()
            recent - earlier
        } else {
            0.0
        }

        return CbtVisualDashboardData(
            trendPoints = trendPoints,
            categoryBars = sortedBars,
            overallAvgAccuracyPct = overallAvgAcc,
            overallAvgNetScore = overallAvgNet,
            bestAccuracyPct = bestAcc,
            trendSlopePct = slopePct,
            totalMocks = chronologicalMocks.size,
            strongCategoriesCount = sortedBars.count { it.tierTag == "STRONG" },
            focusCategoriesCount = sortedBars.count { it.tierTag == "WEAK" }
        )
    }

    private fun classifyTier(avgAccuracy: Double): String = when {
        avgAccuracy >= 75.0 -> "STRONG"
        avgAccuracy >= 55.0 -> "DEVELOPING"
        else -> "WEAK"
    }
}
