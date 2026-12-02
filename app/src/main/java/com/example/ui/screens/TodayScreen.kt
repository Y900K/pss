package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppliedExam
import com.example.data.BadgeProgress
import com.example.data.BriefingStudyItem
import com.example.data.DailyBriefing
import com.example.data.DailyStreakDashboardState
import com.example.data.DailyStudyPlanWidgetState
import com.example.data.DateUtil
import com.example.data.JobAlertFilter
import com.example.data.JobAlertReminder
import com.example.data.JobOpeningAlert
import com.example.data.JobReminderPreset
import com.example.data.LevelStatus
import com.example.data.MockTestRecord
import com.example.data.PsuJobAlertEngine
import com.example.data.PsuJobNotification
import com.example.data.SyllabusTopic
import com.example.data.TopicStatus
import com.example.data.UserProfile
import com.example.ui.components.BannerSeverity
import com.example.ui.components.CustomJobAlertEditorDialog
import com.example.ui.components.DailyStreakDashboardCard
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.JobAlertReminderDialog
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.NonWrappingPill
import com.example.ui.components.PsuJobAlertsNotificationHeader
import com.example.ui.components.PsuJobNotificationCard
import com.example.ui.components.StudyPlanDailyGoalWidgetCard
import com.example.ui.components.SubtleRecoveryBanner
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium
import com.example.viewmodel.AiTaskState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    profile: UserProfile?,
    topics: List<SyllabusTopic>,
    mocks: List<MockTestRecord>,
    appliedExams: List<AppliedExam>,
    todayBriefing: DailyBriefing?,
    dailyStreakState: DailyStreakDashboardState,
    dailyGoalWidgetState: DailyStudyPlanWidgetState = DailyStudyPlanWidgetState(),
    levelStatus: LevelStatus,
    badges: List<BadgeProgress>,
    briefingAiState: AiTaskState,
    examLockSyncState: AiTaskState,
    onCheckInDailyStreak: () -> Unit,
    onGenerateBriefing: () -> Unit,
    onToggleBriefingItem: (String) -> Unit,
    onOpenLearnTab: () -> Unit,
    onOpenPracticeTab: () -> Unit,
    onOpenTrendExplorer: () -> Unit = {},
    onOpenGamificationArena: () -> Unit,
    onOpenExamLockDialog: () -> Unit,
    onTrackJobAlert: (JobOpeningAlert, Boolean) -> Unit,
    psuJobNotifications: List<PsuJobNotification> = PsuJobAlertEngine.latestPsuHrNotifications(),
    jobAlertReminders: Map<String, JobAlertReminder> = emptyMap(),
    onScheduleJobAlertReminder: (PsuJobNotification, JobReminderPreset) -> Unit = { _, _ -> },
    onCancelJobAlertReminder: (String, String) -> Unit = { _, _ -> },
    onSendMockJobAlertPreview: (PsuJobNotification) -> Unit = {},
    onSaveCustomJobAlert: (String, String, String, String, String, String, String, String, String) -> String? = { _, _, _, _, _, _, _, _, _ -> null },
    onDeleteCustomJobAlert: (String, String) -> Unit = { _, _ -> },
    onAutoHeal: () -> Unit = {}
) {
    val adaptive = LocalAdaptiveSpacing.current
    var todayViewFilter by remember { mutableStateOf("FOCUS") } // FOCUS, PLAN, ALERTS, ALL
    var planFilter by remember { mutableStateOf("ALL") } // ALL, NEW, WEAK_AREA, REVISION
    var selectedJobFilter by remember { mutableStateOf(JobAlertFilter.ALL) }
    var reminderTargetAlert by remember { mutableStateOf<PsuJobNotification?>(null) }
    var showAddCustomAlertDialog by remember { mutableStateOf(false) }

    var lockedReadinessExpanded by remember { mutableStateOf(false) }
    var streakExpanded by remember { mutableStateOf(false) }
    var fullPlanExpanded by remember { mutableStateOf(false) }
    var jobAlertsExpanded by remember { mutableStateOf(false) }

    val activeProfile = profile ?: UserProfile()
    val coveredCount = topics.count { it.status == TopicStatus.COVERED.code }
    val revisionCount = topics.count { it.status == TopicStatus.NEEDS_REVISION.code }
    val earnedBadges = badges.count { it.earned }

    val readinessPct = remember(topics, mocks) {
        val syllabusScore = if (topics.isEmpty()) 0f else (coveredCount.toFloat() / topics.size) * 55f
        val mockScore = if (mocks.isEmpty()) 12f else (mocks.map { it.accuracyPercent }.average().toFloat() / 100f) * 45f
        (syllabusScore + mockScore).coerceIn(0f, 100f).toInt()
    }

    val lockedAppliedExam = remember(appliedExams, activeProfile.lockedExamId) {
        appliedExams.firstOrNull { it.locked || it.id == activeProfile.lockedExamId }
    }
    val lockedDaysLeft = remember(lockedAppliedExam) {
        lockedAppliedExam?.let { DateUtil.daysUntil(it.examDate) }
    }

    val studyItems = todayBriefing?.studyItems.orEmpty()
    val filteredItems = remember(studyItems, planFilter) {
        when (planFilter) {
            "NEW" -> studyItems.filter { it.kind.equals("NEW", ignoreCase = true) }
            "WEAK_AREA" -> studyItems.filter { it.kind.equals("WEAK_AREA", ignoreCase = true) }
            "REVISION" -> studyItems.filter { it.kind.equals("REVISION", ignoreCase = true) }
            else -> studyItems
        }
    }

    val filteredJobNotifications = remember(psuJobNotifications, jobAlertReminders, selectedJobFilter) {
        PsuJobAlertEngine.filterNotifications(
            notifications = psuJobNotifications,
            remindedIds = jobAlertReminders.keys,
            filter = selectedJobFilter
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = adaptive.screenPaddingH, vertical = adaptive.screenPaddingV),
        verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
    ) {
        // 1. Personal Greeting + Streak + XP Pill
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(
                        text = "Good Morning, ${activeProfile.fullName.split(" ").firstOrNull() ?: "Aspirant"}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeProfile.discipline} • Full-Time Up to 1+ Yr Exp",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .clickable(onClick = onOpenGamificationArena)
                            .testTag("today_xp_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Total XP",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${levelStatus.totalXp} XP",
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Study streak",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${activeProfile.currentStreak}d",
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero 8 AM AI Study Plan & Daily Goal Home Screen Widget (ViewModel-backed)
        item(key = "study_plan_daily_goal_widget") {
            StudyPlanDailyGoalWidgetCard(
                state = dailyGoalWidgetState,
                briefingAiState = briefingAiState,
                onRefreshPlan = onGenerateBriefing,
                onToggleNextTask = onToggleBriefingItem,
                onOpenScoreTrend = onOpenTrendExplorer,
                onOpenPractice = onOpenPracticeTab
            )
        }

        // 2B. Compact Quick-Filter Bar to eliminate scrolling fatigue
        item(key = "today_quick_filter_bar") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = todayViewFilter == "FOCUS",
                    onClick = { todayViewFilter = "FOCUS" },
                    label = { Text("Focus") },
                    modifier = Modifier.testTag("today_filter_focus")
                )
                FilterChip(
                    selected = todayViewFilter == "PLAN",
                    onClick = {
                        todayViewFilter = "PLAN"
                        fullPlanExpanded = true
                    },
                    label = {
                        Text("8 AM Plan (${studyItems.count { it.completed }}/${studyItems.size})")
                    },
                    modifier = Modifier.testTag("today_filter_plan")
                )
                FilterChip(
                    selected = todayViewFilter == "ALERTS",
                    onClick = {
                        todayViewFilter = "ALERTS"
                        jobAlertsExpanded = true
                    },
                    label = { Text("Job Alerts (${psuJobNotifications.size})") },
                    modifier = Modifier.testTag("today_filter_alerts")
                )
                FilterChip(
                    selected = todayViewFilter == "ALL",
                    onClick = { todayViewFilter = "ALL" },
                    label = { Text("All Panels") },
                    modifier = Modifier.testTag("today_filter_all")
                )
            }
        }

        // 3. Collapsible Locked Exam & Readiness Panel
        if (todayViewFilter == "FOCUS" || todayViewFilter == "ALL") {
            item(key = "today_locked_readiness_panel") {
                val daysTag = if (lockedDaysLeft != null && lockedDaysLeft >= 0) "${lockedDaysLeft}d · " else ""
                ExpandableVisualCard(
                    title = "Locked Exam & Readiness",
                    subtitle = activeProfile.lockedExamTitle,
                    badgeText = "${daysTag}${readinessPct}% · Lvl ${levelStatus.level}",
                    icon = Icons.Filled.Lock,
                    expanded = lockedReadinessExpanded,
                    onToggle = { lockedReadinessExpanded = !lockedReadinessExpanded },
                    testTag = "today_expand_locked_readiness"
                ) {
                    LockedExamCommandCard(
                        profile = activeProfile,
                        daysLeft = lockedDaysLeft,
                        syncState = examLockSyncState,
                        onLockNewExam = onOpenExamLockDialog
                    )
                    GamifiedReadinessHeroCard(
                        profile = activeProfile,
                        levelStatus = levelStatus,
                        earnedBadges = earnedBadges,
                        totalBadges = badges.size,
                        readinessPct = readinessPct,
                        coveredCount = coveredCount,
                        totalTopics = topics.size,
                        revisionCount = revisionCount,
                        onOpenArena = onOpenGamificationArena,
                        onOpenLearnTab = onOpenLearnTab,
                        onOpenPracticeTab = onOpenPracticeTab
                    )
                }
            }

            // 3B. Collapsible Daily Streak Panel
            item(key = "today_streak_panel") {
                ExpandableVisualCard(
                    title = "Daily Study Streak",
                    subtitle = if (dailyStreakState.checkedInToday) "Checked in today • Best ${activeProfile.longestStreak}d" else "Tap to check in & protect your streak",
                    badgeText = "${activeProfile.currentStreak}d",
                    badgeColor = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Filled.LocalFireDepartment,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    expanded = streakExpanded,
                    onToggle = { streakExpanded = !streakExpanded },
                    testTag = "today_expand_streak"
                ) {
                    DailyStreakDashboardCard(
                        state = dailyStreakState,
                        onCheckInToday = onCheckInDailyStreak,
                        onOpenBadgesArena = onOpenGamificationArena
                    )
                }
            }
        }

        // 4. Collapsible Dynamic Time-Blocked Morning Study Plan Checklist
        if (todayViewFilter == "FOCUS" || todayViewFilter == "PLAN" || todayViewFilter == "ALL") {
            item(key = "today_morning_plan_panel") {
                val planBadge = if (studyItems.isEmpty()) "Generate" else "${studyItems.count { it.completed }}/${studyItems.size} done"
                ExpandableVisualCard(
                    title = "Full ${String.format(Locale.US, "%02d:%02d", activeProfile.briefingHour, activeProfile.briefingMinute)} Study Checklist",
                    subtitle = todayBriefing?.headline ?: "Time-blocked weak-area drills, new topics & revision",
                    badgeText = planBadge,
                    icon = Icons.Filled.AutoAwesome,
                    expanded = fullPlanExpanded || todayViewFilter == "PLAN",
                    onToggle = { fullPlanExpanded = !fullPlanExpanded },
                    testTag = "today_expand_full_plan"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (todayBriefing != null) {
                            val isFallback = todayBriefing.aiProviderUsed == "NVIDIA_NIM"
                            NonWrappingPill(
                                text = if (isFallback) "Generated via NVIDIA NIM" else "Generated via Gemini AI",
                                containerColor = if (isFallback) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (isFallback) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        Spacer(Modifier.width(8.dp))

                        FilledTonalButton(
                            onClick = onGenerateBriefing,
                            enabled = briefingAiState !is AiTaskState.Loading,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("generate_morning_briefing_button")
                        ) {
                            if (briefingAiState is AiTaskState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Generate 8 AM AI Plan",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (todayBriefing == null) "Generate" else "Refresh",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    SubtleRecoveryBanner(
                        visible = briefingAiState is AiTaskState.Error,
                        message = (briefingAiState as? AiTaskState.Error)?.message.orEmpty(),
                        severity = BannerSeverity.OFFLINE_FALLBACK,
                        title = "Morning Plan Recovery",
                        retryLabel = "Retry Plan",
                        onRetry = onGenerateBriefing,
                        onAutoHeal = onAutoHeal,
                        testTagPrefix = "today_briefing_recovery"
                    )

                    val motivationTip = todayBriefing?.motivationTip
                    if (!motivationTip.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = motivationTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        FilterChip(
                            selected = planFilter == "ALL",
                            onClick = { planFilter = "ALL" },
                            label = { Text("All (${studyItems.size})") }
                        )
                        FilterChip(
                            selected = planFilter == "WEAK_AREA",
                            onClick = { planFilter = "WEAK_AREA" },
                            label = { Text("Weak Fix (${studyItems.count { it.kind.equals("WEAK_AREA", true) }})") }
                        )
                        FilterChip(
                            selected = planFilter == "NEW",
                            onClick = { planFilter = "NEW" },
                            label = { Text("New (${studyItems.count { it.kind.equals("NEW", true) }})") }
                        )
                        FilterChip(
                            selected = planFilter == "REVISION",
                            onClick = { planFilter = "REVISION" },
                            label = { Text("Revision (${studyItems.count { it.kind.equals("REVISION", true) }})") }
                        )
                    }

                    if (filteredItems.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (studyItems.isEmpty()) {
                                        "Ready for your dynamic morning schedule?"
                                    } else {
                                        "No tasks in this category today."
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Creates time-blocked new topics, mock weak-area drills & spaced revision without repeating the last 14 days.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (studyItems.isEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = onGenerateBriefing,
                                        enabled = briefingAiState !is AiTaskState.Loading,
                                        modifier = Modifier.testTag("empty_generate_briefing_btn")
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Generate Dynamic 8 AM Plan")
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredItems.forEach { item ->
                                BriefingTaskRow(
                                    item = item,
                                    onToggle = { onToggleBriefingItem(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Collapsible PSU HR Recruitment Notification System with 'Remind Me' Scheduling
        if (todayViewFilter == "FOCUS" || todayViewFilter == "ALERTS" || todayViewFilter == "ALL") {
            val alertsOpen = jobAlertsExpanded || todayViewFilter == "ALERTS"
            item(key = "psu_job_alerts_accordion") {
                ExpandableVisualCard(
                    title = "PSU HR Job Alerts & Reminders",
                    subtitle = "0–1+ Yr full-time PSU HR openings (no intern/apprentice)",
                    badgeText = "${psuJobNotifications.size} open • ${jobAlertReminders.size} rem",
                    badgeColor = MaterialTheme.colorScheme.secondary,
                    icon = Icons.Filled.NotificationsActive,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    expanded = alertsOpen,
                    onToggle = { jobAlertsExpanded = !jobAlertsExpanded },
                    testTag = "today_expand_job_alerts"
                ) {
                    PsuJobAlertsNotificationHeader(
                        totalCount = psuJobNotifications.size,
                        remindersCount = jobAlertReminders.size,
                        selectedFilter = selectedJobFilter,
                        onSelectFilter = { selectedJobFilter = it },
                        onSimulateNewAlert = {
                            val sample = filteredJobNotifications.firstOrNull() ?: psuJobNotifications.firstOrNull()
                            if (sample != null) {
                                onSendMockJobAlertPreview(sample)
                            }
                        },
                        onAddCustomAlert = { showAddCustomAlertDialog = true }
                    )

                    if (filteredJobNotifications.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (selectedJobFilter == JobAlertFilter.REMINDERS) {
                                        "No active PSU HR deadline reminders yet."
                                    } else {
                                        "No PSU HR recruitment alerts match this filter."
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FilledTonalButton(
                                    onClick = { selectedJobFilter = JobAlertFilter.ALL },
                                    modifier = Modifier.testTag("reset_job_alert_filter_btn")
                                ) {
                                    Text("Show All Alerts")
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredJobNotifications.forEach { notification ->
                                PsuJobNotificationCard(
                                    notification = notification,
                                    activeReminder = jobAlertReminders[notification.id],
                                    onRemindMeClick = { reminderTargetAlert = notification },
                                    onTrackExam = { onTrackJobAlert(notification.toJobOpeningAlert(), false) },
                                    onLockExam = { onTrackJobAlert(notification.toJobOpeningAlert(), true) },
                                    onDeleteCustomAlert = if (notification.isCustom) {
                                        { onDeleteCustomJobAlert(notification.id, notification.shortOrg) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddCustomAlertDialog) {
        CustomJobAlertEditorDialog(
            onDismiss = { showAddCustomAlertDialog = false },
            onSave = onSaveCustomJobAlert
        )
    }

    reminderTargetAlert?.let { target ->
        JobAlertReminderDialog(
            notification = target,
            activeReminder = jobAlertReminders[target.id],
            onDismiss = { reminderTargetAlert = null },
            onSchedulePreset = { preset ->
                onScheduleJobAlertReminder(target, preset)
                reminderTargetAlert = null
            },
            onCancelReminder = {
                onCancelJobAlertReminder(target.id, target.shortOrg)
                reminderTargetAlert = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LockedExamCommandCard(
    profile: UserProfile,
    daysLeft: Int?,
    syncState: AiTaskState,
    onLockNewExam: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked exam",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "LOCKED TARGET EXAM",
                        style = MonoLabelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (daysLeft != null && daysLeft >= 0) {
                    Spacer(Modifier.width(8.dp))
                    NonWrappingPill(
                        text = if (daysLeft == 0) "EXAM TODAY" else "${daysLeft}d left",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Text(
                text = profile.lockedExamTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = profile.lockedExamPattern,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )

            if (syncState is AiTaskState.Loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text(
                        text = syncState.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Target: ${profile.lockedExamTargetScore} • -${profile.lockedExamNegativeMarking} Neg",
                        style = MonoLabelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(end = 8.dp)
                    )
                    FilledTonalButton(
                        onClick = onLockNewExam,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .testTag("open_exam_lock_btn")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Lock New Exam",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GamifiedReadinessHeroCard(
    profile: UserProfile,
    levelStatus: LevelStatus,
    earnedBadges: Int,
    totalBadges: Int,
    readinessPct: Int,
    coveredCount: Int,
    totalTopics: Int,
    revisionCount: Int,
    onOpenArena: () -> Unit,
    onOpenLearnTab: () -> Unit,
    onOpenPracticeTab: () -> Unit
) {
    val activeDates = profile.recentActiveDates.toSet()
    val last7 = remember { DateUtil.last7DateKeys() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(82.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 8.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = (readinessPct / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$readinessPct%",
                            style = MonoMetricMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lvl ${levelStatus.level} • ${levelStatus.rankTitle}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Covered: $coveredCount/$totalTopics • Weak: $revisionCount • Best: ${profile.longestStreak}d",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { levelStatus.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        last7.forEach { dayKey ->
                            val active = dayKey in activeDates
                            Box(
                                modifier = Modifier
                                    .size(21.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) EmeraldSuccess
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayKey.takeLast(2),
                                    style = MonoLabelSmall,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Gamification Arena Quick-Open Strip
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenArena)
                    .testTag("open_gamification_arena_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Gamification Arena",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "XP League, Cutoffs & $earnedBadges/$totalBadges Badges",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "${(levelStatus.nextLevelXp - levelStatus.totalXp).coerceAtLeast(0L)} XP to Level ${levelStatus.level + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Text(
                        text = "Open →",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenLearnTab,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("quick_open_visual_learn_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Visual Study",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenPracticeTab,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("quick_open_cbt_practice_btn")
                ) {
                    Text(
                        text = "CBT Quiz Drill",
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

@Composable
private fun BriefingTaskRow(
    item: BriefingStudyItem,
    onToggle: () -> Unit
) {
    val badgeBg = when (item.kind.uppercase(Locale.US)) {
        "WEAK_AREA" -> MaterialTheme.colorScheme.errorContainer
        "REVISION" -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val badgeInk = when (item.kind.uppercase(Locale.US)) {
        "WEAK_AREA" -> MaterialTheme.colorScheme.onErrorContainer
        "REVISION" -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val badgeLabel = when (item.kind.uppercase(Locale.US)) {
        "WEAK_AREA" -> "WEAK AREA"
        "REVISION" -> "REVISION"
        else -> "NEW TOPIC"
    }

    Surface(
        color = if (item.completed) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (item.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (item.completed) "Completed" else "Mark completed",
                tint = if (item.completed) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${item.timeSlot} (${item.durationMinutes}m)",
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = if (item.completed) "Done" else "+20 XP",
                        style = MonoLabelSmall,
                        color = if (item.completed) EmeraldSuccess else MaterialTheme.colorScheme.tertiary
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NonWrappingPill(
                        text = badgeLabel,
                        containerColor = badgeBg,
                        contentColor = badgeInk
                    )
                    Text(
                        text = "${item.domain} • ${item.reasonTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}


