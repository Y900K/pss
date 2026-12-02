package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AdaptiveDifficultyProfile
import com.example.data.CoreHrFlashcardItem
import com.example.data.DifficultyTier
import com.example.data.HandbookAdjacentNav
import com.example.data.QuickCheckItem
import com.example.data.ReadingScale
import com.example.data.ResolvedVisualMedia
import com.example.data.StreakAndFlashcardEngine
import com.example.data.StudyFlashcard
import com.example.data.SyllabusTopic
import com.example.data.TopicStatus
import com.example.data.VisualLesson
import com.example.data.VisualMediaCatalog
import com.example.ui.components.BannerSeverity
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.NonWrappingPill
import com.example.ui.components.QuickJumpBar
import com.example.ui.components.QuickJumpItem
import com.example.ui.components.ReadingScaleSelectorBar
import com.example.ui.components.StructuredStudyText
import com.example.ui.components.SubtleRecoveryBanner
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium
import com.example.viewmodel.AiTaskState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualLessonReader(
    topic: SyllabusTopic,
    lesson: VisualLesson,
    adaptiveProfile: AdaptiveDifficultyProfile = AdaptiveDifficultyProfile(),
    lessonAiState: AiTaskState,
    difficultCardIds: Set<String> = emptySet(),
    onBack: () -> Unit,
    onGenerateWithGemini: () -> Unit,
    onUpdateStatus: (TopicStatus) -> Unit,
    onQuickCheckCorrect: () -> Unit,
    onToggleDifficultFlashcard: (CoreHrFlashcardItem) -> Unit = {},
    onQuizThisTopic: () -> Unit,
    onAutoHeal: () -> Unit = {},
    handbookNav: HandbookAdjacentNav? = null,
    onOpenHandbookChapter: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val adaptive = LocalAdaptiveSpacing.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val selectedChecks = remember(lesson.topicId) { mutableStateMapOf<Int, Int>() }
    val rewardedChecks = remember(lesson.topicId) { mutableStateMapOf<Int, Boolean>() }
    var showImageLightbox by remember(lesson.topicId) { mutableStateOf(false) }
    var visualFocusMode by remember(lesson.topicId) { mutableStateOf(false) }
    var readingScale by rememberSaveable { mutableStateOf(ReadingScale.STANDARD) }

    val expandedSections = remember(lesson.topicId) {
        mutableStateMapOf(
            "easy_start" to true,
            "notes" to true,
            "diagram" to true,
            "table" to true,
            "walkthrough" to true,
            "psu_case" to true,
            "formulas" to true,
            "traps" to true,
            "flashcards" to true,
            "mcqs" to true
        )
    }

    val hasEasyStart = lesson.plainEnglishIntro.isNotBlank() || lesson.everydayAnalogy.isNotBlank()
    val hasNotes = lesson.detailedConceptText.isNotBlank()
    val hasDiagram = lesson.diagramNodes.isNotEmpty()
    val hasTable = lesson.tableHeaders.isNotEmpty() && lesson.tableRows.isNotEmpty()
    val hasWalkthrough = lesson.workedStepByStepExample.isNotBlank()
    val hasPsuCase = lesson.psuExampleBody.isNotBlank()
    val hasFormulas = lesson.formulasAndMnemonics.isNotEmpty()
    val hasTraps = lesson.examTraps.isNotEmpty()
    val hasFlashcards = lesson.flashcards.isNotEmpty()
    val hasMcqs = lesson.quickChecks.isNotEmpty()

    val quickJumpItems = remember(
        lesson.topicId,
        hasEasyStart, hasNotes, hasDiagram, hasTable, hasWalkthrough,
        hasPsuCase, hasFormulas, hasTraps, hasFlashcards, hasMcqs
    ) {
        buildList {
            var idx = 0
            add(QuickJumpItem("hero", "Visual", idx++))
            add(QuickJumpItem("overview", "Overview", idx++))
            if (hasEasyStart) add(QuickJumpItem("easy_start", "Easy Start", idx++))
            if (hasNotes) add(QuickJumpItem("notes", "Notes", idx++))
            if (hasDiagram) add(QuickJumpItem("diagram", "Diagram", idx++))
            if (hasTable) add(QuickJumpItem("table", "Table", idx++))
            if (hasWalkthrough) add(QuickJumpItem("walkthrough", "Walkthrough", idx++))
            if (hasPsuCase) add(QuickJumpItem("psu_case", "PSU Case", idx++))
            if (hasFormulas) add(QuickJumpItem("formulas", "Formulas", idx++))
            if (hasTraps) add(QuickJumpItem("traps", "Traps", idx++))
            if (hasFlashcards) add(QuickJumpItem("flashcards", "Flashcards", idx++))
            if (hasMcqs) add(QuickJumpItem("mcqs", "MCQs", idx++))
        }
    }

    val activeJumpId by remember(quickJumpItems) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            quickJumpItems.lastOrNull { it.targetIndex <= firstIdx }?.id ?: "hero"
        }
    }

    val (scopeBadge, isCommon, cleanBodyTitle) = remember(lesson.topicTitle, topic.title, topic.examTag) {
        VisualMediaCatalog.parseTopicScopePrefix(
            title = lesson.topicTitle.ifBlank { topic.title },
            examTag = topic.examTag
        )
    }

    val resolvedMedia = remember(lesson.topicId, lesson.publicImageUrl, lesson.bundledImageKey, lesson.imageCaption, topic.domain, topic.examTag) {
        VisualMediaCatalog.resolveMedia(
            topicId = lesson.topicId.ifBlank { topic.id },
            domain = lesson.domain.ifBlank { topic.domain },
            examTag = topic.examTag,
            explicitUrl = lesson.publicImageUrl,
            explicitKey = lesson.bundledImageKey,
            explicitCaption = lesson.imageCaption
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    val subtitleText = handbookNav?.let {
                        "${it.chapter.part.shortTitle} · Sec ${it.chapter.sectionNumber}/${it.totalChapters} (${it.chapter.pageRange})"
                    } ?: topic.domain
                    Column {
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cleanBodyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Learn syllabus"
                        )
                    }
                },
                actions = {
                    val topBadgeText = when {
                        handbookNav != null -> "Sec %02d/%02d".format(handbookNav.chapter.sectionNumber, handbookNav.totalChapters)
                        topic.examTag == "BHEL_ET_HR_2026" -> "BHEL ET-HR"
                        isCommon -> "COMMON"
                        else -> topic.examTag
                    }
                    NonWrappingPill(
                        text = topBadgeText,
                        containerColor = if (handbookNav != null || isCommon) EmeraldSuccess.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (handbookNav != null || isCommon) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Pinned Visualization & Chapter Quick-Jump Bar
            QuickJumpBar(
                items = quickJumpItems,
                activeId = activeJumpId,
                focusModeActive = visualFocusMode,
                focusActiveLabel = "Expand All",
                focusInactiveLabel = "Visual Focus",
                onToggleFocusMode = {
                    val nextFocus = !visualFocusMode
                    visualFocusMode = nextFocus
                    if (nextFocus) {
                        // Visual Focus keeps diagrams, tables, flashcards & MCQs open while collapsing long prose
                        expandedSections["easy_start"] = false
                        expandedSections["notes"] = false
                        expandedSections["walkthrough"] = false
                        expandedSections["psu_case"] = false
                        expandedSections["formulas"] = false
                        expandedSections["traps"] = false
                        expandedSections["diagram"] = true
                        expandedSections["table"] = true
                        expandedSections["flashcards"] = true
                        expandedSections["mcqs"] = true
                    } else {
                        expandedSections.keys.forEach { expandedSections[it] = true }
                    }
                },
                onSelect = { item ->
                    if (expandedSections.containsKey(item.id)) {
                        expandedSections[item.id] = true
                    }
                    scope.launch {
                        listState.animateScrollToItem(item.targetIndex)
                    }
                },
                testTagPrefix = "lesson_jump",
                modifier = Modifier.padding(
                    horizontal = adaptive.screenPaddingH,
                    vertical = 6.dp
                )
            )

            ReadingScaleSelectorBar(
                selected = readingScale,
                onSelect = { readingScale = it },
                modifier = Modifier.padding(
                    start = adaptive.screenPaddingH,
                    end = adaptive.screenPaddingH,
                    bottom = 4.dp
                )
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = adaptive.screenPaddingH,
                    vertical = adaptive.screenPaddingV
                ),
                verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
            ) {
                // 0. Hybrid Visual Hero Banner (Public Wikimedia Photo + Offline Bundled Editorial Fallback + Zoom Lightbox)
                item(key = "sec_hero") {
                    HybridVisualHeroCard(
                        media = resolvedMedia,
                        scopeBadge = scopeBadge,
                        isCommon = isCommon,
                        chapterTitle = cleanBodyTitle,
                        onTapZoom = { showImageLightbox = true }
                    )
                }

            // 1. Title + Executive Overview + Adaptive Difficulty Strip + Dual-AI Deep Upgrade
            item(key = "sec_overview") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(adaptive.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = cleanBodyTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            val providerLabel = when (lesson.aiProviderUsed) {
                                "NVIDIA_NIM" -> "NVIDIA"
                                "GEMINI" -> "Gemini"
                                "GEMINI_REST" -> "Gemini REST"
                                else -> "Preloaded"
                            }
                            NonWrappingPill(
                                text = providerLabel,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        StructuredStudyText(
                            rawText = lesson.summary,
                            readingScale = readingScale
                        )
                        if (handbookNav != null) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "HR, Payroll & Labour Law Handbook · ${handbookNav.chapter.pageRange} · ~${handbookNav.chapter.estimatedMinutes} min read",
                                        style = MonoLabelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (handbookNav.chapter.whatIsNewTags.isNotEmpty()) {
                                        Text(
                                            text = "Nov 2026 Highlights: ${handbookNav.chapter.whatIsNewTags.joinToString(" • ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val prev = handbookNav.previousChapter
                                        val next = handbookNav.nextChapter
                                        OutlinedButton(
                                            onClick = {
                                                if (prev != null) {
                                                    onOpenHandbookChapter(prev.id)
                                                    scope.launch { listState.scrollToItem(0) }
                                                }
                                            },
                                            enabled = prev != null,
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = if (prev != null) "Sec %02d".format(prev.sectionNumber) else "Start",
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = onBack,
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.fillMaxHeight()
                                        ) {
                                            Text("Index", maxLines = 1, softWrap = false)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (next != null) {
                                                    onOpenHandbookChapter(next.id)
                                                    scope.launch { listState.scrollToItem(0) }
                                                }
                                            },
                                            enabled = next != null,
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        ) {
                                            Text(
                                                text = if (next != null) "Sec %02d".format(next.sectionNumber) else "End",
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(Modifier.height(10.dp))
                            // Adaptive Difficulty Auto-Progression Strip (Easy Start -> 2026-27 Twist)
                            val tierColor = when (adaptiveProfile.tier) {
                                DifficultyTier.EASY_START -> EmeraldSuccess
                                DifficultyTier.EXAM_STANDARD -> MaterialTheme.colorScheme.primary
                                DifficultyTier.ADVANCED_CASE -> MaterialTheme.colorScheme.tertiary
                                DifficultyTier.PREDICTED_TWIST -> MaterialTheme.colorScheme.error
                            }
                            Surface(
                                color = tierColor.copy(alpha = 0.11f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = adaptiveProfile.tier.fullLabel,
                                            style = MonoLabelSmall,
                                            color = tierColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Level ${adaptiveProfile.tier.level}/4",
                                            style = MonoLabelSmall,
                                            color = tierColor
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { adaptiveProfile.progressToNextTier.coerceIn(0.15f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = tierColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = adaptiveProfile.reason,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            FilledTonalButton(
                                onClick = onGenerateWithGemini,
                                enabled = lessonAiState !is AiTaskState.Loading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("generate_visual_lesson_gemini_btn")
                            ) {
                                if (lessonAiState is AiTaskState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Building ${adaptiveProfile.tier.shortLabel} Visual + Text Lesson…")
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("AI Deepen to ${adaptiveProfile.tier.shortLabel} (Optional)")
                                }
                            }
                            if (lessonAiState is AiTaskState.Error) {
                                Spacer(Modifier.height(10.dp))
                                SubtleRecoveryBanner(
                                    visible = true,
                                    message = lessonAiState.message,
                                    severity = BannerSeverity.OFFLINE_FALLBACK,
                                    title = "AI Deep-Dive Temporarily Offline",
                                    retryLabel = "Retry Deepen",
                                    onRetry = onGenerateWithGemini,
                                    onAutoHeal = onAutoHeal,
                                    testTagPrefix = "lesson_ai_recovery"
                                )
                            }
                        }
                    }
                }
            }

            // 1B. Easy-Start Plain-English Intuition & Everyday Analogy Card
            if (hasEasyStart) {
                item(key = "sec_easy_start") {
                    ExpandableVisualCard(
                        title = "Easy-Start Intuition & Analogy",
                        subtitle = "Plain-English mental model before statutory terms",
                        icon = Icons.Filled.Lightbulb,
                        iconTint = EmeraldSuccess,
                        containerColor = EmeraldSuccess.copy(alpha = 0.08f),
                        borderColor = EmeraldSuccess.copy(alpha = 0.32f),
                        expanded = expandedSections["easy_start"] ?: true,
                        onToggle = { expandedSections["easy_start"] = !(expandedSections["easy_start"] ?: true) },
                        testTag = "expand_lesson_easy_start"
                    ) {
                        if (lesson.plainEnglishIntro.isNotBlank()) {
                            StructuredStudyText(
                                rawText = lesson.plainEnglishIntro,
                                readingScale = readingScale
                            )
                        }
                        if (lesson.everydayAnalogy.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    NonWrappingPill(
                                        text = "REAL-LIFE ANALOGY",
                                        containerColor = EmeraldSuccess.copy(alpha = 0.16f),
                                        contentColor = EmeraldSuccess,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                    StructuredStudyText(
                                        rawText = lesson.everydayAnalogy,
                                        readingScale = readingScale
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1C. Detailed Concept Breakdown Text (Progressive Depth Notes)
            if (hasNotes) {
                item(key = "sec_notes") {
                    ExpandableVisualCard(
                        title = "Detailed Concept Breakdown",
                        subtitle = "Structured exam-ready notes & key provisions",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        expanded = expandedSections["notes"] ?: true,
                        onToggle = { expandedSections["notes"] = !(expandedSections["notes"] ?: true) },
                        testTag = "expand_lesson_notes"
                    ) {
                        StructuredStudyText(
                            rawText = lesson.detailedConceptText,
                            readingScale = readingScale
                        )
                    }
                }
            }

            // 2. Visual Concept Diagram (FLOW / COMPARE / MATRIX / PYRAMID)
            if (hasDiagram) {
                item(key = "sec_diagram") {
                    ExpandableVisualCard(
                        title = lesson.diagramTitle.ifBlank { "Visual Concept Diagram" },
                        subtitle = "${lesson.diagramNodes.size} connected visual blocks",
                        badgeText = lesson.diagramType,
                        icon = Icons.Filled.AccountTree,
                        expanded = expandedSections["diagram"] ?: true,
                        onToggle = { expandedSections["diagram"] = !(expandedSections["diagram"] ?: true) },
                        testTag = "expand_lesson_diagram"
                    ) {
                        VisualDiagramBody(
                            diagramType = lesson.diagramType,
                            nodes = lesson.diagramNodes
                        )
                    }
                }
            }

            // 3. Statutory / Concept Comparison Table
            if (hasTable) {
                item(key = "sec_table") {
                    ExpandableVisualCard(
                        title = "Quick-Scan Comparison Matrix",
                        subtitle = "${lesson.tableRows.size} structured threshold & statutory rows",
                        badgeText = "TABLE",
                        icon = Icons.Filled.TableChart,
                        expanded = expandedSections["table"] ?: true,
                        onToggle = { expandedSections["table"] = !(expandedSections["table"] ?: true) },
                        testTag = "expand_lesson_table"
                    ) {
                        StatutoryMatrixTableBody(
                            headers = lesson.tableHeaders,
                            rows = lesson.tableRows
                        )
                    }
                }
            }

            // 3B. Step-by-Step Worked Example Walkthrough
            if (hasWalkthrough) {
                item(key = "sec_walkthrough") {
                    ExpandableVisualCard(
                        title = "Worked Exam Walkthrough",
                        subtitle = "Step-by-step CBT solving framework",
                        icon = Icons.Filled.School,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        expanded = expandedSections["walkthrough"] ?: true,
                        onToggle = { expandedSections["walkthrough"] = !(expandedSections["walkthrough"] ?: true) },
                        testTag = "expand_lesson_walkthrough"
                    ) {
                        StructuredStudyText(
                            rawText = lesson.workedStepByStepExample,
                            readingScale = readingScale
                        )
                    }
                }
            }

            // 4. Real-World PSU Case Example
            if (hasPsuCase) {
                item(key = "sec_psu_case") {
                    ExpandableVisualCard(
                        title = lesson.psuExampleTitle.ifBlank { "Real-World PSU Case Example" },
                        subtitle = "Applied Maharatna / Miniratna HR context",
                        badgeText = "CASE",
                        badgeColor = MaterialTheme.colorScheme.secondary,
                        icon = Icons.Filled.BusinessCenter,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                        expanded = expandedSections["psu_case"] ?: true,
                        onToggle = { expandedSections["psu_case"] = !(expandedSections["psu_case"] ?: true) },
                        testTag = "expand_lesson_psu_case"
                    ) {
                        StructuredStudyText(
                            rawText = lesson.psuExampleBody,
                            readingScale = readingScale
                        )
                    }
                }
            }

            // 5. Formulas & Memory Mnemonics Strip
            if (hasFormulas) {
                item(key = "sec_formulas") {
                    ExpandableVisualCard(
                        title = "Formulas, Numbers & Mnemonics",
                        subtitle = "${lesson.formulasAndMnemonics.size} quick-recall memory anchors",
                        icon = Icons.Filled.Functions,
                        expanded = expandedSections["formulas"] ?: true,
                        onToggle = { expandedSections["formulas"] = !(expandedSections["formulas"] ?: true) },
                        testTag = "expand_lesson_formulas"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            lesson.formulasAndMnemonics.forEach { formula ->
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = formula,
                                        style = MonoLabelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Exam Traps & Trick Questions Alert Card
            if (hasTraps) {
                item(key = "sec_traps") {
                    ExpandableVisualCard(
                        title = "PSU CBT Exam Traps",
                        subtitle = "Common BHEL, CWC & CONCOR negative-marking pitfalls",
                        badgeText = "${lesson.examTraps.size} TRAPS",
                        badgeColor = MaterialTheme.colorScheme.tertiary,
                        icon = Icons.Filled.WarningAmber,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f),
                        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.36f),
                        expanded = expandedSections["traps"] ?: true,
                        onToggle = { expandedSections["traps"] = !(expandedSections["traps"] ?: true) },
                        testTag = "expand_lesson_traps"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val trapsText = lesson.examTraps.joinToString("\n") { rawTrap ->
                                val trimmed = rawTrap.trim()
                                if (trimmed.startsWith("TRAP:", ignoreCase = true)) trimmed else "TRAP: $trimmed"
                            }
                            StructuredStudyText(
                                rawText = trapsText,
                                readingScale = readingScale
                            )
                        }
                    }
                }
            }

            // 6B. Interactive Flip Flashcards Deck (Active Recall)
            if (hasFlashcards) {
                item(key = "sec_flashcards") {
                    ExpandableVisualCard(
                        title = "Active-Recall Flip Flashcards",
                        subtitle = "${lesson.flashcards.size} tap-to-flip revision cards",
                        badgeText = "${lesson.flashcards.size} CARDS",
                        icon = Icons.Filled.Style,
                        expanded = expandedSections["flashcards"] ?: true,
                        onToggle = { expandedSections["flashcards"] = !(expandedSections["flashcards"] ?: true) },
                        testTag = "expand_lesson_flashcards"
                    ) {
                        FlashcardsDeckBody(
                            topicId = lesson.topicId.ifBlank { topic.id },
                            topicTitle = cleanBodyTitle,
                            domain = topic.domain,
                            flashcards = lesson.flashcards,
                            difficultCardIds = difficultCardIds,
                            onToggleDifficult = onToggleDifficultFlashcard
                        )
                    }
                }
            }

            // 7. Interactive 2-Question Instant Mastery Checkpoint
            if (hasMcqs) {
                item(key = "sec_mcqs") {
                    ExpandableVisualCard(
                        title = "Instant Mastery Checkpoint",
                        subtitle = "${lesson.quickChecks.size} quick MCQs (+10 XP each on first try)",
                        badgeText = "MCQs",
                        badgeColor = EmeraldSuccess,
                        icon = Icons.Filled.Quiz,
                        iconTint = EmeraldSuccess,
                        expanded = expandedSections["mcqs"] ?: true,
                        onToggle = { expandedSections["mcqs"] = !(expandedSections["mcqs"] ?: true) },
                        testTag = "expand_lesson_mcqs"
                    ) {
                        QuickChecksBody(
                            checks = lesson.quickChecks,
                            selectedMap = selectedChecks,
                            rewardedMap = rewardedChecks,
                            onCorrectFirstTime = onQuickCheckCorrect
                        )
                    }
                }
            }

            // 8. Action Bar: Mark Covered / Read + Handbook Chapter Stepper OR Quiz Launcher
            item {
                if (handbookNav != null) {
                    val isRead = topic.status == TopicStatus.COVERED.code
                    val prev = handbookNav.previousChapter
                    val next = handbookNav.nextChapter
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onUpdateStatus(if (isRead) TopicStatus.NOT_STARTED else TopicStatus.COVERED)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mark_handbook_read_btn")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isRead) "Section Marked Read ✓ (Tap to Unmark)" else "Mark Section %02d Complete".format(handbookNav.chapter.sectionNumber),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (prev != null) {
                                        onOpenHandbookChapter(prev.id)
                                        scope.launch { listState.scrollToItem(0) }
                                    }
                                },
                                enabled = prev != null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (prev != null) "Prev: Sec %02d".format(prev.sectionNumber) else "First Page",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FilledTonalButton(
                                onClick = {
                                    if (next != null) {
                                        onOpenHandbookChapter(next.id)
                                        scope.launch { listState.scrollToItem(0) }
                                    } else {
                                        onBack()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                Text(
                                    text = if (next != null) "Next: Sec %02d".format(next.sectionNumber) else "Back to Index",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onUpdateStatus(TopicStatus.COVERED) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("mark_topic_covered_btn")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (topic.masteryXpAwarded) "Covered" else "Covered (+30 XP)",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { onUpdateStatus(TopicStatus.NEEDS_REVISION) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("flag_topic_revision_btn")
                            ) {
                                Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Flag Revision",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = onQuizThisTopic,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_this_topic_btn")
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate AI Difficult-Topic Quiz on This Chapter")
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
        }
    }

    if (showImageLightbox) {
        VisualLightboxDialog(
            media = resolvedMedia,
            title = cleanBodyTitle,
            onDismiss = { showImageLightbox = false }
        )
    }
}

@Composable
private fun HybridVisualHeroCard(
    media: ResolvedVisualMedia,
    scopeBadge: String,
    isCommon: Boolean,
    chapterTitle: String,
    onTapZoom: () -> Unit
) {
    val context = LocalContext.current
    val adaptive = LocalAdaptiveSpacing.current
    var retryNonce by remember(media.publicImageUrl) { mutableIntStateOf(0) }
    var imageLoadError by remember(media.publicImageUrl, retryNonce) { mutableStateOf(false) }

    val imageRequest = remember(media.publicImageUrl, media.bundledDrawableRes, retryNonce) {
        ImageRequest.Builder(context)
            .data(media.publicImageUrl.ifBlank { media.bundledDrawableRes })
            .setParameter("retry_nonce", retryNonce)
            .addHeader("User-Agent", "PsuPulsePersonalStudyApp/1.0 (Android; PersonalStudy)")
            .crossfade(true)
            .placeholder(media.bundledDrawableRes)
            .error(media.bundledDrawableRes)
            .fallback(media.bundledDrawableRes)
            .build()
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_hero_visual_card")
            .clickable(onClick = onTapZoom)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(adaptive.heroAspectRatio)
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = "Visual study image for $chapterTitle",
                    contentScale = ContentScale.Crop,
                    onLoading = { imageLoadError = false },
                    onSuccess = { imageLoadError = false },
                    onError = {
                        if (media.publicImageUrl.isNotBlank()) {
                            imageLoadError = true
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )

                // Top Row: Scope Prefix Badge + Tap to Zoom Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isCommon) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = scopeBadge,
                            style = MonoLabelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.58f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ZoomIn,
                                contentDescription = "Expand visual",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Zoom",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                // Bottom Overlay Attribution Chip + Subtle Offline Photo Retry Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (imageLoadError) "Offline Bundled Visual" else media.sourceAttribution,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (imageLoadError && media.publicImageUrl.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clickable { retryNonce += 1 }
                                .testTag("hero_retry_photo_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Retry live photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Retry Photo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (media.caption.isNotBlank()) {
                Text(
                    text = media.caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = adaptive.cardPadding, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun VisualLightboxDialog(
    media: ResolvedVisualMedia,
    title: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val request = remember(media.publicImageUrl, media.bundledDrawableRes) {
        ImageRequest.Builder(context)
            .data(media.publicImageUrl.ifBlank { media.bundledDrawableRes })
            .addHeader("User-Agent", "PsuPulsePersonalStudyApp/1.0 (Android; PersonalStudy)")
            .crossfade(true)
            .placeholder(media.bundledDrawableRes)
            .error(media.bundledDrawableRes)
            .fallback(media.bundledDrawableRes)
            .build()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("lightbox_close_btn")) {
                        Icon(Icons.Filled.Close, contentDescription = "Close visual lightbox")
                    }
                }
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = request,
                    contentDescription = "Full visual reference for $title",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = media.caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Source: ${media.sourceAttribution} (Offline bundled backup embedded)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FlashcardsDeckBody(
    topicId: String,
    topicTitle: String,
    domain: String,
    flashcards: List<StudyFlashcard>,
    difficultCardIds: Set<String>,
    onToggleDifficult: (CoreHrFlashcardItem) -> Unit
) {
    var currentIndex by remember(topicId) { mutableIntStateOf(0) }
    var isFlipped by remember(topicId) { mutableStateOf(false) }
    val masteredMap = remember(topicId) { mutableStateMapOf<Int, Boolean>() }

    val safeIndex = currentIndex.coerceIn(0, flashcards.lastIndex)
    val activeCard = flashcards[safeIndex]
    val activeCardId = StreakAndFlashcardEngine.stableCardId(topicId, safeIndex)
    val isSavedDifficult = activeCardId in difficultCardIds
    val masteredCount = masteredMap.values.count { it }
    val isCurrentMastered = masteredMap[safeIndex] == true

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Card ${safeIndex + 1} of ${flashcards.size} • Tap card to flip",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                color = if (masteredCount == flashcards.size) EmeraldSuccess.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "$masteredCount/${flashcards.size} Got It",
                    style = MonoLabelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (masteredCount == flashcards.size) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

            // Flip Card Surface
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (!isFlipped) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                } else {
                    EmeraldSuccess.copy(alpha = 0.13f)
                },
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (!isFlipped) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else EmeraldSuccess.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 148.dp)
                    .testTag("flashcard_flip_surface")
                    .clickable { isFlipped = !isFlipped }
            ) {
                AnimatedContent(
                    targetState = isFlipped,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "flashcard_flip"
                ) { flipped ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (!flipped) MaterialTheme.colorScheme.primary else EmeraldSuccess,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (!flipped) "PROMPT • ${activeCard.tag}" else "ANSWER • ${activeCard.tag}",
                                    style = MonoLabelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (!flipped) "Tap to reveal" else "Tap for prompt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = if (!flipped) activeCard.front else activeCard.back,
                            style = if (!flipped) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                            fontWeight = if (!flipped) FontWeight.SemiBold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Save to Personalized Difficult Review Deck button
            OutlinedButton(
                onClick = {
                    onToggleDifficult(
                        CoreHrFlashcardItem(
                            cardId = activeCardId,
                            topicId = topicId,
                            topicTitle = topicTitle,
                            domain = domain,
                            front = activeCard.front,
                            back = activeCard.back,
                            tag = activeCard.tag
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSavedDifficult) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("lesson_flashcard_save_difficult_btn")
            ) {
                Icon(
                    imageVector = if (isSavedDifficult) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSavedDifficult) "Remove from Difficult Review Deck" else "Save to Difficult Review Deck",
                    tint = if (isSavedDifficult) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isSavedDifficult) "Saved in Difficult Review Deck" else "Save Difficult Concept to Review Deck",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSavedDifficult) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                )
            }

            // Navigation & Mastery Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        currentIndex = if (safeIndex == 0) flashcards.lastIndex else safeIndex - 1
                        isFlipped = false
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("flashcard_prev_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous flashcard", modifier = Modifier.size(18.dp))
                    Text("Prev")
                }

                FilledTonalButton(
                    onClick = {
                        masteredMap[safeIndex] = !isCurrentMastered
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("flashcard_master_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isCurrentMastered) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isCurrentMastered) "Mastered ✓" else "Got It")
                }

                OutlinedButton(
                    onClick = {
                        currentIndex = (safeIndex + 1) % flashcards.size
                        isFlipped = false
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("flashcard_next_btn")
                ) {
                    Text("Next")
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next flashcard", modifier = Modifier.size(18.dp))
                }
            }
    }
}

@Composable
private fun VisualDiagramBody(
    diagramType: String,
    nodes: List<String>
) {
            if (diagramType.equals("PYRAMID", ignoreCase = true)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val count = nodes.size.coerceAtLeast(1)
                    nodes.forEachIndexed { idx, nodeText ->
                        val widthFraction = (0.74f + (0.26f * idx.toFloat() / (count - 1).coerceAtLeast(1))).coerceIn(0.74f, 1f)
                        val tierBg = when (idx % 3) {
                            0 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            1 -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        }
                        Surface(
                            color = tierBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(widthFraction)
                        ) {
                            Text(
                                text = "Tier ${count - idx} • $nodeText",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    nodes.forEachIndexed { idx, nodeText ->
                        val accentBg = when {
                            diagramType == "COMPARE" && idx % 2 == 1 -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            diagramType == "MATRIX" && idx % 2 == 1 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MonoLabelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                if (idx < nodes.lastIndex && diagramType == "FLOW") {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(22.dp)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Surface(
                                color = accentBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = if (idx < nodes.lastIndex) 10.dp else 0.dp)
                            ) {
                                Text(
                                    text = nodeText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
}

@Composable
private fun StatutoryMatrixTableBody(
    headers: List<String>,
    rows: List<String>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
            // Header band
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    headers.forEachIndexed { idx, h ->
                        Text(
                            text = h,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.weight(if (idx == 0) 1.0f else 1.2f)
                        )
                    }
                }
            }

            rows.forEachIndexed { rIdx, rowStr ->
                val cols = rowStr.split("|")
                val rowBg = if (rIdx % 2 == 0) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    for (c in 0 until headers.size) {
                        Text(
                            text = cols.getOrNull(c)?.trim().orEmpty(),
                            style = if (c == 0) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
                            fontWeight = if (c == 0) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(if (c == 0) 1.0f else 1.2f)
                                .padding(end = 6.dp)
                        )
                    }
                }
                if (rIdx < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
    }
}

@Composable
private fun QuickChecksBody(
    checks: List<QuickCheckItem>,
    selectedMap: MutableMap<Int, Int>,
    rewardedMap: MutableMap<Int, Boolean>,
    onCorrectFirstTime: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

            checks.forEachIndexed { qIdx, item ->
                val picked = selectedMap[qIdx]
                val correctIdx = item.correctIndex.toInt()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Q${qIdx + 1}. ${item.question}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    item.options.forEachIndexed { optIdx, optText ->
                        val isPicked = picked == optIdx
                        val isCorrect = optIdx == correctIdx
                        val bg = when {
                            picked == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            isCorrect -> EmeraldSuccess.copy(alpha = 0.18f)
                            isPicked && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val borderCol = when {
                            picked == null -> MaterialTheme.colorScheme.outlineVariant
                            isCorrect -> EmeraldSuccess
                            isPicked && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val firstTry = selectedMap[qIdx] == null
                                    selectedMap[qIdx] = optIdx
                                    if (firstTry && optIdx == correctIdx && rewardedMap[qIdx] != true) {
                                        rewardedMap[qIdx] = true
                                        onCorrectFirstTime()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${('A' + optIdx)}.",
                                    style = MonoMetricMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    if (picked != null && item.explanation.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Explanation: ${item.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
    }
}
