package com.example.data

import android.content.Context
import com.example.data.local.AppliedExamEntity
import com.example.data.local.ContentHistoryEntity
import com.example.data.local.CustomJobAlertEntity
import com.example.data.local.DailyBriefingEntity
import com.example.data.local.DifficultFlashcardEntity
import com.example.data.local.ForecastSnapshotEntity
import com.example.data.local.JobAlertReminderEntity
import com.example.data.local.MockTestEntity
import com.example.data.local.PsuPulseDao
import com.example.data.local.PsuPulseDatabase
import com.example.data.local.RepairLogEntity
import com.example.data.local.SyllabusTopicEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.VisualLessonEntity
import com.example.data.local.WeeklySprintEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class StudyLocalRepository(
    private val dao: PsuPulseDao,
    private val appContext: Context? = null
) {

    constructor(context: Context) : this(
        dao = PsuPulseDatabase.getInstance(context).dao(),
        appContext = context.applicationContext
    )

    // --- Reactive Streams ---

    fun observeProfile(): Flow<UserProfile?> =
        dao.observeProfile().map { it?.toDomain() }

    fun observeSyllabusTopics(): Flow<List<SyllabusTopic>> =
        dao.observeSyllabusTopics().map { list ->
            list.map { it.toDomain() }
                .sortedWith(
                    compareBy(
                        { CurriculumCatalog.allDomains.indexOf(it.domain).let { idx -> if (idx < 0) 99 else idx } },
                        { it.title }
                    )
                )
        }

    fun observeVisualLessons(): Flow<Map<String, VisualLesson>> =
        dao.observeVisualLessons().map { list ->
            list.map { it.toDomain() }.associateBy { it.topicId }
        }

    fun observeMockTests(): Flow<List<MockTestRecord>> =
        dao.observeMockTests().map { list -> list.map { it.toDomain() } }

    fun observeAppliedExams(): Flow<List<AppliedExam>> =
        dao.observeAppliedExams().map { list -> list.map { it.toDomain() } }

    fun observeTodayBriefing(dateKey: String): Flow<DailyBriefing?> =
        dao.observeBriefing(dateKey).map { it?.toDomain() }

    fun observeWeeklySprints(): Flow<List<WeeklySprint>> =
        dao.observeWeeklySprints().map { list -> list.map { it.toDomain() } }

    fun observeTrackedQuizQuestionCount(): Flow<Int> = dao.observeTrackedQuizQuestionCount()

    fun observeForecastSnapshotsCount(): Flow<Int> = dao.observeForecastSnapshotsCount()

    fun observeRecentRepairLogs(): Flow<List<RepairLogEntry>> =
        dao.observeRecentRepairLogs().map { list -> list.map { it.toDomain() } }

    fun observeDifficultFlashcards(): Flow<List<CoreHrFlashcardItem>> =
        dao.observeDifficultFlashcards().map { list -> list.map { it.toDomain() } }

    fun observeJobAlertReminders(): Flow<Map<String, JobAlertReminder>> =
        dao.observeJobAlertReminders().map { list ->
            list.map { it.toDomain() }.associateBy { it.alertId }
        }

    fun observeActiveQuizDraft(): Flow<ActiveQuizSession?> =
        dao.observeActiveQuizDraft().map { entity -> entity?.let { CbtQuizDraftCoordinator.fromDraftEntity(it) } }

    fun observeCustomJobAlerts(): Flow<List<CustomJobAlert>> =
        dao.observeCustomJobAlerts().map { list -> list.map { it.toDomain() } }

    data class WidgetSnapshot(
        val profile: UserProfile?,
        val todayBriefing: DailyBriefing?,
        val mocks: List<MockTestRecord>
    )

    suspend fun getWidgetSnapshot(dateKey: String): WidgetSnapshot = WidgetSnapshot(
        profile = dao.getProfileOnce()?.toDomain(),
        todayBriefing = dao.getBriefingOnce(dateKey)?.toDomain(),
        mocks = dao.getMockTestsOnce().map { it.toDomain() }
    )

    // --- First-Launch Seeding & Non-Destructive Self-Healing Initialization ---

    suspend fun ensureInitialized() {
        val now = System.currentTimeMillis()

        // 1. Run non-destructive integrity check first (recovers missing tables from verified snapshot if needed)
        appContext?.let { ctx ->
            SelfHealingVault.runIsolated("StartupIntegrityGuard") {
                SelfHealingVault.runIntegrityCheckAndRepair(ctx, dao, recordEvent = false)
            }
        }

        // 2. Seed personal profile only if missing (never overwrites user edits)
        if (dao.getProfileOnce() == null) {
            val defaultProfile = UserProfile(
                fullName = "Kishan Yogesh",
                discipline = "Human Resource",
                experienceYears = "Up to 1+ Year (Full-Time, Excl. Intern/Apprentice)",
                qualification = "MBA (HR) / Post-Graduation",
                categoryNotes = "Internship & Apprenticeship done — regular 0–1+ yr PSU/Govt HR roles only",
                activeExamFocus = ExamFocus.CWC_MT_GENERAL.code,
                targetPsus = "BHEL, CWC, CONCOR, NTPC, ONGC, IOCL, CIL, GAIL, FCI, AAI, PowerGrid",
                dailyGoalMinutes = 90L,
                lockedExamId = "exam_cwc_mt_gen",
                lockedExamTitle = "CWC Management Trainee (General) — PG Level",
                lockedExamCohortKey = "CWC_MT_GENERAL",
                lockedExamPattern = "200 Qs | 235 Marks | 180m Sectional | -0.25 Neg (65 HR+Mkt+SCM)",
                lockedExamNegativeMarking = 0.25,
                lockedExamTargetScore = "168 / 235",
                lockedExamQuestionCount = 200,
                lockedExamDurationMinutes = 180,
                totalXp = 0L,
                level = 1,
                earnedBadges = listOf("EXAM_LOCKED"),
                createdAtMillis = now,
                updatedAtMillis = now
            )
            dao.upsertProfile(defaultProfile.toEntity())
        }

        // 3. Non-destructively sync seed topics (refresh Common/Uncommon prefixes + add new uncommon chapters)
        //    while preserving 100% of existing user status, confidence, revisions, and XP!
        val existingTopics = dao.getSyllabusTopicsOnce()
        if (existingTopics.isEmpty()) {
            val entities = CurriculumCatalog.seedTopics.mapIndexed { idx, def ->
                SyllabusTopicEntity(
                    id = def.id,
                    domain = def.domain,
                    title = def.title,
                    examTag = def.examTag,
                    weightageTag = def.weightageTag,
                    status = TopicStatus.NOT_STARTED.code,
                    confidence = 2L,
                    revisionCount = 0L,
                    lastStudiedDate = "",
                    masteryXpAwarded = false,
                    createdAtMillis = now + idx,
                    updatedAtMillis = now
                )
            }
            dao.upsertTopics(entities)
        } else {
            val seedById = CurriculumCatalog.seedTopics.associateBy { it.id }
            val updatedExisting = existingTopics.mapNotNull { existing ->
                val seed = seedById[existing.id] ?: return@mapNotNull null
                if (existing.title != seed.title || existing.examTag != seed.examTag || existing.domain != seed.domain) {
                    existing.copy(
                        domain = seed.domain,
                        title = seed.title,
                        examTag = seed.examTag,
                        weightageTag = seed.weightageTag,
                        updatedAtMillis = now
                    )
                } else null
            }
            if (updatedExisting.isNotEmpty()) {
                dao.upsertTopics(updatedExisting)
            }

            val existingIds = existingTopics.map { it.id }.toSet()
            val missingSeedTopics = CurriculumCatalog.seedTopics
                .filter { it.id !in existingIds }
                .mapIndexed { idx, def ->
                    SyllabusTopic(
                        id = def.id,
                        domain = def.domain,
                        title = def.title,
                        examTag = def.examTag,
                        weightageTag = def.weightageTag,
                        status = TopicStatus.NOT_STARTED.code,
                        confidence = 2L,
                        createdAtMillis = now + idx,
                        updatedAtMillis = now
                    )
                }
            if (missingSeedTopics.isNotEmpty()) {
                addDeduplicatedTopics(missingSeedTopics)
            }
        }

        // 4. Seed Applied Exams (preserve existing user lock; non-destructively add BHEL 2026-27 if absent)
        val existingExams = dao.getAppliedExamsOnce()
        if (existingExams.isEmpty()) {
            val cwc = AppliedExam(
                id = "exam_cwc_mt_gen",
                organization = "CWC (Central Warehousing Corp.)",
                postTitle = "Management Trainee (General) — PG Level",
                examDate = DateUtil.defaultUpcomingDate(35),
                applicationRef = "",
                stage = ExamStage.APPLIED.code,
                patternSummary = "200 Qs | 235 Marks | 180m Sectional | -0.25 Neg (65 HR+Mkt+SCM)",
                targetScore = "168 / 235",
                negativeMarking = 0.25,
                totalQuestions = 200,
                durationMinutes = 180,
                cohortKey = "CWC_MT_GENERAL",
                locked = true,
                notes = "Locked target: Master CWC crossover Marketing + Warehousing/SCM + DI/Computer Aptitude + Core HR.",
                createdAtMillis = now,
                updatedAtMillis = now
            )
            val bhel = buildDefaultBhelAppliedExam(now + 1)
            val concor = AppliedExam(
                id = "exam_concor_hr",
                organization = "CONCOR (Container Corp. of India)",
                postTitle = "Management Trainee (HR / P&A)",
                examDate = DateUtil.todayKey(),
                applicationRef = "",
                stage = ExamStage.APPEARED.code,
                patternSummary = "100 Qs | 100 Marks | 90m Unified | -0.25 Neg (50 HR + 50 Aptitude)",
                targetScore = "78 / 100",
                negativeMarking = 0.25,
                totalQuestions = 100,
                durationMinutes = 90,
                cohortKey = "CONCOR_HR_TRAINEE",
                locked = false,
                notes = "Recent benchmark exam — leverage core HR & Labour Codes mastery for BHEL, CWC & GD/PI.",
                createdAtMillis = now + 2,
                updatedAtMillis = now
            )
            dao.upsertAppliedExams(listOf(cwc.toEntity(), bhel.toEntity(), concor.toEntity()))
        } else if (existingExams.none { it.id == "exam_bhel_et_hr_2026" || it.cohortKey == "BHEL_ET_HR_2026" }) {
            // Non-destructive upgrade: add Bharat Heavy Electricals Limited (BHEL) 2026-27 without disturbing current lock
            dao.upsertAppliedExam(buildDefaultBhelAppliedExam(now).toEntity())
        } else {
            // Non-destructively upgrade BHEL label to full official name while keeping lock & dates intact
            existingExams.firstOrNull {
                (it.id == "exam_bhel_et_hr_2026" || it.cohortKey == "BHEL_ET_HR_2026") &&
                    !it.organization.startsWith("Bharat Heavy Electricals Limited")
            }?.let { oldBhel ->
                dao.upsertAppliedExam(
                    oldBhel.copy(
                        organization = "Bharat Heavy Electricals Limited (BHEL)",
                        updatedAtMillis = now
                    )
                )
            }
        }

        val currentWeek = DateUtil.currentWeekKey()
        if (dao.getWeeklySprintOnce(currentWeek) == null) {
            dao.upsertWeeklySprint(
                WeeklySprintEntity(
                    weekKey = currentWeek,
                    weekLabel = DateUtil.weekLabelFor(currentWeek),
                    xpEarned = 0L,
                    mocksCompleted = 0,
                    lessonsCompleted = 0,
                    avgAccuracy = 0.0,
                    bestAccuracy = 0.0,
                    activeDays = 0,
                    updatedAtMillis = now
                )
            )
        }

        triggerSafeSnapshotBackup()
    }

    private fun buildDefaultBhelAppliedExam(now: Long): AppliedExam = AppliedExam(
        id = "exam_bhel_et_hr_2026",
        organization = "Bharat Heavy Electricals Limited (BHEL)",
        postTitle = "Executive Trainee (HR) — 2026–27",
        examDate = DateUtil.defaultUpcomingDate(60),
        applicationRef = "",
        stage = ExamStage.APPLIED.code,
        patternSummary = "240 Qs | 240 Marks | 150m | -0.25 Neg (120 HR + 50 Reas/Num + 50 Eng + 20 GK) | 75% CBT + 25% PI",
        targetScore = "178 / 240",
        negativeMarking = 0.25,
        totalQuestions = 240,
        durationMinutes = 150,
        cohortKey = "BHEL_ET_HR_2026",
        locked = false,
        notes = "Maharatna PSU 2026–27 HR cycle: Full-time PG/MBA HR (0–1+ yr eligible, no intern/apprentice). 1:7 PI shortlist.",
        createdAtMillis = now,
        updatedAtMillis = now
    )

    // --- Self-Healing Integrity & Backup Wrappers ---

    private suspend fun triggerSafeSnapshotBackup() {
        val ctx = appContext ?: return
        SelfHealingVault.runIsolated("AtomicBackup") {
            SelfHealingVault.writeAtomicSnapshot(ctx, dao)
        }
    }

    fun getLastBackupTimestamp(): Long {
        val ctx = appContext ?: return 0L
        return SelfHealingVault.getLastBackupTimestamp(ctx)
    }

    suspend fun runManualIntegrityRepair(): Pair<Int, String> {
        val ctx = appContext ?: return 0 to "Local backup context unavailable"
        return SelfHealingVault.runIntegrityCheckAndRepair(ctx, dao, recordEvent = true)
    }

    suspend fun logRepairEvent(module: String, issue: String, action: String, severity: String) {
        SelfHealingVault.logRepair(dao, module, issue, action, severity)
    }

    suspend fun saveForecastSnapshot(result: BacktestValidationResult, summaryJson: String) {
        val entity = ForecastSnapshotEntity(
            id = "fc_${result.examCohortKey}_${result.splitMode.code}_${UUID.randomUUID().toString().take(6)}",
            cohortKey = result.examCohortKey,
            splitMode = result.splitMode.code,
            maePercent = result.maePercent,
            top5HitRatePct = result.top5HitRatePct,
            directionAccPct = result.directionAccuracyPct,
            predictedSummaryJson = summaryJson.take(4_000),
            createdAtMillis = System.currentTimeMillis()
        )
        dao.insertForecastSnapshot(entity)
    }

    // --- Profile, Gamification & Streak Mutations ---

    suspend fun getProfileOnce(): UserProfile? = dao.getProfileOnce()?.toDomain()

    suspend fun updateProfileDetails(
        fullName: String,
        discipline: String,
        experienceYears: String,
        qualification: String,
        categoryNotes: String,
        activeExamFocus: String,
        targetPsus: String,
        dailyGoalMinutes: Long,
        briefingEnabled: Boolean,
        briefingHour: Long,
        briefingMinute: Long,
        jobAlertsEnabled: Boolean
    ) {
        val current = dao.getProfileOnce()?.toDomain() ?: UserProfile()
        val updated = current.copy(
            fullName = fullName.trim().ifBlank { "Personal HR Aspirant" }.take(100),
            discipline = discipline.trim().ifBlank { "Human Resource" }.take(80),
            experienceYears = experienceYears.trim().ifBlank { "Up to 1+ Year (Full-Time)" }.take(80),
            qualification = qualification.trim().ifBlank { "MBA (HR) / PG" }.take(100),
            categoryNotes = categoryNotes.trim().take(160),
            activeExamFocus = ExamFocus.fromCode(activeExamFocus).code,
            targetPsus = targetPsus.trim().take(260),
            dailyGoalMinutes = dailyGoalMinutes.coerceIn(15L, 480L),
            briefingEnabled = briefingEnabled,
            briefingHour = briefingHour.coerceIn(0L, 23L),
            briefingMinute = briefingMinute.coerceIn(0L, 59L),
            jobAlertsEnabled = jobAlertsEnabled,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertProfile(updated.toEntity())
        triggerSafeSnapshotBackup()
    }

    suspend fun recordDailyStreakActivity(): Long {
        val current = dao.getProfileOnce()?.toDomain() ?: return 0L
        val today = DateUtil.todayKey()
        if (current.lastActiveDate == today) return 0L

        val yesterday = DateUtil.yesterdayKey()
        val nextStreak = if (current.lastActiveDate == yesterday) current.currentStreak + 1L else 1L
        val nextLongest = maxOf(current.longestStreak, nextStreak)
        val updatedDates = (current.recentActiveDates + today).distinct().takeLast(14)
        val streakBonusXp = (nextStreak * 10L).coerceAtMost(100L)

        val newTotalXp = current.totalXp + streakBonusXp
        val nextLevel = GamificationEngine.computeLevel(newTotalXp).level

        dao.upsertProfile(
            current.copy(
                currentStreak = nextStreak,
                longestStreak = nextLongest,
                lastActiveDate = today,
                recentActiveDates = updatedDates,
                totalXp = newTotalXp,
                level = nextLevel,
                updatedAtMillis = System.currentTimeMillis()
            ).toEntity()
        )
        updateCurrentWeeklySprint(deltaXp = streakBonusXp, incrementActiveDay = true)
        return streakBonusXp
    }

    /**
     * Explicit manual daily check-in from the Today tab Daily Streak dashboard card.
     * Returns Triple(checkedInNow, streakBonusXp, newlyUnlockedBadges).
     */
    suspend fun checkInDailyStreakManual(): Triple<Boolean, Long, List<BadgeDef>> {
        val current = dao.getProfileOnce()?.toDomain() ?: return Triple(false, 0L, emptyList())
        val today = DateUtil.todayKey()
        if (current.lastActiveDate == today) {
            return Triple(false, 0L, emptyList())
        }
        val streakBonusXp = recordDailyStreakActivity()
        val newlyEarned = awardXpAndEvaluateBadges(deltaXp = 0L)
        return Triple(true, streakBonusXp, newlyEarned)
    }

    // --- Personalized Difficult Flashcards Review Deck ---

    suspend fun toggleDifficultFlashcard(card: CoreHrFlashcardItem): Boolean {
        val exists = dao.isDifficultFlashcard(card.cardId)
        return if (exists) {
            dao.deleteDifficultFlashcard(card.cardId)
            false
        } else {
            dao.upsertDifficultFlashcard(
                card.copy(savedAtMillis = System.currentTimeMillis()).toEntity()
            )
            true
        }
    }

    /**
     * Marks a Core HR flashcard as mastered: removes it from the Difficult Review Deck
     * (if saved there), logs daily streak activity automatically, and awards +15 XP.
     * Returns Pair(removedFromDifficultDeck, newlyUnlockedBadges).
     */
    suspend fun graduateDifficultFlashcard(
        card: CoreHrFlashcardItem,
        awardXp: Boolean = true
    ): Pair<Boolean, List<BadgeDef>> {
        val wasInDifficult = dao.isDifficultFlashcard(card.cardId)
        if (wasInDifficult) {
            dao.deleteDifficultFlashcard(card.cardId)
        }
        recordDailyStreakActivity()
        val newBadges = if (awardXp) {
            awardXpAndEvaluateBadges(deltaXp = GamificationEngine.XP_FLASHCARD_MASTERED)
        } else {
            awardXpAndEvaluateBadges(deltaXp = 0L)
        }
        return wasInDifficult to newBadges
    }

    // --- PSU HR Job Alert Reminders ---

    suspend fun saveJobAlertReminder(reminder: JobAlertReminder) {
        dao.upsertJobAlertReminder(reminder.toEntity())
        triggerSafeSnapshotBackup()
    }

    suspend fun removeJobAlertReminder(alertId: String) {
        dao.deleteJobAlertReminder(alertId)
        triggerSafeSnapshotBackup()
    }

    // --- Process-Death-Safe Active CBT Quiz Draft ---

    suspend fun getActiveQuizDraftOnce(): ActiveQuizSession? =
        dao.getActiveQuizDraftOnce()?.let { CbtQuizDraftCoordinator.fromDraftEntity(it) }

    suspend fun saveActiveQuizDraft(session: ActiveQuizSession) {
        dao.upsertActiveQuizDraft(CbtQuizDraftCoordinator.toDraftEntity(session))
    }

    suspend fun clearActiveQuizDraft() {
        dao.clearActiveQuizDraft()
    }

    // --- Owner-Managed Custom PSU HR Job Alerts ---

    suspend fun getCustomJobAlertsOnce(): List<CustomJobAlert> =
        dao.getCustomJobAlertsOnce().map { it.toDomain() }

    suspend fun saveCustomJobAlert(alert: CustomJobAlert) {
        dao.upsertCustomJobAlert(alert.toEntity())
        triggerSafeSnapshotBackup()
    }

    suspend fun deleteCustomJobAlert(alertId: String) {
        dao.deleteCustomJobAlertById(alertId)
        triggerSafeSnapshotBackup()
    }

    // --- Cloud Sync Snapshot Getters & Non-Destructive Merge Upserts ---

    suspend fun getSyllabusTopicsOnce(): List<SyllabusTopic> =
        dao.getSyllabusTopicsOnce().map { it.toDomain() }

    suspend fun getMockTestsOnce(): List<MockTestRecord> =
        dao.getMockTestsOnce().map { it.toDomain() }

    suspend fun getAppliedExamsOnce(): List<AppliedExam> =
        dao.getAppliedExamsOnce().map { it.toDomain() }

    suspend fun getWeeklySprintsOnce(): List<WeeklySprint> =
        dao.getWeeklySprintsOnce().map { it.toDomain() }

    suspend fun getDifficultFlashcardsOnce(): List<CoreHrFlashcardItem> =
        dao.getDifficultFlashcardsOnce().map { it.toDomain() }

    suspend fun getJobAlertRemindersOnce(): List<JobAlertReminder> =
        dao.getJobAlertRemindersOnce().map { it.toDomain() }

    suspend fun upsertProfileFromCloud(profile: UserProfile) {
        dao.upsertProfile(profile.toEntity())
    }

    suspend fun upsertTopicFromCloud(topic: SyllabusTopic) {
        dao.upsertTopic(topic.toEntity())
    }

    suspend fun upsertMockFromCloud(mock: MockTestRecord) {
        dao.upsertMockTest(mock.toEntity())
    }

    suspend fun upsertAppliedExamFromCloud(exam: AppliedExam) {
        dao.upsertAppliedExam(exam.toEntity())
    }

    suspend fun upsertWeeklySprintFromCloud(sprint: WeeklySprint) {
        dao.upsertWeeklySprint(sprint.toEntity())
    }

    suspend fun upsertDifficultFlashcardFromCloud(card: CoreHrFlashcardItem) {
        dao.upsertDifficultFlashcard(card.toEntity())
    }

    suspend fun upsertJobAlertReminderFromCloud(reminder: JobAlertReminder) {
        dao.upsertJobAlertReminder(reminder.toEntity())
    }

    suspend fun upsertCustomJobAlertFromCloud(alert: CustomJobAlert) {
        dao.upsertCustomJobAlert(alert.toEntity())
    }

    suspend fun refreshAtomicVaultSnapshot() {
        triggerSafeSnapshotBackup()
    }

    suspend fun awardXpAndEvaluateBadges(
        deltaXp: Long,
        incrementLessons: Boolean = false,
        mockAccuracy: Double? = null,
        examLockedAction: Boolean = false
    ): List<BadgeDef> {
        val current = dao.getProfileOnce()?.toDomain() ?: return emptyList()
        val topics = dao.getSyllabusTopicsOnce().map { it.toDomain() }
        val mocks = dao.getMockTestsOnce().map { it.toDomain() }
        val todayBriefing = dao.getBriefingOnce(DateUtil.todayKey())?.toDomain()

        val interimProfile = current.copy(totalXp = (current.totalXp + deltaXp).coerceAtLeast(0L))
        val evaluated = GamificationEngine.evaluateBadges(
            profile = interimProfile,
            topics = topics,
            mocks = mocks,
            todayBriefing = todayBriefing,
            examLockedAction = examLockedAction
        )
        val previouslyEarned = current.earnedBadges.toSet()
        val newlyEarned = evaluated.filter { it.earned && it.def.code !in previouslyEarned }.map { it.def }
        val badgeBonusXp = newlyEarned.sumOf { it.xpReward }

        val finalXp = (current.totalXp + deltaXp + badgeBonusXp).coerceAtLeast(0L)
        val finalLevel = GamificationEngine.computeLevel(finalXp).level
        val allEarnedCodes = evaluated.filter { it.earned }.map { it.def.code }.distinct()

        dao.upsertProfile(
            current.copy(
                totalXp = finalXp,
                level = finalLevel,
                earnedBadges = allEarnedCodes,
                updatedAtMillis = System.currentTimeMillis()
            ).toEntity()
        )

        updateCurrentWeeklySprint(
            deltaXp = deltaXp + badgeBonusXp,
            incrementLessons = incrementLessons,
            mockAccuracy = mockAccuracy
        )
        triggerSafeSnapshotBackup()
        return newlyEarned
    }

    private suspend fun updateCurrentWeeklySprint(
        deltaXp: Long = 0L,
        incrementLessons: Boolean = false,
        mockAccuracy: Double? = null,
        incrementActiveDay: Boolean = false
    ) {
        val weekKey = DateUtil.currentWeekKey()
        val now = System.currentTimeMillis()
        val existing = dao.getWeeklySprintOnce(weekKey)?.toDomain() ?: WeeklySprint(
            weekKey = weekKey,
            weekLabel = DateUtil.weekLabelFor(weekKey)
        )
        val weekMocks = dao.getMockTestsOnce().filter { it.weekKey == weekKey }
        val exactMocksCount = if (weekMocks.isNotEmpty()) {
            weekMocks.size
        } else if (mockAccuracy != null) {
            existing.mocksCompleted + 1
        } else {
            0
        }
        val exactAvgAcc = when {
            weekMocks.isNotEmpty() -> weekMocks.map { it.accuracyPercent }.average()
            mockAccuracy != null -> mockAccuracy
            else -> 0.0
        }
        val exactBestAcc = when {
            weekMocks.isNotEmpty() -> weekMocks.maxOf { it.accuracyPercent }
            mockAccuracy != null -> maxOf(existing.bestAccuracy, mockAccuracy)
            else -> 0.0
        }

        dao.upsertWeeklySprint(
            existing.copy(
                xpEarned = (existing.xpEarned + deltaXp).coerceAtLeast(0L),
                mocksCompleted = exactMocksCount,
                lessonsCompleted = existing.lessonsCompleted + if (incrementLessons) 1 else 0,
                avgAccuracy = exactAvgAcc,
                bestAccuracy = exactBestAcc,
                activeDays = (existing.activeDays + if (incrementActiveDay) 1 else 0).coerceAtMost(7),
                updatedAtMillis = now
            ).toEntity()
        )
    }

    suspend fun recalculateWeeklySprintForWeek(weekKey: String = DateUtil.currentWeekKey()): WeeklySprint {
        val now = System.currentTimeMillis()
        val existing = dao.getWeeklySprintOnce(weekKey)?.toDomain() ?: WeeklySprint(
            weekKey = weekKey,
            weekLabel = DateUtil.weekLabelFor(weekKey)
        )
        val weekMocks = dao.getMockTestsOnce().filter { it.weekKey == weekKey }
        val updated = existing.copy(
            mocksCompleted = weekMocks.size,
            avgAccuracy = if (weekMocks.isEmpty()) 0.0 else weekMocks.map { it.accuracyPercent }.average(),
            bestAccuracy = weekMocks.maxOfOrNull { it.accuracyPercent } ?: 0.0,
            updatedAtMillis = now
        )
        dao.upsertWeeklySprint(updated.toEntity())
        return updated
    }

    // --- Exam Lock Operations ---

    suspend fun lockExam(exam: AppliedExam): AppliedExam {
        val now = System.currentTimeMillis()
        val id = exam.id.ifBlank { "exam_${DateUtil.slugify(exam.organization)}_${UUID.randomUUID().toString().take(6)}" }
        val cohortKey = exam.cohortKey.ifBlank {
            DateUtil.slugify("${exam.organization}_${exam.postTitle}").uppercase()
        }
        val lockedExam = exam.copy(
            id = id,
            cohortKey = cohortKey,
            locked = true,
            updatedAtMillis = now
        )
        dao.clearAllExamLocks()
        dao.upsertAppliedExam(lockedExam.toEntity())

        val currentProfile = dao.getProfileOnce()?.toDomain() ?: UserProfile()
        val focusCode = when {
            cohortKey.contains("BHEL") -> ExamFocus.BHEL_ET_HR.code
            cohortKey.contains("CONCOR") -> ExamFocus.CONCOR_HR_TRAINEE.code
            cohortKey.contains("CWC") -> ExamFocus.CWC_MT_GENERAL.code
            else -> ExamFocus.PSU_HR_OFFICER.code
        }
        dao.upsertProfile(
            currentProfile.copy(
                activeExamFocus = focusCode,
                lockedExamId = lockedExam.id,
                lockedExamTitle = "${lockedExam.organization} — ${lockedExam.postTitle}",
                lockedExamCohortKey = cohortKey,
                lockedExamPattern = lockedExam.patternSummary.ifBlank {
                    "${lockedExam.totalQuestions} Qs | ${lockedExam.durationMinutes}m | -${lockedExam.negativeMarking} Neg"
                },
                lockedExamNegativeMarking = lockedExam.negativeMarking,
                lockedExamTargetScore = lockedExam.targetScore.ifBlank { "78%" },
                lockedExamQuestionCount = lockedExam.totalQuestions.coerceIn(10, 250),
                lockedExamDurationMinutes = lockedExam.durationMinutes.coerceIn(10, 240),
                updatedAtMillis = now
            ).toEntity()
        )
        triggerSafeSnapshotBackup()
        return lockedExam
    }

    // --- Syllabus & Visual Lessons ---

    suspend fun updateTopicStatus(
        topic: SyllabusTopic,
        newStatus: TopicStatus,
        confidence: Long,
        incrementRevision: Boolean
    ): Pair<Boolean, SyllabusTopic> {
        val shouldAwardMasteryXp = newStatus == TopicStatus.COVERED && !topic.masteryXpAwarded
        val nextRev = if (incrementRevision) (topic.revisionCount + 1L).coerceAtMost(500L) else topic.revisionCount
        val updatedTopic = topic.copy(
            status = newStatus.code,
            confidence = confidence.coerceIn(1L, 5L),
            revisionCount = nextRev,
            lastStudiedDate = DateUtil.todayKey(),
            masteryXpAwarded = topic.masteryXpAwarded || shouldAwardMasteryXp,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertTopic(updatedTopic.toEntity())
        triggerSafeSnapshotBackup()
        return shouldAwardMasteryXp to updatedTopic
    }

    suspend fun addDeduplicatedTopics(newTopics: List<SyllabusTopic>): List<SyllabusTopic> {
        val existing = dao.getSyllabusTopicsOnce()
        val existingNorm = existing.map { DateUtil.sha256Normalized(it.title) }.toMutableSet()
        val insertedDomains = mutableListOf<SyllabusTopic>()
        val now = System.currentTimeMillis()

        newTopics.forEachIndexed { idx, t ->
            val norm = DateUtil.sha256Normalized(t.title)
            if (t.title.isNotBlank() && norm !in existingNorm) {
                existingNorm.add(norm)
                val safeId = t.id.ifBlank { "topic_${DateUtil.slugify(t.title).take(28)}_${UUID.randomUUID().toString().take(5)}" }
                insertedDomains.add(
                    t.copy(
                        id = safeId,
                        createdAtMillis = now + idx,
                        updatedAtMillis = now
                    )
                )
            }
        }
        if (insertedDomains.isNotEmpty()) {
            dao.upsertTopics(insertedDomains.map { it.toEntity() })
        }
        return insertedDomains
    }

    suspend fun saveVisualLesson(lesson: VisualLesson) {
        val now = System.currentTimeMillis()
        dao.upsertVisualLesson(
            lesson.copy(updatedAtMillis = now).toEntity()
        )
    }

    // --- Mock Tests ---

    suspend fun saveMockTest(record: MockTestRecord): MockTestRecord {
        val now = System.currentTimeMillis()
        val saved = record.copy(
            id = record.id.ifBlank { "mock_${UUID.randomUUID().toString().take(10)}" },
            dateKey = record.dateKey.ifBlank { DateUtil.todayKey() },
            weekKey = record.weekKey.ifBlank { DateUtil.currentWeekKey() },
            createdAtMillis = if (record.createdAtMillis > 0) record.createdAtMillis else now,
            updatedAtMillis = now
        )
        dao.upsertMockTest(saved.toEntity())
        recalculateWeeklySprintForWeek(saved.weekKey)
        triggerSafeSnapshotBackup()
        return saved
    }

    suspend fun deleteMockTest(id: String) {
        val existingWeekKey = dao.getMockTestsOnce().firstOrNull { it.id == id }?.weekKey
            ?: DateUtil.currentWeekKey()
        dao.deleteMockTestById(id)
        recalculateWeeklySprintForWeek(existingWeekKey)
        triggerSafeSnapshotBackup()
    }

    // --- Applied Exams ---

    suspend fun saveAppliedExam(exam: AppliedExam): AppliedExam {
        val now = System.currentTimeMillis()
        val id = exam.id.ifBlank { "exam_${DateUtil.slugify(exam.organization)}_${UUID.randomUUID().toString().take(6)}" }
        val cohort = exam.cohortKey.ifBlank { DateUtil.slugify("${exam.organization}_${exam.postTitle}").uppercase() }
        val saved = exam.copy(
            id = id,
            cohortKey = cohort,
            updatedAtMillis = now
        )
        dao.upsertAppliedExam(saved.toEntity())
        triggerSafeSnapshotBackup()
        return saved
    }

    suspend fun deleteAppliedExam(id: String) {
        dao.deleteAppliedExamById(id)
        triggerSafeSnapshotBackup()
    }

    // --- Daily Briefings ---

    suspend fun getBriefingOnce(dateKey: String): DailyBriefing? = dao.getBriefingOnce(dateKey)?.toDomain()

    suspend fun saveDailyBriefing(briefing: DailyBriefing) {
        val now = System.currentTimeMillis()
        val safeDate = briefing.dateKey.ifBlank { DateUtil.todayKey() }
        val existing = dao.getBriefingOnce(safeDate)?.toDomain()
        val merged = briefing.copy(
            id = safeDate,
            dateKey = safeDate,
            trendReport = briefing.trendReport.ifBlank { existing?.trendReport.orEmpty() },
            interviewTips = briefing.interviewTips.ifBlank { existing?.interviewTips.orEmpty() },
            createdAtMillis = existing?.createdAtMillis ?: now,
            updatedAtMillis = now
        )
        dao.upsertBriefing(merged.toEntity())
    }

    suspend fun saveTrendReport(dateKey: String, reportText: String, interviewTips: String, providerUsed: String) {
        val safeDate = dateKey.ifBlank { DateUtil.todayKey() }
        val existing = dao.getBriefingOnce(safeDate)?.toDomain()
        val profile = dao.getProfileOnce()?.toDomain()
        val updated = (existing ?: DailyBriefing(
            id = safeDate,
            dateKey = safeDate,
            lockedExamKey = profile?.lockedExamCohortKey.orEmpty(),
            headline = "Daily 8 AM Dynamic Study Schedule",
            motivationTip = "Eliminate -0.25 negative marking leaks and review weak domains daily.",
            jobAlerts = OpportunityEligibilityFilter.verifiedUpTo1YrOpportunities
        )).copy(
            trendReport = reportText.take(10_000),
            interviewTips = interviewTips.take(4_000),
            aiProviderUsed = providerUsed,
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertBriefing(updated.toEntity())
    }

    // --- Anti-Repetition Content History ---

    suspend fun getUsedQuizHashes(): Set<String> =
        dao.getHashesByKind("QUIZ_QUESTION").toSet()

    suspend fun getRecentQuizPreviews(domain: String, limit: Int = 30): List<String> =
        dao.getRecentPreviews("QUIZ_QUESTION", domain, limit)

    suspend fun recordQuizQuestions(questions: List<QuizQuestion>, domain: String, examKey: String) {
        val now = System.currentTimeMillis()
        val entries = questions.mapIndexed { idx, q ->
            ContentHistoryEntity(
                fingerprintHash = DateUtil.sha256Normalized(q.question),
                kind = "QUIZ_QUESTION",
                domain = domain,
                examKey = examKey,
                previewText = q.question.take(160),
                createdAtMillis = now + idx
            )
        }
        dao.insertContentHistory(entries)
    }

    suspend fun getRecentStudyTopicTitlesLast14Days(): List<String> {
        val fourteenDaysAgo = System.currentTimeMillis() - (14L * 24L * 60L * 60L * 1000L)
        return dao.getRecentPreviewsSince("STUDY_TOPIC", fourteenDaysAgo, 45)
    }

    suspend fun recordAssignedStudyItems(items: List<BriefingStudyItem>, examKey: String) {
        val now = System.currentTimeMillis()
        val entries = items.mapIndexed { idx, item ->
            ContentHistoryEntity(
                fingerprintHash = DateUtil.sha256Normalized("${DateUtil.todayKey()}_${item.title}"),
                kind = "STUDY_TOPIC",
                domain = item.domain,
                examKey = examKey,
                previewText = item.title.take(160),
                createdAtMillis = now + idx
            )
        }
        dao.insertContentHistory(entries)
    }

    // --- Entity <-> Domain Mappers ---

    private fun UserProfile.toEntity() = UserProfileEntity(
        id = "personal_profile",
        fullName = fullName,
        discipline = discipline,
        experienceYears = experienceYears,
        qualification = qualification,
        categoryNotes = categoryNotes,
        activeExamFocus = activeExamFocus,
        targetPsus = targetPsus,
        dailyGoalMinutes = dailyGoalMinutes,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        lastActiveDate = lastActiveDate,
        recentActiveDatesJson = listToJson(recentActiveDates),
        briefingEnabled = briefingEnabled,
        briefingHour = briefingHour,
        briefingMinute = briefingMinute,
        jobAlertsEnabled = jobAlertsEnabled,
        lockedExamId = lockedExamId,
        lockedExamTitle = lockedExamTitle,
        lockedExamCohortKey = lockedExamCohortKey,
        lockedExamPattern = lockedExamPattern,
        lockedExamNegativeMarking = lockedExamNegativeMarking,
        lockedExamTargetScore = lockedExamTargetScore,
        lockedExamQuestionCount = lockedExamQuestionCount,
        lockedExamDurationMinutes = lockedExamDurationMinutes,
        totalXp = totalXp,
        level = level,
        earnedBadgesJson = listToJson(earnedBadges),
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun UserProfileEntity.toDomain() = UserProfile(
        id = id,
        fullName = fullName,
        discipline = discipline,
        experienceYears = experienceYears,
        qualification = qualification,
        categoryNotes = categoryNotes,
        activeExamFocus = activeExamFocus,
        targetPsus = targetPsus,
        dailyGoalMinutes = dailyGoalMinutes,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        lastActiveDate = lastActiveDate,
        recentActiveDates = jsonToList(recentActiveDatesJson),
        briefingEnabled = briefingEnabled,
        briefingHour = briefingHour,
        briefingMinute = briefingMinute,
        jobAlertsEnabled = jobAlertsEnabled,
        lockedExamId = lockedExamId,
        lockedExamTitle = lockedExamTitle,
        lockedExamCohortKey = lockedExamCohortKey,
        lockedExamPattern = lockedExamPattern,
        lockedExamNegativeMarking = lockedExamNegativeMarking,
        lockedExamTargetScore = lockedExamTargetScore,
        lockedExamQuestionCount = lockedExamQuestionCount,
        lockedExamDurationMinutes = lockedExamDurationMinutes,
        totalXp = totalXp,
        level = level,
        earnedBadges = jsonToList(earnedBadgesJson),
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun SyllabusTopic.toEntity() = SyllabusTopicEntity(
        id = id,
        domain = domain,
        title = title,
        examTag = examTag,
        weightageTag = weightageTag,
        status = status,
        confidence = confidence,
        revisionCount = revisionCount,
        lastStudiedDate = lastStudiedDate,
        masteryXpAwarded = masteryXpAwarded,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun SyllabusTopicEntity.toDomain() = SyllabusTopic(
        id = id,
        domain = domain,
        title = title,
        examTag = examTag,
        weightageTag = weightageTag,
        status = status,
        confidence = confidence,
        revisionCount = revisionCount,
        lastStudiedDate = lastStudiedDate,
        masteryXpAwarded = masteryXpAwarded,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun VisualLesson.toEntity() = VisualLessonEntity(
        topicId = topicId,
        topicTitle = topicTitle,
        domain = domain,
        difficultyTier = difficultyTier.coerceIn(1, 4),
        plainEnglishIntro = plainEnglishIntro,
        everydayAnalogy = everydayAnalogy,
        summary = summary,
        detailedConceptText = detailedConceptText,
        diagramTitle = diagramTitle,
        diagramType = diagramType,
        diagramNodesJson = listToJson(diagramNodes),
        tableHeadersJson = listToJson(tableHeaders),
        tableRowsJson = listToJson(tableRows),
        workedStepByStepExample = workedStepByStepExample,
        psuExampleTitle = psuExampleTitle,
        psuExampleBody = psuExampleBody,
        formulasJson = listToJson(formulasAndMnemonics),
        examTrapsJson = listToJson(examTraps),
        quickChecksJson = quickChecksToJson(quickChecks),
        publicImageUrl = publicImageUrl,
        bundledImageKey = bundledImageKey,
        imageCaption = imageCaption,
        flashcardsJson = flashcardsToJson(flashcards),
        aiProviderUsed = aiProviderUsed,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun VisualLessonEntity.toDomain() = VisualLesson(
        id = topicId,
        topicId = topicId,
        topicTitle = topicTitle,
        domain = domain,
        difficultyTier = difficultyTier.coerceIn(1, 4),
        plainEnglishIntro = plainEnglishIntro,
        everydayAnalogy = everydayAnalogy,
        summary = summary,
        detailedConceptText = detailedConceptText,
        diagramTitle = diagramTitle,
        diagramType = diagramType,
        diagramNodes = jsonToList(diagramNodesJson),
        tableHeaders = jsonToList(tableHeadersJson),
        tableRows = jsonToList(tableRowsJson),
        workedStepByStepExample = workedStepByStepExample,
        psuExampleTitle = psuExampleTitle,
        psuExampleBody = psuExampleBody,
        formulasAndMnemonics = jsonToList(formulasJson),
        examTraps = jsonToList(examTrapsJson),
        quickChecks = jsonToQuickChecks(quickChecksJson),
        publicImageUrl = publicImageUrl,
        bundledImageKey = bundledImageKey,
        imageCaption = imageCaption,
        flashcards = jsonToFlashcards(flashcardsJson),
        aiProviderUsed = aiProviderUsed,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun MockTestRecord.toEntity() = MockTestEntity(
        id = id,
        title = title,
        examBlueprint = examBlueprint,
        domain = domain,
        totalQuestions = totalQuestions,
        correctCount = correctCount,
        wrongCount = wrongCount,
        skippedCount = skippedCount,
        negativePenalty = negativePenalty,
        netScore = netScore,
        accuracyPercent = accuracyPercent,
        durationSeconds = durationSeconds,
        weakTopicsJson = listToJson(weakTopics),
        notes = notes,
        dateKey = dateKey,
        weekKey = weekKey,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun MockTestEntity.toDomain() = MockTestRecord(
        id = id,
        title = title,
        examBlueprint = examBlueprint,
        domain = domain,
        totalQuestions = totalQuestions,
        correctCount = correctCount,
        wrongCount = wrongCount,
        skippedCount = skippedCount,
        negativePenalty = negativePenalty,
        netScore = netScore,
        accuracyPercent = accuracyPercent,
        durationSeconds = durationSeconds,
        weakTopics = jsonToList(weakTopicsJson),
        notes = notes,
        dateKey = dateKey,
        weekKey = weekKey,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun AppliedExam.toEntity() = AppliedExamEntity(
        id = id,
        organization = organization,
        postTitle = postTitle,
        examDate = examDate,
        applicationRef = applicationRef,
        stage = stage,
        patternSummary = patternSummary,
        targetScore = targetScore,
        negativeMarking = negativeMarking,
        totalQuestions = totalQuestions,
        durationMinutes = durationMinutes,
        cohortKey = cohortKey,
        locked = locked,
        notes = notes,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun AppliedExamEntity.toDomain() = AppliedExam(
        id = id,
        organization = organization,
        postTitle = postTitle,
        examDate = examDate,
        applicationRef = applicationRef,
        stage = stage,
        patternSummary = patternSummary,
        targetScore = targetScore,
        negativeMarking = negativeMarking,
        totalQuestions = totalQuestions,
        durationMinutes = durationMinutes,
        cohortKey = cohortKey,
        locked = locked,
        notes = notes,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun DailyBriefing.toEntity() = DailyBriefingEntity(
        dateKey = dateKey,
        lockedExamKey = lockedExamKey,
        headline = headline,
        motivationTip = motivationTip,
        studyItemsJson = studyItemsToJson(studyItems),
        jobAlertsJson = jobAlertsToJson(jobAlerts),
        trendReport = trendReport,
        interviewTips = interviewTips,
        aiProviderUsed = aiProviderUsed,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun DailyBriefingEntity.toDomain() = DailyBriefing(
        id = dateKey,
        dateKey = dateKey,
        lockedExamKey = lockedExamKey,
        headline = headline,
        motivationTip = motivationTip,
        studyItems = jsonToStudyItems(studyItemsJson),
        jobAlerts = jsonToJobAlerts(jobAlertsJson),
        trendReport = trendReport,
        interviewTips = interviewTips,
        aiProviderUsed = aiProviderUsed,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun WeeklySprint.toEntity() = WeeklySprintEntity(
        weekKey = weekKey,
        weekLabel = weekLabel,
        xpEarned = xpEarned,
        mocksCompleted = mocksCompleted,
        lessonsCompleted = lessonsCompleted,
        avgAccuracy = avgAccuracy,
        bestAccuracy = bestAccuracy,
        activeDays = activeDays,
        updatedAtMillis = updatedAtMillis
    )

    private fun WeeklySprintEntity.toDomain() = WeeklySprint(
        weekKey = weekKey,
        weekLabel = weekLabel,
        xpEarned = xpEarned,
        mocksCompleted = mocksCompleted,
        lessonsCompleted = lessonsCompleted,
        avgAccuracy = avgAccuracy,
        bestAccuracy = bestAccuracy,
        activeDays = activeDays,
        updatedAtMillis = updatedAtMillis
    )

    private fun RepairLogEntity.toDomain() = RepairLogEntry(
        id = id,
        module = module,
        issueSummary = issueSummary,
        repairAction = repairAction,
        severity = severity,
        createdAtMillis = createdAtMillis
    )

    private fun CoreHrFlashcardItem.toEntity() = DifficultFlashcardEntity(
        cardId = cardId,
        topicId = topicId,
        topicTitle = topicTitle,
        domain = domain,
        front = front,
        back = back,
        tag = tag,
        savedAtMillis = if (savedAtMillis > 0L) savedAtMillis else System.currentTimeMillis()
    )

    private fun DifficultFlashcardEntity.toDomain() = CoreHrFlashcardItem(
        cardId = cardId,
        topicId = topicId,
        topicTitle = topicTitle,
        domain = domain,
        front = front,
        back = back,
        tag = tag,
        savedAtMillis = savedAtMillis
    )

    private fun JobAlertReminder.toEntity() = JobAlertReminderEntity(
        alertId = alertId,
        organization = organization,
        roleTitle = roleTitle,
        deadlineDate = deadlineDate,
        remindAtMillis = remindAtMillis,
        reminderLabel = reminderLabel,
        createdAtMillis = createdAtMillis
    )

    private fun JobAlertReminderEntity.toDomain() = JobAlertReminder(
        alertId = alertId,
        organization = organization,
        roleTitle = roleTitle,
        deadlineDate = deadlineDate,
        remindAtMillis = remindAtMillis,
        reminderLabel = reminderLabel,
        createdAtMillis = createdAtMillis
    )

    private fun CustomJobAlert.toEntity() = CustomJobAlertEntity(
        id = id,
        organization = organization,
        shortOrg = shortOrg,
        psuCategory = psuCategory,
        roleTitle = roleTitle,
        vacanciesLabel = vacanciesLabel,
        payScale = payScale,
        deadlineDate = deadlineDate,
        experienceRequired = experienceRequired,
        portalHint = portalHint,
        syllabusOverlap = syllabusOverlap,
        advtRef = advtRef,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    private fun CustomJobAlertEntity.toDomain() = CustomJobAlert(
        id = id,
        organization = organization,
        shortOrg = shortOrg,
        psuCategory = psuCategory,
        roleTitle = roleTitle,
        vacanciesLabel = vacanciesLabel,
        payScale = payScale,
        deadlineDate = deadlineDate,
        experienceRequired = experienceRequired,
        portalHint = portalHint,
        syllabusOverlap = syllabusOverlap,
        advtRef = advtRef,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    // --- Compact JSON Helpers ---

    private fun listToJson(list: List<String>): String = JSONArray(list).toString()

    private fun jsonToList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun quickChecksToJson(items: List<QuickCheckItem>): String {
        val arr = JSONArray()
        items.forEach { q ->
            arr.put(
                JSONObject().apply {
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanation", q.explanation)
                }
            )
        }
        return arr.toString()
    }

    private fun jsonToQuickChecks(raw: String): List<QuickCheckItem> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val optsArr = o.optJSONArray("options") ?: return@mapNotNull null
                val opts = (0 until optsArr.length()).map { optsArr.optString(it) }
                QuickCheckItem(
                    question = o.optString("question"),
                    options = opts,
                    correctIndex = o.optLong("correctIndex", 0L),
                    explanation = o.optString("explanation")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun flashcardsToJson(items: List<StudyFlashcard>): String {
        val arr = JSONArray()
        items.forEach { card ->
            arr.put(
                JSONObject().apply {
                    put("front", card.front)
                    put("back", card.back)
                    put("tag", card.tag)
                }
            )
        }
        return arr.toString()
    }

    private fun jsonToFlashcards(raw: String): List<StudyFlashcard> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val front = o.optString("front").trim()
                val back = o.optString("back").trim()
                if (front.isBlank() || back.isBlank()) return@mapNotNull null
                StudyFlashcard(
                    front = front,
                    back = back,
                    tag = o.optString("tag", "CORE")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun studyItemsToJson(items: List<BriefingStudyItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("domain", item.domain)
                    put("kind", item.kind)
                    put("timeSlot", item.timeSlot)
                    put("durationMinutes", item.durationMinutes)
                    put("reasonTag", item.reasonTag)
                    put("completed", item.completed)
                }
            )
        }
        return arr.toString()
    }

    private fun jsonToStudyItems(raw: String): List<BriefingStudyItem> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                BriefingStudyItem(
                    id = o.optString("id", "task_$i"),
                    title = o.optString("title"),
                    domain = o.optString("domain"),
                    kind = o.optString("kind", "NEW"),
                    timeSlot = o.optString("timeSlot", "08:00 - 08:20"),
                    durationMinutes = o.optInt("durationMinutes", 20),
                    reasonTag = o.optString("reasonTag", "Priority"),
                    completed = o.optBoolean("completed", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun jobAlertsToJson(alerts: List<JobOpeningAlert>): String {
        val arr = JSONArray()
        alerts.forEach { j ->
            arr.put(
                JSONObject().apply {
                    put("organization", j.organization)
                    put("roleTitle", j.roleTitle)
                    put("experienceRequired", j.experienceRequired)
                    put("portalHint", j.portalHint)
                    put("syllabusOverlap", j.syllabusOverlap)
                }
            )
        }
        return arr.toString()
    }

    private fun jsonToJobAlerts(raw: String): List<JobOpeningAlert> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                JobOpeningAlert(
                    organization = o.optString("organization"),
                    roleTitle = o.optString("roleTitle"),
                    experienceRequired = o.optString("experienceRequired"),
                    portalHint = o.optString("portalHint"),
                    syllabusOverlap = o.optString("syllabusOverlap")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
