package com.example.data

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ExamFocus(val code: String, val label: String, val shortLabel: String) {
    BHEL_ET_HR("BHEL_ET_HR_2026", "BHEL Executive Trainee (HR) — 2026–27", "BHEL ET-HR"),
    CWC_MT_GENERAL("CWC_MT_GENERAL", "CWC MT (General) — PG Level", "CWC PG"),
    CONCOR_HR_TRAINEE("CONCOR_HR_TRAINEE", "CONCOR HR Trainee (MT — P&A)", "CONCOR HR"),
    PSU_HR_OFFICER("PSU_HR_OFFICER", "PSU HR Officer (Up to 1+ Yr Exp)", "PSU HR");

    companion object {
        fun fromCode(raw: String?): ExamFocus =
            entries.firstOrNull { it.code == raw } ?: CWC_MT_GENERAL
    }
}

enum class TopicStatus(val code: String, val label: String) {
    NOT_STARTED("NOT_STARTED", "Not Started"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    COVERED("COVERED", "Covered"),
    NEEDS_REVISION("NEEDS_REVISION", "Needs Revision");

    companion object {
        fun fromCode(raw: String?): TopicStatus =
            entries.firstOrNull { it.code == raw } ?: NOT_STARTED
    }
}

enum class ExamStage(val code: String, val label: String) {
    APPLIED("APPLIED", "Applied"),
    ADMIT_CARD("ADMIT_CARD", "Admit Card"),
    APPEARED("APPEARED", "Appeared"),
    GD_PI("GD_PI", "GD / Interview"),
    SHORTLISTED("SHORTLISTED", "Shortlisted"),
    RESULT("RESULT", "Result");

    companion object {
        fun fromCode(raw: String?): ExamStage =
            entries.firstOrNull { it.code == raw } ?: APPLIED
    }
}

enum class DifficultyTier(
    val level: Int,
    val shortLabel: String,
    val fullLabel: String,
    val quizDifficultyPrompt: String,
    val description: String
) {
    EASY_START(
        level = 1,
        shortLabel = "T1 Easy Start",
        fullLabel = "Tier 1 · Easy Start (Foundation)",
        quizDifficultyPrompt = "Foundation Easy Start (clear definitions & direct concepts)",
        description = "Plain-English intuition, everyday analogies, core rules & gentle warm-up checks"
    ),
    EXAM_STANDARD(
        level = 2,
        shortLabel = "T2 Exam Standard",
        fullLabel = "Tier 2 · PSU CBT Exam Standard",
        quizDifficultyPrompt = "PSU CBT Exam Standard (-0.25 trap-aware MCQs)",
        description = "Exact statutory thresholds, comparison matrices & standard BHEL/CWC/CONCOR speed MCQs"
    ),
    ADVANCED_CASE(
        level = 3,
        shortLabel = "T3 Advanced Case",
        fullLabel = "Tier 3 · Advanced Case-Study & Numericals",
        quizDifficultyPrompt = "Experienced Case-Study & Multi-Section Numericals",
        description = "Multi-section Labour Code caselets, EOQ/Gratuity numericals & PSU officer decisions"
    ),
    PREDICTED_TWIST(
        level = 4,
        shortLabel = "T4 2026–27 Twist",
        fullLabel = "Tier 4 · 2026–27 Predicted High-Yield Twist",
        quizDifficultyPrompt = "2026-27 Predicted High-Difficulty Assertion-Reason & Twist Caselets",
        description = "Forecasted 2026–27 rising themes, assertion-reason traps & peak countdown sharpening"
    );

    companion object {
        fun fromLevel(lvl: Int): DifficultyTier =
            entries.firstOrNull { it.level == lvl } ?: EASY_START
    }
}

data class AdaptiveDifficultyProfile(
    val tier: DifficultyTier = DifficultyTier.EASY_START,
    val reason: String = "Fresh topic — starting gently with plain-English intuition",
    val domainAvgAccuracy: Double? = null,
    val daysToExam: Int? = null,
    val progressToNextTier: Float = 0.25f
)

enum class ForecastHorizon(val code: String, val label: String, val yearsBack: Int) {
    FIVE_YEAR("5Y", "5Y (2021–25)", 5),
    THREE_YEAR("3Y", "3Y (2023–25)", 3),
    TWO_YEAR("2Y", "2Y (2024–25)", 2),
    ONE_YEAR("1Y", "1Y (2025)", 1),
    NEXT_2026_27("2026_27", "2026–27 Forecast", 0)
}

enum class BacktestSplitMode(
    val code: String,
    val label: String,
    val trainYearsCount: Int,
    val description: String
) {
    TRAIN_5Y_TEST_1Y("5Y_TO_1Y", "Train 4Y → Test 1Y", 4, "Train 2021–2024 → Validate on 2025"),
    TRAIN_3Y_TEST_1Y("3Y_TO_1Y", "Train 3Y → Test 1Y", 3, "Train 2022–2024 → Validate on 2025"),
    TRAIN_2Y_TEST_1Y("2Y_TO_1Y", "Train 2Y → Test 1Y", 2, "Train 2023–2024 → Validate on 2025")
}

data class IntervalDomainTrend(
    val domain: String,
    val intervalAvgWeightPct: Double,
    val latestYearWeightPct: Double,
    val predicted2026WeightPct: Double,
    val shiftDeltaPct: Double,
    val momentumTag: String, // "SURGING", "RISING", "STEADY", "COOLING"
    val annualWeights: List<Pair<Int, Double>>, // (year, weightPct)
    val userDomainAccuracy: Double?,
    val expectedQuestionsInExam: Int,
    val key2026FocusThemes: List<String>
)

data class BacktestDomainComparison(
    val domain: String,
    val predictedPct: Double,
    val actualPct: Double,
    val absErrorPct: Double,
    val directionCorrect: Boolean
)

data class BacktestValidationResult(
    val examCohortKey: String,
    val splitMode: BacktestSplitMode,
    val maePercent: Double,
    val directionAccuracyPct: Double,
    val top5HitRatePct: Double,
    val confidenceGrade: String, // "HIGH", "MODERATE", "ADAPTIVE"
    val comparisons: List<BacktestDomainComparison>,
    val evaluatedAtMillis: Long = System.currentTimeMillis()
)

data class ProjectedScoreEstimate(
    val projectedScore: Double,
    val maxScore: Int,
    val projectedAccuracyPct: Double,
    val safeCutoffScore: String,
    val readinessVerdict: String,
    val topRoiDomains: List<String>
)

data class ForecastStudioState(
    val selectedCohortKey: String = "BHEL_ET_HR_2026",
    val selectedExamLabel: String = "BHEL Executive Trainee (HR) — 2026–27",
    val selectedHorizon: ForecastHorizon = ForecastHorizon.NEXT_2026_27,
    val selectedSplitMode: BacktestSplitMode = BacktestSplitMode.TRAIN_5Y_TEST_1Y,
    val domainTrends: List<IntervalDomainTrend> = emptyList(),
    val backtest: BacktestValidationResult? = null,
    val projectedScore: ProjectedScoreEstimate? = null,
    val difficultyEvolutionNote: String = "",
    val aiForecastBrief: String = "",
    val aiForecastProvider: String = "",
    val savedSnapshotsCount: Int = 0
)

data class RepairLogEntry(
    val id: String,
    val module: String,
    val issueSummary: String,
    val repairAction: String,
    val severity: String, // "AUTO_REPAIRED", "BACKUP_OK", "FALLBACK_USED"
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class SystemHealthState(
    val healthy: Boolean = true,
    val statusHeadline: String = "All Data & Modules Healthy",
    val lastBackupTimestampMillis: Long = 0L,
    val protectedRecordsCount: Int = 0,
    val autoRepairsCount: Int = 0,
    val recentEvents: List<RepairLogEntry> = emptyList(),
    val checking: Boolean = false
)

data class UserProfile(
    val id: String = "personal_profile",
    val fullName: String = "Personal HR Aspirant",
    val discipline: String = "Human Resource",
    val experienceYears: String = "Up to 1+ Year (Full-Time, Excl. Intern/Apprentice)",
    val qualification: String = "MBA (HR) / Post-Graduation",
    val categoryNotes: String = "Internship & Apprenticeship completed — full-time roles only",
    val activeExamFocus: String = ExamFocus.CWC_MT_GENERAL.code,
    val targetPsus: String = "BHEL, CWC, CONCOR, NTPC, ONGC, IOCL, CIL, GAIL, FCI, AAI, PowerGrid",
    val dailyGoalMinutes: Long = 90L,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val lastActiveDate: String = "",
    val recentActiveDates: List<String> = emptyList(),
    val briefingEnabled: Boolean = true,
    val briefingHour: Long = 8L,
    val briefingMinute: Long = 0L,
    val jobAlertsEnabled: Boolean = true,
    // Exam Lock state
    val lockedExamId: String = "exam_cwc_mt_gen",
    val lockedExamTitle: String = "CWC Management Trainee (General) — PG Level",
    val lockedExamCohortKey: String = "CWC_MT_GENERAL",
    val lockedExamPattern: String = "200 Qs | 235 Marks | 180m Sectional | -0.25 Neg (HR+Mkt+SCM+Aptitude)",
    val lockedExamNegativeMarking: Double = 0.25,
    val lockedExamTargetScore: String = "168 / 235",
    val lockedExamQuestionCount: Int = 200,
    val lockedExamDurationMinutes: Int = 180,
    // Gamification state
    val totalXp: Long = 0L,
    val level: Int = 1,
    val earnedBadges: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class SyllabusTopic(
    val id: String = "",
    val domain: String = "",
    val title: String = "",
    val examTag: String = "BOTH",
    val weightageTag: String = "HIGH",
    val status: String = TopicStatus.NOT_STARTED.code,
    val confidence: Long = 2L,
    val revisionCount: Long = 0L,
    val lastStudiedDate: String = "",
    val masteryXpAwarded: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class QuickCheckItem(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = ""
)

data class StudyFlashcard(
    val front: String = "",
    val back: String = "",
    val tag: String = "KEY CONCEPT"
)

data class VisualLesson(
    val id: String = "",
    val topicId: String = "",
    val topicTitle: String = "",
    val domain: String = "",
    val difficultyTier: Int = 1,
    val plainEnglishIntro: String = "",
    val everydayAnalogy: String = "",
    val summary: String = "",
    val detailedConceptText: String = "",
    val diagramTitle: String = "",
    val diagramType: String = "FLOW",
    val diagramNodes: List<String> = emptyList(),
    val tableHeaders: List<String> = emptyList(),
    val tableRows: List<String> = emptyList(),
    val workedStepByStepExample: String = "",
    val psuExampleTitle: String = "",
    val psuExampleBody: String = "",
    val formulasAndMnemonics: List<String> = emptyList(),
    val examTraps: List<String> = emptyList(),
    val quickChecks: List<QuickCheckItem> = emptyList(),
    val publicImageUrl: String = "",
    val bundledImageKey: String = "",
    val imageCaption: String = "",
    val flashcards: List<StudyFlashcard> = emptyList(),
    val aiProviderUsed: String = "CURATED",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class MockTestRecord(
    val id: String = "",
    val title: String = "",
    val examBlueprint: String = "AI_TOPIC_DRILL",
    val domain: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val skippedCount: Long = 0L,
    val negativePenalty: Double = 0.0,
    val netScore: Double = 0.0,
    val accuracyPercent: Double = 0.0,
    val durationSeconds: Long = 0L,
    val weakTopics: List<String> = emptyList(),
    val notes: String = "",
    val dateKey: String = "",
    val weekKey: String = DateUtil.currentWeekKey(),
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class AppliedExam(
    val id: String = "",
    val organization: String = "",
    val postTitle: String = "",
    val examDate: String = "",
    val applicationRef: String = "",
    val stage: String = ExamStage.APPLIED.code,
    val patternSummary: String = "",
    val targetScore: String = "",
    val negativeMarking: Double = 0.25,
    val totalQuestions: Int = 100,
    val durationMinutes: Int = 90,
    val cohortKey: String = "",
    val locked: Boolean = false,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class BriefingStudyItem(
    val id: String = "",
    val title: String = "",
    val domain: String = "",
    val kind: String = "NEW", // "NEW", "WEAK_AREA", or "REVISION"
    val timeSlot: String = "08:00 - 08:20",
    val durationMinutes: Int = 20,
    val reasonTag: String = "Priority",
    val completed: Boolean = false
)

data class JobOpeningAlert(
    val organization: String = "",
    val roleTitle: String = "",
    val experienceRequired: String = "",
    val portalHint: String = "",
    val syllabusOverlap: String = ""
)

data class DailyBriefing(
    val id: String = "",
    val dateKey: String = "",
    val lockedExamKey: String = "",
    val headline: String = "",
    val motivationTip: String = "",
    val studyItems: List<BriefingStudyItem> = emptyList(),
    val jobAlerts: List<JobOpeningAlert> = emptyList(),
    val trendReport: String = "",
    val interviewTips: String = "",
    val aiProviderUsed: String = "GEMINI",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class WeeklySprint(
    val weekKey: String,
    val weekLabel: String,
    val xpEarned: Long = 0L,
    val mocksCompleted: Int = 0,
    val lessonsCompleted: Int = 0,
    val avgAccuracy: Double = 0.0,
    val bestAccuracy: Double = 0.0,
    val activeDays: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val referenceTag: String,
    val subTopic: String
)

data class ActiveQuizSession(
    val title: String,
    val examBlueprint: String,
    val domain: String,
    val negativeMarking: Double,
    val durationSeconds: Int,
    val questions: List<QuizQuestion>,
    val aiProviderUsed: String = "GEMINI",
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val markedForReview: Set<Int> = emptySet(),
    val currentIndex: Int = 0,
    val remainingSeconds: Int = durationSeconds,
    val paused: Boolean = false,
    val submitted: Boolean = false,
    val earnedXpOnSubmit: Long = 0L,
    val xpBreakdownNote: String = ""
)

data class AiResult<T>(
    val data: T,
    val providerUsed: String // "GEMINI" or "NVIDIA_NIM"
)

data class ProviderHealthStatus(
    val providerName: String,
    val modelName: String,
    val state: String, // "IDLE", "CHECKING", "VERIFIED", "KEY_MISSING", "ERROR"
    val latencyMs: Long = 0L,
    val detail: String = "Not checked yet"
)

data class DualAiHealthReport(
    val gemini: ProviderHealthStatus = ProviderHealthStatus(
        providerName = "Gemini (Primary)",
        modelName = "gemini-3.8-flash • Firebase AI Logic",
        state = "IDLE",
        detail = "Tap Verify Both Providers to test live connectivity"
    ),
    val nvidia: ProviderHealthStatus = ProviderHealthStatus(
        providerName = "NVIDIA NIM (Auto Fallback)",
        modelName = "NVIDIA NIM (Auto-Select Active Model)",
        state = "IDLE",
        detail = "Uses NVIDIA_API_KEY from AI Studio Secrets"
    ),
    val fallbackDrillStatus: String = "",
    val checking: Boolean = false
)

data class ExamCutoffTier(
    val tierName: String,
    val minAccuracyPercent: Double,
    val scoreHint: String,
    val description: String
)

data class ExamPreset(
    val id: String,
    val cohortKey: String,
    val organization: String,
    val postTitle: String,
    val experienceBand: String,
    val patternSummary: String,
    val targetScore: String,
    val negativeMarking: Double,
    val totalQuestions: Int,
    val durationMinutes: Int,
    val coreDomains: List<String>,
    val cutoffTiers: List<ExamCutoffTier>
)

data class DomainAnalyticsSummary(
    val domain: String,
    val mockCount: Int,
    val avgAccuracy: Double,
    val avgNetScore: Double,
    val firstAccuracy: Double,
    val latestAccuracy: Double,
    val deltaAccuracy: Double,
    val totalNegativeLoss: Double,
    val coveredTopics: Int,
    val totalTopics: Int
)

data class HistoricalComparisonStats(
    val hasComparison: Boolean = false,
    val comparisonLabel: String = "Recent vs. Earlier Mocks",
    val recentAvgAccuracy: Double = 0.0,
    val earlierAvgAccuracy: Double = 0.0,
    val accuracyDelta: Double = 0.0,
    val recentAvgNetScore: Double = 0.0,
    val earlierAvgNetScore: Double = 0.0,
    val netScoreDelta: Double = 0.0,
    val recentAvgNegLoss: Double = 0.0,
    val earlierAvgNegLoss: Double = 0.0,
    val negLossDelta: Double = 0.0,
    val personalBestAccuracy: Double = 0.0,
    val rollingAvgAccuracy: Double = 0.0,
    val personalBestNetScore: Double = 0.0,
    val thisWeekXp: Long = 0L,
    val lastWeekXp: Long = 0L,
    val thisWeekMocks: Int = 0,
    val lastWeekMocks: Int = 0
)

data class AnalyticsDashboardState(
    val chronologicalMocks: List<MockTestRecord> = emptyList(),
    val domainSummaries: List<DomainAnalyticsSummary> = emptyList(),
    val strengths: List<DomainAnalyticsSummary> = emptyList(),
    val developing: List<DomainAnalyticsSummary> = emptyList(),
    val weaknesses: List<DomainAnalyticsSummary> = emptyList(),
    val historical: HistoricalComparisonStats = HistoricalComparisonStats(),
    val totalMocks: Int = 0,
    val overallAvgAccuracy: Double = 0.0,
    val totalNegativeLoss: Double = 0.0
)

object DateUtil {
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = synchronized(formatter) { formatter.format(Date()) }

    fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return synchronized(formatter) { formatter.format(cal.time) }
    }

    fun currentWeekKey(): String {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun previousWeekKey(): String {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.add(Calendar.WEEK_OF_YEAR, -1)
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    fun weekLabelFor(weekKey: String): String {
        val current = currentWeekKey()
        val prev = previousWeekKey()
        return when (weekKey) {
            current -> "This Week ($weekKey)"
            prev -> "Last Week ($weekKey)"
            else -> "Week $weekKey"
        }
    }

    fun last7DateKeys(): List<String> {
        val result = mutableListOf<String>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        repeat(7) {
            result.add(synchronized(formatter) { formatter.format(cal.time) })
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    fun daysUntil(dateKey: String): Int? {
        if (dateKey.isBlank()) return null
        return try {
            val target = synchronized(formatter) { formatter.parse(dateKey) } ?: return null
            val todayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val diffMillis = target.time - todayStart
            (diffMillis / (1000L * 60L * 60L * 24L)).toInt()
        } catch (_: Exception) {
            null
        }
    }

    fun defaultUpcomingDate(daysFromNow: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysFromNow)
        return synchronized(formatter) { formatter.format(cal.time) }
    }

    fun sha256Normalized(raw: String): String {
        val normalized = raw
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun slugify(raw: String): String {
        return raw.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(40)
            .ifBlank { "custom_exam" }
    }
}
