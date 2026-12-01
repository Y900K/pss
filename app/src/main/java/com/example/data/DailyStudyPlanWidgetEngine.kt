package com.example.data

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Shared state for both the in-app "8 AM AI Study Plan & Daily Goal" widget card
 * (powered by StudyHubViewModel) and the Android home screen AppWidgetProvider.
 */
data class DailyStudyPlanWidgetState(
    val planTimeLabel: String = "8:00 AM",
    val headline: String = "Generate your 8 AM AI Study Plan to lock today's focus blocks",
    val completedTasks: Int = 0,
    val totalTasks: Int = 0,
    val nextTaskId: String? = null,
    val nextTaskTitle: String = "Tap Refresh Plan to build today's 8 AM schedule",
    val nextTaskMinutes: Int = 0,
    val nextTaskTimeSlot: String = "",
    val completedMinutesToday: Int = 0,
    val briefingCompletedMinutes: Int = 0,
    val mockMinutesToday: Int = 0,
    val dailyGoalMinutes: Int = 90,
    val progressFraction: Float = 0f,
    val progressPercent: Int = 0,
    val goalAchieved: Boolean = false,
    val overachievedMinutes: Int = 0,
    val currentStreak: Long = 0L,
    val lockedExamShort: String = "PSU HR",
    val aiProviderBadge: String = "Ready",
    val hasPlan: Boolean = false
)

object DailyStudyPlanWidgetEngine {

    fun computeState(
        profile: UserProfile?,
        todayBriefing: DailyBriefing?,
        mocks: List<MockTestRecord>,
        todayKey: String = DateUtil.todayKey()
    ): DailyStudyPlanWidgetState {
        val activeProfile = profile ?: UserProfile()
        val goalMinutes = activeProfile.dailyGoalMinutes.toInt().coerceIn(15, 600)
        val planTimeLabel = formatPlanTime(activeProfile.briefingHour.toInt(), activeProfile.briefingMinute.toInt())

        val studyItems = todayBriefing?.studyItems.orEmpty()
        val completedTasks = studyItems.count { it.completed }
        val totalTasks = studyItems.size
        val hasPlan = todayBriefing != null && (studyItems.isNotEmpty() || todayBriefing.headline.isNotBlank())

        val briefingCompletedMinutes = studyItems
            .filter { it.completed }
            .sumOf { it.durationMinutes.coerceAtLeast(5) }

        val mockMinutesToday = mocks
            .filter { it.dateKey == todayKey }
            .sumOf { mock ->
                val secs = mock.durationSeconds.coerceAtLeast(0L)
                if (secs == 0L) 0 else ((secs + 59L) / 60L).toInt().coerceAtLeast(1)
            }

        val completedMinutesToday = briefingCompletedMinutes + mockMinutesToday
        val rawFraction = if (goalMinutes > 0) {
            completedMinutesToday.toFloat() / goalMinutes.toFloat()
        } else {
            0f
        }
        val clampedFraction = rawFraction.coerceIn(0f, 1f)
        val progressPercent = (clampedFraction * 100f).roundToInt().coerceIn(0, 100)
        val goalAchieved = completedMinutesToday >= goalMinutes
        val overachievedMinutes = (completedMinutesToday - goalMinutes).coerceAtLeast(0)

        val nextPending = studyItems.firstOrNull { !it.completed }
        val nextTaskTitle = when {
            nextPending != null -> nextPending.title
            hasPlan && totalTasks > 0 -> "All $totalTasks morning plan blocks completed!"
            else -> "Tap Refresh to generate today's $planTimeLabel AI Study Plan"
        }

        val headline = todayBriefing?.headline?.takeIf { it.isNotBlank() }
            ?: "Ready to build your $planTimeLabel AI Study Plan for ${shortExamLabel(activeProfile.lockedExamTitle)}"

        val aiProviderBadge = when {
            todayBriefing == null || !hasPlan -> "Ready"
            todayBriefing.aiProviderUsed == "NVIDIA_NIM" -> "NVIDIA"
            todayBriefing.aiProviderUsed == "OFFLINE_HEALED" -> "Offline"
            else -> "Gemini"
        }

        return DailyStudyPlanWidgetState(
            planTimeLabel = planTimeLabel,
            headline = headline,
            completedTasks = completedTasks,
            totalTasks = totalTasks,
            nextTaskId = nextPending?.id,
            nextTaskTitle = nextTaskTitle,
            nextTaskMinutes = nextPending?.durationMinutes ?: 0,
            nextTaskTimeSlot = nextPending?.timeSlot.orEmpty(),
            completedMinutesToday = completedMinutesToday,
            briefingCompletedMinutes = briefingCompletedMinutes,
            mockMinutesToday = mockMinutesToday,
            dailyGoalMinutes = goalMinutes,
            progressFraction = clampedFraction,
            progressPercent = progressPercent,
            goalAchieved = goalAchieved,
            overachievedMinutes = overachievedMinutes,
            currentStreak = activeProfile.currentStreak,
            lockedExamShort = shortExamLabel(activeProfile.lockedExamTitle),
            aiProviderBadge = aiProviderBadge,
            hasPlan = hasPlan
        )
    }

    fun formatPlanTime(hour24: Int, minute: Int): String {
        val h = hour24.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val amPm = if (h < 12) "AM" else "PM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return if (m == 0) "$h12 $amPm" else String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    private fun shortExamLabel(rawTitle: String): String {
        val upper = rawTitle.uppercase(Locale.US)
        return when {
            upper.contains("BHEL") -> "BHEL ET-HR"
            upper.contains("CONCOR") -> "CONCOR HR"
            upper.contains("CWC") -> "CWC MT-Gen"
            upper.contains("NTPC") -> "NTPC HR"
            upper.contains("CIL") -> "CIL HR"
            upper.contains("AAI") -> "AAI HR"
            else -> rawTitle.take(22).ifBlank { "PSU HR" }
        }
    }
}
