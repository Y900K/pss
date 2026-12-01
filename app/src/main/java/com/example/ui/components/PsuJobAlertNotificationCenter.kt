package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.JobAlertFilter
import com.example.data.JobAlertReminder
import com.example.data.JobReminderPreset
import com.example.data.PsuJobNotification
import com.example.notifications.DailyBriefingReceiver
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PsuJobAlertsNotificationHeader(
    totalCount: Int,
    remindersCount: Int,
    selectedFilter: JobAlertFilter,
    onSelectFilter: (JobAlertFilter) -> Unit,
    onSimulateNewAlert: () -> Unit,
    onAddCustomAlert: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpacing.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Campaign,
                    contentDescription = "PSU HR Recruitment Notifications",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "PSU HR Recruitment Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "$totalCount curated & custom notifications • $remindersCount reminder(s) active",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onAddCustomAlert,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("add_custom_job_alert_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add custom PSU job alert",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add Alert", style = MaterialTheme.typography.labelMedium)
                }

                FilledTonalButton(
                    onClick = onSimulateNewAlert,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("simulate_job_alert_push_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = "Test push alert",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Test Alert", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(adaptive.chipSpacing)
        ) {
            JobAlertFilter.entries.forEach { filter ->
                val label = when (filter) {
                    JobAlertFilter.REMINDERS -> "${filter.label} ($remindersCount)"
                    else -> filter.label
                }
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("job_alert_filter_${filter.code.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PsuJobNotificationCard(
    notification: PsuJobNotification,
    activeReminder: JobAlertReminder?,
    onRemindMeClick: () -> Unit,
    onTrackExam: () -> Unit,
    onLockExam: () -> Unit,
    onDeleteCustomAlert: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpacing.current
    val isReminded = activeReminder != null

    val statusColor = when (notification.statusTag) {
        "CLOSING SOON" -> MaterialTheme.colorScheme.error
        "OPEN NOW" -> EmeraldSuccess
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isReminded) 1.5.dp else 1.dp,
            color = if (isReminded) EmeraldSuccess.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("psu_job_alert_card_${notification.id}")
    ) {
        Column(
            modifier = Modifier.padding(adaptive.cardPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Meta Strip: Status Badge + Maharatna/Navratna Pill + Custom Badge + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = statusColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = notification.statusTag,
                            style = MonoLabelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = notification.psuCategory,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    if (notification.isCustom) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "CUSTOM",
                                style = MonoLabelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = notification.postedAgoLabel,
                        style = MonoLabelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (notification.isCustom && onDeleteCustomAlert != null) {
                        IconButton(
                            onClick = onDeleteCustomAlert,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("delete_custom_alert_${notification.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete custom PSU alert",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Organization + Role + Advt Ref
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = notification.organization,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = notification.roleTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Advt: ${notification.advtRef} • ${notification.portalHint}",
                    style = MonoLabelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Structured Metadata Chips: Vacancies, Pay Scale, Deadline
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = notification.vacanciesLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Payments,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = notification.payScale,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Event,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Closes ${notification.deadlineDate} (${notification.daysUntilDeadline}d)",
                            style = MonoLabelSmall,
                            color = statusColor
                        )
                    }
                }
            }

            // Eligibility & Syllabus Overlap
            Text(
                text = "Eligibility: ${notification.experienceRequired}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Syllabus Overlap: ${notification.syllabusOverlap}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            // Primary Remind Me Button (Min 48dp Touch Target)
            if (activeReminder != null) {
                FilledTonalButton(
                    onClick = onRemindMeClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = EmeraldSuccess.copy(alpha = 0.16f),
                        contentColor = EmeraldSuccess
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("remind_me_btn_${notification.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = "Manage reminder",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Reminded ✓ (${activeReminder.reminderLabel}) • Tap to Edit",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Button(
                    onClick = onRemindMeClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("remind_me_btn_${notification.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = "Set reminder for ${notification.shortOrg}",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Remind Me Before Deadline",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Secondary Track / Lock Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTrackExam,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Track Exam", style = MaterialTheme.typography.labelMedium)
                }
                FilledTonalButton(
                    onClick = onLockExam,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Lock Target", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun JobAlertReminderDialog(
    notification: PsuJobNotification,
    activeReminder: JobAlertReminder?,
    onDismiss: () -> Unit,
    onSchedulePreset: (JobReminderPreset) -> Unit,
    onCancelReminder: () -> Unit
) {
    val context = LocalContext.current
    var pendingPreset by remember { mutableStateOf<JobReminderPreset?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        // Proceed with scheduling whether granted or denied (in-app reminder is still saved)
        pendingPreset?.let { preset ->
            onSchedulePreset(preset)
            pendingPreset = null
        }
    }

    fun triggerPreset(preset: JobReminderPreset) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !DailyBriefingReceiver.hasNotificationPermission(context)
        ) {
            pendingPreset = preset
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSchedulePreset(preset)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = if (activeReminder != null) {
                    "Manage ${notification.shortOrg} Reminder"
                } else {
                    "Remind Me: ${notification.shortOrg} HR"
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${notification.roleTitle}\nApplication closes: ${notification.deadlineDate} (${notification.daysUntilDeadline} days left)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                JobReminderPreset.entries.forEach { preset ->
                    val isSelected = activeReminder?.reminderLabel == preset.shortTag
                    Surface(
                        color = if (isSelected) {
                            EmeraldSuccess.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { triggerPreset(preset) }
                            .testTag("reminder_preset_${preset.code.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (preset == JobReminderPreset.INSTANT_AND_24H) {
                                        "Sends an instant confirmation alert + 24h deadline ping"
                                    } else {
                                        "Schedules an on-device PSU recruitment notification"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Active reminder preset",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (activeReminder != null) {
                TextButton(
                    onClick = onCancelReminder,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("cancel_job_reminder_btn")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remove Reminder")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
        dismissButton = {
            if (activeReminder != null) {
                TextButton(onClick = onDismiss) { Text("Done") }
            }
        }
    )
}

@Composable
fun CustomJobAlertEditorDialog(
    onDismiss: () -> Unit,
    onSave: (
        organization: String,
        psuCategory: String,
        roleTitle: String,
        vacanciesLabel: String,
        payScale: String,
        deadlineDate: String,
        portalHint: String,
        syllabusOverlap: String,
        advtRef: String
    ) -> String?
) {
    var organization by remember { mutableStateOf("") }
    var psuCategory by remember { mutableStateOf("Maharatna") }
    var roleTitle by remember { mutableStateOf("Executive Trainee (HR)") }
    var vacanciesLabel by remember { mutableStateOf("20 HR Posts") }
    var payScale by remember { mutableStateOf("₹60,000–₹1,80,000 (E1)") }
    var deadlineDate by remember { mutableStateOf(com.example.data.DateUtil.defaultUpcomingDate(15)) }
    var portalHint by remember { mutableStateOf("") }
    var syllabusOverlap by remember { mutableStateOf("Core HR · 4 Labour Codes · Aptitude") }
    var advtRef by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Maharatna", "Navratna", "Miniratna-I", "Govt / PSU")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom PSU HR Alert") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Track any new PSU recruitment notice directly in your app without editing code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!validationError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = organization,
                    onValueChange = { organization = it; validationError = null },
                    label = { Text("PSU / Organization *") },
                    placeholder = { Text("e.g., GAIL (India) Limited") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_alert_org_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = psuCategory == cat,
                            onClick = { psuCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                OutlinedTextField(
                    value = roleTitle,
                    onValueChange = { roleTitle = it; validationError = null },
                    label = { Text("Post / Role Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_alert_role_input")
                )

                OutlinedTextField(
                    value = deadlineDate,
                    onValueChange = { deadlineDate = it; validationError = null },
                    label = { Text("Closing Date (YYYY-MM-DD) *") },
                    placeholder = { Text("2026-12-20") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_alert_deadline_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = vacanciesLabel,
                        onValueChange = { vacanciesLabel = it },
                        label = { Text("Vacancies") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = advtRef,
                        onValueChange = { advtRef = it },
                        label = { Text("Advt Ref") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = payScale,
                    onValueChange = { payScale = it },
                    label = { Text("Pay Scale / Grade") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = portalHint,
                    onValueChange = { portalHint = it; validationError = null },
                    label = { Text("Official Portal (https://... or domain)") },
                    placeholder = { Text("https://gailonline.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_alert_portal_input")
                )

                OutlinedTextField(
                    value = syllabusOverlap,
                    onValueChange = { syllabusOverlap = it },
                    label = { Text("Syllabus / CBT Pattern Notes") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = onSave(
                        organization,
                        psuCategory,
                        roleTitle,
                        vacanciesLabel,
                        payScale,
                        deadlineDate,
                        portalHint,
                        syllabusOverlap,
                        advtRef
                    )
                    if (err == null) {
                        onDismiss()
                    } else {
                        validationError = err
                    }
                },
                modifier = Modifier.testTag("save_custom_alert_confirm_btn")
            ) {
                Text("Save Alert")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
