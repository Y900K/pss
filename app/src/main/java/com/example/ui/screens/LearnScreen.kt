package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdaptiveDifficultyProfile
import com.example.data.CoreHrFlashcardItem
import com.example.data.CurriculumCatalog
import com.example.data.DifficultyTier
import com.example.data.SyllabusTopic
import com.example.data.TopicStatus
import com.example.data.VisualLesson
import com.example.data.VisualMediaCatalog
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.NonWrappingPill
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.viewmodel.AiTaskState

@Composable
fun LearnScreen(
    topics: List<SyllabusTopic>,
    cachedLessons: Map<String, VisualLesson>,
    coreHrFlashcards: List<CoreHrFlashcardItem>,
    difficultFlashcards: List<CoreHrFlashcardItem>,
    lockedExamCohortKey: String,
    lockedExamTitle: String,
    lessonAiState: AiTaskState,
    resolveLesson: (SyllabusTopic) -> VisualLesson,
    computeTopicDifficulty: (SyllabusTopic) -> AdaptiveDifficultyProfile,
    onGenerateVisualLesson: (SyllabusTopic) -> Unit,
    onUpdateTopicStatus: (SyllabusTopic, TopicStatus) -> Unit,
    onQuickCheckCorrect: () -> Unit,
    onToggleDifficultFlashcard: (CoreHrFlashcardItem) -> Unit,
    onMasterFlashcard: (CoreHrFlashcardItem, Boolean) -> Unit,
    onAddCustomTopic: (String, String, String) -> Unit,
    onQuizTopic: (SyllabusTopic) -> Unit,
    onAutoHeal: () -> Unit = {}
) {
    val adaptive = LocalAdaptiveSpacing.current
    var selectedScopeFilter by remember { mutableStateOf("ALL") } // ALL, COMMON, UNCOMMON
    var selectedExamFilter by remember { mutableStateOf("ALL") } // ALL, LOCKED, BHEL, CWC, CONCOR, NTPC_CIL_AAI, NEEDS_REVISION, COVERED
    var activeTopicId by remember { mutableStateOf<String?>(null) }
    var activeFlashcardDeckMode by remember { mutableStateOf<FlashcardDeckMode?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    val expandedDomains = remember { mutableStateMapOf<String, Boolean>() }

    val difficultCardIds = remember(difficultFlashcards) {
        difficultFlashcards.map { it.cardId }.toSet()
    }

    if (activeFlashcardDeckMode != null) {
        CoreHrFlashcardStudioScreen(
            allCoreHrCards = coreHrFlashcards,
            difficultCards = difficultFlashcards,
            initialMode = activeFlashcardDeckMode ?: FlashcardDeckMode.CORE_HR,
            onBack = { activeFlashcardDeckMode = null },
            onToggleDifficult = onToggleDifficultFlashcard,
            onMasterCard = onMasterFlashcard
        )
        return
    }

    val activeTopic = remember(activeTopicId, topics) {
        topics.firstOrNull { it.id == activeTopicId }
    }

    if (activeTopic != null) {
        val lesson = resolveLesson(activeTopic)
        val adaptiveDiff = computeTopicDifficulty(activeTopic)
        VisualLessonReader(
            topic = activeTopic,
            lesson = lesson,
            adaptiveProfile = adaptiveDiff,
            lessonAiState = lessonAiState,
            difficultCardIds = difficultCardIds,
            onBack = { activeTopicId = null },
            onGenerateWithGemini = { onGenerateVisualLesson(activeTopic) },
            onUpdateStatus = { newStatus -> onUpdateTopicStatus(activeTopic, newStatus) },
            onQuickCheckCorrect = onQuickCheckCorrect,
            onToggleDifficultFlashcard = onToggleDifficultFlashcard,
            onQuizThisTopic = {
                activeTopicId = null
                onQuizTopic(activeTopic)
            },
            onAutoHeal = onAutoHeal
        )
        return
    }

    val commonCount = remember(topics) {
        topics.count { VisualMediaCatalog.parseTopicScopePrefix(it.title, it.examTag).second }
    }
    val uncommonCount = remember(topics, commonCount) {
        (topics.size - commonCount).coerceAtLeast(0)
    }

    val filteredTopics = remember(topics, selectedScopeFilter, selectedExamFilter, lockedExamCohortKey) {
        val scopeMatched = when (selectedScopeFilter) {
            "COMMON" -> topics.filter { VisualMediaCatalog.parseTopicScopePrefix(it.title, it.examTag).second }
            "UNCOMMON" -> topics.filter { !VisualMediaCatalog.parseTopicScopePrefix(it.title, it.examTag).second }
            else -> topics
        }
        when (selectedExamFilter) {
            "LOCKED" -> scopeMatched.filter {
                it.examTag.equals(lockedExamCohortKey, ignoreCase = true) ||
                    it.examTag.equals("BOTH", ignoreCase = true) ||
                    (lockedExamCohortKey.contains("BHEL", ignoreCase = true) && it.examTag.contains("BHEL", ignoreCase = true)) ||
                    (lockedExamCohortKey.contains("CWC", ignoreCase = true) && it.examTag == "CWC") ||
                    (lockedExamCohortKey.contains("CONCOR", ignoreCase = true) && it.examTag == "CONCOR") ||
                    ((lockedExamCohortKey.contains("NTPC", true) || lockedExamCohortKey.contains("CIL", true) || lockedExamCohortKey.contains("AAI", true)) &&
                        it.examTag == "NTPC_CIL_AAI")
            }
            "BHEL" -> scopeMatched.filter { it.examTag.contains("BHEL", ignoreCase = true) || it.examTag == "BOTH" }
            "CWC" -> scopeMatched.filter { it.examTag == "CWC" || it.examTag == "BOTH" }
            "CONCOR" -> scopeMatched.filter { it.examTag == "CONCOR" || it.examTag == "BOTH" }
            "NTPC_CIL_AAI" -> scopeMatched.filter { it.examTag == "NTPC_CIL_AAI" || it.examTag == "BOTH" }
            "NEEDS_REVISION" -> scopeMatched.filter { it.status == TopicStatus.NEEDS_REVISION.code }
            "COVERED" -> scopeMatched.filter { it.status == TopicStatus.COVERED.code }
            else -> scopeMatched
        }
    }

    val groupedByDomain = remember(filteredTopics) {
        filteredTopics.groupBy { it.domain }
    }

    val coveredCount = topics.count { it.status == TopicStatus.COVERED.code }
    val preloadedCount = topics.count {
        cachedLessons.containsKey(it.id) || CurriculumCatalog.preloadedVisualLessons.containsKey(it.id)
    }
    val progressFraction = if (topics.isEmpty()) 0f else coveredCount.toFloat() / topics.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = adaptive.screenPaddingH, vertical = adaptive.screenPaddingV),
        verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Illustrated Reading Library",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Locked: $lockedExamTitle",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_custom_topic_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add topic", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Topic", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Core HR Topics Interactive Flashcard Deck & Difficult Review Deck Launcher Card
        item {
            CoreHrFlashcardsLauncherCard(
                totalCoreHrCards = coreHrFlashcards.size,
                difficultCount = difficultFlashcards.size,
                onLaunchCoreHrDeck = { activeFlashcardDeckMode = FlashcardDeckMode.CORE_HR },
                onLaunchDifficultDeck = { activeFlashcardDeckMode = FlashcardDeckMode.DIFFICULT_REVIEW }
            )
        }

        // Coverage Summary + Scope & Exam Filter Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(adaptive.cardPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Preloaded Common & Uncommon Library",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$preloadedCount/${topics.size} illustrated chapters with visuals, diagrams, tables & flashcards",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        NonWrappingPill(
                            text = "$coveredCount/${topics.size}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    // Row 1: Common Core vs Uncommon Exam-Specific Scope Pills
                    Text(
                        text = "Topic Scope",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(
                            "ALL" to "All (${topics.size})",
                            "COMMON" to "Common Core ($commonCount)",
                            "UNCOMMON" to "Uncommon Only ($uncommonCount)"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = selectedScopeFilter == key,
                                onClick = { selectedScopeFilter = key },
                                label = { Text(label) },
                                modifier = Modifier.testTag("scope_filter_${key.lowercase()}")
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Row 2: Exam Filter Pills (including full Bharat Heavy Electricals Limited)
                    Text(
                        text = "Exam & Mastery Filter",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(
                            "ALL" to "All Exams",
                            "LOCKED" to "Locked Exam",
                            "BHEL" to "Bharat Heavy Electricals (BHEL ET-HR)",
                            "CWC" to "CWC PG",
                            "CONCOR" to "CONCOR HR",
                            "NTPC_CIL_AAI" to "NTPC / CIL / AAI",
                            "NEEDS_REVISION" to "Weak Revision",
                            "COVERED" to "Covered ($coveredCount)"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = selectedExamFilter == key,
                                onClick = { selectedExamFilter = key },
                                label = { Text(label) },
                                modifier = Modifier.testTag("exam_filter_${key.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        if (groupedByDomain.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No topics match this scope + exam filter.",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Try switching Topic Scope back to 'All' to view both Common Core and Uncommon chapters for this exam.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item(key = "learn_domain_controls") {
                val allExpanded = groupedByDomain.keys.isNotEmpty() &&
                    groupedByDomain.keys.all { expandedDomains[it] == true }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Syllabus Domains (${groupedByDomain.size} groups • ${filteredTopics.size} ch.)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            val target = !allExpanded
                            groupedByDomain.keys.forEach { expandedDomains[it] = target }
                        },
                        modifier = Modifier.testTag("learn_toggle_all_domains_btn")
                    ) {
                        Text(
                            text = if (allExpanded) "Collapse All" else "Expand All",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            groupedByDomain.entries.forEachIndexed { idx, (domain, domainTopics) ->
                item(key = "domain_accordion_$domain") {
                    val domainCovered = domainTopics.count { it.status == TopicStatus.COVERED.code }
                    val domainRevision = domainTopics.count { it.status == TopicStatus.NEEDS_REVISION.code }
                    val isExpanded = expandedDomains[domain]
                        ?: (idx == 0 || selectedExamFilter == "NEEDS_REVISION" || domainRevision > 0)
                    val subtitleText = if (domainRevision > 0) {
                        "$domainRevision chapter(s) flagged for weak revision"
                    } else {
                        "${domainTopics.size} illustrated chapters"
                    }

                    ExpandableVisualCard(
                        title = domain,
                        subtitle = subtitleText,
                        badgeText = "$domainCovered/${domainTopics.size}",
                        badgeColor = if (domainCovered == domainTopics.size && domainTopics.isNotEmpty()) {
                            EmeraldSuccess
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        expanded = isExpanded,
                        onToggle = { expandedDomains[domain] = !isExpanded },
                        testTag = "learn_domain_accordion_$idx"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            domainTopics.forEach { topic ->
                                val hasRichVisual = cachedLessons.containsKey(topic.id) ||
                                    CurriculumCatalog.preloadedVisualLessons.containsKey(topic.id)
                                val adaptiveTopic = computeTopicDifficulty(topic)
                                SyllabusTopicCard(
                                    topic = topic,
                                    adaptiveProfile = adaptiveTopic,
                                    hasRichVisual = hasRichVisual,
                                    onOpenVisual = { activeTopicId = topic.id },
                                    onQuickToggleCovered = {
                                        val next = if (topic.status == TopicStatus.COVERED.code) {
                                            TopicStatus.NEEDS_REVISION
                                        } else {
                                            TopicStatus.COVERED
                                        }
                                        onUpdateTopicStatus(topic, next)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddDialog) {
        AddCustomTopicDialog(
            onDismiss = { showAddDialog = false },
            onSave = { domain, title, tag ->
                onAddCustomTopic(domain, title, tag)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CoreHrFlashcardsLauncherCard(
    totalCoreHrCards: Int,
    difficultCount: Int,
    onLaunchCoreHrDeck: () -> Unit,
    onLaunchDifficultDeck: () -> Unit
) {
    val adaptive = LocalAdaptiveSpacing.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("core_hr_flashcard_launcher_card")
    ) {
        Column(
            modifier = Modifier.padding(adaptive.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Style,
                                contentDescription = "Core HR Flashcards",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Core HR Topics Flashcards",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$totalCoreHrCards interactive flip cards across Labour Codes, IR, HRM, OB & HRD",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (difficultCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "Difficult cards saved",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "$difficultCount",
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLaunchCoreHrDeck,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 48.dp)
                        .testTag("launch_core_hr_flashcards_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Flip,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Study Core HR Deck",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onLaunchDifficultDeck,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 48.dp)
                        .testTag("launch_difficult_review_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Difficult ($difficultCount)",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SyllabusTopicCard(
    topic: SyllabusTopic,
    adaptiveProfile: AdaptiveDifficultyProfile,
    hasRichVisual: Boolean,
    onOpenVisual: () -> Unit,
    onQuickToggleCovered: () -> Unit
) {
    val statusEnum = TopicStatus.fromCode(topic.status)
    val statusColor = when (statusEnum) {
        TopicStatus.COVERED -> EmeraldSuccess
        TopicStatus.NEEDS_REVISION -> MaterialTheme.colorScheme.error
        TopicStatus.IN_PROGRESS -> MaterialTheme.colorScheme.tertiary
        TopicStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val tierColor = when (adaptiveProfile.tier) {
        DifficultyTier.EASY_START -> EmeraldSuccess
        DifficultyTier.EXAM_STANDARD -> MaterialTheme.colorScheme.primary
        DifficultyTier.ADVANCED_CASE -> MaterialTheme.colorScheme.tertiary
        DifficultyTier.PREDICTED_TWIST -> MaterialTheme.colorScheme.error
    }

    val (scopeBadge, isCommon, cleanBodyTitle) = remember(topic.title, topic.examTag) {
        VisualMediaCatalog.parseTopicScopePrefix(topic.title, topic.examTag)
    }
    val scopeBadgeBg = if (isCommon) {
        EmeraldSuccess.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val scopeBadgeFg = if (isCommon) {
        EmeraldSuccess
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }
    val thumbRes = remember(topic.id, topic.domain, topic.examTag) {
        VisualMediaCatalog.drawableForKey(
            VisualMediaCatalog.inferKeyForTopic(topic.id, topic.domain, topic.examTag)
        )
    }

    val adaptive = LocalAdaptiveSpacing.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_card_${topic.id}")
            .clickable(onClick = onOpenVisual)
    ) {
        Column(modifier = Modifier.padding(adaptive.cardPadding)) {
            // Top Scope Badge + Auto-Difficulty Tier Pill
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = scopeBadgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = scopeBadge,
                        style = MonoLabelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scopeBadgeFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = tierColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = adaptiveProfile.tier.shortLabel,
                        style = MonoLabelSmall,
                        color = tierColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Bundled Editorial Thumbnail + Clean Prefixed Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 50.dp)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Image(
                        painter = painterResource(id = thumbRes),
                        contentDescription = "Visual cover for $cleanBodyTitle",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = cleanBodyTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable(onClick = onQuickToggleCovered)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (statusEnum) {
                                    TopicStatus.COVERED -> Icons.Filled.CheckCircle
                                    TopicStatus.NEEDS_REVISION -> Icons.Filled.Flag
                                    else -> Icons.Filled.Schedule
                                },
                                contentDescription = statusEnum.label,
                                tint = statusColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = statusEnum.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor
                            )
                        }
                    }

                    if (hasRichVisual) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Style,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Visual + Flashcards",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "AI Visual Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Read",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCustomTopicDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf(CurriculumCatalog.allDomains.first()) }
    var examTag by remember { mutableStateOf("BHEL_ET_HR_2026") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Syllabus Topic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Chapter / Topic Name") },
                    placeholder = { Text("e.g., Contract Labour Act Sec 10 & POSH Rules") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Exam Relevance (Auto-Prefixed)", style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(
                        "BOTH" to "Common Core",
                        "BHEL_ET_HR_2026" to "BHEL ET-HR",
                        "CWC" to "CWC PG",
                        "CONCOR" to "CONCOR HR",
                        "NTPC_CIL_AAI" to "NTPC/CIL/AAI"
                    ).forEach { (tag, label) ->
                        FilterChip(
                            selected = examTag == tag,
                            onClick = { examTag = tag },
                            label = { Text(label) }
                        )
                    }
                }
                Text("Domain", style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    CurriculumCatalog.allDomains.forEach { d ->
                        FilterChip(
                            selected = domain == d,
                            onClick = { domain = d },
                            label = { Text(d.take(22)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    val prefixed = if (trimmed.startsWith("[")) trimmed else {
                        val badge = when (examTag) {
                            "BOTH" -> "[COMMON · ALL PSU HR]"
                            "BHEL_ET_HR_2026" -> "[BHEL ET-HR · UNCOMMON]"
                            "CWC" -> "[CWC PG · UNCOMMON]"
                            "CONCOR" -> "[CONCOR HR · UNCOMMON]"
                            else -> "[NTPC / CIL / AAI · UNCOMMON]"
                        }
                        "$badge $trimmed"
                    }
                    onSave(domain, prefixed, examTag)
                },
                enabled = title.isNotBlank()
            ) {
                Text("Add Topic")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
