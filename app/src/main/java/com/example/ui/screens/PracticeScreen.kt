package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActiveQuizSession
import com.example.data.AdaptiveDifficultyProfile
import com.example.data.ConcorPyqSection
import com.example.data.CurriculumCatalog
import com.example.data.DifficultyTier
import com.example.data.MockTestRecord
import com.example.data.SyllabusTopic
import com.example.data.TopicStatus
import com.example.data.UserProfile
import com.example.ui.components.BannerSeverity
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.SubtleRecoveryBanner
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium
import com.example.viewmodel.AiTaskState
import java.util.Locale

@Composable
fun PracticeScreen(
    profile: UserProfile?,
    topics: List<SyllabusTopic>,
    mocks: List<MockTestRecord>,
    trackedUniqueQuizCount: Int,
    activeQuiz: ActiveQuizSession?,
    savedQuizDraft: ActiveQuizSession? = null,
    quizAiState: AiTaskState,
    computeDomainDifficulty: (String) -> AdaptiveDifficultyProfile,
    onLaunchAiQuiz: (String, String?, String, String, Int, Double) -> Unit,
    onLaunchConcorPyq: (ConcorPyqSection, Double) -> Unit = { _, _ -> },
    onResumeSavedDraft: () -> Unit = {},
    onDiscardSavedDraft: () -> Unit = {},
    onTogglePauseQuiz: () -> Unit = {},
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onToggleMarkReview: (Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onCloseQuiz: () -> Unit,
    onLogExternalMock: (String, String, String, Int, Int, Int, Double, Int, String, String) -> Unit,
    onDeleteMock: (String) -> Unit,
    onAutoHeal: () -> Unit = {}
) {
    if (activeQuiz != null) {
        CbtQuizRunnerView(
            session = activeQuiz,
            onTogglePause = onTogglePauseQuiz,
            onSelectAnswer = onSelectAnswer,
            onClearAnswer = onClearAnswer,
            onToggleMarkReview = onToggleMarkReview,
            onGoToQuestion = onGoToQuestion,
            onSubmit = onSubmitQuiz,
            onClose = onCloseQuiz
        )
        return
    }

    val adaptive = LocalAdaptiveSpacing.current
    val activeProfile = profile ?: UserProfile()
    val availableDomains = remember(topics) {
        (CurriculumCatalog.allDomains + topics.map { it.domain }).distinct()
    }
    var selectedDomain by remember { mutableStateOf(CurriculumCatalog.allDomains.first()) }
    var customFocusTopic by remember { mutableStateOf("") }
    var selectedBlueprint by remember { mutableStateOf("LOCKED_EXAM") }
    var selectedDifficulty by remember { mutableStateOf("AUTO") }
    var questionCount by remember { mutableIntStateOf(5) }
    var negativeMarkingEnabled by remember { mutableStateOf(activeProfile.lockedExamNegativeMarking > 0.0) }
    var showExternalLogDialog by remember { mutableStateOf(false) }
    var blueprintsExpanded by remember { mutableStateOf(false) }
    var historyExpanded by remember { mutableStateOf(mocks.size <= 2) }

    val adaptiveDomainProfile = remember(selectedDomain, topics, mocks) {
        computeDomainDifficulty(selectedDomain)
    }

    val activeNegativeValue = if (selectedBlueprint == "LOCKED_EXAM") {
        activeProfile.lockedExamNegativeMarking
    } else 0.25

    val weakSyllabusTopics = remember(topics) {
        topics.filter { it.status == TopicStatus.NEEDS_REVISION.code }.take(5)
    }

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
                        text = "CBT Mock & AI Quiz Studio",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Zero-repeat drills synced to ${activeProfile.lockedExamTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { showExternalLogDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("log_external_mock_btn")
                ) {
                    Icon(Icons.Filled.AddChart, contentDescription = "Log external mock", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log Mock", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
            }
        }

        // Process-Death-Safe CBT Mock Auto-Save Recovery Banner
        if (savedQuizDraft != null) {
            item(key = "resume_saved_cbt_draft_card") {
                val minsLeft = savedQuizDraft.remainingSeconds / 60
                val secsLeft = savedQuizDraft.remainingSeconds % 60
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_saved_quiz_draft_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Saved mock draft",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Unfinished CBT Mock Auto-Saved",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Text(
                            text = "${savedQuizDraft.title} • ${savedQuizDraft.selectedAnswers.size}/${savedQuizDraft.questions.size} answered • ${String.format(Locale.US, "%02d:%02d", minsLeft, secsLeft)} left",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onResumeSavedDraft,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("resume_saved_quiz_btn")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Resume Mock")
                            }
                            OutlinedButton(
                                onClick = onDiscardSavedDraft,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("discard_saved_quiz_btn")
                            ) {
                                Text("Discard")
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Quick-Launch Exam Blueprint Presets (keeps CONCOR PYQ & Quiz Builder above the fold)
        item(key = "practice_blueprints_accordion") {
            val activeBlueprintBadge = when (selectedBlueprint) {
                "BHEL_ET_HR_2026" -> "BHEL 240Q"
                "CWC_SECTIONAL" -> "CWC 235M"
                "CONCOR_CBT" -> "CONCOR 100Q"
                else -> "Locked Exam"
            }
            ExpandableVisualCard(
                title = "Exam Blueprint Presets",
                subtitle = "Switch between Locked Exam, BHEL ET-HR, CWC PG & CONCOR CBT",
                badgeText = activeBlueprintBadge,
                icon = Icons.Filled.Lock,
                expanded = blueprintsExpanded,
                onToggle = { blueprintsExpanded = !blueprintsExpanded },
                testTag = "practice_expand_blueprints"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BlueprintCard(
                        title = "Locked Exam CBT: ${activeProfile.lockedExamTitle}",
                        subtitle = "${activeProfile.lockedExamPattern} • Target ${activeProfile.lockedExamTargetScore}",
                        selected = selectedBlueprint == "LOCKED_EXAM",
                        onClick = { selectedBlueprint = "LOCKED_EXAM" },
                        isLockedPreset = true,
                        modifier = Modifier.fillMaxWidth().testTag("blueprint_locked_exam")
                    )
                    BlueprintCard(
                        title = "Bharat Heavy Electricals Limited — Executive Trainee (HR)",
                        subtitle = "240 Qs · 240 Marks · 150m · -0.25 Neg (120 HR + 50 Reas + 50 Eng + 20 GK) • 75% CBT + 25% PI",
                        selected = selectedBlueprint == "BHEL_ET_HR_2026",
                        onClick = { selectedBlueprint = "BHEL_ET_HR_2026" },
                        modifier = Modifier.fillMaxWidth().testTag("blueprint_bhel_et_hr")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BlueprintCard(
                            title = "CWC PG Sectional",
                            subtitle = "HR + Marketing + SCM/DI\n235M · -0.25 Neg",
                            selected = selectedBlueprint == "CWC_SECTIONAL",
                            onClick = { selectedBlueprint = "CWC_SECTIONAL" },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        BlueprintCard(
                            title = "CONCOR HR CBT",
                            subtitle = "50 HR/Laws + 50 Apt\n100M · 90m · -0.25",
                            selected = selectedBlueprint == "CONCOR_CBT",
                            onClick = { selectedBlueprint = "CONCOR_CBT" },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        // Authentic CONCOR HR 2026 Real Past Exam Paper (100 Verified Qs · 100% Offline)
        item(key = "concor_real_pyq_card") {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
                ),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("concor_real_pyq_card")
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CONCOR HR 2026 Real PYQ Paper",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "100 verified official questions · Works 100% offline · -0.25 neg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "OFFLINE PYQ",
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onLaunchConcorPyq(
                                ConcorPyqSection.FULL_PAPER,
                                if (negativeMarkingEnabled) 0.25 else 0.0
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("launch_concor_pyq_full_btn")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start Full 100-Q CONCOR Paper (90 min)")
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            ConcorPyqSection.PROFESSIONAL_KNOWLEDGE,
                            ConcorPyqSection.GENERAL_KNOWLEDGE,
                            ConcorPyqSection.QUANTITATIVE_APTITUDE,
                            ConcorPyqSection.ENGLISH_LANGUAGE,
                            ConcorPyqSection.REASONING
                        ).forEach { section ->
                            FilledTonalButton(
                                onClick = {
                                    onLaunchConcorPyq(
                                        section,
                                        if (negativeMarkingEnabled) 0.25 else 0.0
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("launch_${section.code.lowercase()}")
                            ) {
                                Text(section.shortLabel, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // AI Difficult-Topic Quiz Builder Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(adaptive.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Dual-AI Zero-Repeat Quiz",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Zero repeat shield",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "$trackedUniqueQuizCount tracked",
                                    style = MonoLabelSmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }

                    if (weakSyllabusTopics.isNotEmpty()) {
                        Text(
                            text = "Tap a detected Weak / Revision Topic:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            weakSyllabusTopics.forEach { wt ->
                                FilterChip(
                                    selected = customFocusTopic == wt.title,
                                    onClick = {
                                        selectedDomain = wt.domain
                                        customFocusTopic = wt.title
                                    },
                                    label = { Text(wt.title.take(28)) }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Select Exam Domain",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        availableDomains.forEach { domain ->
                            FilterChip(
                                selected = selectedDomain == domain,
                                onClick = { selectedDomain = domain },
                                label = { Text(domain) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customFocusTopic,
                        onValueChange = { customFocusTopic = it },
                        label = { Text("Specific Difficult Sub-Topic (Optional)") },
                        placeholder = { Text("e.g., EOQ Numericals, IR Code Standing Orders, 7Ps") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Live Auto-Advancing Difficulty Indicator
                    val tierColor = when (adaptiveDomainProfile.tier) {
                        DifficultyTier.EASY_START -> EmeraldSuccess
                        DifficultyTier.EXAM_STANDARD -> MaterialTheme.colorScheme.primary
                        DifficultyTier.ADVANCED_CASE -> MaterialTheme.colorScheme.tertiary
                        DifficultyTier.PREDICTED_TWIST -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        color = tierColor.copy(alpha = 0.11f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Adaptive Difficulty: ${adaptiveDomainProfile.tier.fullLabel}",
                                style = MonoLabelSmall,
                                color = tierColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = adaptiveDomainProfile.reason,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "AUTO" to "Auto (${adaptiveDomainProfile.tier.shortLabel})",
                            DifficultyTier.EASY_START.quizDifficultyPrompt to "T1 Easy",
                            DifficultyTier.EXAM_STANDARD.quizDifficultyPrompt to "T2 Exam",
                            DifficultyTier.ADVANCED_CASE.quizDifficultyPrompt to "T3 Case",
                            DifficultyTier.PREDICTED_TWIST.quizDifficultyPrompt to "T4 2026 Twist"
                        ).forEach { (value, label) ->
                            FilterChip(
                                selected = selectedDifficulty == value,
                                onClick = { selectedDifficulty = value },
                                label = { Text(label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5, 10, 15).forEach { count ->
                                FilterChip(
                                    selected = questionCount == count,
                                    onClick = { questionCount = count },
                                    label = { Text("$count Qs") }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("-${activeNegativeValue} Neg", style = MonoLabelSmall)
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = negativeMarkingEnabled,
                                onCheckedChange = { negativeMarkingEnabled = it }
                            )
                        }
                    }

                    if (quizAiState is AiTaskState.Error) {
                        SubtleRecoveryBanner(
                            visible = true,
                            message = quizAiState.message,
                            severity = BannerSeverity.ERROR,
                            title = "Quiz Generation Recovery",
                            retryLabel = "Retry Quiz",
                            onRetry = {
                                onLaunchAiQuiz(
                                    selectedDomain,
                                    customFocusTopic.ifBlank { null },
                                    selectedBlueprint,
                                    selectedDifficulty,
                                    questionCount,
                                    if (negativeMarkingEnabled) activeNegativeValue else 0.0
                                )
                            },
                            onAutoHeal = onAutoHeal,
                            testTagPrefix = "practice_quiz_recovery"
                        )
                    }

                    Button(
                        onClick = {
                            onLaunchAiQuiz(
                                selectedDomain,
                                customFocusTopic.ifBlank { null },
                                selectedBlueprint,
                                selectedDifficulty,
                                questionCount,
                                if (negativeMarkingEnabled) activeNegativeValue else 0.0
                            )
                        },
                        enabled = quizAiState !is AiTaskState.Loading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_ai_quiz_button")
                    ) {
                        if (quizAiState is AiTaskState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Generating $questionCount CBT Questions…")
                        } else {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Start Timed CBT Quiz ($questionCount Qs)")
                        }
                    }
                }
            }
        }

        // Collapsible Recent Mock Attempts History
        item(key = "practice_recent_mocks_accordion") {
            val latestAcc = mocks.firstOrNull()?.let {
                "Latest ${String.format(Locale.US, "%.0f", it.accuracyPercent)}%"
            } ?: "Tap Log Mock"
            ExpandableVisualCard(
                title = "Recent Mock Attempts",
                subtitle = latestAcc,
                badgeText = "${mocks.size} mocks",
                badgeColor = MaterialTheme.colorScheme.secondary,
                icon = Icons.Filled.History,
                iconTint = MaterialTheme.colorScheme.secondary,
                expanded = historyExpanded,
                onToggle = { historyExpanded = !historyExpanded },
                testTag = "practice_expand_mock_history"
            ) {
                if (mocks.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No mock tests recorded yet", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Run the offline CONCOR 2026 PYQ paper, launch an AI CBT drill, or tap 'Log Mock' to track an external test.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        mocks.forEach { mock ->
                            MockHistoryCard(
                                mock = mock,
                                onDelete = { onDeleteMock(mock.id) }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showExternalLogDialog) {
        LogExternalMockDialog(
            onDismiss = { showExternalLogDialog = false },
            onSave = { title, bp, dom, total, corr, wrong, neg, mins, weak, notes ->
                onLogExternalMock(title, bp, dom, total, corr, wrong, neg, mins, weak, notes)
                showExternalLogDialog = false
            }
        )
    }
}

@Composable
private fun BlueprintCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    isLockedPreset: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLockedPreset) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CbtQuizRunnerView(
    session: ActiveQuizSession,
    onTogglePause: () -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onToggleMarkReview: (Int) -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val q = session.questions[session.currentIndex]
    val selectedOpt = session.selectedAnswers[session.currentIndex]
    val isMarked = session.currentIndex in session.markedForReview

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val timerLabel = String.format(Locale.US, "%02d:%02d", mins, secs)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1
                        )
                        val providerShort = when {
                            session.aiProviderUsed == "NVIDIA_NIM" -> "NVIDIA"
                            session.aiProviderUsed == "OFFLINE_HEALED" -> "Offline PYQ"
                            session.aiProviderUsed.contains("CONCOR", ignoreCase = true) -> "CONCOR PYQ"
                            else -> "Gemini"
                        }
                        Text(
                            text = "Q ${session.currentIndex + 1}/${session.questions.size} • Neg -${session.negativeMarking} • $providerShort",
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit quiz")
                    }
                },
                actions = {
                    if (!session.submitted) {
                        Surface(
                            color = if (session.paused) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clickable(onClick = onTogglePause)
                                .testTag("cbt_timer_pause_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (session.paused) Icons.Filled.PlayArrow else Icons.Filled.Timer,
                                    contentDescription = if (session.paused) "Resume timer" else "Pause timer",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (session.paused) "PAUSED ($timerLabel)" else timerLabel,
                                    style = MonoMetricMedium
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (session.paused && !session.submitted) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Exam Timer Paused • Checkpoint Saved",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Your answers and remaining time ($timerLabel) are safely stored in Room.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            FilledTonalButton(
                                onClick = onTogglePause,
                                modifier = Modifier.testTag("cbt_resume_timer_btn")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Resume")
                            }
                        }
                    }
                }
            }
            // Post-Submit Score & XP Banner
            if (session.submitted) {
                item {
                    val correct = session.questions.indices.count { session.selectedAnswers[it] == session.questions[it].correctIndex }
                    val wrong = session.questions.indices.count {
                        val a = session.selectedAnswers[it]
                        a != null && a != session.questions[it].correctIndex
                    }
                    val penalty = wrong * session.negativeMarking
                    val net = correct - penalty
                    val acc = if (correct + wrong == 0) 0.0 else (correct.toDouble() / (correct + wrong)) * 100.0

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "CBT Scorecard Saved to Local Analytics",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Net Score: ${String.format(Locale.US, "%.2f", net)} / ${session.questions.size}   •   Accuracy: ${String.format(Locale.US, "%.1f", acc)}%",
                                style = MonoMetricMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Correct: $correct  |  Wrong: $wrong (-${String.format(Locale.US, "%.2f", penalty)})  |  Skipped: ${session.questions.size - correct - wrong}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (session.earnedXpOnSubmit > 0L) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "+${session.earnedXpOnSubmit} XP • ${session.xpBreakdownNote}",
                                            style = MonoLabelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onClose,
                                modifier = Modifier.testTag("finish_quiz_review_btn")
                            ) {
                                Text("Done & Return to Practice")
                            }
                        }
                    }
                }
            }

            // Question Palette Strip
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    session.questions.indices.forEach { idx ->
                        val answered = session.selectedAnswers.containsKey(idx)
                        val marked = idx in session.markedForReview
                        val current = idx == session.currentIndex
                        val bg = when {
                            session.submitted && session.selectedAnswers[idx] == session.questions[idx].correctIndex -> EmeraldSuccess
                            session.submitted && answered -> MaterialTheme.colorScheme.error
                            current -> MaterialTheme.colorScheme.primary
                            marked -> MaterialTheme.colorScheme.tertiary
                            answered -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .clickable { onGoToQuestion(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MonoLabelSmall,
                                color = if (answered || current || marked || session.submitted) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Active Question Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = q.referenceTag.ifBlank { session.domain },
                                    style = MonoLabelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (!session.submitted) {
                                TextButton(onClick = { onToggleMarkReview(session.currentIndex) }) {
                                    Icon(
                                        imageVector = if (isMarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Mark for review",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isMarked) "Marked" else "Review Later")
                                }
                            }
                        }

                        Text(
                            text = "Q${session.currentIndex + 1}. ${q.question}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        q.options.forEachIndexed { optIdx, text ->
                            val isSelected = selectedOpt == optIdx
                            val isCorrect = optIdx == q.correctIndex
                            val bg = when {
                                session.submitted && isCorrect -> EmeraldSuccess.copy(alpha = 0.16f)
                                session.submitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                            val border = when {
                                session.submitted && isCorrect -> EmeraldSuccess
                                session.submitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                color = bg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (isSelected || (session.submitted && isCorrect)) 1.5.dp else 1.dp, border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !session.submitted) {
                                        onSelectAnswer(session.currentIndex, optIdx)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${('A' + optIdx)}.",
                                        style = MonoMetricMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (session.submitted && isCorrect) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Correct option",
                                            tint = EmeraldSuccess,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!session.submitted && selectedOpt != null) {
                            TextButton(onClick = { onClearAnswer(session.currentIndex) }) {
                                Text("Clear Response (Avoid -0.25 Guess)")
                            }
                        }

                        if (session.submitted && q.explanation.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Explanation (${q.referenceTag}): ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Navigation & Submit Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onGoToQuestion(session.currentIndex - 1) },
                        enabled = session.currentIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Previous")
                    }
                    if (session.currentIndex < session.questions.lastIndex) {
                        Button(
                            onClick = { onGoToQuestion(session.currentIndex + 1) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next")
                        }
                    } else if (!session.submitted) {
                        Button(
                            onClick = onSubmit,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("submit_cbt_quiz_button")
                        ) {
                            Text("Submit Test")
                        }
                    }
                }
                if (!session.submitted && session.currentIndex < session.questions.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = onSubmit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_cbt_early_btn")
                    ) {
                        Text("Submit CBT Mock Now (${session.selectedAnswers.size}/${session.questions.size} answered)")
                    }
                }
            }
        }
    }
}

@Composable
private fun MockHistoryCard(
    mock: MockTestRecord,
    onDelete: () -> Unit
) {
    val accColor = when {
        mock.accuracyPercent >= 75.0 -> EmeraldSuccess
        mock.accuracyPercent >= 55.0 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.error
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mock.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${mock.dateKey}  •  ${mock.domain}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete mock record",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Net ${String.format(Locale.US, "%.2f", mock.netScore)}/${mock.totalQuestions}",
                    style = MonoMetricMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Acc ${String.format(Locale.US, "%.1f", mock.accuracyPercent)}%",
                    style = MonoMetricMedium,
                    color = accColor
                )
                Text(
                    text = "Neg -${String.format(Locale.US, "%.2f", mock.negativePenalty)}",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (mock.weakTopics.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Weak areas: ${mock.weakTopics.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun LogExternalMockDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Int, Int, Double, Int, String, String) -> Unit
) {
    var title by remember { mutableStateOf("CWC Full-Length Mock #1") }
    var blueprint by remember { mutableStateOf("CWC_SECTIONAL") }
    var domain by remember { mutableStateOf(CurriculumCatalog.allDomains.first()) }
    var totalStr by remember { mutableStateOf("100") }
    var correctStr by remember { mutableStateOf("72") }
    var wrongStr by remember { mutableStateOf("14") }
    var minsStr by remember { mutableStateOf("90") }
    var weakStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var negPerWrong by remember { mutableDoubleStateOf(0.25) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log External Mock Test") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Mock Test Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        listOf(
                            "LOCKED_EXAM" to "Locked Exam",
                            "CWC_SECTIONAL" to "CWC PG",
                            "CONCOR_CBT" to "CONCOR",
                            "EXTERNAL_MOCK" to "Other PSU"
                        ).forEach { (k, lbl) ->
                            FilterChip(
                                selected = blueprint == k,
                                onClick = { blueprint = k },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        CurriculumCatalog.allDomains.forEach { d ->
                            FilterChip(
                                selected = domain == d,
                                onClick = { domain = d },
                                label = { Text(d.take(20)) }
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = totalStr,
                            onValueChange = { totalStr = it.filter(Char::isDigit) },
                            label = { Text("Total Qs") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = correctStr,
                            onValueChange = { correctStr = it.filter(Char::isDigit) },
                            label = { Text("Correct") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = wrongStr,
                            onValueChange = { wrongStr = it.filter(Char::isDigit) },
                            label = { Text("Wrong") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = minsStr,
                        onValueChange = { minsStr = it.filter(Char::isDigit) },
                        label = { Text("Duration (Minutes)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = weakStr,
                        onValueChange = { weakStr = it },
                        label = { Text("Weak Topics (comma-separated)") },
                        placeholder = { Text("EOQ, Standing Orders, Data Interpretation") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Reflection / Mistakes Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        blueprint,
                        domain,
                        totalStr.toIntOrNull() ?: 0,
                        correctStr.toIntOrNull() ?: 0,
                        wrongStr.toIntOrNull() ?: 0,
                        negPerWrong,
                        minsStr.toIntOrNull() ?: 60,
                        weakStr,
                        notes
                    )
                }
            ) {
                Text("Save Mock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
