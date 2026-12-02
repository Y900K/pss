package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActiveQuizSession
import com.example.data.CbtQuizDraftCoordinator
import com.example.data.CrashShieldHandler
import com.example.data.PsuJobAlertEngine
import com.example.data.QuizQuestion
import com.example.data.local.CustomJobAlertEntity
import com.example.data.local.JobAlertReminderEntity
import com.example.data.local.PsuPulseDatabase
import com.example.data.local.UserProfileEntity
import com.example.notifications.BootRescheduleReceiver
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PsuPulseReliabilityRobolectricTest {

    private lateinit var context: Context
    private val testDbNames = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        CrashShieldHandler.clearCrashReport(context)
    }

    @After
    fun tearDown() {
        CrashShieldHandler.clearCrashReport(context)
        testDbNames.forEach { dbName ->
            context.deleteDatabase(dbName)
        }
        testDbNames.clear()
    }

    @Test
    fun `room non-destructive migration v1 to v6 preserves user data and creates new tables`() = runBlocking {
        val dbName = "migration_v1_to_v6_${System.nanoTime()}.db"
        testDbNames.add(dbName)
        val dbFile: File = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()

        // 1. Seed a genuine Schema v1 SQLite database with user study history
        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        rawDb.execSQL(
            """
            CREATE TABLE `user_profile` (
                `id` TEXT NOT NULL, `fullName` TEXT NOT NULL, `discipline` TEXT NOT NULL,
                `experienceYears` TEXT NOT NULL, `qualification` TEXT NOT NULL, `categoryNotes` TEXT NOT NULL,
                `activeExamFocus` TEXT NOT NULL, `targetPsus` TEXT NOT NULL, `dailyGoalMinutes` INTEGER NOT NULL,
                `currentStreak` INTEGER NOT NULL, `longestStreak` INTEGER NOT NULL, `lastActiveDate` TEXT NOT NULL,
                `recentActiveDatesJson` TEXT NOT NULL, `briefingEnabled` INTEGER NOT NULL, `briefingHour` INTEGER NOT NULL,
                `briefingMinute` INTEGER NOT NULL, `jobAlertsEnabled` INTEGER NOT NULL, `lockedExamId` TEXT NOT NULL,
                `lockedExamTitle` TEXT NOT NULL, `lockedExamCohortKey` TEXT NOT NULL, `lockedExamPattern` TEXT NOT NULL,
                `lockedExamNegativeMarking` REAL NOT NULL, `lockedExamTargetScore` TEXT NOT NULL,
                `lockedExamQuestionCount` INTEGER NOT NULL, `lockedExamDurationMinutes` INTEGER NOT NULL,
                `totalXp` INTEGER NOT NULL, `level` INTEGER NOT NULL, `earnedBadgesJson` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `syllabus_topics` (
                `id` TEXT NOT NULL, `domain` TEXT NOT NULL, `title` TEXT NOT NULL, `examTag` TEXT NOT NULL,
                `weightageTag` TEXT NOT NULL, `status` TEXT NOT NULL, `confidence` INTEGER NOT NULL,
                `revisionCount` INTEGER NOT NULL, `lastStudiedDate` TEXT NOT NULL, `masteryXpAwarded` INTEGER NOT NULL,
                `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `visual_lessons` (
                `topicId` TEXT NOT NULL, `topicTitle` TEXT NOT NULL, `domain` TEXT NOT NULL,
                `summary` TEXT NOT NULL, `diagramTitle` TEXT NOT NULL, `diagramType` TEXT NOT NULL,
                `diagramNodesJson` TEXT NOT NULL, `tableHeadersJson` TEXT NOT NULL, `tableRowsJson` TEXT NOT NULL,
                `psuExampleTitle` TEXT NOT NULL, `psuExampleBody` TEXT NOT NULL, `formulasJson` TEXT NOT NULL,
                `examTrapsJson` TEXT NOT NULL, `quickChecksJson` TEXT NOT NULL, `aiProviderUsed` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`topicId`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `mock_tests` (
                `id` TEXT NOT NULL, `title` TEXT NOT NULL, `examBlueprint` TEXT NOT NULL, `domain` TEXT NOT NULL,
                `totalQuestions` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, `wrongCount` INTEGER NOT NULL,
                `skippedCount` INTEGER NOT NULL, `negativePenalty` REAL NOT NULL, `netScore` REAL NOT NULL,
                `accuracyPercent` REAL NOT NULL, `durationSeconds` INTEGER NOT NULL, `weakTopicsJson` TEXT NOT NULL,
                `notes` TEXT NOT NULL, `dateKey` TEXT NOT NULL, `weekKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `applied_exams` (
                `id` TEXT NOT NULL, `organization` TEXT NOT NULL, `postTitle` TEXT NOT NULL, `examDate` TEXT NOT NULL,
                `applicationRef` TEXT NOT NULL, `stage` TEXT NOT NULL, `patternSummary` TEXT NOT NULL,
                `targetScore` TEXT NOT NULL, `negativeMarking` REAL NOT NULL, `totalQuestions` INTEGER NOT NULL,
                `durationMinutes` INTEGER NOT NULL, `cohortKey` TEXT NOT NULL, `locked` INTEGER NOT NULL,
                `notes` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `daily_briefings` (
                `dateKey` TEXT NOT NULL, `lockedExamKey` TEXT NOT NULL, `headline` TEXT NOT NULL,
                `motivationTip` TEXT NOT NULL, `studyItemsJson` TEXT NOT NULL, `jobAlertsJson` TEXT NOT NULL,
                `trendReport` TEXT NOT NULL, `interviewTips` TEXT NOT NULL, `aiProviderUsed` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`dateKey`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `content_history` (
                `fingerprintHash` TEXT NOT NULL, `kind` TEXT NOT NULL, `domain` TEXT NOT NULL,
                `examKey` TEXT NOT NULL, `previewText` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`fingerprintHash`)
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            CREATE TABLE `weekly_sprints` (
                `weekKey` TEXT NOT NULL, `weekLabel` TEXT NOT NULL, `xpEarned` INTEGER NOT NULL,
                `mocksCompleted` INTEGER NOT NULL, `lessonsCompleted` INTEGER NOT NULL, `avgAccuracy` REAL NOT NULL,
                `bestAccuracy` REAL NOT NULL, `activeDays` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL,
                PRIMARY KEY(`weekKey`)
            )
            """.trimIndent()
        )

        rawDb.execSQL(
            """
            INSERT INTO `user_profile` VALUES (
                'personal_profile', 'Ananya Sharma', 'HR', '1 Yr HR Executive', 'MBA HR', 'General',
                'BHEL ET HR', 'BHEL, NTPC', 90, 9, 14, '2026-11-24', '["2026-11-24"]', 1, 8, 0, 1,
                'bhel_et_hr', 'BHEL ET HR', 'BHEL_ET_HR', '240Q', 0.25, '82%', 240, 150,
                1850, 5, '["STREAK_7"]', 1700000000000, 1700000005000
            )
            """.trimIndent()
        )
        rawDb.execSQL(
            """
            INSERT INTO `mock_tests` VALUES (
                'mock_v1_preserved', 'BHEL HR Full CBT', 'BHEL_ET_HR_2026', 'CORE_HR',
                100, 82, 12, 6, 3.0, 79.0, 82.0, 3600, '["IR Code"]', 'Solid pace',
                '2026-11-24', '2026-W47', 1700000001000, 1700000002000
            )
            """.trimIndent()
        )
        rawDb.version = 1
        rawDb.close()

        // 2. Re-open using Room v6 with the full non-destructive migration chain
        val migratedDb = Room.databaseBuilder(context, PsuPulseDatabase::class.java, dbName)
            .addMigrations(
                PsuPulseDatabase.MIGRATION_1_2,
                PsuPulseDatabase.MIGRATION_2_3,
                PsuPulseDatabase.MIGRATION_3_4,
                PsuPulseDatabase.MIGRATION_4_5,
                PsuPulseDatabase.MIGRATION_5_6
            )
            .allowMainThreadQueries()
            .build()

        try {
            val dao = migratedDb.dao()

            // Verify v1 rows survived completely untouched
            val profile = dao.getProfileOnce()
            assertNotNull(profile)
            assertEquals("Ananya Sharma", profile?.fullName)
            assertEquals(1850L, profile?.totalXp)
            assertEquals(9L, profile?.currentStreak)

            val mocks = dao.getMockTestsOnce()
            assertEquals(1, mocks.size)
            assertEquals("mock_v1_preserved", mocks.first().id)
            assertEquals(79.0, mocks.first().netScore, 0.001)

            // Verify new v6 tables accept inserts & queries cleanly
            val sampleSession = ActiveQuizSession(
                title = "Labour Codes Rapid CBT",
                examBlueprint = "BHEL_ET_HR_2026",
                domain = "LABOUR_CODES",
                negativeMarking = 0.25,
                durationSeconds = 900,
                questions = listOf(
                    QuizQuestion(
                        question = "Which Code consolidates Payment of Wages & Minimum Wages?",
                        options = listOf("Code on Wages, 2019", "IR Code, 2020", "OSH Code, 2020", "SS Code, 2020"),
                        correctIndex = 0,
                        explanation = "Code on Wages, 2019 subsumes 4 central wage laws.",
                        referenceTag = "Code on Wages",
                        subTopic = "Wage Consolidation"
                    )
                ),
                aiProviderUsed = "Curated Bank",
                selectedAnswers = mapOf(0 to 0),
                markedForReview = setOf(0),
                currentIndex = 0,
                remainingSeconds = 640
            )
            dao.upsertActiveQuizDraft(CbtQuizDraftCoordinator.toDraftEntity(sampleSession, 1700000100000L))
            val restoredEntity = dao.getActiveQuizDraftOnce()
            assertNotNull(restoredEntity)
            val restoredSession = CbtQuizDraftCoordinator.fromDraftEntity(restoredEntity!!)
            assertNotNull(restoredSession)
            assertEquals("Labour Codes Rapid CBT", restoredSession?.title)
            assertEquals(640, restoredSession?.remainingSeconds)
            assertEquals(0, restoredSession?.selectedAnswers?.get(0))
            assertTrue(restoredSession?.markedForReview?.contains(0) == true)

            dao.upsertCustomJobAlert(
                CustomJobAlertEntity(
                    id = "custom_sail_mt_hr",
                    organization = "SAIL",
                    shortOrg = "SAIL",
                    psuCategory = "Maharatna",
                    roleTitle = "Management Trainee (HR)",
                    vacanciesLabel = "25 HR Posts",
                    payScale = "₹50,000–₹1,60,000 (E1)",
                    deadlineDate = "2027-01-20",
                    experienceRequired = "0–1+ Yr Full-Time MBA HR",
                    portalHint = "https://sailcareers.com",
                    syllabusOverlap = "Core HR · Labour Codes",
                    advtRef = "SAIL/MT-HR/2026",
                    createdAtMillis = 1700000100000L,
                    updatedAtMillis = 1700000100000L
                )
            )
            val customAlerts = dao.getCustomJobAlertsOnce()
            assertEquals(1, customAlerts.size)
            assertEquals("SAIL", customAlerts.first().organization)
        } finally {
            migratedDb.close()
        }
    }

    @Test
    fun `boot reschedule receiver restores enabled briefing and future reminders only`() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, PsuPulseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.dao()
            val now = 1_800_000_000_000L
            dao.upsertProfile(
                UserProfileEntity(
                    id = "personal_profile",
                    fullName = "Aspirant",
                    discipline = "HR",
                    experienceYears = "1 Yr",
                    qualification = "MBA HR",
                    categoryNotes = "",
                    activeExamFocus = "BHEL ET HR",
                    targetPsus = "BHEL",
                    dailyGoalMinutes = 60,
                    currentStreak = 3,
                    longestStreak = 5,
                    lastActiveDate = "2026-11-25",
                    recentActiveDatesJson = "[]",
                    briefingEnabled = true,
                    briefingHour = 8,
                    briefingMinute = 0,
                    jobAlertsEnabled = true,
                    lockedExamId = "bhel",
                    lockedExamTitle = "BHEL ET HR",
                    lockedExamCohortKey = "BHEL_ET_HR",
                    lockedExamPattern = "240Q",
                    lockedExamNegativeMarking = 0.25,
                    lockedExamTargetScore = "80%",
                    lockedExamQuestionCount = 240,
                    lockedExamDurationMinutes = 150,
                    totalXp = 300,
                    level = 2,
                    earnedBadgesJson = "[]",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            // One expired reminder (should be skipped) + one future reminder (should be restored)
            dao.upsertJobAlertReminder(
                JobAlertReminderEntity(
                    alertId = "expired_alert",
                    organization = "Old PSU",
                    roleTitle = "Expired HR Role",
                    deadlineDate = "2025-01-01",
                    remindAtMillis = now - 60_000L,
                    reminderLabel = "24h Before",
                    createdAtMillis = now - 120_000L
                )
            )
            dao.upsertJobAlertReminder(
                JobAlertReminderEntity(
                    alertId = "future_alert",
                    organization = "NTPC",
                    roleTitle = "Executive Trainee (HR)",
                    deadlineDate = "2027-02-10",
                    remindAtMillis = now + 86_400_000L,
                    reminderLabel = "Tomorrow 9 AM",
                    createdAtMillis = now
                )
            )

            val restoredCount = BootRescheduleReceiver.rescheduleAllPendingAlarms(context, dao, now)
            // 1 daily briefing + 1 future job alert reminder = 2
            assertEquals(2, restoredCount)
        } finally {
            db.close()
        }
    }

    @Test
    fun `custom job alert validation blocks unsafe schemes and invalid dates`() {
        val jsResult = PsuJobAlertEngine.validateAndBuildCustomAlert(
            organization = "GAIL India",
            psuCategory = "Maharatna",
            roleTitle = "Executive Trainee (HR)",
            vacanciesLabel = "15 Posts",
            payScale = "E1",
            deadlineDate = "2027-01-15",
            portalHint = "javascript:alert(1)",
            syllabusOverlap = "Core HR",
            advtRef = "GAIL-2026"
        )
        assertTrue(jsResult.isFailure)

        val fileResult = PsuJobAlertEngine.validateAndBuildCustomAlert(
            organization = "GAIL India",
            psuCategory = "Maharatna",
            roleTitle = "Executive Trainee (HR)",
            vacanciesLabel = "15 Posts",
            payScale = "E1",
            deadlineDate = "2027-01-15",
            portalHint = "file:///etc/passwd",
            syllabusOverlap = "Core HR",
            advtRef = "GAIL-2026"
        )
        assertTrue(fileResult.isFailure)

        val badDateResult = PsuJobAlertEngine.validateAndBuildCustomAlert(
            organization = "GAIL India",
            psuCategory = "Maharatna",
            roleTitle = "Executive Trainee (HR)",
            vacanciesLabel = "15 Posts",
            payScale = "E1",
            deadlineDate = "15/01/2027",
            portalHint = "https://gailonline.com",
            syllabusOverlap = "Core HR",
            advtRef = "GAIL-2026"
        )
        assertTrue(badDateResult.isFailure)

        val validResult = PsuJobAlertEngine.validateAndBuildCustomAlert(
            organization = "GAIL (India) Limited",
            psuCategory = "Maharatna",
            roleTitle = "Executive Trainee (HR)",
            vacanciesLabel = "20 HR Posts",
            payScale = "₹60,000–₹1,80,000 (E1)",
            deadlineDate = "2027-03-10",
            portalHint = "https://gailonline.com/careers",
            syllabusOverlap = "UGC-NET Code 55 · Labour Codes",
            advtRef = "GAIL/ET-HR/2026"
        )
        assertTrue(validResult.isSuccess)
        val built = validResult.getOrThrow()
        assertEquals("India", built.shortOrg)

        val merged = PsuJobAlertEngine.mergeCuratedAndCustom(
            curated = PsuJobAlertEngine.latestPsuHrNotifications(),
            customAlerts = listOf(built)
        )
        assertTrue(merged.first().isCustom)
        assertEquals(built.id, merged.first().id)
    }

    @Test
    fun `crash shield redacts secrets and emails and clears cleanly`() {
        val secretError = IllegalStateException(
            "Request failed for aspirant.hr@gmail.com with key AIzaSyD1234567890ABCDEFGHIJKLMN and Bearer abc.def.ghi"
        )
        CrashShieldHandler.recordCrash(context, "main", secretError)

        val report = CrashShieldHandler.getLastCrashReport(context)
        assertNotNull(report)
        assertEquals("IllegalStateException", report?.exceptionClass)
        assertFalse(report!!.summaryMessage.contains("aspirant.hr@gmail.com"))
        assertFalse(report.summaryMessage.contains("AIzaSyD1234567890"))
        assertFalse(report.summaryMessage.contains("abc.def.ghi"))
        assertTrue(report.summaryMessage.contains("[REDACTED_EMAIL]"))
        assertTrue(report.summaryMessage.contains("[REDACTED_KEY]"))

        CrashShieldHandler.clearCrashReport(context)
        assertNull(CrashShieldHandler.getLastCrashReport(context))
    }

    @Test
    fun `concor 2026 pyq bank contains 100 verified questions across all 5 sections and 14 flashcards`() {
        assertEquals(50, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.PROFESSIONAL_KNOWLEDGE).size)
        assertEquals(15, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.GENERAL_KNOWLEDGE).size)
        assertEquals(15, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.QUANTITATIVE_APTITUDE).size)
        assertEquals(10, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.ENGLISH_LANGUAGE).size)
        assertEquals(10, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.REASONING).size)

        val full = com.example.data.ConcorPyqCatalog.all100Questions
        assertEquals(100, full.size)
        full.forEach { q ->
            assertTrue("Question stem blank", q.question.isNotBlank())
            assertEquals("Expected 4 options for ${q.referenceTag}", 4, q.options.size)
            assertTrue("Invalid correctIndex for ${q.referenceTag}", q.correctIndex in q.options.indices)
            assertTrue("Explanation blank for ${q.referenceTag}", q.explanation.isNotBlank())
        }

        val coreDeck = com.example.data.StreakAndFlashcardEngine.buildCoreHrFlashcards(emptyList(), emptyMap())
        assertTrue(coreDeck.count { it.tag == "CONCOR PYQ" } == 14)
    }

    @Test
    fun `github update checker parses latest-apk release metadata and detects newer build`() {
        val sampleJson = """
            {
              "tag_name": "latest-apk",
              "name": "PSU Pulse — Latest Direct APK (Build #5)",
              "body": "**PSU Pulse v1.0.5 (Build #5)**\nSHA-256: `abc`",
              "published_at": "2026-12-02T09:00:00Z",
              "html_url": "https://github.com/Y900K/pss/releases/tag/latest-apk",
              "assets": [
                {
                  "name": "PSU-Pulse-Universal.apk",
                  "size": 34183577,
                  "browser_download_url": "https://github.com/Y900K/pss/releases/download/latest-apk/PSU-Pulse-Universal.apk"
                }
              ]
            }
        """.trimIndent()

        val newer = com.example.data.GitHubUpdateChecker.parseLatestReleaseJson(
            rawJson = sampleJson,
            currentVersionCode = 2,
            currentVersionLabel = "v1.0.2 (Build 2)"
        )
        assertTrue(newer.updateAvailable)
        assertEquals(5, newer.remoteBuildNumber)
        assertEquals("PSU-Pulse-Universal.apk", newer.apkAssetName)
        assertEquals("32.6 MB", com.example.data.GitHubUpdateChecker.formatSizeMb(newer.apkSizeBytes))

        val same = com.example.data.GitHubUpdateChecker.parseLatestReleaseJson(
            rawJson = sampleJson,
            currentVersionCode = 5,
            currentVersionLabel = "v1.0.5 (Build 5)"
        )
        assertFalse(same.updateAvailable)
    }

    @Test
    fun `gemini rest client extracts candidate text cleanly`() {
        val sampleResponse = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "{\"status\":\"ok\"}" }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
        val extracted = com.example.data.GeminiRestClient.extractCandidateText(sampleResponse)
        assertEquals("{\"status\":\"ok\"}", extracted)
    }
}
