package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "DualAiOrchestrator"
private const val GEMINI_MODEL = "gemini-3.8-flash"

/**
 * Dual-AI Orchestrator:
 * - PRIMARY: Gemini (gemini-3.8-flash) via Firebase AI Logic + App Check (zero API key needed).
 * - OPTIONAL REST FALLBACK: Direct Gemini REST via BuildConfig.GEMINI_API_KEY when configured.
 * - AUTOMATIC FALLBACK: Self-healing NVIDIA NIM (active Nemotron/Llama + live /v1/models discovery) via BuildConfig.NVIDIA_API_KEY.
 * Enforces strict anti-repetition prompts/filtering and up-to-1+ yr full-time eligibility rules.
 */
class GeminiAiRepository(
    private val nvidiaClient: NvidiaNimClient = NvidiaNimClient(),
    private val geminiRestClient: GeminiRestClient = GeminiRestClient()
) {

    // 1. Dynamic Time-Blocked Morning 8:00 AM Schedule & 0-1+ Yr Full-Time Job Alerts
    private val briefingModel by lazy {
        val studyItemSchema = Schema.obj(
            properties = mapOf(
                "id" to Schema.string(description = "Short unique slug id"),
                "title" to Schema.string(description = "Specific study or revision topic title"),
                "domain" to Schema.string(description = "Matching PSU syllabus domain"),
                "kind" to Schema.enumeration(
                    values = listOf("NEW", "WEAK_AREA", "REVISION"),
                    description = "NEW for uncovered topic, WEAK_AREA for low-accuracy mock topic, REVISION for spaced recall"
                ),
                "timeSlot" to Schema.string(description = "Time block e.g. 08:00 - 08:20"),
                "durationMinutes" to Schema.integer(description = "Block duration in minutes"),
                "reasonTag" to Schema.string(description = "Short 2-4 word rationale e.g. Weak Mock Area, Locked Exam Core, Spaced Recall")
            )
        )
        val jobAlertSchema = Schema.obj(
            properties = mapOf(
                "organization" to Schema.string(description = "Indian PSU / Govt body"),
                "roleTitle" to Schema.string(description = "Full-time HR / Management Trainee / Officer role (NEVER internship or apprentice)"),
                "experienceRequired" to Schema.string(description = "Up to 1+ Yr Exp / 0-1+ Yr Full-Time (NEVER >2 yrs, NEVER intern/apprentice)"),
                "portalHint" to Schema.string(description = "Official career portal domain"),
                "syllabusOverlap" to Schema.string(description = "Overlap with locked exam syllabus")
            )
        )
        val briefingSchema = Schema.obj(
            properties = mapOf(
                "headline" to Schema.string(description = "Punchy 8 AM dynamic study plan headline"),
                "motivationTip" to Schema.string(description = "Actionable daily execution tip"),
                "studyItems" to Schema.array(
                    items = studyItemSchema,
                    description = "5 time-blocked study tasks totaling the candidate's dailyGoalMinutes: 2-3 NEW locked-exam topics + 2-3 WEAK_AREA/REVISION items"
                ),
                "jobAlerts" to Schema.array(
                    items = jobAlertSchema,
                    description = "4 regular full-time Indian PSU HR / MT opportunities eligible for up to 1+ year experience ONLY (strictly exclude internships and apprenticeships)"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = briefingSchema
            }
        )
    }

    // 2. Exam Lock Syllabus Generator
    private val examSyllabusModel by lazy {
        val topicSchema = Schema.obj(
            properties = mapOf(
                "domain" to Schema.string(description = "Core subject domain name"),
                "title" to Schema.string(description = "Specific high-yield chapter title tailored to the locked exam"),
                "weightageTag" to Schema.enumeration(values = listOf("HIGH", "CORE", "MEDIUM"))
            )
        )
        val syllabusSchema = Schema.obj(
            properties = mapOf(
                "topics" to Schema.array(items = topicSchema, description = "10 to 12 deduplicated high-yield syllabus chapters")
            )
        )
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = syllabusSchema
            }
        )
    }

    // 3. Visualized Reading Material Lesson Builder
    private val visualLessonModel by lazy {
        val quickCheckSchema = Schema.obj(
            properties = mapOf(
                "question" to Schema.string(description = "PSU CBT style multiple choice question"),
                "options" to Schema.array(items = Schema.string(), description = "Exactly 4 concise options"),
                "correctIndex" to Schema.integer(description = "Zero-based index 0 to 3"),
                "explanation" to Schema.string(description = "Authoritative explanation with section/model citation")
            )
        )
        val lessonSchema = Schema.obj(
            properties = mapOf(
                "plainEnglishIntro" to Schema.string(description = "Warm, super-clear 2-3 sentence Easy-Start explanation anyone can understand immediately"),
                "everydayAnalogy" to Schema.string(description = "Relatable real-life analogy that makes the concept click instantly"),
                "summary" to Schema.string(description = "Executive overview tailored to the locked PSU exam"),
                "detailedConceptText" to Schema.string(description = "Comprehensive structured plain-text concept notes with numbered points, legal sections/models, and depth matching the active difficulty tier"),
                "diagramTitle" to Schema.string(description = "Title of visual concept diagram"),
                "diagramType" to Schema.enumeration(values = listOf("FLOW", "COMPARE", "MATRIX")),
                "diagramNodes" to Schema.array(items = Schema.string(), description = "4 to 6 crisp structured visual diagram nodes"),
                "tableHeaders" to Schema.array(items = Schema.string(), description = "3 column headers"),
                "tableRows" to Schema.array(items = Schema.string(), description = "4 to 6 rows formatted as 'Col1|Col2|Col3'"),
                "workedStepByStepExample" to Schema.string(description = "Step-by-step solved numerical or scenario question walkthrough (Step 1, Step 2, Step 3)"),
                "psuExampleTitle" to Schema.string(description = "Real-world PSU workplace scenario title"),
                "psuExampleBody" to Schema.string(description = "Concrete practical scenario inside the locked PSU / HR workplace"),
                "formulasAndMnemonics" to Schema.array(items = Schema.string(), description = "2 to 4 formulas, statutory numbers, or mnemonics"),
                "examTraps" to Schema.array(items = Schema.string(), description = "2 to 4 'TRAP:' callouts"),
                "quickChecks" to Schema.array(items = quickCheckSchema, description = "Exactly 2 comprehension MCQs")
            )
        )
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = lessonSchema
            }
        )
    }

    // 4. Anti-Repetition CBT Quiz Generator
    private val quizModel by lazy {
        val questionSchema = Schema.obj(
            properties = mapOf(
                "question" to Schema.string(description = "Fresh, non-repeated exam-standard MCQ stem"),
                "options" to Schema.array(items = Schema.string(), description = "Exactly 4 distinct options"),
                "correctIndex" to Schema.integer(description = "0 to 3"),
                "explanation" to Schema.string(description = "Detailed explanation citing Act/section, theorist, or formula"),
                "referenceTag" to Schema.string(description = "Short reference tag"),
                "subTopic" to Schema.string(description = "Specific sub-topic name for weak-area tracking")
            )
        )
        val quizSchema = Schema.obj(
            properties = mapOf(
                "quizTitle" to Schema.string(description = "Descriptive CBT drill title"),
                "questions" to Schema.array(items = questionSchema)
            )
        )
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    // 5. Plain / Streaming Gemini Model
    private val textModel by lazy {
        Firebase.ai.generativeModel(modelName = GEMINI_MODEL)
    }

    // --- Helper: Gemini Primary -> NVIDIA Automatic Fallback ---

    private suspend fun executeJsonWithFallback(
        geminiCall: suspend () -> String,
        nvidiaSystem: String,
        nvidiaPrompt: String
    ): Pair<String, String> {
        var geminiError: Exception? = null
        try {
            val raw = withTimeout(55_000L) { geminiCall() }
            if (raw.isNotBlank()) {
                return raw to "GEMINI"
            }
            geminiError = IllegalStateException("Gemini returned empty response.")
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.w(TAG, "Gemini timed out; attempting automatic NVIDIA NIM fallback...")
                geminiError = e
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(TAG, "Gemini call failed (${e.message}); attempting automatic NVIDIA NIM fallback...")
            geminiError = e
        }

        if (geminiRestClient.isConfigured()) {
            try {
                val restRaw = withTimeout(55_000L) {
                    geminiRestClient.generateJson(nvidiaSystem, nvidiaPrompt)
                }
                if (restRaw.isNotBlank()) {
                    return restRaw to "GEMINI_REST"
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                Log.w(TAG, "Gemini REST fallback timed out; trying NVIDIA NIM...")
            } catch (e: Exception) {
                Log.w(TAG, "Gemini REST fallback failed (${e.message}); trying NVIDIA NIM...")
            }
        }

        if (!nvidiaClient.isConfigured()) {
            throw IllegalStateException(
                "Gemini failed (${geminiError.localizedMessage ?: "unavailable"}) and NVIDIA_API_KEY is not configured in Secrets for fallback."
            )
        }

        return try {
            val nvidiaRaw = withTimeout(55_000L) {
                nvidiaClient.generateJson(nvidiaSystem, nvidiaPrompt)
            }
            nvidiaRaw to "NVIDIA_NIM"
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                throw IllegalStateException("Both Gemini and NVIDIA NIM fallback timed out. Please retry.")
            }
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "NVIDIA fallback also failed: ${e.message}")
            throw IllegalStateException(
                "Primary Gemini failed and NVIDIA fallback failed: ${e.localizedMessage ?: "Please check network & Secrets."}"
            )
        }
    }

    // --- 1. Personalized Dynamic Morning Study Schedule (Gemini -> NVIDIA -> Deterministic Offline Engine) ---

    suspend fun generateDynamicMorningSchedule(
        profile: UserProfile,
        topics: List<SyllabusTopic>,
        recentMocks: List<MockTestRecord>,
        appliedExams: List<AppliedExam>,
        recentAssignedTitles14d: List<String>
    ): AiResult<DailyBriefing> {
        val domainAcc = recentMocks.groupBy { it.domain }.mapValues { (_, list) ->
            list.map { it.accuracyPercent }.average()
        }
        val weakDomains = domainAcc.entries.filter { it.value < 65.0 }.sortedBy { it.value }
            .map { "${it.key} (${String.format("%.0f", it.value)}% acc)" }
        val weakTopicsFromMocks = recentMocks.flatMap { it.weakTopics }.distinct().take(6)
        val flaggedWeakTopics = topics.filter { it.status == TopicStatus.NEEDS_REVISION.code }
            .map { "${it.domain}: ${it.title}" }
        val coveredForSpacedRecall = topics.filter {
            it.status == TopicStatus.COVERED.code && it.lastStudiedDate != DateUtil.todayKey()
        }.sortedBy { it.lastStudiedDate }.take(6).map { "${it.domain}: ${it.title}" }
        val uncoveredNewTopics = topics.filter {
            it.status == TopicStatus.NOT_STARTED.code || it.status == TopicStatus.IN_PROGRESS.code
        }.filter { t -> recentAssignedTitles14d.none { prev -> prev.equals(t.title, ignoreCase = true) } }
            .take(10).map { "${it.examTag} | ${it.domain}: ${it.title}" }

        val startHour = String.format("%02d:%02d", profile.briefingHour, profile.briefingMinute)
        val examsSummary = appliedExams.joinToString("; ") {
            "${it.organization} ${it.postTitle} [${if (it.locked) "LOCKED" else it.stage}, Date: ${it.examDate}]"
        }

        val prompt = """
            You are an expert Indian PSU HR exam strategist creating a personalized dynamic morning study schedule for ${DateUtil.todayKey()}.
            Candidate Profile:
            - Name: ${profile.fullName}
            - Locked Primary Exam: ${profile.lockedExamTitle} (${profile.lockedExamPattern})
            - Experience: UP TO 1+ YEAR FULL-TIME HR EXPERIENCE (internships & apprenticeships ALREADY DONE — STRICTLY EXCLUDE ALL internships, apprenticeships, NATS/NAPS, GAT, and 3+ yr senior posts!)
            - Daily Study Budget: ${profile.dailyGoalMinutes} minutes starting at $startHour | Streak: ${profile.currentStreak} days
            - Applied Exams: $examsSummary
            - Weak Mock Domains (<65% acc): ${weakDomains.joinToString(" | ").ifBlank { "No weak mocks yet — prioritize locked exam differentiators" }}
            - Weak Sub-Topics from Recent Mocks: ${weakTopicsFromMocks.joinToString(" | ").ifBlank { "None yet" }}
            - Flagged Weak Syllabus Topics: ${flaggedWeakTopics.joinToString(" | ").ifBlank { "None yet" }}
            - Covered Topics Ready for Spaced Revision: ${coveredForSpacedRecall.joinToString(" | ").ifBlank { "None yet" }}
            - Fresh Uncovered Syllabus Topics: ${uncoveredNewTopics.joinToString(" | ")}
            - DO NOT REPEAT THESE RECENTLY ASSIGNED TOPICS FROM PAST 14 DAYS: ${recentAssignedTitles14d.take(16).joinToString(" | ").ifBlank { "None" }}

            Output strict JSON with keys: headline, motivationTip, studyItems (array of 5 objects: id, title, domain, kind [NEW|WEAK_AREA|REVISION], timeSlot, durationMinutes, reasonTag), jobAlerts (array of 4 objects: organization, roleTitle, experienceRequired, portalHint, syllabusOverlap).
            Rules:
            1. Time-block the 5 studyItems sequentially starting from $startHour so their durationMinutes sum roughly to ${profile.dailyGoalMinutes} mins. Mix 2–3 NEW locked-exam topics + 2–3 WEAK_AREA/REVISION items. Never repeat any title in the 14-day exclusion list.
            2. Every jobAlert MUST be a regular full-time PSU/Govt HR or Management Trainee role accepting candidates with UP TO 1+ year experience (0–1+ / 0–2 yrs). NEVER include internships, apprenticeships, NATS/NAPS, or 3+ year roles.
        """.trimIndent()

        val nvidiaSystem = "You are a strict JSON API for Indian PSU HR exam planning. Return ONLY valid JSON with keys: headline, motivationTip, studyItems, jobAlerts. Strictly exclude internships, apprenticeships, and 3+ year roles."

        return try {
            val (rawJson, providerUsed) = executeJsonWithFallback(
                geminiCall = { briefingModel.generateContent(prompt).text.orEmpty() },
                nvidiaSystem = nvidiaSystem,
                nvidiaPrompt = prompt
            )

            val json = SelfHealingVault.sanitizeAndParseJsonObject(rawJson)
            val itemsJson = json.optJSONArray("studyItems") ?: JSONArray()
            val seenTitles = mutableSetOf<String>()
            val studyItems = (0 until itemsJson.length()).mapNotNull { i ->
                val obj = itemsJson.optJSONObject(i) ?: return@mapNotNull null
                val title = obj.optString("title", "").trim()
                if (title.isBlank() || !seenTitles.add(title.lowercase())) return@mapNotNull null
                val rawKind = obj.optString("kind", "NEW").uppercase()
                val kind = if (rawKind in listOf("NEW", "WEAK_AREA", "REVISION")) rawKind else "NEW"
                BriefingStudyItem(
                    id = obj.optString("id", "task_${DateUtil.todayKey()}_$i"),
                    title = title,
                    domain = obj.optString("domain", "HRM & Strategic HR"),
                    kind = kind,
                    timeSlot = obj.optString("timeSlot", "08:${(i * 15).toString().padStart(2, '0')}"),
                    durationMinutes = obj.optInt("durationMinutes", 20).coerceIn(10, 90),
                    reasonTag = obj.optString("reasonTag", if (kind == "NEW") "Locked Exam" else "Weak/Revision"),
                    completed = false
                )
            }

            if (studyItems.isEmpty()) {
                throw IllegalStateException("Cloud AI returned empty study items; switching to deterministic offline planner.")
            }

            val jobsJson = json.optJSONArray("jobAlerts") ?: JSONArray()
            val parsedJobs = (0 until jobsJson.length()).mapNotNull { i ->
                val obj = jobsJson.optJSONObject(i) ?: return@mapNotNull null
                JobOpeningAlert(
                    organization = obj.optString("organization", ""),
                    roleTitle = obj.optString("roleTitle", ""),
                    experienceRequired = obj.optString("experienceRequired", "0–1+ Yr Exp"),
                    portalHint = obj.optString("portalHint", "Official PSU Portal"),
                    syllabusOverlap = obj.optString("syllabusOverlap", "Core HR & Aptitude")
                )
            }

            val eligibleJobs = OpportunityEligibilityFilter.filterAndEnsure(parsedJobs, minCount = 4)

            val briefing = DailyBriefing(
                id = DateUtil.todayKey(),
                dateKey = DateUtil.todayKey(),
                lockedExamKey = profile.lockedExamCohortKey,
                headline = json.optString("headline", "8 AM Dynamic Plan — ${profile.lockedExamTitle}"),
                motivationTip = json.optString("motivationTip", "Protect your morning focus block before office hours."),
                studyItems = studyItems,
                jobAlerts = eligibleJobs,
                aiProviderUsed = providerUsed
            )
            AiResult(briefing, providerUsed)
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            Log.w(TAG, "Morning schedule timed out; auto-healing with deterministic offline schedule")
            val offlineBriefing = buildDeterministicMorningSchedule(
                profile = profile,
                topics = topics,
                recentMocks = recentMocks,
                recentAssignedTitles14d = recentAssignedTitles14d
            )
            AiResult(offlineBriefing, "OFFLINE_HEALED")
        } catch (e: Exception) {
            Log.w(TAG, "Morning schedule cloud AI unavailable (${e.message}); auto-healing with deterministic offline schedule")
            val offlineBriefing = buildDeterministicMorningSchedule(
                profile = profile,
                topics = topics,
                recentMocks = recentMocks,
                recentAssignedTitles14d = recentAssignedTitles14d
            )
            AiResult(offlineBriefing, "OFFLINE_HEALED")
        }
    }

    // --- 2. Exam-Lock Syllabus Generator ---

    suspend fun generateExamLockSyllabus(
        exam: AppliedExam,
        existingTopicTitles: List<String>
    ): AiResult<List<SyllabusTopic>> {
        val prompt = """
            Generate 10 high-yield, exam-specific syllabus topics tailored specifically for this LOCKED Indian PSU exam:
            - Organization: ${exam.organization}
            - Post Title: ${exam.postTitle}
            - Exam Pattern: ${exam.patternSummary}
            - Target Score: ${exam.targetScore}
            - Candidate: Post-Graduate HR professional (up to 1+ year full-time experience).

            DO NOT duplicate any of these existing topics already in the user's library:
            ${existingTopicTitles.take(40).joinToString(" | ")}

            Return strict JSON with key "topics": array of objects with keys "domain", "title", "weightageTag" (HIGH, CORE, or MEDIUM).
            Ensure topics cover the exact domain differentiators, statutory acts, sector awareness, and aptitude sections of ${exam.organization} ${exam.postTitle}.
        """.trimIndent()

        val nvidiaSystem = "Return ONLY valid JSON with key 'topics' (array of objects with domain, title, weightageTag). Do not duplicate any existing topic."

        val (rawJson, providerUsed) = executeJsonWithFallback(
            geminiCall = { examSyllabusModel.generateContent(prompt).text.orEmpty() },
            nvidiaSystem = nvidiaSystem,
            nvidiaPrompt = prompt
        )

        val json = SelfHealingVault.sanitizeAndParseJsonObject(rawJson)
        val arr = json.optJSONArray("topics") ?: JSONArray()
        val tag = exam.cohortKey.ifBlank { DateUtil.slugify(exam.organization).uppercase() }
        val generated = (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val title = obj.optString("title", "").trim()
            if (title.isBlank()) return@mapNotNull null
            val weight = obj.optString("weightageTag", "HIGH").uppercase().let {
                if (it in listOf("HIGH", "CORE", "MEDIUM")) it else "HIGH"
            }
            SyllabusTopic(
                domain = obj.optString("domain", "HRM & Strategic HR").trim().ifBlank { "HRM & Strategic HR" },
                title = title,
                examTag = tag,
                weightageTag = weight,
                status = TopicStatus.NOT_STARTED.code,
                confidence = 2L
            )
        }
        return AiResult(generated, providerUsed)
    }

    // --- 3. Deep Visual Lesson Generator ---

    suspend fun generateVisualLesson(
        topic: SyllabusTopic,
        profile: UserProfile,
        adaptiveProfile: AdaptiveDifficultyProfile = AdaptiveDifficultyProfile()
    ): AiResult<VisualLesson> {
        val prompt = """
            Create deeply researched, easy-to-start yet progressively rich visualized reading material for an Indian PSU aspirant preparing for their LOCKED EXAM:
            - Locked Exam: ${profile.lockedExamTitle} (${profile.lockedExamPattern})
            - Candidate: ${profile.discipline}, ${profile.experienceYears}, ${profile.qualification}
            - Domain: ${topic.domain}
            - Topic: ${topic.title}
            - Active Adaptive Difficulty Tier: ${adaptiveProfile.tier.fullLabel} (${adaptiveProfile.tier.description})
            - Auto-Progression Rationale: ${adaptiveProfile.reason}

            Return strict JSON with keys:
            plainEnglishIntro (super-clear 2-3 sentence Easy-Start explanation), everydayAnalogy (relatable real-world analogy), summary, detailedConceptText (detailed multi-point concept notes scaled to ${adaptiveProfile.tier.shortLabel}), diagramTitle, diagramType (FLOW|COMPARE|MATRIX), diagramNodes (4-6 strings), tableHeaders (3 strings), tableRows (4-6 strings formatted as 'Col1|Col2|Col3'), workedStepByStepExample (Step 1 -> Step 2 -> Step 3 solved walkthrough), psuExampleTitle, psuExampleBody (concrete scenario inside ${profile.lockedExamTitle} / Indian PSU workplace), formulasAndMnemonics (2-4 strings), examTraps (2-4 strings starting with 'TRAP:'), quickChecks (array of 2 MCQs scaled to ${adaptiveProfile.tier.shortLabel}: question, options [4 strings], correctIndex [0-3], explanation).
        """.trimIndent()

        val nvidiaSystem = "Return ONLY valid JSON matching the visual lesson keys: plainEnglishIntro, everydayAnalogy, summary, detailedConceptText, diagramTitle, diagramType, diagramNodes, tableHeaders, tableRows, workedStepByStepExample, psuExampleTitle, psuExampleBody, formulasAndMnemonics, examTraps, quickChecks."

        val (rawJson, providerUsed) = executeJsonWithFallback(
            geminiCall = { visualLessonModel.generateContent(prompt).text.orEmpty() },
            nvidiaSystem = nvidiaSystem,
            nvidiaPrompt = prompt
        )

        val json = SelfHealingVault.sanitizeAndParseJsonObject(rawJson)
        fun JSONArray?.toStrList(): List<String> {
            if (this == null) return emptyList()
            return (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }
        }

        val checksArr = json.optJSONArray("quickChecks") ?: JSONArray()
        val quickChecks = (0 until checksArr.length()).mapNotNull { idx ->
            val obj = checksArr.optJSONObject(idx) ?: return@mapNotNull null
            val opts = obj.optJSONArray("options").toStrList()
            if (opts.size < 2) return@mapNotNull null
            QuickCheckItem(
                question = obj.optString("question", ""),
                options = opts,
                correctIndex = obj.optLong("correctIndex", 0L).coerceIn(0L, (opts.size - 1).toLong()),
                explanation = obj.optString("explanation", "")
            )
        }
        val safeType = json.optString("diagramType", "FLOW").uppercase().let {
            if (it in listOf("FLOW", "COMPARE", "MATRIX", "PYRAMID")) it else "FLOW"
        }
        val media = VisualMediaCatalog.resolveMedia(
            topicId = topic.id,
            domain = topic.domain,
            examTag = topic.examTag
        )

        val baseLesson = VisualLesson(
            id = topic.id,
            topicId = topic.id,
            topicTitle = topic.title,
            domain = topic.domain,
            difficultyTier = adaptiveProfile.tier.level,
            plainEnglishIntro = json.optString("plainEnglishIntro", ""),
            everydayAnalogy = json.optString("everydayAnalogy", ""),
            summary = json.optString("summary", ""),
            detailedConceptText = json.optString("detailedConceptText", ""),
            diagramTitle = json.optString("diagramTitle", "Visual Concept Map"),
            diagramType = safeType,
            diagramNodes = json.optJSONArray("diagramNodes").toStrList(),
            tableHeaders = json.optJSONArray("tableHeaders").toStrList(),
            tableRows = json.optJSONArray("tableRows").toStrList(),
            workedStepByStepExample = json.optString("workedStepByStepExample", ""),
            psuExampleTitle = json.optString("psuExampleTitle", "PSU Workplace Case Example"),
            psuExampleBody = json.optString("psuExampleBody", ""),
            formulasAndMnemonics = json.optJSONArray("formulasAndMnemonics").toStrList(),
            examTraps = json.optJSONArray("examTraps").toStrList(),
            quickChecks = quickChecks,
            publicImageUrl = media.publicImageUrl,
            bundledImageKey = media.bundledImageKey,
            imageCaption = media.caption,
            aiProviderUsed = providerUsed
        )
        val lesson = baseLesson.copy(flashcards = PreloadedStudyPacks.resolveFlashcardsFor(baseLesson))
        return AiResult(lesson, providerUsed)
    }

    // --- 4. Strict Anti-Repetition Quiz Generator (Gemini -> NVIDIA -> Deterministic Offline PYQ Engine) ---

    suspend fun generateDeduplicatedQuiz(
        domain: String,
        focusTopic: String?,
        examBlueprint: String,
        lockedExamTitle: String,
        difficulty: String,
        questionCount: Int,
        usedQuestionHashes: Set<String>,
        recentQuestionPreviews: List<String>
    ): AiResult<Pair<String, List<QuizQuestion>>> {
        return try {
            val (title, firstPassQuestions, providerUsed) = requestQuizBatch(
                domain = domain,
                focusTopic = focusTopic,
                examBlueprint = examBlueprint,
                lockedExamTitle = lockedExamTitle,
                difficulty = difficulty,
                requestedCount = questionCount,
                excludePreviews = recentQuestionPreviews
            )

            val seenHashes = usedQuestionHashes.toMutableSet()
            val uniqueQuestions = mutableListOf<QuizQuestion>()

            for (q in firstPassQuestions) {
                val hash = DateUtil.sha256Normalized(q.question)
                if (seenHashes.add(hash)) {
                    uniqueQuestions.add(q)
                }
            }

            // Single automatic backfill pass if any collision occurred
            val deficit = questionCount - uniqueQuestions.size
            var finalProvider = providerUsed
            if (deficit > 0) {
                try {
                    val combinedExclusions = (recentQuestionPreviews + uniqueQuestions.map { it.question.take(120) }).take(40)
                    val (_, backfill, backfillProvider) = requestQuizBatch(
                        domain = domain,
                        focusTopic = focusTopic,
                        examBlueprint = examBlueprint,
                        lockedExamTitle = lockedExamTitle,
                        difficulty = difficulty,
                        requestedCount = deficit + 1,
                        excludePreviews = combinedExclusions
                    )
                    finalProvider = backfillProvider
                    for (q in backfill) {
                        if (uniqueQuestions.size >= questionCount) break
                        val hash = DateUtil.sha256Normalized(q.question)
                        if (seenHashes.add(hash)) {
                            uniqueQuestions.add(q)
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Quiz backfill skipped: ${e.message}")
                }
            }

            if (uniqueQuestions.isEmpty()) {
                val offlinePair = buildDeterministicOfflineQuiz(
                    domain = domain,
                    focusTopic = focusTopic,
                    questionCount = questionCount,
                    usedQuestionHashes = usedQuestionHashes
                )
                return AiResult(offlinePair, "OFFLINE_HEALED")
            }

            AiResult(title to uniqueQuestions.take(questionCount), finalProvider)
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            Log.w(TAG, "Quiz generation timed out; falling back to deterministic offline question bank")
            val offlinePair = buildDeterministicOfflineQuiz(
                domain = domain,
                focusTopic = focusTopic,
                questionCount = questionCount,
                usedQuestionHashes = usedQuestionHashes
            )
            AiResult(offlinePair, "OFFLINE_HEALED")
        } catch (e: Exception) {
            Log.w(TAG, "Quiz cloud AI unavailable (${e.message}); falling back to deterministic offline question bank")
            val offlinePair = buildDeterministicOfflineQuiz(
                domain = domain,
                focusTopic = focusTopic,
                questionCount = questionCount,
                usedQuestionHashes = usedQuestionHashes
            )
            AiResult(offlinePair, "OFFLINE_HEALED")
        }
    }

    private suspend fun requestQuizBatch(
        domain: String,
        focusTopic: String?,
        examBlueprint: String,
        lockedExamTitle: String,
        difficulty: String,
        requestedCount: Int,
        excludePreviews: List<String>
    ): Triple<String, List<QuizQuestion>, String> {
        val examContext = when (examBlueprint) {
            "LOCKED_EXAM" -> "LOCKED TARGET EXAM: $lockedExamTitle"
            "BHEL_ET_HR_2026" -> "BHEL Recruitment 2026-27 Executive Trainee (HR) CBT (240 Qs, 240 Marks, 150m, -0.25 Neg: 120 HR UGC-NET Code 55 + 50 Reasoning/Numerical + 50 English + 20 GK; 75% CBT + 25% PI)"
            "CONCOR_CBT" -> "CONCOR Management Trainee (HR / P&A) CBT (100 Qs, 90m, -0.25 negative marking)"
            "CWC_SECTIONAL" -> "CWC Post-Graduation Management Trainee (General) CBT (200 Qs, 235 Marks, sectional timer, -0.25 neg)"
            else -> "Indian PSU HR Officer (Up to 1+ Yr Exp) Difficult-Topic Remediation Drill"
        }

        val exclusionBlock = if (excludePreviews.isEmpty()) {
            "None yet — generate completely original questions."
        } else {
            excludePreviews.take(28).joinToString("\n") { "- $it" }
        }

        val prompt = """
            Generate $requestedCount BRAND-NEW, NON-REPEATED exam-accurate Multiple Choice Questions for Indian PSU recruitment:
            - Target Exam Pattern: $examContext
            - Domain: $domain
            - Specific Focus Topic: ${focusTopic?.ifBlank { "High-yield & tricky concepts in $domain" } ?: "High-yield & tricky concepts in $domain"}
            - Difficulty: $difficulty

            STRICT ANTI-REPETITION RULE — DO NOT repeat or paraphrase ANY of these previously asked questions:
            $exclusionBlock

            Return strict JSON with keys: "quizTitle" (string) and "questions" (array of objects with: question, options [4 distinct strings], correctIndex [0-3], explanation, referenceTag, subTopic).
        """.trimIndent()

        val nvidiaSystem = "Return ONLY valid JSON with keys 'quizTitle' and 'questions'. Every question must be completely original and never repeat any excluded question."

        val (rawJson, providerUsed) = executeJsonWithFallback(
            geminiCall = { quizModel.generateContent(prompt).text.orEmpty() },
            nvidiaSystem = nvidiaSystem,
            nvidiaPrompt = prompt
        )

        val json = SelfHealingVault.sanitizeAndParseJsonObject(rawJson)
        val title = json.optString("quizTitle", "$domain — $difficulty Drill")
        val arr = json.optJSONArray("questions") ?: JSONArray()
        val questions = (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val optsArr = obj.optJSONArray("options") ?: return@mapNotNull null
            val opts = (0 until optsArr.length()).map { optsArr.optString(it) }.filter { it.isNotBlank() }
            if (opts.size < 2) return@mapNotNull null
            QuizQuestion(
                question = obj.optString("question").trim(),
                options = opts.take(4),
                correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtMost(3)),
                explanation = obj.optString("explanation", ""),
                referenceTag = obj.optString("referenceTag", domain),
                subTopic = obj.optString("subTopic", focusTopic ?: domain)
            )
        }.filter { it.question.isNotBlank() }

        return Triple(title, questions, providerUsed)
    }

    // --- 5. Streaming Improvement Trend Report (Gemini Primary -> NVIDIA Fallback -> Deterministic Offline Report) ---

    fun streamImprovementTrendReport(
        profile: UserProfile,
        topics: List<SyllabusTopic>,
        mocks: List<MockTestRecord>,
        appliedExams: List<AppliedExam>,
        historical: HistoricalComparisonStats
    ): Flow<AiResult<String>> = flow {
        val domainStats = mocks.groupBy { it.domain }.entries.joinToString("\n") { (dom, list) ->
            val sorted = list.sortedBy { it.createdAtMillis }
            val firstAcc = sorted.first().accuracyPercent
            val latestAcc = sorted.last().accuracyPercent
            val avgAcc = list.map { it.accuracyPercent }.average()
            val negLoss = list.sumOf { it.negativePenalty }
            "- $dom: ${list.size} mocks | Avg ${"%.1f".format(avgAcc)}% | Trend ${"%.1f".format(firstAcc)}% → ${"%.1f".format(latestAcc)}% | Neg Penalty: -${"%.2f".format(negLoss)}"
        }.ifBlank { "No mock tests logged yet — analyze based on locked exam syllabus readiness." }

        val coveredCount = topics.count { it.status == TopicStatus.COVERED.code }
        val revisionCount = topics.count { it.status == TopicStatus.NEEDS_REVISION.code }
        val examsText = appliedExams.joinToString("; ") { "${it.organization} ${it.postTitle} (${if (it.locked) "LOCKED" else it.stage}, ${it.examDate})" }
        val histText = if (historical.hasComparison) {
            "Historical Self-Comparison (${historical.comparisonLabel}): Accuracy ${"%.1f".format(historical.earlierAvgAccuracy)}% → ${"%.1f".format(historical.recentAvgAccuracy)}% (${if (historical.accuracyDelta >= 0) "+" else ""}${"%.1f".format(historical.accuracyDelta)}%) | Personal Best Accuracy: ${"%.1f".format(historical.personalBestAccuracy)}%."
        } else {
            "Log 2+ mock tests to unlock multi-period delta comparison."
        }

        val prompt = """
            You are an executive Indian PSU HR Exam Mentor. Generate a concise, high-impact Subject Improvement Trend Report & 7-Day Action Plan for:
            - Candidate: ${profile.fullName} (${profile.discipline}, ${profile.experienceYears}, ${profile.qualification})
            - Locked Target Exam: ${profile.lockedExamTitle} (${profile.lockedExamPattern})
            - Applied Exams: $examsText
            - Streak: ${profile.currentStreak} days | Total XP: ${profile.totalXp} (Lvl ${profile.level})
            - Syllabus Progress: $coveredCount / ${topics.size} covered, $revisionCount flagged for weak-area revision.
            - $histText

            Mock Test Performance Data:
            $domainStats

            Format clearly with plain-text headings (no markdown tables):
            1. OVERALL READINESS & HISTORICAL MOMENTUM
            2. STRENGTHS VS. WEAKNESSES & SUBJECT DELTAS
            3. NEGATIVE MARKING (-0.25) & SPEED FIXES
            4. 7-DAY LOCKED-EXAM PRIORITY SPRINT
            5. FULL-TIME HR (UP TO 1+ YR EXP) GD & PERSONAL INTERVIEW COACHING (2 tailored PSU HR questions + framing tips)
        """.trimIndent()

        val accumulated = StringBuilder()
        var geminiSucceeded = false
        try {
            withTimeout(60_000L) {
                textModel.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(AiResult(accumulated.toString(), "GEMINI"))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                geminiSucceeded = true
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            Log.w(TAG, "Gemini report stream timed out; falling back to NVIDIA NIM...")
        } catch (e: Exception) {
            Log.w(TAG, "Gemini report stream failed (${e.message}); falling back to NVIDIA NIM...")
        }

        if (!geminiSucceeded && geminiRestClient.isConfigured()) {
            try {
                val restReport = withTimeout(55_000L) {
                    geminiRestClient.generateText(
                        systemInstruction = "You are an executive Indian PSU HR Exam Mentor. Output clean, structured plain-text coaching with numbered headings.",
                        userPrompt = prompt
                    )
                }
                if (restReport.isNotBlank()) {
                    emit(AiResult(restReport, "GEMINI_REST"))
                    geminiSucceeded = true
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                Log.w(TAG, "Gemini REST report timed out; falling back to NVIDIA NIM...")
            } catch (e: Exception) {
                Log.w(TAG, "Gemini REST report failed (${e.message}); falling back to NVIDIA NIM...")
            }
        }

        if (!geminiSucceeded) {
            var nvidiaSucceeded = false
            if (nvidiaClient.isConfigured()) {
                try {
                    val fallbackReport = withTimeout(55_000L) {
                        nvidiaClient.generateText(
                            systemInstruction = "You are an executive Indian PSU HR Exam Mentor. Output clean, structured plain-text coaching with numbered headings.",
                            userPrompt = prompt
                        )
                    }
                    if (fallbackReport.isNotBlank()) {
                        emit(AiResult(fallbackReport, "NVIDIA_NIM"))
                        nvidiaSucceeded = true
                    }
                } catch (e: CancellationException) {
                    if (e !is TimeoutCancellationException) throw e
                    Log.w(TAG, "NVIDIA report timed out; falling back to deterministic offline coaching engine...")
                } catch (e: Exception) {
                    Log.w(TAG, "NVIDIA report failed (${e.message}); falling back to deterministic offline coaching engine...")
                }
            }
            if (!nvidiaSucceeded) {
                val offlineReport = buildDeterministicImprovementReport(
                    profile = profile,
                    topics = topics,
                    mocks = mocks,
                    historical = historical
                )
                emit(AiResult(offlineReport, "OFFLINE_HEALED"))
            }
        }
    }

    // --- 6. Live Dual-AI Health & Fallback Verification ---

    suspend fun verifyBothProviders(): DualAiHealthReport {
        // 1. Verify Gemini Primary (Firebase AI Logic)
        val geminiStart = System.currentTimeMillis()
        val geminiStatus = try {
            val res = withTimeout(25_000L) {
                textModel.generateContent("Reply with only the single word: VERIFIED")
            }
            val latency = System.currentTimeMillis() - geminiStart
            val ok = !res.text.isNullOrBlank()
            ProviderHealthStatus(
                providerName = "Gemini (Primary)",
                modelName = "$GEMINI_MODEL • Firebase AI Logic",
                state = if (ok) "VERIFIED" else "ERROR",
                latencyMs = latency,
                detail = if (ok) "Firebase AI Logic + App Check active (${latency}ms)" else "Empty response"
            )
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                ProviderHealthStatus(
                    providerName = "Gemini (Primary)",
                    modelName = "$GEMINI_MODEL • Firebase AI Logic",
                    state = "ERROR",
                    latencyMs = System.currentTimeMillis() - geminiStart,
                    detail = "Timed out after 25s"
                )
            } else throw e
        } catch (e: Exception) {
            ProviderHealthStatus(
                providerName = "Gemini (Primary)",
                modelName = "$GEMINI_MODEL • Firebase AI Logic",
                state = "ERROR",
                latencyMs = System.currentTimeMillis() - geminiStart,
                detail = e.localizedMessage?.take(120) ?: "Gemini verification failed"
            )
        }

        val resolvedGeminiStatus = if (geminiStatus.state != "VERIFIED" && geminiRestClient.isConfigured()) {
            val restHealth = geminiRestClient.verifyHealth()
            if (restHealth.state == "VERIFIED") {
                restHealth
            } else {
                geminiStatus.copy(
                    detail = "${geminiStatus.detail} | REST fallback: ${restHealth.detail}".take(160)
                )
            }
        } else {
            geminiStatus
        }

        // 2. Verify NVIDIA NIM Automatic Fallback
        val nvidiaStatus = nvidiaClient.verifyHealth()

        return DualAiHealthReport(
            gemini = resolvedGeminiStatus,
            nvidia = nvidiaStatus,
            checking = false
        )
    }

    suspend fun runNvidiaFallbackTest(): String {
        val start = System.currentTimeMillis()
        val raw = withTimeout(30_000L) {
            nvidiaClient.generateJson(
                systemInstruction = "Return ONLY valid JSON: {\"tip\":\"<one crisp 12-word PSU HR exam tip>\"}",
                userPrompt = "Give one crisp exam tip for BHEL / CWC / PSU HR aspirants."
            )
        }
        val latency = System.currentTimeMillis() - start
        val tip = try {
            SelfHealingVault.sanitizeAndParseJsonObject(raw).optString("tip", raw)
        } catch (_: Exception) {
            raw
        }
        return "NVIDIA NIM (${nvidiaClient.currentModelName()}) Verified (${latency}ms): \"$tip\""
    }

    // --- 7. 2026–27 Multi-Interval Predictive Brief (Gemini -> NVIDIA -> Deterministic Offline Fallback) ---

    suspend fun generate2026ForecastBrief(
        state: ForecastStudioState,
        profile: UserProfile
    ): AiResult<String> {
        val trendsBlock = state.domainTrends.joinToString("\n") { t ->
            "- ${t.domain}: 5Y/Interval Avg=${String.format("%.1f", t.intervalAvgWeightPct)}%, 2025 Actual=${String.format("%.1f", t.latestYearWeightPct)}%, Predicted 2026-27=${String.format("%.1f", t.predicted2026WeightPct)}% (~${t.expectedQuestionsInExam} Qs), Momentum=${t.momentumTag}, User Acc=${t.userDomainAccuracy?.let { "${String.format("%.0f", it)}%" } ?: "Untested"}"
        }
        val bt = state.backtest
        val btLine = if (bt != null) {
            "Walk-Forward Backtest (${bt.splitMode.label}): MAE=${String.format("%.2f", bt.maePercent)}%, Top-5 Hit Rate=${String.format("%.0f", bt.top5HitRatePct)}%, Direction Accuracy=${String.format("%.0f", bt.directionAccuracyPct)}%"
        } else "Walk-forward calibration ready"
        val proj = state.projectedScore
        val projLine = if (proj != null) {
            "Projected 2026-27 Score: ${String.format("%.1f", proj.projectedScore)}/${proj.maxScore} (Safe Cutoff: ${proj.safeCutoffScore}) | Top ROI Domains: ${proj.topRoiDomains.joinToString(", ")}"
        } else ""

        val prompt = """
            You are an expert Indian PSU HR exam data scientist. Write a concise, actionable 2026–27 Next-Period Prediction & Study Action Brief for:
            - Target Exam: ${state.selectedExamLabel}
            - Candidate: ${profile.fullName} (${profile.qualification}, ${profile.experienceYears})
            - Historical Evolution: ${state.difficultyEvolutionNote}
            - $btLine
            - $projLine

            Multi-Interval Weightage Data (2021–2025 → 2026–27 Forecast):
            $trendsBlock

            Output crisp plain text with 4 numbered sections (no markdown tables, max 280 words):
            1. 5Y→1Y DIFFICULTY & PATTERN SHIFT
            2. HIGHEST-PROBABILITY 2026–27 TOPICS TO MASTER FIRST
            3. PERSONAL SCORE-BOOST PLAN (CLOSING THE CUTOFF GAP)
            4. SIMILAR PSU OVERLAP ADVANTAGE (BHEL / CWC / CONCOR / NTPC / CIL / AAI)
        """.trimIndent()

        // Layer 1: Gemini Primary
        try {
            val res = withTimeout(45_000L) { textModel.generateContent(prompt) }
            val text = res.text?.trim().orEmpty()
            if (text.isNotBlank()) {
                return AiResult(text, "GEMINI")
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            Log.w(TAG, "Gemini forecast brief timed out; switching to NVIDIA NIM fallback")
        } catch (e: Exception) {
            Log.w(TAG, "Gemini forecast brief failed (${e.message}); switching to NVIDIA NIM fallback")
        }

        // Layer 1B: Direct Gemini REST Fallback (if configured via Secrets)
        if (geminiRestClient.isConfigured()) {
            try {
                val restText = withTimeout(45_000L) {
                    geminiRestClient.generateText(
                        systemInstruction = "You are a concise Indian PSU HR exam forecaster. Output 4 numbered plain-text sections.",
                        userPrompt = prompt
                    )
                }.trim()
                if (restText.isNotBlank()) {
                    return AiResult(restText, "GEMINI_REST")
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                Log.w(TAG, "Gemini REST forecast brief timed out; switching to NVIDIA NIM fallback")
            } catch (e: Exception) {
                Log.w(TAG, "Gemini REST forecast brief failed (${e.message}); switching to NVIDIA NIM fallback")
            }
        }

        // Layer 2: NVIDIA NIM Automatic Fallback
        if (nvidiaClient.isConfigured()) {
            try {
                val nvidiaText = withTimeout(45_000L) {
                    nvidiaClient.generateText(
                        systemInstruction = "You are a concise Indian PSU HR exam forecaster. Output 4 numbered plain-text sections.",
                        userPrompt = prompt
                    )
                }.trim()
                if (nvidiaText.isNotBlank()) {
                    return AiResult(nvidiaText, "NVIDIA_NIM")
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                Log.w(TAG, "NVIDIA forecast brief timed out; switching to deterministic offline engine")
            } catch (e: Exception) {
                Log.w(TAG, "NVIDIA forecast brief failed (${e.message}); switching to deterministic offline engine")
            }
        }

        // Layer 3: Deterministic Local Self-Healing Fallback (never fails!)
        return AiResult(
            data = MultiIntervalForecastEngine.buildDeterministicForecastSummary(state),
            providerUsed = "OFFLINE_HEALED"
        )
    }

    companion object {

        /**
         * Layer-3 Deterministic On-Device 8 AM Schedule Builder:
         * Synthesizes a 4-block study schedule totaling the user's dailyGoalMinutes by combining
         * weak mock areas, flagged revision chapters, and uncovered high-weightage syllabus topics.
         */
        fun buildDeterministicMorningSchedule(
            profile: UserProfile,
            topics: List<SyllabusTopic>,
            recentMocks: List<MockTestRecord>,
            recentAssignedTitles14d: List<String> = emptyList(),
            todayKey: String = DateUtil.todayKey()
        ): DailyBriefing {
            val totalGoal = profile.dailyGoalMinutes.toInt().coerceIn(30, 360)
            val block1Min = (totalGoal * 0.28).toInt().coerceAtLeast(15)
            val block2Min = (totalGoal * 0.27).toInt().coerceAtLeast(15)
            val block3Min = (totalGoal * 0.25).toInt().coerceAtLeast(15)
            val block4Min = (totalGoal - block1Min - block2Min - block3Min).coerceAtLeast(10)

            val excludedLower = recentAssignedTitles14d.map { it.lowercase() }.toSet()
            val catalogOrRoomTopics = if (topics.isNotEmpty()) topics else CurriculumCatalog.seedTopics.map {
                SyllabusTopic(id = it.id, domain = it.domain, title = it.title, examTag = it.examTag, weightageTag = it.weightageTag)
            }

            val weakDomain = recentMocks.groupBy { it.domain }
                .minByOrNull { (_, list) -> list.map { it.accuracyPercent }.average() }
                ?.key
            val weakTopicCandidate = catalogOrRoomTopics.firstOrNull {
                it.status == TopicStatus.NEEDS_REVISION.code && it.title.lowercase() !in excludedLower
            } ?: catalogOrRoomTopics.firstOrNull {
                weakDomain != null && it.domain.equals(weakDomain, ignoreCase = true) && it.title.lowercase() !in excludedLower
            } ?: catalogOrRoomTopics.firstOrNull()

            val newCandidates = catalogOrRoomTopics.filter {
                (it.status == TopicStatus.NOT_STARTED.code || it.status == TopicStatus.IN_PROGRESS.code) &&
                    it.id != weakTopicCandidate?.id &&
                    it.title.lowercase() !in excludedLower
            }.ifEmpty { catalogOrRoomTopics.take(4) }

            val newTopic1 = newCandidates.getOrNull(0)
            val newTopic2 = newCandidates.getOrNull(1) ?: newCandidates.firstOrNull()
            val revisionCandidate = catalogOrRoomTopics.firstOrNull {
                it.status == TopicStatus.COVERED.code && it.id != weakTopicCandidate?.id
            } ?: newCandidates.getOrNull(2) ?: catalogOrRoomTopics.lastOrNull()

            val baseHour = profile.briefingHour.toInt().coerceIn(5, 22)
            val baseMin = profile.briefingMinute.toInt().coerceIn(0, 59)
            fun formatWindow(offsetStartMin: Int, durationMin: Int): String {
                val startTotal = baseHour * 60 + baseMin + offsetStartMin
                val endTotal = startTotal + durationMin
                val sH = (startTotal / 60) % 24
                val sM = startTotal % 60
                val eH = (endTotal / 60) % 24
                val eM = endTotal % 60
                return String.format("%02d:%02d - %02d:%02d", sH, sM, eH, eM)
            }

            val items = listOf(
                BriefingStudyItem(
                    id = "offline_${todayKey}_0",
                    title = newTopic1?.title ?: "4 Labour Codes Statutory Thresholds & Penalties Drill",
                    domain = newTopic1?.domain ?: "Industrial Relations & Labour Laws",
                    kind = "NEW",
                    timeSlot = formatWindow(0, block1Min),
                    durationMinutes = block1Min,
                    reasonTag = "Locked Exam Core",
                    completed = false
                ),
                BriefingStudyItem(
                    id = "offline_${todayKey}_1",
                    title = weakTopicCandidate?.title ?: "Negative-Marking (-0.25) Trap Elimination & Weak-Area Remediation",
                    domain = weakTopicCandidate?.domain ?: (weakDomain ?: "HRM & Strategic HR"),
                    kind = "WEAK_AREA",
                    timeSlot = formatWindow(block1Min, block2Min),
                    durationMinutes = block2Min,
                    reasonTag = "Weak Area Fix",
                    completed = false
                ),
                BriefingStudyItem(
                    id = "offline_${todayKey}_2",
                    title = newTopic2?.title ?: "CONCOR & PSU CBT Quantitative, Reasoning & Section Cutoff Sprint",
                    domain = newTopic2?.domain ?: "Quant & Data Interpretation",
                    kind = "NEW",
                    timeSlot = formatWindow(block1Min + block2Min, block3Min),
                    durationMinutes = block3Min,
                    reasonTag = "High-Yield Concept",
                    completed = false
                ),
                BriefingStudyItem(
                    id = "offline_${todayKey}_3",
                    title = revisionCandidate?.title ?: "Spaced Recall: Core HR Flashcards & Statutory Numbers",
                    domain = revisionCandidate?.domain ?: "Organizational Behavior (OB)",
                    kind = "REVISION",
                    timeSlot = formatWindow(block1Min + block2Min + block3Min, block4Min),
                    durationMinutes = block4Min,
                    reasonTag = "Spaced Recall",
                    completed = false
                )
            )

            return DailyBriefing(
                id = todayKey,
                dateKey = todayKey,
                lockedExamKey = profile.lockedExamCohortKey,
                headline = "8 AM Smart Plan — ${profile.lockedExamTitle}",
                motivationTip = "Execute your first ${block1Min}-minute statutory block before checking messages to lock in daily momentum.",
                studyItems = items,
                jobAlerts = OpportunityEligibilityFilter.verifiedUpTo1YrOpportunities.take(4),
                aiProviderUsed = "OFFLINE_HEALED"
            )
        }

        /**
         * Layer-3 Deterministic On-Device Quiz Generator:
         * Selects unseen, domain-matched questions from the 100-question CONCOR verified PYQ bank
         * and preloaded curriculum quick-checks when offline or when cloud AI times out.
         */
        fun buildDeterministicOfflineQuiz(
            domain: String,
            focusTopic: String?,
            questionCount: Int,
            usedQuestionHashes: Set<String>
        ): Pair<String, List<QuizQuestion>> {
            val safeCount = questionCount.coerceIn(1, 50)
            val allConcor = ConcorPyqCatalog.all100Questions
            val domainLower = domain.lowercase()

            val matchingBank = allConcor.filter { q ->
                when {
                    domainLower.contains("quant") || domainLower.contains("data") ->
                        q in ConcorPyqAptitudeBank.quantitativeAptitudeQuestions
                    domainLower.contains("reason") || domainLower.contains("computer") ->
                        q in ConcorPyqAptitudeBank.reasoningQuestions
                    domainLower.contains("english") || domainLower.contains("general") ->
                        q in ConcorPyqAptitudeBank.englishLanguageQuestions || q in ConcorPyqAptitudeBank.generalKnowledgeQuestions
                    else ->
                        q in ConcorPyqProfessionalBank.professionalKnowledgeQuestions
                }
            }.ifEmpty { allConcor }

            val focusKey = focusTopic?.trim()?.lowercase().orEmpty()
            val prioritized = if (focusKey.length >= 3) {
                val focusMatches = matchingBank.filter {
                    it.subTopic.lowercase().contains(focusKey) || it.question.lowercase().contains(focusKey)
                }
                (focusMatches + matchingBank).distinctBy { it.question }
            } else {
                matchingBank
            }

            val unseen = prioritized.filter { q ->
                DateUtil.sha256Normalized(q.question) !in usedQuestionHashes
            }
            val selected = (unseen + prioritized + allConcor)
                .distinctBy { it.question }
                .take(safeCount)

            val quizTitle = if (!focusTopic.isNullOrBlank()) {
                "$domain · $focusTopic (Offline PYQ Drill)"
            } else {
                "$domain — Verified PSU PYQ Drill (Offline)"
            }
            return quizTitle to selected
        }

        /**
         * Layer-3 Deterministic On-Device Improvement Trend Report:
         * Synthesizes a 5-section executive coaching report directly from the candidate's Room
         * mock history, historical delta comparison, and syllabus mastery.
         */
        fun buildDeterministicImprovementReport(
            profile: UserProfile,
            topics: List<SyllabusTopic>,
            mocks: List<MockTestRecord>,
            historical: HistoricalComparisonStats
        ): String {
            val covered = topics.count { it.status == TopicStatus.COVERED.code }
            val totalTopics = topics.size.coerceAtLeast(1)
            val avgAcc = if (mocks.isEmpty()) 0.0 else mocks.map { it.accuracyPercent }.average()
            val totalNeg = mocks.sumOf { it.negativePenalty }
            val byDomain = mocks.groupBy { it.domain }.mapValues { (_, list) ->
                list.map { it.accuracyPercent }.average()
            }
            val strongest = byDomain.maxByOrNull { it.value }
            val weakest = byDomain.minByOrNull { it.value }

            val momentumLine = if (historical.hasComparison) {
                "Historical Delta (${historical.comparisonLabel}): Accuracy moved from ${"%.1f".format(historical.earlierAvgAccuracy)}% to ${"%.1f".format(historical.recentAvgAccuracy)}% (${if (historical.accuracyDelta >= 0) "+" else ""}${"%.1f".format(historical.accuracyDelta)}%), with Personal Best at ${"%.1f".format(historical.personalBestAccuracy)}%."
            } else {
                "Baseline Readiness: ${mocks.size} mock(s) recorded (Avg Accuracy ${"%.1f".format(avgAcc)}%). Complete 2+ mocks to unlock multi-week delta velocity."
            }

            return """
                1. OVERALL READINESS & HISTORICAL MOMENTUM
                Target Exam: ${profile.lockedExamTitle} (${profile.lockedExamPattern})
                $momentumLine
                Syllabus Mastery: $covered / $totalTopics chapters covered (${(covered * 100) / totalTopics}%) • Current Streak: ${profile.currentStreak} day(s).

                2. STRENGTHS VS. WEAKNESSES & SUBJECT DELTAS
                - Top Anchor Domain: ${strongest?.let { "${it.key} (${String.format("%.1f", it.value)}% avg accuracy)" } ?: "Core HR & Statutory Acts (build baseline via 15Q sectional drills)"}
                - Priority Remediation Domain: ${weakest?.let { "${it.key} (${String.format("%.1f", it.value)}% avg accuracy)" } ?: "Industrial Relations & 4 Labour Codes"}
                - Action: Allocate your first 40 morning minutes to ${weakest?.key ?: "Industrial Relations & Labour Laws"} before switching to speed aptitude.

                3. NEGATIVE MARKING (-0.25) & SPEED FIXES
                - Cumulative Negative Penalty: -${"%.2f".format(totalNeg)} marks across ${mocks.size} mock(s).
                - Rule of 2-Option Elimination: Only attempt 50/50 statutory section or date questions when you can eliminate at least 2 options with certainty; skip pure guesses to protect +2 to +4 net marks per paper.

                4. 7-DAY LOCKED-EXAM PRIORITY SPRINT
                - Days 1–2: Master 4 Labour Codes threshold comparison tables (headcount 10, 20, 50, 100, 300) + 15Q PYQ drill.
                - Days 3–4: Complete 1 full CONCOR/PSU 50Q Professional Knowledge sectional mock and bookmark every missed concept into the Difficult Flashcard Deck.
                - Days 5–7: Run a timed full-blueprint CBT mock and review the Score Trend Explorer to verify >75% safe cutoff stability.

                5. FULL-TIME HR (UP TO 1+ YR EXP) GD & PERSONAL INTERVIEW COACHING
                - PI Prompt 1: "How do the 4 consolidated Labour Codes simplify compliance for a multi-state PSU like CONCOR, BHEL, or CWC?" (Frame around single registration, unified definition of wages at 50% floor, and 300-worker standing order threshold).
                - PI Prompt 2: "As an entry-level HR Officer with up to 1+ year experience, how would you handle contract labour grievance escalation at a regional terminal?" (Highlight principal employer accountability under CLRA/OSH Code, statutory wage parity, and structured bipartite conciliation).
            """.trimIndent()
        }
    }
}
