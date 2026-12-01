package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "personal_profile",
    val fullName: String,
    val discipline: String,
    val experienceYears: String,
    val qualification: String,
    val categoryNotes: String,
    val activeExamFocus: String,
    val targetPsus: String,
    val dailyGoalMinutes: Long,
    val currentStreak: Long,
    val longestStreak: Long,
    val lastActiveDate: String,
    val recentActiveDatesJson: String,
    val briefingEnabled: Boolean,
    val briefingHour: Long,
    val briefingMinute: Long,
    val jobAlertsEnabled: Boolean,
    val lockedExamId: String,
    val lockedExamTitle: String,
    val lockedExamCohortKey: String,
    val lockedExamPattern: String,
    val lockedExamNegativeMarking: Double,
    val lockedExamTargetScore: String,
    val lockedExamQuestionCount: Int,
    val lockedExamDurationMinutes: Int,
    val totalXp: Long,
    val level: Int,
    val earnedBadgesJson: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "syllabus_topics")
data class SyllabusTopicEntity(
    @PrimaryKey val id: String,
    val domain: String,
    val title: String,
    val examTag: String,
    val weightageTag: String,
    val status: String,
    val confidence: Long,
    val revisionCount: Long,
    val lastStudiedDate: String,
    val masteryXpAwarded: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "visual_lessons")
data class VisualLessonEntity(
    @PrimaryKey val topicId: String,
    val topicTitle: String,
    val domain: String,
    val difficultyTier: Int = 1,
    val plainEnglishIntro: String = "",
    val everydayAnalogy: String = "",
    val summary: String,
    val detailedConceptText: String = "",
    val diagramTitle: String,
    val diagramType: String,
    val diagramNodesJson: String,
    val tableHeadersJson: String,
    val tableRowsJson: String,
    val workedStepByStepExample: String = "",
    val psuExampleTitle: String,
    val psuExampleBody: String,
    val formulasJson: String,
    val examTrapsJson: String,
    val quickChecksJson: String,
    val publicImageUrl: String = "",
    val bundledImageKey: String = "",
    val imageCaption: String = "",
    val flashcardsJson: String = "[]",
    val aiProviderUsed: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val examBlueprint: String,
    val domain: String,
    val totalQuestions: Long,
    val correctCount: Long,
    val wrongCount: Long,
    val skippedCount: Long,
    val negativePenalty: Double,
    val netScore: Double,
    val accuracyPercent: Double,
    val durationSeconds: Long,
    val weakTopicsJson: String,
    val notes: String,
    val dateKey: String,
    val weekKey: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "applied_exams")
data class AppliedExamEntity(
    @PrimaryKey val id: String,
    val organization: String,
    val postTitle: String,
    val examDate: String,
    val applicationRef: String,
    val stage: String,
    val patternSummary: String,
    val targetScore: String,
    val negativeMarking: Double,
    val totalQuestions: Int,
    val durationMinutes: Int,
    val cohortKey: String,
    val locked: Boolean,
    val notes: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "daily_briefings")
data class DailyBriefingEntity(
    @PrimaryKey val dateKey: String,
    val lockedExamKey: String,
    val headline: String,
    val motivationTip: String,
    val studyItemsJson: String,
    val jobAlertsJson: String,
    val trendReport: String,
    val interviewTips: String,
    val aiProviderUsed: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "content_history")
data class ContentHistoryEntity(
    @PrimaryKey val fingerprintHash: String,
    val kind: String, // "QUIZ_QUESTION", "STUDY_TOPIC", "VISUAL_LESSON"
    val domain: String,
    val examKey: String,
    val previewText: String,
    val createdAtMillis: Long
)

@Entity(tableName = "weekly_sprints")
data class WeeklySprintEntity(
    @PrimaryKey val weekKey: String,
    val weekLabel: String,
    val xpEarned: Long,
    val mocksCompleted: Int,
    val lessonsCompleted: Int,
    val avgAccuracy: Double,
    val bestAccuracy: Double,
    val activeDays: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "forecast_snapshots")
data class ForecastSnapshotEntity(
    @PrimaryKey val id: String,
    val cohortKey: String,
    val splitMode: String,
    val maePercent: Double,
    val top5HitRatePct: Double,
    val directionAccPct: Double,
    val predictedSummaryJson: String,
    val createdAtMillis: Long
)

@Entity(tableName = "system_repair_log")
data class RepairLogEntity(
    @PrimaryKey val id: String,
    val module: String,
    val issueSummary: String,
    val repairAction: String,
    val severity: String, // "AUTO_REPAIRED", "BACKUP_OK", "FALLBACK_USED"
    val createdAtMillis: Long
)

@Entity(tableName = "difficult_flashcards")
data class DifficultFlashcardEntity(
    @PrimaryKey val cardId: String,
    val topicId: String,
    val topicTitle: String,
    val domain: String,
    val front: String,
    val back: String,
    val tag: String,
    val savedAtMillis: Long
)

@Entity(tableName = "job_alert_reminders")
data class JobAlertReminderEntity(
    @PrimaryKey val alertId: String,
    val organization: String,
    val roleTitle: String,
    val deadlineDate: String,
    val remindAtMillis: Long,
    val reminderLabel: String,
    val createdAtMillis: Long
)

@Entity(tableName = "active_quiz_draft")
data class ActiveQuizDraftEntity(
    @PrimaryKey val id: String = "active_draft",
    val title: String,
    val examBlueprint: String,
    val domain: String,
    val negativeMarking: Double,
    val durationSeconds: Int,
    val aiProviderUsed: String,
    val questionsJson: String,
    val selectedAnswersJson: String,
    val markedForReviewJson: String,
    val currentIndex: Int,
    val remainingSeconds: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "custom_job_alerts")
data class CustomJobAlertEntity(
    @PrimaryKey val id: String,
    val organization: String,
    val shortOrg: String,
    val psuCategory: String,
    val roleTitle: String,
    val vacanciesLabel: String,
    val payScale: String,
    val deadlineDate: String,
    val experienceRequired: String,
    val portalHint: String,
    val syllabusOverlap: String,
    val advtRef: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Dao
interface PsuPulseDao {

    // --- Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 'personal_profile' LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'personal_profile' LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // --- Syllabus Topics ---
    @Query("SELECT * FROM syllabus_topics ORDER BY createdAtMillis ASC")
    fun observeSyllabusTopics(): Flow<List<SyllabusTopicEntity>>

    @Query("SELECT * FROM syllabus_topics")
    suspend fun getSyllabusTopicsOnce(): List<SyllabusTopicEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopic(topic: SyllabusTopicEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopics(topics: List<SyllabusTopicEntity>)

    // --- Visual Lessons ---
    @Query("SELECT * FROM visual_lessons")
    fun observeVisualLessons(): Flow<List<VisualLessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisualLesson(lesson: VisualLessonEntity)

    // --- Mock Tests ---
    @Query("SELECT * FROM mock_tests ORDER BY createdAtMillis DESC")
    fun observeMockTests(): Flow<List<MockTestEntity>>

    @Query("SELECT * FROM mock_tests ORDER BY createdAtMillis DESC")
    suspend fun getMockTestsOnce(): List<MockTestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMockTest(mock: MockTestEntity)

    @Query("DELETE FROM mock_tests WHERE id = :id")
    suspend fun deleteMockTestById(id: String)

    // --- Applied Exams ---
    @Query("SELECT * FROM applied_exams ORDER BY locked DESC, examDate ASC")
    fun observeAppliedExams(): Flow<List<AppliedExamEntity>>

    @Query("SELECT * FROM applied_exams")
    suspend fun getAppliedExamsOnce(): List<AppliedExamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppliedExam(exam: AppliedExamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppliedExams(exams: List<AppliedExamEntity>)

    @Query("UPDATE applied_exams SET locked = 0")
    suspend fun clearAllExamLocks()

    @Query("DELETE FROM applied_exams WHERE id = :id")
    suspend fun deleteAppliedExamById(id: String)

    // --- Daily Briefings ---
    @Query("SELECT * FROM daily_briefings WHERE dateKey = :dateKey LIMIT 1")
    fun observeBriefing(dateKey: String): Flow<DailyBriefingEntity?>

    @Query("SELECT * FROM daily_briefings WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getBriefingOnce(dateKey: String): DailyBriefingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBriefing(briefing: DailyBriefingEntity)

    // --- Anti-Repetition Content History ---
    @Query("SELECT fingerprintHash FROM content_history WHERE kind = :kind")
    suspend fun getHashesByKind(kind: String): List<String>

    @Query("SELECT previewText FROM content_history WHERE kind = :kind AND (:domain = '' OR domain = :domain) ORDER BY createdAtMillis DESC LIMIT :limit")
    suspend fun getRecentPreviews(kind: String, domain: String = "", limit: Int = 30): List<String>

    @Query("SELECT previewText FROM content_history WHERE kind = :kind AND createdAtMillis >= :sinceMillis ORDER BY createdAtMillis DESC LIMIT :limit")
    suspend fun getRecentPreviewsSince(kind: String, sinceMillis: Long, limit: Int = 40): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertContentHistory(entries: List<ContentHistoryEntity>)

    @Query("SELECT COUNT(*) FROM content_history WHERE kind = 'QUIZ_QUESTION'")
    fun observeTrackedQuizQuestionCount(): Flow<Int>

    // --- Weekly Sprints ---
    @Query("SELECT * FROM weekly_sprints ORDER BY xpEarned DESC, avgAccuracy DESC")
    fun observeWeeklySprints(): Flow<List<WeeklySprintEntity>>

    @Query("SELECT * FROM weekly_sprints ORDER BY updatedAtMillis DESC")
    suspend fun getWeeklySprintsOnce(): List<WeeklySprintEntity>

    @Query("SELECT * FROM weekly_sprints WHERE weekKey = :weekKey LIMIT 1")
    suspend fun getWeeklySprintOnce(weekKey: String): WeeklySprintEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklySprint(sprint: WeeklySprintEntity)

    // --- Multi-Interval Forecast Snapshots ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForecastSnapshot(snapshot: ForecastSnapshotEntity)

    @Query("SELECT COUNT(*) FROM forecast_snapshots")
    fun observeForecastSnapshotsCount(): Flow<Int>

    // --- Fault-Isolated Self-Healing Repair Log ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairLog(entry: RepairLogEntity)

    @Query("SELECT * FROM system_repair_log ORDER BY createdAtMillis DESC LIMIT 20")
    fun observeRecentRepairLogs(): Flow<List<RepairLogEntity>>

    @Query("DELETE FROM system_repair_log WHERE id NOT IN (SELECT id FROM system_repair_log ORDER BY createdAtMillis DESC LIMIT 25)")
    suspend fun pruneOldRepairLogs()

    // --- Personalized Difficult Flashcards Review Deck ---
    @Query("SELECT * FROM difficult_flashcards ORDER BY savedAtMillis DESC")
    fun observeDifficultFlashcards(): Flow<List<DifficultFlashcardEntity>>

    @Query("SELECT * FROM difficult_flashcards ORDER BY savedAtMillis DESC")
    suspend fun getDifficultFlashcardsOnce(): List<DifficultFlashcardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDifficultFlashcard(card: DifficultFlashcardEntity)

    @Query("DELETE FROM difficult_flashcards WHERE cardId = :cardId")
    suspend fun deleteDifficultFlashcard(cardId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM difficult_flashcards WHERE cardId = :cardId)")
    suspend fun isDifficultFlashcard(cardId: String): Boolean

    // --- PSU HR Job Alert Reminders ---
    @Query("SELECT * FROM job_alert_reminders ORDER BY remindAtMillis ASC")
    fun observeJobAlertReminders(): Flow<List<JobAlertReminderEntity>>

    @Query("SELECT * FROM job_alert_reminders ORDER BY remindAtMillis ASC")
    suspend fun getJobAlertRemindersOnce(): List<JobAlertReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJobAlertReminder(reminder: JobAlertReminderEntity)

    @Query("DELETE FROM job_alert_reminders WHERE alertId = :alertId")
    suspend fun deleteJobAlertReminder(alertId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM job_alert_reminders WHERE alertId = :alertId)")
    suspend fun isJobAlertReminded(alertId: String): Boolean

    // --- Process-Death-Safe Active CBT Quiz Draft ---
    @Query("SELECT * FROM active_quiz_draft WHERE id = 'active_draft' LIMIT 1")
    fun observeActiveQuizDraft(): Flow<ActiveQuizDraftEntity?>

    @Query("SELECT * FROM active_quiz_draft WHERE id = 'active_draft' LIMIT 1")
    suspend fun getActiveQuizDraftOnce(): ActiveQuizDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveQuizDraft(draft: ActiveQuizDraftEntity)

    @Query("DELETE FROM active_quiz_draft")
    suspend fun clearActiveQuizDraft()

    // --- Owner-Managed Custom PSU HR Job Alerts ---
    @Query("SELECT * FROM custom_job_alerts ORDER BY deadlineDate ASC, updatedAtMillis DESC")
    fun observeCustomJobAlerts(): Flow<List<CustomJobAlertEntity>>

    @Query("SELECT * FROM custom_job_alerts ORDER BY deadlineDate ASC, updatedAtMillis DESC")
    suspend fun getCustomJobAlertsOnce(): List<CustomJobAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomJobAlert(alert: CustomJobAlertEntity)

    @Query("DELETE FROM custom_job_alerts WHERE id = :id")
    suspend fun deleteCustomJobAlertById(id: String)
}

@Database(
    entities = [
        UserProfileEntity::class,
        SyllabusTopicEntity::class,
        VisualLessonEntity::class,
        MockTestEntity::class,
        AppliedExamEntity::class,
        DailyBriefingEntity::class,
        ContentHistoryEntity::class,
        WeeklySprintEntity::class,
        ForecastSnapshotEntity::class,
        RepairLogEntity::class,
        DifficultFlashcardEntity::class,
        JobAlertReminderEntity::class,
        ActiveQuizDraftEntity::class,
        CustomJobAlertEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class PsuPulseDatabase : RoomDatabase() {
    abstract fun dao(): PsuPulseDao

    companion object {
        @Volatile
        private var INSTANCE: PsuPulseDatabase? = null

        /**
         * Explicit non-destructive v1 -> v2 schema migration.
         * Preserves 100% of existing profile, mock tests, syllabus progress, streaks, XP, and exams.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN difficultyTier INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN plainEnglishIntro TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN everydayAnalogy TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN detailedConceptText TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN workedStepByStepExample TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `forecast_snapshots` (
                        `id` TEXT NOT NULL,
                        `cohortKey` TEXT NOT NULL,
                        `splitMode` TEXT NOT NULL,
                        `maePercent` REAL NOT NULL,
                        `top5HitRatePct` REAL NOT NULL,
                        `directionAccPct` REAL NOT NULL,
                        `predictedSummaryJson` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `system_repair_log` (
                        `id` TEXT NOT NULL,
                        `module` TEXT NOT NULL,
                        `issueSummary` TEXT NOT NULL,
                        `repairAction` TEXT NOT NULL,
                        `severity` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Explicit non-destructive v2 -> v3 schema migration.
         * Adds hybrid visual media URL/drawable metadata & interactive flashcards to cached lessons
         * without touching any existing user records.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN publicImageUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN bundledImageKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN imageCaption TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE visual_lessons ADD COLUMN flashcardsJson TEXT NOT NULL DEFAULT '[]'")
            }
        }

        /**
         * Explicit non-destructive v3 -> v4 schema migration.
         * Adds personalized Difficult Flashcards review deck table without touching existing user records.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `difficult_flashcards` (
                        `cardId` TEXT NOT NULL,
                        `topicId` TEXT NOT NULL,
                        `topicTitle` TEXT NOT NULL,
                        `domain` TEXT NOT NULL,
                        `front` TEXT NOT NULL,
                        `back` TEXT NOT NULL,
                        `tag` TEXT NOT NULL,
                        `savedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`cardId`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Explicit non-destructive v4 -> v5 schema migration.
         * Adds PSU HR Job Alert Reminders table without modifying any existing user tables.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `job_alert_reminders` (
                        `alertId` TEXT NOT NULL,
                        `organization` TEXT NOT NULL,
                        `roleTitle` TEXT NOT NULL,
                        `deadlineDate` TEXT NOT NULL,
                        `remindAtMillis` INTEGER NOT NULL,
                        `reminderLabel` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`alertId`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Explicit non-destructive v5 -> v6 schema migration.
         * Adds process-death-safe active CBT mock draft and owner-managed custom PSU HR alerts
         * without touching any existing study history, streak, XP, or mock records.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `active_quiz_draft` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `examBlueprint` TEXT NOT NULL,
                        `domain` TEXT NOT NULL,
                        `negativeMarking` REAL NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        `aiProviderUsed` TEXT NOT NULL,
                        `questionsJson` TEXT NOT NULL,
                        `selectedAnswersJson` TEXT NOT NULL,
                        `markedForReviewJson` TEXT NOT NULL,
                        `currentIndex` INTEGER NOT NULL,
                        `remainingSeconds` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_job_alerts` (
                        `id` TEXT NOT NULL,
                        `organization` TEXT NOT NULL,
                        `shortOrg` TEXT NOT NULL,
                        `psuCategory` TEXT NOT NULL,
                        `roleTitle` TEXT NOT NULL,
                        `vacanciesLabel` TEXT NOT NULL,
                        `payScale` TEXT NOT NULL,
                        `deadlineDate` TEXT NOT NULL,
                        `experienceRequired` TEXT NOT NULL,
                        `portalHint` TEXT NOT NULL,
                        `syllabusOverlap` TEXT NOT NULL,
                        `advtRef` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): PsuPulseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PsuPulseDatabase::class.java,
                    "psu_pulse_personal.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
