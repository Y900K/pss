package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TrendTimeRange(val label: String, val days: Int?) {
    DAYS_7("7D", 7),
    DAYS_30("30D", 30),
    DAYS_90("90D", 90),
    ALL("All", null)
}

enum class TrendExamFilter(val label: String) {
    ALL("All Exams"),
    CONCOR("CONCOR"),
    BHEL("BHEL"),
    CWC("CWC"),
    OTHER("Other")
}

enum class TrendMetricMode(val label: String, val unitSuffix: String) {
    ACCURACY("Accuracy %", "%"),
    NET_SCORE("Net Score", "pts"),
    NEGATIVE_LOSS("Neg Loss", "pts")
}

data class CbtTrendExplorerPoint(
    val mock: MockTestRecord,
    val index: Int,
    val shortDateLabel: String,
    val metricValue: Double,
    val rollingAvg3: Double
)

data class CbtTrendExplorerState(
    val points: List<CbtTrendExplorerPoint> = emptyList(),
    val totalMocksInDb: Int = 0,
    val filteredCount: Int = 0,
    val avgAccuracy: Double = 0.0,
    val bestAccuracy: Double = 0.0,
    val avgMetricValue: Double = 0.0,
    val bestMetricValue: Double = 0.0,
    val latestValue: Double = 0.0,
    val latestDelta: Double = 0.0,
    val trendSlope: Double = 0.0,
    val minY: Double = 0.0,
    val maxY: Double = 100.0,
    val metricMode: TrendMetricMode = TrendMetricMode.ACCURACY
)

object CbtTrendExplorerEngine {

    private val shortDateFormatter = SimpleDateFormat("dd MMM", Locale.US)

    fun build(
        allMocks: List<MockTestRecord>,
        timeRange: TrendTimeRange = TrendTimeRange.ALL,
        examFilter: TrendExamFilter = TrendExamFilter.ALL,
        metricMode: TrendMetricMode = TrendMetricMode.ACCURACY,
        nowMillis: Long = System.currentTimeMillis()
    ): CbtTrendExplorerState {
        val cutoffMillis = timeRange.days?.let { days ->
            nowMillis - days.toLong() * 86_400_000L
        }

        val filtered = allMocks
            .asSequence()
            .filter { mock ->
                cutoffMillis == null || mock.createdAtMillis >= cutoffMillis
            }
            .filter { mock ->
                matchesExamFilter(mock, examFilter)
            }
            .sortedBy { it.createdAtMillis }
            .toList()

        if (filtered.isEmpty()) {
            val defaultMax = when (metricMode) {
                TrendMetricMode.ACCURACY -> 100.0
                TrendMetricMode.NET_SCORE -> 100.0
                TrendMetricMode.NEGATIVE_LOSS -> 10.0
            }
            return CbtTrendExplorerState(
                points = emptyList(),
                totalMocksInDb = allMocks.size,
                filteredCount = 0,
                minY = 0.0,
                maxY = defaultMax,
                metricMode = metricMode
            )
        }

        val rawValues = filtered.map { metricValueFor(it, metricMode) }
        val points = filtered.mapIndexed { idx, mock ->
            val windowStart = (idx - 2).coerceAtLeast(0)
            val rolling = rawValues.subList(windowStart, idx + 1).average()
            CbtTrendExplorerPoint(
                mock = mock,
                index = idx,
                shortDateLabel = formatShortDate(mock),
                metricValue = rawValues[idx],
                rollingAvg3 = rolling
            )
        }

        val avgAcc = filtered.map { it.accuracyPercent }.average()
        val bestAcc = filtered.maxOf { it.accuracyPercent }
        val avgVal = rawValues.average()
        val bestVal = if (metricMode == TrendMetricMode.NEGATIVE_LOSS) {
            rawValues.min()
        } else {
            rawValues.max()
        }
        val latest = rawValues.last()
        val latestDelta = if (rawValues.size >= 2) latest - rawValues[rawValues.size - 2] else 0.0
        val slope = if (rawValues.size >= 2) latest - rawValues.first() else 0.0

        val (minY, maxY) = when (metricMode) {
            TrendMetricMode.ACCURACY -> 0.0 to 100.0
            TrendMetricMode.NET_SCORE -> {
                val lo = (rawValues.min().coerceAtMost(0.0) - 2.0).coerceAtMost(0.0)
                val hi = (rawValues.max() * 1.15).coerceAtLeast(10.0)
                lo to hi
            }
            TrendMetricMode.NEGATIVE_LOSS -> {
                val hi = (rawValues.max() * 1.25).coerceAtLeast(4.0)
                0.0 to hi
            }
        }

        return CbtTrendExplorerState(
            points = points,
            totalMocksInDb = allMocks.size,
            filteredCount = points.size,
            avgAccuracy = avgAcc,
            bestAccuracy = bestAcc,
            avgMetricValue = avgVal,
            bestMetricValue = bestVal,
            latestValue = latest,
            latestDelta = latestDelta,
            trendSlope = slope,
            minY = minY,
            maxY = maxY,
            metricMode = metricMode
        )
    }

    fun matchesExamFilter(mock: MockTestRecord, filter: TrendExamFilter): Boolean {
        if (filter == TrendExamFilter.ALL) return true
        val haystack = "${mock.examBlueprint} ${mock.title} ${mock.domain}".uppercase(Locale.US)
        val isConcor = haystack.contains("CONCOR")
        val isBhel = haystack.contains("BHEL")
        val isCwc = haystack.contains("CWC")
        return when (filter) {
            TrendExamFilter.ALL -> true
            TrendExamFilter.CONCOR -> isConcor
            TrendExamFilter.BHEL -> isBhel
            TrendExamFilter.CWC -> isCwc
            TrendExamFilter.OTHER -> !isConcor && !isBhel && !isCwc
        }
    }

    private fun metricValueFor(mock: MockTestRecord, mode: TrendMetricMode): Double = when (mode) {
        TrendMetricMode.ACCURACY -> mock.accuracyPercent.coerceIn(0.0, 100.0)
        TrendMetricMode.NET_SCORE -> mock.netScore
        TrendMetricMode.NEGATIVE_LOSS -> mock.negativePenalty.coerceAtLeast(0.0)
    }

    private fun formatShortDate(mock: MockTestRecord): String {
        if (mock.createdAtMillis > 0L) {
            return synchronized(shortDateFormatter) {
                shortDateFormatter.format(Date(mock.createdAtMillis))
            }
        }
        return mock.dateKey.takeLast(5).ifBlank { "Mock" }
    }
}
