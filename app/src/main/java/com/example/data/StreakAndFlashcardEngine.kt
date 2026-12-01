package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CoreHrFlashcardItem(
    val cardId: String,
    val topicId: String,
    val topicTitle: String,
    val domain: String,
    val front: String,
    val back: String,
    val tag: String = "CORE HR",
    val savedAtMillis: Long = 0L
)

data class StreakDayNode(
    val dateKey: String,
    val dayInitial: String,
    val dayNumber: String,
    val completed: Boolean,
    val isToday: Boolean
)

data class DailyStreakDashboardState(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val checkedInToday: Boolean = false,
    val sevenDayChain: List<StreakDayNode> = emptyList(),
    val daysRemainingFor7DayBadge: Int = 7,
    val progressFractionTo7Day: Float = 0f,
    val isSevenDayMilestoneUnlocked: Boolean = false,
    val milestoneTitle: String = "7-Day Iron Streak",
    val milestoneMessage: String = "Check in today to ignite your consecutive study streak."
)

object StreakAndFlashcardEngine {

    const val SEVEN_DAY_MILESTONE_TARGET = 7

    val coreHrDomains: List<String> = listOf(
        "Labour Codes & Legislation",
        "Industrial Relations & Disputes",
        "HRM & Strategic HR",
        "Organizational Behaviour & OD",
        "HRD, Training & Welfare"
    )

    private val coreHrDomainSet: Set<String> = coreHrDomains.toSet()

    fun shortDomainLabel(domain: String): String = when (domain) {
        "Labour Codes & Legislation" -> "Labour Codes"
        "Industrial Relations & Disputes" -> "IR & Disputes"
        "HRM & Strategic HR" -> "HRM & SHRM"
        "Organizational Behaviour & OD" -> "OB & OD"
        "HRD, Training & Welfare" -> "HRD & Welfare"
        else -> domain.take(16)
    }

    fun stableCardId(topicId: String, index: Int): String = "${topicId}::card_$index"

    /**
     * Aggregates interactive flashcards from all Core HR Topics (Labour Codes, IR, HRM/SHRM,
     * OB/OD, HRD/Welfare) by merging any Room-cached AI lessons over the preloaded reading library.
     */
    fun buildCoreHrFlashcards(
        topics: List<SyllabusTopic>,
        cachedLessons: Map<String, VisualLesson>
    ): List<CoreHrFlashcardItem> {
        val sourceTopics = if (topics.isNotEmpty()) {
            topics
        } else {
            CurriculumCatalog.seedTopics.map { seed ->
                SyllabusTopic(
                    id = seed.id,
                    domain = seed.domain,
                    title = seed.title,
                    examTag = seed.examTag,
                    weightageTag = seed.weightageTag
                )
            }
        }

        val coreTopics = sourceTopics
            .filter { it.domain in coreHrDomainSet }
            .sortedWith(
                compareBy(
                    { coreHrDomains.indexOf(it.domain).let { idx -> if (idx < 0) 99 else idx } },
                    { it.title }
                )
            )

        val result = mutableListOf<CoreHrFlashcardItem>()
        result.addAll(ConcorPyqCatalog.pyqFlashcards)
        coreTopics.forEach { topic ->
            val lesson = cachedLessons[topic.id]
                ?: CurriculumCatalog.preloadedVisualLessons[topic.id]
                ?: return@forEach
            val (_, _, cleanTitle) = VisualMediaCatalog.parseTopicScopePrefix(topic.title, topic.examTag)
            lesson.flashcards.forEachIndexed { idx, card ->
                if (card.front.isNotBlank() && card.back.isNotBlank()) {
                    result.add(
                        CoreHrFlashcardItem(
                            cardId = stableCardId(topic.id, idx),
                            topicId = topic.id,
                            topicTitle = cleanTitle.ifBlank { topic.title },
                            domain = topic.domain,
                            front = card.front.trim(),
                            back = card.back.trim(),
                            tag = card.tag.ifBlank { "CORE HR" }
                        )
                    )
                }
            }
        }
        return result
    }

    /**
     * Computes the Daily Streak dashboard state, 7-day visual activity chain, and
     * motivational 7-day milestone badge progress/unlock status.
     */
    fun computeDailyStreakDashboard(
        profile: UserProfile,
        todayKey: String = DateUtil.todayKey(),
        last7Keys: List<String> = DateUtil.last7DateKeys()
    ): DailyStreakDashboardState {
        val activeDates = buildSet {
            addAll(profile.recentActiveDates.filter { it.isNotBlank() })
            if (profile.lastActiveDate.isNotBlank()) add(profile.lastActiveDate)
        }
        val checkedInToday = todayKey in activeDates
        val currentStreak = profile.currentStreak.toInt().coerceAtLeast(0)
        val longestStreak = maxOf(profile.longestStreak.toInt().coerceAtLeast(0), currentStreak)

        val isSevenDayUnlocked = currentStreak >= SEVEN_DAY_MILESTONE_TARGET ||
            longestStreak >= SEVEN_DAY_MILESTONE_TARGET ||
            "STREAK_7" in profile.earnedBadges

        val daysRemaining = if (isSevenDayUnlocked) {
            0
        } else {
            (SEVEN_DAY_MILESTONE_TARGET - currentStreak).coerceAtLeast(0)
        }

        val progressFraction = if (isSevenDayUnlocked) {
            1f
        } else {
            (currentStreak.toFloat() / SEVEN_DAY_MILESTONE_TARGET.toFloat()).coerceIn(0f, 1f)
        }

        val chain = last7Keys.map { key ->
            StreakDayNode(
                dateKey = key,
                dayInitial = weekdayInitialFor(key),
                dayNumber = key.takeLast(2),
                completed = key in activeDates,
                isToday = key == todayKey
            )
        }

        val (title, message) = when {
            currentStreak >= 14 ->
                "7-Day Iron Streak • Elite Momentum" to
                    "$currentStreak consecutive days locked in! Your PSU HR consistency puts you ahead of the cutoff curve."
            isSevenDayUnlocked && currentStreak >= SEVEN_DAY_MILESTONE_TARGET ->
                "7-Day Iron Streak Unlocked!" to
                    "Incredible discipline — $currentStreak straight study days! Keep checking in daily toward the 21-Day Habit Master badge."
            isSevenDayUnlocked ->
                "7-Day Iron Streak Badge Earned!" to
                    "You've proven a ${longestStreak}-day iron streak. Check in daily to rebuild your live chain!"
            currentStreak == 6 ->
                "1 Day Away from 7-Day Iron Streak!" to
                    "Tomorrow unlocks your motivational 7-Day Iron Streak badge and +100 XP bonus."
            currentStreak >= 3 ->
                "$daysRemaining Days to 7-Day Iron Streak" to
                    "Strong $currentStreak-day spark! Keep your daily habit alive to claim the 7-Day Iron Streak badge (+100 XP)."
            currentStreak >= 1 ->
                "$daysRemaining Days to 7-Day Iron Streak" to
                    "Day $currentStreak logged! Complete any flashcard, chapter, mock, or quick check-in each day to reach 7 days."
            else ->
                "Start Your 7-Day Iron Streak" to
                    "Tap Check In Today or study a Core HR flashcard to light Day 1 and build toward the 7-Day badge (+100 XP)."
        }

        return DailyStreakDashboardState(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            checkedInToday = checkedInToday,
            sevenDayChain = chain,
            daysRemainingFor7DayBadge = daysRemaining,
            progressFractionTo7Day = progressFraction,
            isSevenDayMilestoneUnlocked = isSevenDayUnlocked,
            milestoneTitle = title,
            milestoneMessage = message
        )
    }

    private fun weekdayInitialFor(dateKey: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = parser.parse(dateKey) ?: return "•"
            val cal = Calendar.getInstance().apply { time = parsed }
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "S"
                Calendar.MONDAY -> "M"
                Calendar.TUESDAY -> "T"
                Calendar.WEDNESDAY -> "W"
                Calendar.THURSDAY -> "T"
                Calendar.FRIDAY -> "F"
                Calendar.SATURDAY -> "S"
                else -> "•"
            }
        } catch (_: Exception) {
            "•"
        }
    }
}
