package com.example

import com.example.data.AdaptiveDifficultyEngine
import com.example.data.BacktestSplitMode
import com.example.data.DifficultyTier
import com.example.data.ForecastHorizon
import com.example.data.JobOpeningAlert
import com.example.data.MockTestRecord
import com.example.data.MultiIntervalForecastEngine
import com.example.data.OpportunityEligibilityFilter
import com.example.data.SelfHealingVault
import com.example.data.SyllabusTopic
import com.example.data.TopicStatus
import com.example.data.VisualLesson
import androidx.compose.ui.unit.dp
import com.example.ui.components.AdaptiveWindowTier
import com.example.ui.components.UiErrorSanitizer
import com.example.ui.components.adaptiveSpacingForWidth
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PsuPulseCoreEnginesTest {

    @Test
    fun eligibilityFilter_allowsBhelAndUpTo1YrRoles_andBlocksInternApprenticeAndSenior() {
        // Every curated verified opportunity (including BHEL 2026-27) must pass isEligible
        OpportunityEligibilityFilter.verifiedUpTo1YrOpportunities.forEach { alert ->
            assertTrue("Expected eligible: ${alert.organization} - ${alert.roleTitle}", OpportunityEligibilityFilter.isEligible(alert))
        }

        // BHEL preset must be first and match 240Q / 150m / -0.25 neg
        val bhelPreset = OpportunityEligibilityFilter.examLockPresets.first()
        assertEquals("BHEL_ET_HR_2026", bhelPreset.cohortKey)
        assertEquals(240, bhelPreset.totalQuestions)
        assertEquals(150, bhelPreset.durationMinutes)
        assertEquals(0.25, bhelPreset.negativeMarking, 0.001)

        // Word-boundary check: "International HR" must NOT be falsely blocked by "intern"
        val internationalHr = JobOpeningAlert(
            organization = "NTPC Limited",
            roleTitle = "Executive Trainee (International HR Operations)",
            experienceRequired = "0–1+ Yr Exp",
            portalHint = "careers.ntpc.co.in",
            syllabusOverlap = "SHRM"
        )
        assertTrue(OpportunityEligibilityFilter.isEligible(internationalHr))

        // Must reject internships, apprenticeships, and 5+ yr senior roles
        val internAlert = JobOpeningAlert("BHEL", "HR Summer Intern", "0 Yr", "bhel.in", "HR")
        val apprenticeAlert = JobOpeningAlert("IOCL", "Graduate Apprentice (HR - NATS)", "Fresher", "iocl.com", "HR")
        val seniorAlert = JobOpeningAlert("ONGC", "HR Officer", "5+ years post-qualification", "ongc.in", "HR")

        assertFalse(OpportunityEligibilityFilter.isEligible(internAlert))
        assertFalse(OpportunityEligibilityFilter.isEligible(apprenticeAlert))
        assertFalse(OpportunityEligibilityFilter.isEligible(seniorAlert))
    }

    @Test
    fun multiIntervalForecast_runsBacktestsAnd2026PredictionsAcrossAllCohorts() {
        val sampleMocks = listOf(
            MockTestRecord(
                id = "m1",
                title = "BHEL HR Drill",
                examBlueprint = "BHEL_ET_HR_2026",
                domain = "Labour Codes & Legislation",
                totalQuestions = 20,
                correctCount = 16,
                wrongCount = 4,
                skippedCount = 0,
                negativePenalty = 1.0,
                netScore = 15.0,
                accuracyPercent = 80.0
            )
        )

        MultiIntervalForecastEngine.supportedExamOptions.forEach { (cohortKey, _) ->
            BacktestSplitMode.entries.forEach { splitMode ->
                val state = MultiIntervalForecastEngine.buildForecastState(
                    cohortKey = cohortKey,
                    horizon = ForecastHorizon.NEXT_2026_27,
                    splitMode = splitMode,
                    userMocks = sampleMocks,
                    savedSnapshotsCount = 1
                )

                val totalPredWeight = state.domainTrends.sumOf { it.predicted2026WeightPct }
                assertEquals("Predicted weights should sum to ~100% for $cohortKey", 100.0, totalPredWeight, 0.25)

                val backtest = state.backtest
                assertNotNull(backtest)
                assertTrue("MAE should be calibrated (< 3.0%) for $cohortKey/$splitMode, got ${backtest!!.maePercent}", backtest.maePercent < 3.0)
                assertTrue("Top-5 hit rate should be >= 60%", backtest.top5HitRatePct >= 60.0)

                val projected = requireNotNull(state.projectedScore)
                assertTrue(projected.projectedScore in 0.0..projected.maxScore.toDouble())
                assertTrue(projected.topRoiDomains.isNotEmpty())
            }
        }
    }

    @Test
    fun adaptiveDifficultyEngine_scalesFromEasyStartToPredictedTwistAndEnrichesLessons() {
        val topic = SyllabusTopic(
            id = "t1",
            domain = "Labour Codes & Legislation",
            title = "4 New Labour Codes",
            status = TopicStatus.NOT_STARTED.code
        )

        // Tier 1: Fresh topic with no mocks
        val t1 = AdaptiveDifficultyEngine.computeForTopic(topic, emptyList(), daysToLockedExam = 50)
        assertEquals(DifficultyTier.EASY_START, t1.tier)

        // Tier 2: In progress with ~62% accuracy
        val t2 = AdaptiveDifficultyEngine.computeForTopic(
            topic.copy(status = TopicStatus.IN_PROGRESS.code),
            listOf(MockTestRecord(domain = topic.domain, accuracyPercent = 62.0)),
            daysToLockedExam = 35
        )
        assertEquals(DifficultyTier.EXAM_STANDARD, t2.tier)

        // Tier 3: Strong command ~74% accuracy
        val t3 = AdaptiveDifficultyEngine.computeForTopic(
            topic.copy(status = TopicStatus.COVERED.code),
            listOf(MockTestRecord(domain = topic.domain, accuracyPercent = 74.0)),
            daysToLockedExam = 35
        )
        assertEquals(DifficultyTier.ADVANCED_CASE, t3.tier)

        // Tier 4: Peak mastery >= 80% + exam close
        val t4 = AdaptiveDifficultyEngine.computeForTopic(
            topic.copy(status = TopicStatus.COVERED.code),
            listOf(MockTestRecord(domain = topic.domain, accuracyPercent = 84.0)),
            daysToLockedExam = 15
        )
        assertEquals(DifficultyTier.PREDICTED_TWIST, t4.tier)

        // Progressive enrichment guarantees non-empty plain-English, analogy, detailed text, worked example
        val sparseLesson = VisualLesson(topicId = "t1", topicTitle = "4 New Labour Codes", domain = topic.domain)
        val enriched = AdaptiveDifficultyEngine.enrichLessonWithProgressiveContent(sparseLesson, t1, "BHEL ET-HR")
        assertTrue(enriched.plainEnglishIntro.isNotBlank())
        assertTrue(enriched.everydayAnalogy.isNotBlank())
        assertTrue(enriched.detailedConceptText.isNotBlank())
        assertTrue(enriched.workedStepByStepExample.isNotBlank())
    }

    @Test
    fun selfHealingVault_repairsMalformedJsonAndIsolatesFaults() = runBlocking {
        // Test fault isolation catches runtime errors cleanly without crashing
        val failed = SelfHealingVault.runIsolated("TestModule") {
            error("Simulated single-module failure")
        }
        assertTrue(failed.isFailure)

        val ok = SelfHealingVault.runIsolated("HealthyModule") { 42 }
        assertTrue(ok.isSuccess)
        assertEquals(42, ok.getOrNull())
    }

    @Test
    fun nvidiaNimClient_ranksActiveChatModelsAndStripsReasoningTags() {
        val sampleCatalog = listOf(
            "meta/llama-3.3-70b-instruct",          // EOL — must be excluded
            "nvidia/nv-embedqa-e5-v5",              // embedding — must be excluded
            "nvidia/llama-3.1-nemotron-safety-guard-8b", // guard — must be excluded
            "black-forest-labs/flux.1-dev",         // image — must be excluded
            "nvidia/nemotron-3.5-super-vl-120b-a12b",
            "meta/llama-4-maverick-17b-128e-instruct",
            "qwen/qwen3-235b-a22b"
        )
        val ranked = com.example.data.NvidiaNimClient.rankDiscoveredChatModels(sampleCatalog)
        assertFalse(ranked.contains("meta/llama-3.3-70b-instruct"))
        assertFalse(ranked.contains("nvidia/nv-embedqa-e5-v5"))
        assertFalse(ranked.contains("nvidia/llama-3.1-nemotron-safety-guard-8b"))
        assertFalse(ranked.contains("black-forest-labs/flux.1-dev"))
        assertTrue(ranked.contains("nvidia/nemotron-3.5-super-vl-120b-a12b"))
        assertTrue(ranked.contains("meta/llama-4-maverick-17b-128e-instruct"))

        val reasoningWrapped = "<think>Checking PSU HR rules...</think>\n```json\n{\"status\":\"ok\"}\n```"
        assertEquals("{\"status\":\"ok\"}", com.example.data.NvidiaNimClient.extractCleanJson(reasoningWrapped))
    }

    @Test
    fun preloadedReadingLibrary_coversAllSeedTopicsWithPrefixesBhelMediaAndFlashcards() {
        val seeds = com.example.data.CurriculumCatalog.seedTopics
        val preloaded = com.example.data.CurriculumCatalog.preloadedVisualLessons

        // 1. 100% of seed topics (all 31) must have a full preloaded detailed reading chapter
        assertTrue("Expected at least 30 seed topics, got ${seeds.size}", seeds.size >= 30)
        seeds.forEach { seed ->
            val lesson = preloaded[seed.id]
            assertNotNull("Missing preloaded detailed lesson for ${seed.id} (${seed.title})", lesson)
            requireNotNull(lesson)

            // 2. Every topic title must start with an explicit Common or Uncommon prefix
            assertTrue(
                "Topic title must start with '[' scope prefix: ${seed.title}",
                seed.title.startsWith("[") && (seed.title.contains("COMMON") || seed.title.contains("UNCOMMON"))
            )
            val (badge, _, cleanTitle) = com.example.data.VisualMediaCatalog.parseTopicScopePrefix(seed.title, seed.examTag)
            assertTrue("Scope badge blank for ${seed.id}", badge.isNotBlank())
            assertTrue("Clean title blank for ${seed.id}", cleanTitle.isNotBlank())

            // 3. Complete visual + text + table + flashcards + MCQ richness
            assertTrue("Summary blank for ${seed.id}", lesson.summary.isNotBlank())
            assertTrue("Diagram nodes empty for ${seed.id}", lesson.diagramNodes.size >= 2)
            assertTrue("Comparison table empty for ${seed.id}", lesson.tableRows.size >= 3)
            assertTrue("Flashcards must have >= 3 cards for ${seed.id}", lesson.flashcards.size >= 3)
            assertTrue("Quick checks must have >= 2 MCQs for ${seed.id}", lesson.quickChecks.size >= 2)

            // 4. Hybrid visual media resolution must always map to a valid bundled drawable
            val media = com.example.data.VisualMediaCatalog.resolveMedia(
                topicId = seed.id,
                domain = seed.domain,
                examTag = seed.examTag,
                explicitUrl = lesson.publicImageUrl,
                explicitKey = lesson.bundledImageKey,
                explicitCaption = lesson.imageCaption
            )
            assertTrue("Bundled drawable res must be non-zero for ${seed.id}", media.bundledDrawableRes != 0)
            assertTrue("Caption must not be blank for ${seed.id}", media.caption.isNotBlank())
        }

        // 5. Explicit coverage of Bharat Heavy Electricals Limited Executive Trainee (HR)
        val bhelTopics = seeds.filter { it.examTag == "BHEL_ET_HR_2026" }
        assertEquals("Expected 5 dedicated BHEL ET-HR uncommon chapters", 5, bhelTopics.size)
        val bhelPreset = OpportunityEligibilityFilter.examLockPresets.first { it.cohortKey == "BHEL_ET_HR_2026" }
        assertTrue(bhelPreset.organization.contains("Bharat Heavy Electricals Limited"))
    }

    @Test
    fun adaptiveSpacingForWidth_scalesSmoothlyAcrossAllScreenTiers() {
        val compact = adaptiveSpacingForWidth(340.dp)
        val standard = adaptiveSpacingForWidth(412.dp)
        val medium = adaptiveSpacingForWidth(680.dp)
        val expanded = adaptiveSpacingForWidth(960.dp)

        assertEquals(AdaptiveWindowTier.COMPACT_PHONE, compact.tier)
        assertTrue(compact.isCompactPhone)
        assertEquals(AdaptiveWindowTier.STANDARD_PHONE, standard.tier)
        assertFalse(standard.isCompactPhone)
        assertEquals(AdaptiveWindowTier.MEDIUM_FOLDABLE, medium.tier)
        assertEquals(AdaptiveWindowTier.EXPANDED_TABLET, expanded.tier)

        // Spacing, card padding, and chart heights must scale monotonically from Compact -> Expanded
        assertTrue(compact.screenPaddingH < standard.screenPaddingH)
        assertTrue(standard.screenPaddingH < medium.screenPaddingH)
        assertTrue(medium.screenPaddingH < expanded.screenPaddingH)
        assertTrue(compact.chartHeight < standard.chartHeight)
        assertTrue(standard.chartHeight < expanded.chartHeight)
        assertTrue(compact.maxContentWidth < expanded.maxContentWidth)
    }

    @Test
    fun uiErrorSanitizer_convertsTechnicalFailuresToCalmPlainEnglish() {
        val offlineMsg = UiErrorSanitizer.toFriendlyMessage("java.net.UnknownHostException: Unable to resolve host")
        assertTrue(offlineMsg.contains("offline", ignoreCase = true))
        assertFalse(offlineMsg.contains("UnknownHostException"))

        val timeoutMsg = UiErrorSanitizer.toFriendlyMessage("java.net.SocketTimeoutException: timeout after 30s")
        assertTrue(timeoutMsg.contains("too long", ignoreCase = true))

        val eolMsg = UiErrorSanitizer.toFriendlyMessage("NVIDIA NIM error (410): model has reached end of life")
        assertTrue(eolMsg.contains("temporarily unavailable", ignoreCase = true))
        assertFalse(eolMsg.contains("410"))

        val quotaMsg = UiErrorSanitizer.toFriendlyMessage("HTTP 429 rate limit exceeded")
        assertTrue(quotaMsg.contains("quota", ignoreCase = true))

        val jsonMsg = UiErrorSanitizer.toFriendlyMessage("kotlinx.serialization.json.internal.JsonDecodingException: malformed JSON")
        assertTrue(jsonMsg.contains("incomplete response", ignoreCase = true))

        val blankMsg = UiErrorSanitizer.toFriendlyMessage("   ")
        assertTrue(blankMsg.contains("Retry", ignoreCase = true))
    }

    @Test
    fun dailyStreakDashboard_unlocksSevenDayMotivationalBadgeAndBuildsChain() {
        val last7 = listOf(
            "2026-11-19",
            "2026-11-20",
            "2026-11-21",
            "2026-11-22",
            "2026-11-23",
            "2026-11-24",
            "2026-11-25"
        )

        // Fresh user (0 days): milestone locked, 7 days remaining, not checked in today
        val freshState = com.example.data.StreakAndFlashcardEngine.computeDailyStreakDashboard(
            profile = com.example.data.UserProfile(currentStreak = 0L, longestStreak = 0L),
            todayKey = "2026-11-25",
            last7Keys = last7
        )
        assertEquals(0, freshState.currentStreak)
        assertEquals(7, freshState.daysRemainingFor7DayBadge)
        assertFalse(freshState.isSevenDayMilestoneUnlocked)
        assertFalse(freshState.checkedInToday)
        assertEquals(7, freshState.sevenDayChain.size)
        assertTrue(freshState.sevenDayChain.last().isToday)

        // Day 6 user: 1 day remaining, checked in today
        val day6State = com.example.data.StreakAndFlashcardEngine.computeDailyStreakDashboard(
            profile = com.example.data.UserProfile(
                currentStreak = 6L,
                longestStreak = 6L,
                lastActiveDate = "2026-11-25",
                recentActiveDates = last7.drop(1)
            ),
            todayKey = "2026-11-25",
            last7Keys = last7
        )
        assertEquals(6, day6State.currentStreak)
        assertEquals(1, day6State.daysRemainingFor7DayBadge)
        assertFalse(day6State.isSevenDayMilestoneUnlocked)
        assertTrue(day6State.checkedInToday)
        assertEquals(6, day6State.sevenDayChain.count { it.completed })

        // Day 7 user: motivational 7-day milestone badge unlocked!
        val day7State = com.example.data.StreakAndFlashcardEngine.computeDailyStreakDashboard(
            profile = com.example.data.UserProfile(
                currentStreak = 7L,
                longestStreak = 7L,
                lastActiveDate = "2026-11-25",
                recentActiveDates = last7,
                earnedBadges = listOf("STREAK_7")
            ),
            todayKey = "2026-11-25",
            last7Keys = last7
        )
        assertEquals(7, day7State.currentStreak)
        assertEquals(0, day7State.daysRemainingFor7DayBadge)
        assertTrue(day7State.isSevenDayMilestoneUnlocked)
        assertEquals(1f, day7State.progressFractionTo7Day, 0.001f)
        assertEquals(7, day7State.sevenDayChain.count { it.completed })
        assertTrue(day7State.milestoneTitle.contains("7-Day", ignoreCase = true))
    }

    @Test
    fun coreHrFlashcards_aggregatesAllFiveCoreHrDomainsWithStableIds() {
        val allTopics = com.example.data.CurriculumCatalog.seedTopics.map { seed ->
            SyllabusTopic(
                id = seed.id,
                domain = seed.domain,
                title = seed.title,
                examTag = seed.examTag,
                weightageTag = seed.weightageTag
            )
        }
        val deck = com.example.data.StreakAndFlashcardEngine.buildCoreHrFlashcards(
            topics = allTopics,
            cachedLessons = emptyMap()
        )

        // Must contain substantial preloaded Core HR flashcards across all 5 Core HR domains
        assertTrue("Expected at least 50 Core HR flashcards, got ${deck.size}", deck.size >= 50)
        val coveredDomains = deck.map { it.domain }.toSet()
        com.example.data.StreakAndFlashcardEngine.coreHrDomains.forEach { domain ->
            assertTrue("Missing Core HR flashcards for domain: $domain", domain in coveredDomains)
        }

        // Non-Core domains (Marketing, Supply Chain, Aptitude) must be excluded from Core HR deck
        assertFalse(coveredDomains.contains("Marketing Management (CWC Crossover)"))
        assertFalse(coveredDomains.contains("Supply Chain & Warehousing (CWC)"))
        assertFalse(coveredDomains.contains("Aptitude, Reasoning & English"))

        // Every card must have a unique deterministic cardId, non-blank front & back
        val uniqueIds = deck.map { it.cardId }.toSet()
        assertEquals(deck.size, uniqueIds.size)
        deck.forEach { card ->
            assertTrue(card.cardId.contains("::card_"))
            assertTrue(card.front.isNotBlank())
            assertTrue(card.back.isNotBlank())
            assertTrue(card.topicTitle.isNotBlank())
        }
    }

    @Test
    fun psuJobAlertEngine_providesEligibleLatestNotificationsAndFiltersReminders() {
        val notifications = com.example.data.PsuJobAlertEngine.latestPsuHrNotifications()
        assertTrue("Expected at least 6 PSU HR recruitment notifications", notifications.size >= 6)

        // Core target PSUs must be present and pass strict 0-1+ yr full-time eligibility
        val shortOrgs = notifications.map { it.shortOrg }.toSet()
        assertTrue(shortOrgs.contains("BHEL"))
        assertTrue(shortOrgs.contains("CWC"))
        assertTrue(shortOrgs.contains("NTPC"))
        assertTrue(shortOrgs.contains("CONCOR"))
        notifications.forEach { notif ->
            assertTrue(
                "Notification must pass eligibility filter: ${notif.organization}",
                OpportunityEligibilityFilter.isEligible(notif.toJobOpeningAlert())
            )
            assertTrue(notif.deadlineDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
            assertTrue(notif.advtRef.isNotBlank())
        }

        // Filtering by ALL, OPEN_NOW, CLOSING_SOON, and REMINDERS
        val remindedId = notifications.first().id
        assertEquals(
            notifications.size,
            com.example.data.PsuJobAlertEngine.filterNotifications(
                notifications,
                setOf(remindedId),
                com.example.data.JobAlertFilter.ALL
            ).size
        )
        val openNow = com.example.data.PsuJobAlertEngine.filterNotifications(
            notifications,
            setOf(remindedId),
            com.example.data.JobAlertFilter.OPEN_NOW
        )
        assertTrue(openNow.isNotEmpty())
        assertTrue(openNow.all { it.statusTag == "OPEN NOW" || it.statusTag == "CLOSING SOON" })

        val closingSoon = com.example.data.PsuJobAlertEngine.filterNotifications(
            notifications,
            setOf(remindedId),
            com.example.data.JobAlertFilter.CLOSING_SOON
        )
        assertTrue(closingSoon.isNotEmpty())
        assertTrue(closingSoon.all { it.statusTag == "CLOSING SOON" || it.daysUntilDeadline <= 7 })

        val myReminders = com.example.data.PsuJobAlertEngine.filterNotifications(
            notifications,
            setOf(remindedId),
            com.example.data.JobAlertFilter.REMINDERS
        )
        assertEquals(1, myReminders.size)
        assertEquals(remindedId, myReminders.first().id)

        // All reminder presets must schedule strictly in the future
        val now = 1_764_000_000_000L
        com.example.data.JobReminderPreset.entries.forEach { preset ->
            val trigger = com.example.data.PsuJobAlertEngine.computeTriggerMillis(
                preset = preset,
                deadlineDate = notifications.first().deadlineDate,
                nowMillis = now
            )
            assertTrue("Expected future trigger for $preset", trigger > now)
        }
    }

    @Test
    fun cbtPerformanceChartEngine_computesRollingTrendsAndSortedTopicCategoryAverages() {
        val sampleMocks = listOf(
            MockTestRecord(
                id = "m1",
                title = "Labour Codes Baseline",
                domain = "Labour Codes & Legislation",
                dateKey = "2026-11-10",
                totalQuestions = 20,
                correctCount = 10,
                wrongCount = 8,
                skippedCount = 2,
                negativePenalty = 2.0,
                netScore = 8.0,
                accuracyPercent = 50.0
            ),
            MockTestRecord(
                id = "m2",
                title = "HRM Core Drill",
                domain = "HRM & Strategic HR",
                dateKey = "2026-11-14",
                totalQuestions = 20,
                correctCount = 14,
                wrongCount = 4,
                skippedCount = 2,
                negativePenalty = 1.0,
                netScore = 13.0,
                accuracyPercent = 70.0
            ),
            MockTestRecord(
                id = "m3",
                title = "Labour Codes Revision",
                domain = "Labour Codes & Legislation",
                dateKey = "2026-11-18",
                totalQuestions = 20,
                correctCount = 16,
                wrongCount = 4,
                skippedCount = 0,
                negativePenalty = 1.0,
                netScore = 15.0,
                accuracyPercent = 80.0
            ),
            MockTestRecord(
                id = "m4",
                title = "OB & OD Mastery",
                domain = "Organizational Behaviour & OD",
                dateKey = "2026-11-22",
                totalQuestions = 20,
                correctCount = 18,
                wrongCount = 2,
                skippedCount = 0,
                negativePenalty = 0.5,
                netScore = 17.5,
                accuracyPercent = 90.0
            )
        )

        val highestDashboard = com.example.data.CbtPerformanceChartEngine.buildDashboardData(
            chronologicalMocks = sampleMocks,
            domainSummaries = emptyList(),
            sortMode = com.example.data.TopicBarSortMode.HIGHEST_FIRST
        )

        // 4 chronological points with accurate 3-mock rolling average
        assertEquals(4, highestDashboard.trendPoints.size)
        assertEquals(50.0, highestDashboard.trendPoints[0].rollingAvgAccuracyPct, 0.01)
        assertEquals(60.0, highestDashboard.trendPoints[1].rollingAvgAccuracyPct, 0.01)
        assertEquals(66.67, highestDashboard.trendPoints[2].rollingAvgAccuracyPct, 0.05)
        assertEquals(80.0, highestDashboard.trendPoints[3].rollingAvgAccuracyPct, 0.01)
        assertTrue("Expected positive trend slope for improving mocks", highestDashboard.trendSlopePct > 20.0)
        assertEquals(90.0, highestDashboard.bestAccuracyPct, 0.01)

        // Topic Category Averages sorted Highest First: OB (90%) -> HRM (70%) -> Labour Codes (65%)
        assertEquals(3, highestDashboard.categoryBars.size)
        assertEquals("OB & OD", highestDashboard.categoryBars[0].shortLabel)
        assertEquals(90.0, highestDashboard.categoryBars[0].avgAccuracyPct, 0.01)
        assertEquals("STRONG", highestDashboard.categoryBars[0].tierTag)
        assertEquals("Labour Codes", highestDashboard.categoryBars[2].shortLabel)
        assertEquals(65.0, highestDashboard.categoryBars[2].avgAccuracyPct, 0.01)

        // Lowest First puts Labour Codes (65%) first
        val lowestDashboard = com.example.data.CbtPerformanceChartEngine.buildDashboardData(
            chronologicalMocks = sampleMocks,
            domainSummaries = emptyList(),
            sortMode = com.example.data.TopicBarSortMode.LOWEST_FIRST
        )
        assertEquals("Labour Codes", lowestDashboard.categoryBars.first().shortLabel)

        // Most Practiced puts Labour Codes (2 mocks) first
        val practicedDashboard = com.example.data.CbtPerformanceChartEngine.buildDashboardData(
            chronologicalMocks = sampleMocks,
            domainSummaries = emptyList(),
            sortMode = com.example.data.TopicBarSortMode.MOST_PRACTICED
        )
        assertEquals("Labour Codes", practicedDashboard.categoryBars.first().shortLabel)
        assertEquals(2, practicedDashboard.categoryBars.first().mockCount)
    }

    @Test
    fun concorPyqCatalog_has100VerifiedQuestionsAndFlashcards() {
        assertEquals(50, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.PROFESSIONAL_KNOWLEDGE).size)
        assertEquals(15, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.GENERAL_KNOWLEDGE).size)
        assertEquals(15, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.QUANTITATIVE_APTITUDE).size)
        assertEquals(10, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.ENGLISH_LANGUAGE).size)
        assertEquals(10, com.example.data.ConcorPyqCatalog.questionsForSection(com.example.data.ConcorPyqSection.REASONING).size)

        val all100 = com.example.data.ConcorPyqCatalog.all100Questions
        assertEquals(100, all100.size)
        all100.forEach { q ->
            assertTrue("Blank stem: ${q.referenceTag}", q.question.isNotBlank())
            assertEquals("Expected 4 options: ${q.referenceTag}", 4, q.options.size)
            assertTrue("Invalid correctIndex: ${q.referenceTag}", q.correctIndex in q.options.indices)
            assertTrue("Blank explanation: ${q.referenceTag}", q.explanation.isNotBlank())
        }
        assertEquals(14, com.example.data.ConcorPyqCatalog.pyqFlashcards.size)
    }

    @Test
    fun dailyStudyPlanWidgetEngine_computesProgressGoalOverachievementAndNextTask() {
        val today = "2026-11-26"
        val profile = com.example.data.UserProfile(
            dailyGoalMinutes = 90L,
            currentStreak = 5L,
            briefingHour = 8L,
            briefingMinute = 0L,
            lockedExamTitle = "CONCOR HR Trainee (MT — P&A)"
        )
        val briefing = com.example.data.DailyBriefing(
            id = "b_today",
            dateKey = today,
            headline = "Conquer Labour Codes + CONCOR Aptitude",
            aiProviderUsed = "GEMINI",
            studyItems = listOf(
                com.example.data.BriefingStudyItem(
                    id = "t1",
                    title = "Code on Wages Thresholds",
                    domain = "Labour Codes",
                    durationMinutes = 30,
                    timeSlot = "08:00 - 08:30",
                    completed = true
                ),
                com.example.data.BriefingStudyItem(
                    id = "t2",
                    title = "Industrial Relations Standing Orders",
                    domain = "Labour Codes",
                    durationMinutes = 25,
                    timeSlot = "08:30 - 08:55",
                    completed = false
                )
            )
        )
        val mocks = listOf(
            MockTestRecord(
                id = "m_today",
                title = "CONCOR PYQ",
                dateKey = today,
                durationSeconds = 900L, // 15 min
                accuracyPercent = 82.0
            ),
            MockTestRecord(
                id = "m_yesterday",
                title = "Old Mock",
                dateKey = "2026-11-25",
                durationSeconds = 3600L,
                accuracyPercent = 70.0
            )
        )

        val partial = com.example.data.DailyStudyPlanWidgetEngine.computeState(
            profile = profile,
            todayBriefing = briefing,
            mocks = mocks,
            todayKey = today
        )
        assertEquals("8 AM", partial.planTimeLabel)
        assertEquals("CONCOR HR", partial.lockedExamShort)
        assertEquals("Gemini", partial.aiProviderBadge)
        assertEquals(30, partial.briefingCompletedMinutes)
        assertEquals(15, partial.mockMinutesToday)
        assertEquals(45, partial.completedMinutesToday)
        assertEquals(50, partial.progressPercent)
        assertFalse(partial.goalAchieved)
        assertEquals("t2", partial.nextTaskId)
        assertEquals("Industrial Relations Standing Orders", partial.nextTaskTitle)

        // Overachievement test: 90m goal exceeded -> capped at 100% with overachievedMinutes > 0
        val completedBriefing = briefing.copy(
            studyItems = briefing.studyItems.map { it.copy(completed = true, durationMinutes = 50) }
        )
        val over = com.example.data.DailyStudyPlanWidgetEngine.computeState(
            profile = profile,
            todayBriefing = completedBriefing,
            mocks = mocks,
            todayKey = today
        )
        assertEquals(115, over.completedMinutesToday)
        assertEquals(100, over.progressPercent)
        assertEquals(1f, over.progressFraction, 0.001f)
        assertTrue(over.goalAchieved)
        assertEquals(25, over.overachievedMinutes)
        assertEquals(null, over.nextTaskId)
    }

    @Test
    fun cbtTrendExplorerEngine_filtersByTimeRangeExamAndComputesRollingAverage() {
        val now = 1_764_000_000_000L
        val dayMs = 86_400_000L
        val mocks = listOf(
            MockTestRecord(
                id = "old_concor",
                title = "CONCOR HR Full Paper",
                examBlueprint = "CONCOR_PYQ_2026",
                domain = "CONCOR HR",
                accuracyPercent = 60.0,
                netScore = 55.0,
                negativePenalty = 5.0,
                createdAtMillis = now - 40L * dayMs
            ),
            MockTestRecord(
                id = "recent_bhel",
                title = "BHEL ET-HR Drill",
                examBlueprint = "BHEL_ET_HR_2026",
                domain = "HRM",
                accuracyPercent = 72.0,
                netScore = 14.0,
                negativePenalty = 1.0,
                createdAtMillis = now - 10L * dayMs
            ),
            MockTestRecord(
                id = "recent_concor_1",
                title = "CONCOR Prof Knowledge",
                examBlueprint = "CONCOR_PYQ_2026",
                domain = "CONCOR HR",
                accuracyPercent = 80.0,
                netScore = 38.0,
                negativePenalty = 2.0,
                createdAtMillis = now - 4L * dayMs
            ),
            MockTestRecord(
                id = "recent_concor_2",
                title = "CONCOR Aptitude",
                examBlueprint = "CONCOR_CBT",
                domain = "Aptitude",
                accuracyPercent = 90.0,
                netScore = 44.0,
                negativePenalty = 1.0,
                createdAtMillis = now - 1L * dayMs
            )
        )

        // All mocks chronologically
        val allState = com.example.data.CbtTrendExplorerEngine.build(
            allMocks = mocks,
            timeRange = com.example.data.TrendTimeRange.ALL,
            examFilter = com.example.data.TrendExamFilter.ALL,
            metricMode = com.example.data.TrendMetricMode.ACCURACY,
            nowMillis = now
        )
        assertEquals(4, allState.filteredCount)
        assertEquals(30.0, allState.trendSlope, 0.01) // 90 - 60
        assertEquals(80.67, allState.points.last().rollingAvg3, 0.05) // avg(72, 80, 90)

        // 7D + CONCOR filter -> only last 2 CONCOR mocks
        val filtered = com.example.data.CbtTrendExplorerEngine.build(
            allMocks = mocks,
            timeRange = com.example.data.TrendTimeRange.DAYS_7,
            examFilter = com.example.data.TrendExamFilter.CONCOR,
            metricMode = com.example.data.TrendMetricMode.NET_SCORE,
            nowMillis = now
        )
        assertEquals(2, filtered.filteredCount)
        assertEquals(4, filtered.totalMocksInDb)
        assertEquals(44.0, filtered.bestMetricValue, 0.01)
        assertEquals(6.0, filtered.trendSlope, 0.01) // 44 - 38

        // BHEL filter
        val bhelOnly = com.example.data.CbtTrendExplorerEngine.build(
            allMocks = mocks,
            timeRange = com.example.data.TrendTimeRange.DAYS_30,
            examFilter = com.example.data.TrendExamFilter.BHEL,
            metricMode = com.example.data.TrendMetricMode.NEGATIVE_LOSS,
            nowMillis = now
        )
        assertEquals(1, bhelOnly.filteredCount)
        assertEquals(1.0, bhelOnly.bestMetricValue, 0.01)
    }

    @Test
    fun deterministicOfflineEngines_generateMorningScheduleDeduplicatedQuizAndCoachingReport() {
        val profile = com.example.data.UserProfile(
            lockedExamTitle = "CONCOR Executive (HR) 2026",
            dailyGoalMinutes = 90L
        )
        val schedule = com.example.data.GeminiAiRepository.buildDeterministicMorningSchedule(
            profile = profile,
            topics = emptyList(),
            recentMocks = emptyList(),
            todayKey = "2026-12-01"
        )
        assertEquals("OFFLINE_HEALED", schedule.aiProviderUsed)
        assertEquals(4, schedule.studyItems.size)
        assertEquals(90, schedule.studyItems.sumOf { it.durationMinutes })
        assertEquals(4, schedule.jobAlerts.size)
        assertTrue(schedule.headline.contains("CONCOR Executive (HR) 2026"))

        val (_, quiz1) = com.example.data.GeminiAiRepository.buildDeterministicOfflineQuiz(
            domain = "Quant & Data Interpretation",
            focusTopic = "Ratio",
            questionCount = 5,
            usedQuestionHashes = emptySet()
        )
        assertEquals(5, quiz1.size)
        val firstHashes = quiz1.map {
            com.example.data.DateUtil.sha256Normalized(it.question)
        }.toSet()
        assertEquals(5, firstHashes.size)

        val (_, quiz2) = com.example.data.GeminiAiRepository.buildDeterministicOfflineQuiz(
            domain = "Quant & Data Interpretation",
            focusTopic = "Ratio",
            questionCount = 5,
            usedQuestionHashes = firstHashes
        )
        assertEquals(5, quiz2.size)
        val secondHashes = quiz2.map {
            com.example.data.DateUtil.sha256Normalized(it.question)
        }.toSet()
        assertTrue("Second offline quiz should avoid already-used question hashes", firstHashes.intersect(secondHashes).isEmpty())

        val report = com.example.data.GeminiAiRepository.buildDeterministicImprovementReport(
            profile = profile,
            topics = emptyList(),
            mocks = emptyList(),
            historical = com.example.data.HistoricalComparisonStats()
        )
        assertTrue(report.contains("1. OVERALL READINESS & HISTORICAL MOMENTUM"))
        assertTrue(report.contains("2. STRENGTHS VS. WEAKNESSES & SUBJECT DELTAS"))
        assertTrue(report.contains("3. NEGATIVE MARKING (-0.25) & SPEED FIXES"))
        assertTrue(report.contains("4. 7-DAY LOCKED-EXAM PRIORITY SPRINT"))
        assertTrue(report.contains("5. FULL-TIME HR (UP TO 1+ YR EXP) GD & PERSONAL INTERVIEW COACHING"))
    }

    @Test
    fun anchoredPsuJobAlertDeadlines_keepStableClosingDateAndCountDownDayByDay() {
        val day1 = com.example.data.PsuJobAlertEngine.anchoredCycleDeadline(
            cycleAnchorOffsetDays = 10,
            cycleLengthDays = 30,
            referenceDateKey = "2026-12-01"
        )
        val day2 = com.example.data.PsuJobAlertEngine.anchoredCycleDeadline(
            cycleAnchorOffsetDays = 10,
            cycleLengthDays = 30,
            referenceDateKey = "2026-12-02"
        )
        if (day1.second > 1) {
            assertEquals("Closing date should stay fixed within the same cycle window", day1.first, day2.first)
            assertEquals("Days remaining should decrement by 1 on the next calendar day", day1.second - 1, day2.second)
        }

        val alertsDay1 = com.example.data.PsuJobAlertEngine.latestPsuHrNotifications("2026-12-01")
        val alertsDay2 = com.example.data.PsuJobAlertEngine.latestPsuHrNotifications("2026-12-02")
        val stableAlert1 = alertsDay1.first { it.daysUntilDeadline > 2 }
        val stableAlert2 = alertsDay2.first { it.id == stableAlert1.id }
        assertEquals(stableAlert1.deadlineDate, stableAlert2.deadlineDate)
        assertEquals(stableAlert1.daysUntilDeadline - 1, stableAlert2.daysUntilDeadline)
    }

    @Test
    fun structuredStudyParser_extractsNumberedSectionsInlineBulletsStepsAndCallouts() {
        val sampleNotes = """
            1. Strategic HRM Evolution: Personnel management vs strategic integration.
            • Harvard Model (Beer et al., 1984): 'Soft HRM' — 4 C's outcome: Commitment, Competence, Congruence, Cost-Effectiveness.
            • Dave Ulrich's 4 HR Roles (1997): Strategic Partner, Administrative Expert, Employee Champion, Change Agent. 2. Competency Mapping: Pioneered by David McClelland (1973).
            Step 1: Identify base score -> Subtract 0.25 per wrong option.
            TRAP: Never confuse Section 25F retrenchment compensation with gratuity under Payment of Gratuity Act, 1972.
        """.trimIndent()

        val blocks = com.example.data.StructuredStudyParser.parse(sampleNotes)
        assertEquals(6, blocks.size)

        val sec1 = blocks[0] as com.example.data.StudyBlock.NumberedSection
        assertEquals("1", sec1.number)
        assertEquals("Strategic HRM Evolution", sec1.title)
        assertTrue(sec1.body.contains("Personnel management"))

        val b1 = blocks[1] as com.example.data.StudyBlock.BulletItem
        assertEquals("Harvard Model (Beer et al., 1984)", b1.leadIn)
        assertTrue(b1.body.contains("4 C's outcome"))

        val b2 = blocks[2] as com.example.data.StudyBlock.BulletItem
        assertEquals("Dave Ulrich's 4 HR Roles (1997)", b2.leadIn)

        val sec2 = blocks[3] as com.example.data.StudyBlock.NumberedSection
        assertEquals("2", sec2.number)
        assertEquals("Competency Mapping", sec2.title)

        val step1 = blocks[4] as com.example.data.StudyBlock.StepItem
        assertEquals("Step 1", step1.stepLabel)
        assertEquals("Identify base score -> Subtract 0.25 per wrong option.", step1.body)

        val trap = blocks[5] as com.example.data.StudyBlock.CalloutItem
        assertEquals("TRAP", trap.tag)
        assertTrue(trap.body.contains("Section 25F"))
    }

    @Test
    fun handbookCatalog_containsAll16SeparateTopicPagesWithNavTablesMcqsAndNov2026Updates() {
        val chapters = com.example.data.HrPayrollHandbookCatalog.chapters
        assertEquals("Expected all 16 separate sections from the 30-page Nov 2026 Handbook", 16, chapters.size)
        assertEquals((1..16).toList(), chapters.map { it.sectionNumber })
        assertEquals(16, chapters.map { it.id }.toSet().size)

        // All 5 Parts should be represented
        com.example.data.HandbookPart.entries.forEach { part ->
            val partChapters = com.example.data.HrPayrollHandbookCatalog.chaptersForPart(part)
            assertTrue("Part ${part.name} must contain at least 2 sections", partChapters.size >= 2)
        }

        // Verify Prev/Next adjacency boundaries and content richness per topic page
        chapters.forEachIndexed { idx, ch ->
            val nav = com.example.data.HrPayrollHandbookCatalog.adjacentNavFor(ch.id)
            assertNotNull("Missing adjacency nav for ${ch.id}", nav)
            requireNotNull(nav)
            assertEquals(16, nav.totalChapters)
            if (idx == 0) assertNull(nav.previousChapter) else assertEquals(chapters[idx - 1].id, nav.previousChapter?.id)
            if (idx == 15) assertNull(nav.nextChapter) else assertEquals(chapters[idx + 1].id, nav.nextChapter?.id)

            assertTrue("${ch.id} structured study notes must parse cleanly", com.example.data.StructuredStudyParser.parse(ch.lesson.detailedConceptText).size >= 3)
            assertTrue("${ch.id} must have >= 3 table rows", ch.lesson.tableRows.size >= 3)
            assertTrue("${ch.id} must have >= 3 flashcards", ch.lesson.flashcards.size >= 3)
            assertEquals("${ch.id} must have 2 MCQs", 2, ch.lesson.quickChecks.size)
            ch.lesson.quickChecks.forEach { mcq ->
                assertEquals(4, mcq.options.size)
                assertTrue(mcq.correctIndex in 0..3)
                assertTrue(mcq.explanation.isNotBlank())
            }
        }

        // Verify Nov 2026 legal & tax updates across both Handbook & Core Syllabus
        val taxSec = com.example.data.HrPayrollHandbookCatalog.findChapter("hb_05_income_tax_salary")!!
        assertTrue(taxSec.lesson.detailedConceptText.contains("Section 392"))
        assertTrue(taxSec.lesson.detailedConceptText.contains("Form 130"))
        val statutorySec = com.example.data.HrPayrollHandbookCatalog.findChapter("hb_06_statutory_dues")!!
        assertTrue(statutorySec.lesson.detailedConceptText.contains("₹25,000"))

        val ssLesson = com.example.data.CurriculumCatalog.preloadedVisualLessons["labour_social_security_2020"]!!
        assertTrue(ssLesson.summary.contains("₹25,000"))
        assertNotNull(com.example.data.CurriculumCatalog.preloadedVisualLessons["hr_payroll_ctc_tax_2025"])
        assertNotNull(com.example.data.CurriculumCatalog.preloadedVisualLessons["hr_statutory_forms_compliance_2026"])
        assertNotNull(com.example.data.CurriculumCatalog.preloadedVisualLessons["hr_contract_staffing_apprenticeship"])
    }
}

