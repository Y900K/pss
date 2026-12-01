package com.example.data

import kotlin.math.roundToInt

/**
 * Auto-Advancing Progressive Difficulty & Visual-Text Pedagogical Engine.
 *
 * Automatically computes each topic/domain's active mastery tier (Tier 1 Easy Start →
 * Tier 2 Exam Standard → Tier 3 Advanced Case → Tier 4 2026–27 Predicted Twist) from:
 *   1. User's rolling mock accuracy in that domain
 *   2. Topic coverage status & revision count
 *   3. Days remaining until the locked target PSU exam
 *
 * Also enriches any VisualLesson (preloaded, cached, or AI-generated) with structured
 * plain-English intuition, everyday analogies, detailed concept text, and step-by-step
 * worked examples so every chapter is easy to start and scales smoothly with mastery.
 */
object AdaptiveDifficultyEngine {

    fun computeForTopic(
        topic: SyllabusTopic,
        mocks: List<MockTestRecord>,
        daysToLockedExam: Int?
    ): AdaptiveDifficultyProfile {
        val domainMocks = mocks.filter { it.domain.equals(topic.domain, ignoreCase = true) }
        val domainAcc = if (domainMocks.isNotEmpty()) {
            domainMocks.map { it.accuracyPercent }.average()
        } else null

        val isCovered = topic.status == TopicStatus.COVERED.code
        val isNeedsRevision = topic.status == TopicStatus.NEEDS_REVISION.code
        val isUntouched = topic.status == TopicStatus.NOT_STARTED.code && domainMocks.isEmpty()

        val (tier, reason, progress) = when {
            isUntouched -> Triple(
                DifficultyTier.EASY_START,
                "Fresh topic — starting gently with plain-English intuition & visual flow",
                0.2f
            )
            isNeedsRevision && (domainAcc == null || domainAcc < 58.0) -> Triple(
                DifficultyTier.EASY_START,
                "Weak area (${domainAcc?.roundToInt() ?: 0}% acc) — reinforcing core fundamentals first",
                0.35f
            )
            (domainAcc != null && domainAcc >= 80.0 && (isCovered || (daysToLockedExam != null && daysToLockedExam <= 25))) -> Triple(
                DifficultyTier.PREDICTED_TWIST,
                "Peak mastery (${domainAcc.roundToInt()}% acc${daysToLockedExam?.let { ", ${it}d left" } ?: ""}) — 2026–27 predicted twists",
                1.0f
            )
            (domainAcc != null && domainAcc >= 70.0) || (isCovered && topic.revisionCount >= 2L) -> Triple(
                DifficultyTier.ADVANCED_CASE,
                "Strong command (${domainAcc?.roundToInt() ?: 72}% acc) — scaling up to PSU caselets & numericals",
                0.78f
            )
            (domainAcc != null && domainAcc >= 55.0) || topic.status == TopicStatus.IN_PROGRESS.code || isCovered || (daysToLockedExam != null && daysToLockedExam <= 30) -> Triple(
                DifficultyTier.EXAM_STANDARD,
                buildString {
                    append("Building CBT speed")
                    if (domainAcc != null) append(" (${domainAcc.roundToInt()}% acc)")
                    if (daysToLockedExam != null && daysToLockedExam >= 0) append(" • ${daysToLockedExam}d to exam")
                },
                0.55f
            )
            else -> Triple(
                DifficultyTier.EASY_START,
                "Easy Start foundation — complete Quick Check to unlock Tier 2 CBT depth",
                0.28f
            )
        }

        return AdaptiveDifficultyProfile(
            tier = tier,
            reason = reason,
            domainAvgAccuracy = domainAcc,
            daysToExam = daysToLockedExam,
            progressToNextTier = progress
        )
    }

    fun computeForDomain(
        domain: String,
        topics: List<SyllabusTopic>,
        mocks: List<MockTestRecord>,
        daysToLockedExam: Int?
    ): AdaptiveDifficultyProfile {
        val domainMocks = mocks.filter { it.domain.equals(domain, ignoreCase = true) }
        val domainTopics = topics.filter { it.domain.equals(domain, ignoreCase = true) }
        val coveredRatio = if (domainTopics.isEmpty()) 0.0
        else domainTopics.count { it.status == TopicStatus.COVERED.code }.toDouble() / domainTopics.size
        val domainAcc = if (domainMocks.isNotEmpty()) domainMocks.map { it.accuracyPercent }.average() else null

        val (tier, reason, progress) = when {
            domainMocks.isEmpty() && coveredRatio < 0.25 -> Triple(
                DifficultyTier.EASY_START,
                "Auto Tier 1 (Easy Start) — No mocks yet in $domain; build clean fundamentals first",
                0.25f
            )
            domainAcc != null && domainAcc < 55.0 -> Triple(
                DifficultyTier.EASY_START,
                "Auto Tier 1 (Easy Start) — ${domainAcc.roundToInt()}% avg accuracy; stabilize core concepts before traps",
                0.35f
            )
            domainAcc != null && domainAcc >= 78.0 && (daysToLockedExam == null || daysToLockedExam <= 45) -> Triple(
                DifficultyTier.PREDICTED_TWIST,
                "Auto Tier 4 (2026–27 Twist) — ${domainAcc.roundToInt()}% avg accuracy${daysToLockedExam?.let { " • ${it}d left" } ?: ""}",
                1.0f
            )
            (domainAcc != null && domainAcc >= 68.0) || coveredRatio >= 0.70 -> Triple(
                DifficultyTier.ADVANCED_CASE,
                "Auto Tier 3 (Advanced Case) — ${domainAcc?.roundToInt() ?: 70}% acc • ${(coveredRatio * 100).roundToInt()}% syllabus covered",
                0.76f
            )
            else -> Triple(
                DifficultyTier.EXAM_STANDARD,
                "Auto Tier 2 (Exam Standard) — ${domainAcc?.roundToInt() ?: 60}% acc${daysToLockedExam?.let { " • ${it}d left" } ?: ""}",
                0.55f
            )
        }

        return AdaptiveDifficultyProfile(
            tier = tier,
            reason = reason,
            domainAvgAccuracy = domainAcc,
            daysToExam = daysToLockedExam,
            progressToNextTier = progress
        )
    }

    /**
     * Ensures every VisualLesson always provides a clear Easy-Start plain-English intro,
     * everyday analogy, detailed concept explanation, and step-by-step worked walkthrough
     * (never leaving a blank section even for older cached or offline preloaded cards).
     */
    fun enrichLessonWithProgressiveContent(
        lesson: VisualLesson,
        adaptiveProfile: AdaptiveDifficultyProfile,
        lockedExamTitle: String
    ): VisualLesson {
        val intro = lesson.plainEnglishIntro.ifBlank {
            "Start Simple: Think of '${lesson.topicTitle}' as a clear decision toolkit that PSU HR & Management officers use every day. Master the 3–4 core rules in the diagram below first, then layer on exact statutory numbers and exam traps."
        }
        val analogy = lesson.everydayAnalogy.ifBlank {
            when {
                lesson.domain.contains("Labour", true) ->
                    "Everyday Analogy: Just like traffic signals set clear speed limits and lane rules so everyone drives safely without conflict, Indian Labour Codes set uniform wage, safety, and dispute rules across factories and PSUs."
                lesson.domain.contains("Industrial", true) ->
                    "Everyday Analogy: Industrial Relations works like a structured cricket umpire + captain dialogue — clear standing rules, recognized team captains (51% sole union), and escalation steps before any match stops."
                lesson.domain.contains("Supply Chain", true) || lesson.domain.contains("Warehousing", true) ->
                    "Everyday Analogy: Managing a warehouse is like stocking your kitchen pantry — order too late and you run out (stockout), order too much at once and groceries spoil (holding cost). EOQ finds the exact sweet spot."
                lesson.domain.contains("Marketing", true) ->
                    "Everyday Analogy: STP & 7Ps work like opening a specialty cafe — decide who your customers are (Segment/Target), what makes you memorable (Position), and align people, process, and physical space."
                lesson.domain.contains("Quant", true) || lesson.domain.contains("Reasoning", true) ->
                    "Everyday Analogy: CBT Aptitude is a speed-sorting relay — spot the ratio or pattern in 10 seconds, eliminate impossible options first, and skip time-traps to protect your -0.25 negative marking budget."
                else ->
                    "Everyday Analogy: Every HR framework turns messy people decisions (hiring, appraisal, pay, or leadership) into repeatable, fair scorecards that stand up to PSU audit and employee scrutiny."
            }
        }
        val detailedText = lesson.detailedConceptText.ifBlank {
            buildString {
                appendLine("Step-by-Step Deep Breakdown (${adaptiveProfile.tier.fullLabel}):")
                if (lesson.summary.isNotBlank()) {
                    appendLine("• Core Principle: ${lesson.summary}")
                }
                if (lesson.diagramNodes.isNotEmpty()) {
                    appendLine("• How the Pieces Connect: ${lesson.diagramNodes.take(3).joinToString(" → ")}")
                }
                append("• Why $lockedExamTitle Tests This: Examiners routinely convert these rules into numerical threshold questions, pair-matching tables, and scenario caselets with -0.25 negative marking.")
            }
        }
        val workedExample = lesson.workedStepByStepExample.ifBlank {
            buildString {
                appendLine("Worked Walkthrough (${adaptiveProfile.tier.shortLabel}):")
                appendLine("Step 1 — Identify the trigger/threshold in the question stem (employee headcount, service years, or formula variable).")
                appendLine("Step 2 — Map it to the quick-scan table above (${lesson.tableRows.firstOrNull()?.replace("|", " → ") ?: "apply the primary rule first"}).")
                append("Step 3 — Cross-check against the Exam Traps box to eliminate the classic -0.25 distractor before locking your option.")
            }
        }

        val media = VisualMediaCatalog.resolveMedia(
            topicId = lesson.topicId,
            domain = lesson.domain,
            explicitUrl = lesson.publicImageUrl,
            explicitKey = lesson.bundledImageKey,
            explicitCaption = lesson.imageCaption
        )
        val enrichedBase = lesson.copy(
            difficultyTier = maxOf(lesson.difficultyTier, adaptiveProfile.tier.level),
            plainEnglishIntro = intro,
            everydayAnalogy = analogy,
            detailedConceptText = detailedText,
            workedStepByStepExample = workedExample,
            publicImageUrl = media.publicImageUrl,
            bundledImageKey = media.bundledImageKey,
            imageCaption = media.caption
        )
        return enrichedBase.copy(
            flashcards = PreloadedStudyPacks.resolveFlashcardsFor(enrichedBase)
        )
    }
}
