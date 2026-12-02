package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppHealthDiagnosticsReport
import com.example.data.AppliedExam
import com.example.data.CloudSyncState
import com.example.data.DateUtil
import com.example.data.DualAiHealthReport
import com.example.data.ExamFocus
import com.example.data.ExamStage
import com.example.data.ProviderHealthStatus
import com.example.data.SystemHealthState
import com.example.data.UserProfile
import com.example.notifications.DailyBriefingReceiver
import com.example.ui.components.ExpandableVisualCard
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.components.NonWrappingPill
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.ui.theme.MonoMetricMedium
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    appliedExams: List<AppliedExam>,
    dualAiHealth: DualAiHealthReport,
    systemHealth: SystemHealthState,
    cloudSyncState: CloudSyncState = CloudSyncState(),
    diagnosticsReport: AppHealthDiagnosticsReport = AppHealthDiagnosticsReport(),
    onSyncCloudNow: () -> Unit = {},
    onOpenGoogleSignIn: () -> Unit = {},
    onSignOutGoogle: () -> Unit = {},
    onOpenHealthConsole: () -> Unit = {},
    onVerifyDualAi: () -> Unit,
    onRunNvidiaFallbackTest: () -> Unit,
    onRunIntegrityRepair: () -> Unit,
    onOpenExamLockDialog: () -> Unit,
    onLockAppliedExam: (AppliedExam) -> Unit,
    onSaveProfile: (String, String, String, String, String, String, String, Long, Boolean, Long, Long, Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onSaveAppliedExam: (AppliedExam) -> Unit,
    onDeleteAppliedExam: (String) -> Unit
) {
    val context = LocalContext.current
    val adaptive = LocalAdaptiveSpacing.current

    var fullName by remember { mutableStateOf(profile?.fullName ?: "Personal HR Aspirant") }
    var discipline by remember { mutableStateOf(profile?.discipline ?: "Human Resource") }
    var experienceYears by remember {
        mutableStateOf(profile?.experienceYears ?: "Up to 1+ Year (Full-Time, Excl. Intern/Apprentice)")
    }
    var qualification by remember { mutableStateOf(profile?.qualification ?: "MBA (HR) / Post-Graduation") }
    var categoryNotes by remember {
        mutableStateOf(profile?.categoryNotes ?: "Internship & Apprenticeship completed — full-time roles only")
    }
    var activeExamFocus by remember { mutableStateOf(profile?.activeExamFocus ?: ExamFocus.CWC_MT_GENERAL.code) }
    var targetPsus by remember {
        mutableStateOf(profile?.targetPsus ?: "CWC, CONCOR, NTPC, ONGC, IOCL, BHEL, CIL, GAIL, FCI, AAI, PowerGrid")
    }
    var dailyGoalStr by remember { mutableStateOf((profile?.dailyGoalMinutes ?: 90L).toString()) }
    var briefingEnabled by remember { mutableStateOf(profile?.briefingEnabled ?: true) }
    var briefingHour by remember { mutableIntStateOf((profile?.briefingHour ?: 8L).toInt()) }
    var briefingMinute by remember { mutableIntStateOf((profile?.briefingMinute ?: 0L).toInt()) }
    var jobAlertsEnabled by remember { mutableStateOf(profile?.jobAlertsEnabled ?: true) }

    LaunchedEffect(profile) {
        profile?.let {
            fullName = it.fullName
            discipline = it.discipline
            experienceYears = it.experienceYears
            qualification = it.qualification
            categoryNotes = it.categoryNotes
            activeExamFocus = it.activeExamFocus
            targetPsus = it.targetPsus
            dailyGoalStr = it.dailyGoalMinutes.toString()
            briefingEnabled = it.briefingEnabled
            briefingHour = it.briefingHour.toInt()
            briefingMinute = it.briefingMinute.toInt()
            jobAlertsEnabled = it.jobAlertsEnabled
        }
    }

    var editingExam by remember { mutableStateOf<AppliedExam?>(null) }
    var showExamDialog by remember { mutableStateOf(false) }
    var examsExpanded by remember { mutableStateOf(false) }
    var scheduleExpanded by remember { mutableStateOf(false) }
    var detailsExpanded by remember { mutableStateOf(false) }
    var aiVaultExpanded by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSendTestNotification()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = adaptive.screenPaddingH, vertical = adaptive.screenPaddingV),
        verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
    ) {
        // Header (Cloud Sync + Local Resilience Mode)
        item {
            val badgeLabel = when {
                !diagnosticsReport.networkStatus.isOnline -> "OFFLINE"
                cloudSyncState.isSignedIn -> "CLOUD SYNC"
                else -> "LOCAL ONLY"
            }
            val badgeColor = when {
                !diagnosticsReport.networkStatus.isOnline -> AmberWarning
                cloudSyncState.isSignedIn -> EmeraldSuccess
                else -> MaterialTheme.colorScheme.primary
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Personal Workspace & AI Engine",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (cloudSyncState.isSignedIn) {
                            "Signed in (${cloudSyncState.userEmail.ifBlank { cloudSyncState.userName }}) • Auto Cloud Backup"
                        } else {
                            "Private on-device Room v6 • Sign in anytime for Google Cloud backup"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                NonWrappingPill(
                    text = badgeLabel,
                    containerColor = badgeColor.copy(alpha = 0.14f),
                    contentColor = badgeColor
                )
            }
        }

        // 0. Cloud Sync & Owner Health Diagnostic Console Launcher
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (cloudSyncState.isSignedIn) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = "Cloud sync status",
                                tint = if (cloudSyncState.isSignedIn) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (cloudSyncState.isSignedIn) "Google Cloud Backup Connected" else "Google Cloud Backup (Optional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = cloudSyncState.lastStatusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (cloudSyncState.isSignedIn) {
                            Button(
                                onClick = onSyncCloudNow,
                                enabled = !cloudSyncState.syncing && diagnosticsReport.networkStatus.isOnline,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_sync_cloud_btn")
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (cloudSyncState.syncing) "Syncing..." else "Sync Now")
                            }
                            OutlinedButton(
                                onClick = onSignOutGoogle,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("profile_sign_out_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sign Out")
                            }
                        } else {
                            Button(
                                onClick = onOpenGoogleSignIn,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_google_sign_in_btn")
                            ) {
                                Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign in with Google to Sync")
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = onOpenHealthConsole,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_health_console_btn")
                    ) {
                        Icon(Icons.Filled.MonitorHeart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open App Health Console & APK Guide")
                    }
                }
            }
        }

        // 1. Collapsible Applied PSU Exams & Lock Manager
        item(key = "profile_exams_accordion") {
            ExpandableVisualCard(
                title = "Applied PSU Exams & Lock",
                subtitle = profile?.lockedExamTitle ?: "Manage locked target & applied PSU dates",
                badgeText = "${appliedExams.size} exams",
                icon = Icons.Filled.Lock,
                expanded = examsExpanded,
                onToggle = { examsExpanded = !examsExpanded },
                testTag = "profile_expand_exams"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenExamLockDialog,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("profile_lock_new_exam_btn")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Lock exam", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Lock New Exam",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            editingExam = null
                            showExamDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("add_applied_exam_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add applied exam", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Add Applied",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    appliedExams.forEach { exam ->
                        AppliedExamCard(
                            exam = exam,
                            isLocked = exam.locked || exam.id == profile?.lockedExamId,
                            onLock = { onLockAppliedExam(exam) },
                            onEdit = {
                                editingExam = exam
                                showExamDialog = true
                            },
                            onDelete = { onDeleteAppliedExam(exam.id) }
                        )
                    }
                }
            }
        }

        // 2. Collapsible Daily 8:00 AM Schedule & Job Alerts
        item(key = "profile_schedule_accordion") {
            val timeStr = String.format(Locale.US, "%02d:%02d", briefingHour, briefingMinute)
            ExpandableVisualCard(
                title = "8 AM Briefing & Job Alerts",
                subtitle = if (briefingEnabled) "Daily schedule active at $timeStr • 0–1+ Yr HR filter" else "Morning briefing notifications paused",
                badgeText = timeStr,
                icon = Icons.Filled.NotificationsActive,
                expanded = scheduleExpanded,
                onToggle = { scheduleExpanded = !scheduleExpanded },
                testTag = "profile_expand_schedule"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Morning Briefing Notification", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Scheduled daily at $timeStr",
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Switch(
                        checked = briefingEnabled,
                        onCheckedChange = { briefingEnabled = it }
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(6 to 30, 7 to 0, 8 to 0, 9 to 0, 20 to 0).forEach { (h, m) ->
                        FilterChip(
                            selected = briefingHour == h && briefingMinute == m,
                            onClick = {
                                briefingHour = h
                                briefingMinute = m
                            },
                            label = { Text(String.format(Locale.US, "%02d:%02d", h, m)) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Full-Time HR Job Alerts (0–1+ Yr)", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Automatically excludes internships & apprenticeships",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = jobAlertsEnabled,
                        onCheckedChange = { jobAlertsEnabled = it }
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !DailyBriefingReceiver.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestNotification()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_test_notification_btn")
                ) {
                    Text("Preview / Send 8:00 AM Briefing Notification Now")
                }

                Button(
                    onClick = {
                        onSaveProfile(
                            fullName,
                            discipline,
                            experienceYears,
                            qualification,
                            categoryNotes,
                            activeExamFocus,
                            targetPsus,
                            dailyGoalStr.toLongOrNull() ?: 90L,
                            briefingEnabled,
                            briefingHour.toLong(),
                            briefingMinute.toLong(),
                            jobAlertsEnabled
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_schedule_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save 8 AM Schedule & Widget Goal")
                }
            }
        }

        // 3. Collapsible Personal Candidate Details Form
        item(key = "profile_details_accordion") {
            ExpandableVisualCard(
                title = "Personal Candidate Details",
                subtitle = "$fullName • $discipline",
                badgeText = "${dailyGoalStr.ifBlank { "90" }}m/day",
                icon = Icons.Filled.Person,
                expanded = detailsExpanded,
                onToggle = { detailsExpanded = !detailsExpanded },
                testTag = "profile_expand_details"
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discipline,
                        onValueChange = { discipline = it },
                        label = { Text("Discipline") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dailyGoalStr,
                        onValueChange = { dailyGoalStr = it.filter(Char::isDigit) },
                        label = { Text("Daily Goal (m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }

                OutlinedTextField(
                    value = experienceYears,
                    onValueChange = { experienceYears = it },
                    label = { Text("Experience Eligibility Band") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = qualification,
                    onValueChange = { qualification = it },
                    label = { Text("Post-Graduation / Qualification") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = targetPsus,
                    onValueChange = { targetPsus = it },
                    label = { Text("Target PSUs") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = categoryNotes,
                    onValueChange = { categoryNotes = it },
                    label = { Text("Eligibility / Career Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        onSaveProfile(
                            fullName,
                            discipline,
                            experienceYears,
                            qualification,
                            categoryNotes,
                            activeExamFocus,
                            targetPsus,
                            dailyGoalStr.toLongOrNull() ?: 90L,
                            briefingEnabled,
                            briefingHour.toLong(),
                            briefingMinute.toLong(),
                            jobAlertsEnabled
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_profile_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Personal Profile & 8 AM Schedule")
                }
            }
        }

        // 4. Collapsible Dual-AI Engine & Self-Healing Vault Diagnostics
        item(key = "profile_ai_vault_accordion") {
            ExpandableVisualCard(
                title = "Dual-AI Engine & Self-Healing Vault",
                subtitle = systemHealth.statusHeadline,
                badgeText = "${systemHealth.protectedRecordsCount} recs",
                badgeColor = EmeraldSuccess,
                icon = Icons.Filled.Hub,
                iconTint = EmeraldSuccess,
                expanded = aiVaultExpanded,
                onToggle = { aiVaultExpanded = !aiVaultExpanded },
                testTag = "profile_expand_ai_vault"
            ) {
                DualAiDiagnosticsCard(
                    health = dualAiHealth,
                    onVerifyBoth = onVerifyDualAi,
                    onTestFallback = onRunNvidiaFallbackTest
                )
                DataIntegrityGuardCard(
                    health = systemHealth,
                    onRunIntegrityRepair = onRunIntegrityRepair
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showExamDialog) {
        AppliedExamDialog(
            initial = editingExam,
            onDismiss = { showExamDialog = false },
            onSave = { exam ->
                onSaveAppliedExam(exam)
                showExamDialog = false
            }
        )
    }
}

@Composable
private fun DualAiDiagnosticsCard(
    health: DualAiHealthReport,
    onVerifyBoth: () -> Unit,
    onTestFallback: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Hub,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dual-AI Engine & Fallback Diagnostics",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Gemini Primary (Firebase AI Logic) → NVIDIA NIM Auto Fallback",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ProviderStatusTile(status = health.gemini)
            ProviderStatusTile(status = health.nvidia)

            if (health.fallbackDrillStatus.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = health.fallbackDrillStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onVerifyBoth,
                    enabled = !health.checking,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("verify_dual_ai_btn")
                ) {
                    if (health.checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(6.dp))
                    } else {
                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text("Verify Both", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onTestFallback,
                    enabled = !health.checking,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("test_nvidia_fallback_btn")
                ) {
                    Text("Test NVIDIA Fallback", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ProviderStatusTile(status: ProviderHealthStatus) {
    val badgeColor = when (status.state) {
        "VERIFIED" -> EmeraldSuccess
        "CHECKING" -> MaterialTheme.colorScheme.primary
        "KEY_MISSING", "ERROR" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (status.state) {
                    "VERIFIED" -> Icons.Filled.CheckCircle
                    "ERROR", "KEY_MISSING" -> Icons.Filled.ErrorOutline
                    else -> Icons.Filled.Hub
                },
                contentDescription = status.state,
                tint = badgeColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = status.providerName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (status.latencyMs > 0L) "${status.state} • ${status.latencyMs}ms" else status.state,
                        style = MonoLabelSmall,
                        color = badgeColor
                    )
                }
                Text(
                    text = status.modelName,
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = status.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DataIntegrityGuardCard(
    health: SystemHealthState,
    onRunIntegrityRepair: () -> Unit
) {
    val timeFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }
    val backupLabel = if (health.lastBackupTimestampMillis > 0L) {
        timeFmt.format(Date(health.lastBackupTimestampMillis))
    } else {
        "Pending first snapshot"
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Data Integrity & Self-Healing Guard",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = health.statusHeadline,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSuccess
                        )
                    }
                }
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "ZERO-LOSS",
                        style = MonoLabelSmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Atomic Backup", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(backupLabel, style = MonoLabelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.8f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Protected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${health.protectedRecordsCount} records", style = MonoLabelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.75f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Repairs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${health.autoRepairsCount}", style = MonoLabelSmall, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                    }
                }
            }

            Text(
                text = "Non-destructive Room v5 migration + double-buffered SHA-256 JSON snapshots + fault-isolated AI failover keep every previous record safe if any module hits an error.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (health.recentEvents.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Recent Self-Healing & Backup Events",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                health.recentEvents.take(4).forEach { ev ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ev.module}: ${ev.repairAction}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ev.issueSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = ev.severity.replace("_", " "),
                            style = MonoLabelSmall,
                            color = if (ev.severity == "BACKUP_OK") EmeraldSuccess else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            FilledTonalButton(
                onClick = onRunIntegrityRepair,
                enabled = !health.checking,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("run_integrity_repair_btn")
            ) {
                if (health.checking) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Verifying & Refreshing Snapshot…")
                } else {
                    Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Run Integrity Check & Auto-Repair Now")
                }
            }
        }
    }
}

@Composable
private fun AppliedExamCard(
    exam: AppliedExam,
    isLocked: Boolean,
    onLock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val days = DateUtil.daysUntil(exam.examDate)
    val stageLabel = ExamStage.fromCode(exam.stage).label
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLocked) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isLocked) 1.5.dp else 1.dp,
            color = if (isLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = exam.organization,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isLocked) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LOCKED",
                                    style = MonoLabelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = exam.postTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit exam")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete exam")
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stageLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (exam.examDate.isNotBlank()) {
                    Text(
                        text = "Date: ${exam.examDate}" + when {
                            days == null -> ""
                            days > 0 -> " (${days}d left)"
                            days == 0 -> " (Today)"
                            else -> " (${-days}d ago)"
                        },
                        style = MonoLabelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (exam.patternSummary.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = exam.patternSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (exam.applicationRef.isNotBlank() || exam.targetScore.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = listOfNotNull(
                        exam.applicationRef.takeIf { it.isNotBlank() }?.let { "Ref: $it" },
                        exam.targetScore.takeIf { it.isNotBlank() }?.let { "Target: $it" }
                    ).joinToString("  •  "),
                    style = MonoMetricMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (!isLocked) {
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = onLock,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Lock This Exam & Auto-Sync Everything", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun AppliedExamDialog(
    initial: AppliedExam?,
    onDismiss: () -> Unit,
    onSave: (AppliedExam) -> Unit
) {
    var organization by remember { mutableStateOf(initial?.organization ?: "") }
    var postTitle by remember { mutableStateOf(initial?.postTitle ?: "") }
    var examDate by remember { mutableStateOf(initial?.examDate ?: DateUtil.defaultUpcomingDate(30)) }
    var appRef by remember { mutableStateOf(initial?.applicationRef ?: "") }
    var stage by remember { mutableStateOf(initial?.stage ?: ExamStage.APPLIED.code) }
    var pattern by remember { mutableStateOf(initial?.patternSummary ?: "") }
    var targetScore by remember { mutableStateOf(initial?.targetScore ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Applied PSU Exam" else "Edit Applied Exam") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(
                        value = organization,
                        onValueChange = { organization = it },
                        label = { Text("PSU Organization") },
                        placeholder = { Text("e.g., CWC, CONCOR, NTPC, AAI") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = postTitle,
                        onValueChange = { postTitle = it },
                        label = { Text("Post Title (Full-Time Role)") },
                        placeholder = { Text("e.g., Management Trainee (General / HR)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = examDate,
                        onValueChange = { examDate = it },
                        label = { Text("Exam Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        ExamStage.entries.forEach { st ->
                            FilterChip(
                                selected = stage == st.code,
                                onClick = { stage = st.code },
                                label = { Text(st.label) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = appRef,
                        onValueChange = { appRef = it },
                        label = { Text("Application / Roll Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = pattern,
                        onValueChange = { pattern = it },
                        label = { Text("Exam Pattern Summary") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = targetScore,
                        onValueChange = { targetScore = it },
                        label = { Text("Target Score") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Prep Notes") },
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
                        (initial ?: AppliedExam()).copy(
                            organization = organization,
                            postTitle = postTitle,
                            examDate = examDate,
                            applicationRef = appRef,
                            stage = stage,
                            patternSummary = pattern,
                            targetScore = targetScore,
                            notes = notes
                        )
                    )
                },
                enabled = organization.isNotBlank() && postTitle.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
