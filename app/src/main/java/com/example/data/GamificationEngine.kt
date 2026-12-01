package com.example.data

data class BadgeDef(
    val code: String,
    val title: String,
    val subtitle: String,
    val targetValue: Int,
    val xpReward: Long
)

data class BadgeProgress(
    val def: BadgeDef,
    val earned: Boolean,
    val currentValue: Int,
    val progressFraction: Float
)

data class LevelStatus(
    val level: Int,
    val rankTitle: String,
    val totalXp: Long,
    val currentLevelBaseXp: Long,
    val nextLevelXp: Long,
    val progressFraction: Float
)

object GamificationEngine {

    const val XP_TOPIC_COVERED = 30L
    const val XP_QUICK_CHECK_CORRECT = 10L
    const val XP_DAILY_TASK = 20L
    const val XP_DAILY_SWEEP_BONUS = 50L
    const val XP_MOCK_BASE = 40L
    const val XP_MOCK_ACC_75_BONUS = 25L
    const val XP_MOCK_ACC_90_BONUS = 50L
    const val XP_MOCK_ZERO_LEAK_BONUS = 15L
    const val XP_EXAM_LOCK = 35L
    const val XP_FLASHCARD_MASTERED = 15L

    val allBadges: List<BadgeDef> = listOf(
        BadgeDef("FIRST_STEPS", "First Steps", "Complete your first visual syllabus topic", 1, 25L),
        BadgeDef("TOPIC_MASTER", "Topic Master", "Mark 5 syllabus topics as Covered", 5, 60L),
        BadgeDef("SYLLABUS_CONQUEROR", "Syllabus Conqueror", "Master 15+ syllabus topics", 15, 150L),
        BadgeDef("STREAK_3", "3-Day Spark", "Maintain a 3-day study streak", 3, 40L),
        BadgeDef("STREAK_7", "7-Day Iron Streak", "Maintain a 7-day study streak", 7, 100L),
        BadgeDef("STREAK_21", "21-Day Habit Master", "Maintain a 21-day study streak", 21, 250L),
        BadgeDef("MOCK_WARRIOR", "Mock Warrior", "Complete 5 CBT mocks or drills", 5, 80L),
        BadgeDef("SHARPSHOOTER", "Sharpshooter", "Score 85%+ accuracy in a mock test", 85, 90L),
        BadgeDef("ZERO_LEAK_PRO", "Zero Leak Pro", "Finish a timed drill with 0 negative loss", 1, 75L),
        BadgeDef("EXAM_LOCKED", "Exam Locked", "Lock a target PSU exam & sync ecosystem", 1, 40L),
        BadgeDef("DAILY_SWEEP", "Daily Sweep", "Complete 100% of a morning study schedule", 1, 60L)
    )

    private val levelThresholds = listOf(
        0L to "HR Trainee",
        150L to "Junior HR Associate",
        350L to "Management Trainee",
        650L to "HR Officer (E1)",
        1050L to "Senior HR Executive (E2)",
        1550L to "Assistant Manager (HR)",
        2200L to "Deputy Manager (HR)",
        3000L to "Manager (HR & IR)",
        4000L to "Senior Manager (PSU)",
        5200L to "Chief PSU Strategist"
    )

    fun computeLevel(totalXp: Long): LevelStatus {
        val safeXp = totalXp.coerceAtLeast(0L)
        var levelIdx = 0
        for (i in levelThresholds.indices) {
            if (safeXp >= levelThresholds[i].first) {
                levelIdx = i
            }
        }
        val baseXp = levelThresholds[levelIdx].first
        val nextXp = levelThresholds.getOrNull(levelIdx + 1)?.first ?: (baseXp + 1500L)
        val span = (nextXp - baseXp).coerceAtLeast(1L)
        val frac = ((safeXp - baseXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        return LevelStatus(
            level = levelIdx + 1,
            rankTitle = levelThresholds[levelIdx].second,
            totalXp = safeXp,
            currentLevelBaseXp = baseXp,
            nextLevelXp = nextXp,
            progressFraction = frac
        )
    }

    fun calculateMockXp(accuracyPercent: Double, negativePenalty: Double, totalQuestions: Int): Pair<Long, String> {
        var total = XP_MOCK_BASE
        val notes = mutableListOf("+${XP_MOCK_BASE} Base")
        if (accuracyPercent >= 90.0) {
            total += XP_MOCK_ACC_90_BONUS
            notes.add("+${XP_MOCK_ACC_90_BONUS} Elite ≥90%")
        } else if (accuracyPercent >= 75.0) {
            total += XP_MOCK_ACC_75_BONUS
            notes.add("+${XP_MOCK_ACC_75_BONUS} Strong ≥75%")
        }
        if (negativePenalty == 0.0 && totalQuestions >= 3 && accuracyPercent >= 60.0) {
            total += XP_MOCK_ZERO_LEAK_BONUS
            notes.add("+${XP_MOCK_ZERO_LEAK_BONUS} Zero-Leak")
        }
        return total to notes.joinToString(" • ")
    }

    fun evaluateBadges(
        profile: UserProfile,
        topics: List<SyllabusTopic>,
        mocks: List<MockTestRecord>,
        todayBriefing: DailyBriefing?,
        examLockedAction: Boolean = false
    ): List<BadgeProgress> {
        val coveredCount = topics.count { it.status == TopicStatus.COVERED.code }
        val maxStreak = maxOf(profile.currentStreak, profile.longestStreak).toInt()
        val mockCount = mocks.size
        val bestAccuracy = mocks.maxOfOrNull { it.accuracyPercent }?.toInt() ?: 0
        val hasZeroLeak = mocks.any { it.negativePenalty == 0.0 && it.totalQuestions >= 3 && it.accuracyPercent >= 60.0 }
        val hasDailySweep = todayBriefing != null &&
            todayBriefing.studyItems.isNotEmpty() &&
            todayBriefing.studyItems.all { it.completed }
        val hasLockedExam = examLockedAction || profile.lockedExamId.isNotBlank()

        val alreadyEarned = profile.earnedBadges.toSet()

        return allBadges.map { def ->
            val currentVal = when (def.code) {
                "FIRST_STEPS", "TOPIC_MASTER", "SYLLABUS_CONQUEROR" -> coveredCount
                "STREAK_3", "STREAK_7", "STREAK_21" -> maxStreak
                "MOCK_WARRIOR" -> mockCount
                "SHARPSHOOTER" -> bestAccuracy
                "ZERO_LEAK_PRO" -> if (hasZeroLeak) 1 else 0
                "EXAM_LOCKED" -> if (hasLockedExam) 1 else 0
                "DAILY_SWEEP" -> if (hasDailySweep) 1 else 0
                else -> 0
            }
            val earnedNow = (def.code in alreadyEarned) || (currentVal >= def.targetValue)
            val progress = if (earnedNow) 1f else (currentVal.toFloat() / def.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
            BadgeProgress(
                def = def,
                earned = earnedNow,
                currentValue = currentVal.coerceAtMost(def.targetValue),
                progressFraction = progress
            )
        }
    }
}
