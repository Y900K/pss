package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppHealthDiagnosticsReport
import com.example.data.AppUpdateCheckState
import com.example.data.CrashShieldHandler
import com.example.data.GitHubUpdateChecker
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppHealthConsoleScreen(
    report: AppHealthDiagnosticsReport,
    updateState: AppUpdateCheckState = AppUpdateCheckState(),
    onRefresh: () -> Unit,
    onCheckForUpdate: () -> Unit = {},
    onSyncCloudNow: () -> Unit,
    onOpenGoogleSignIn: () -> Unit,
    onRunIntegrityRepair: () -> Unit,
    onClearCrashReport: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val adaptive = LocalAdaptiveSpacing.current
    var showHandbook by remember { mutableStateOf(true) }
    var copiedFeedback by remember { mutableStateOf(false) }
    var issueCopiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onRefresh()
    }

    val statusColor = when (report.overallGrade) {
        "HEALTHY" -> EmeraldSuccess
        "OFFLINE" -> AmberWarning
        else -> MaterialTheme.colorScheme.error
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { Text("App Health & Owner Console") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("health_console_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("health_console_refresh_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh health status")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = adaptive.screenPaddingH, vertical = adaptive.screenPaddingV),
            verticalArrangement = Arrangement.spacedBy(adaptive.sectionGap)
        ) {
            // 1. Overall Traffic-Light Summary Banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (report.overallGrade == "HEALTHY") Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                            contentDescription = "Overall status",
                            tint = statusColor,
                            modifier = Modifier.size(34.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (report.overallGrade) {
                                    "HEALTHY" -> "All Personal APK Systems Healthy"
                                    "OFFLINE" -> "Offline Mode — On-Device Vault Active"
                                    else -> "Action Recommended Below"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "PSU Pulse ${report.appVersionLabel} • Room Schema v${report.roomSchemaVersion} • Min Android 7.0 (API 24)",
                                style = MonoLabelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Live Network & Cloud Sync Traffic-Light Cards
            item {
                DiagnosticSectionCard(
                    icon = if (report.networkStatus.isOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                    title = "Live Connectivity: ${report.networkStatus.transportLabel}",
                    badgeText = if (report.networkStatus.isOnline) "ONLINE" else "OFFLINE",
                    badgeColor = if (report.networkStatus.isOnline) EmeraldSuccess else AmberWarning,
                    body = if (report.networkStatus.isOnline) {
                        "Dual-AI (Gemini + NVIDIA NIM fallback) and Google Cloud Sync are ready."
                    } else {
                        "No active internet connection. All preloaded lessons, flashcards, mock history, and Room database features continue working offline."
                    }
                )
            }

            item {
                val cloud = report.cloudSyncState
                val lastSyncStr = if (cloud.lastSyncedAtMillis > 0L) {
                    SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(cloud.lastSyncedAtMillis))
                } else {
                    "Not synced yet"
                }
                DiagnosticSectionCard(
                    icon = if (cloud.isSignedIn) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                    title = if (cloud.isSignedIn) "Google Cloud Sync Active" else "Local-Only Mode (Not Signed In)",
                    badgeText = if (cloud.isSignedIn) "CLOUD ON" else "LOCAL ONLY",
                    badgeColor = if (cloud.isSignedIn) EmeraldSuccess else AmberWarning,
                    body = if (cloud.isSignedIn) {
                        "Account: ${cloud.userEmail.ifBlank { cloud.userName }}\nLast synced: $lastSyncStr • ${cloud.lastStatusNote}"
                    } else {
                        "Your data is stored safely on this phone. Sign in with Google to back up streaks, mocks, flashcards, and custom alerts across devices."
                    },
                    actionContent = {
                        if (cloud.isSignedIn) {
                            FilledTonalButton(
                                onClick = onSyncCloudNow,
                                enabled = !cloud.syncing && report.networkStatus.isOnline,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("health_sync_cloud_now_btn")
                            ) {
                                Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (cloud.syncing) "Syncing with Google Cloud..." else "Sync Now with Google Cloud")
                            }
                        } else {
                            Button(
                                onClick = onOpenGoogleSignIn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("health_sign_in_google_btn")
                            ) {
                                Icon(Icons.Filled.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign in with Google for Cloud Backup")
                            }
                        }
                    }
                )
            }

            // 3. Notifications, Reboot Guard & Battery Optimization
            item {
                DiagnosticSectionCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = "Alarms, Reboot Guard & Battery",
                    badgeText = if (report.notificationPermissionGranted) "ARMED" else "CHECK",
                    badgeColor = if (report.notificationPermissionGranted) EmeraldSuccess else MaterialTheme.colorScheme.error,
                    body = buildString {
                        append("Notification Permission: ${if (report.notificationPermissionGranted) "Allowed ✓" else "Blocked — enable in Android Settings"}\n")
                        append("Reboot Recovery Receiver: Registered ✓ (re-arms 8 AM briefing & ${report.activeRemindersCount} job reminder(s) after phone restarts)\n")
                        append("Battery Mode: ${if (report.batteryOptimizationIgnored) "Unrestricted ✓ (reliable morning alarms)" else "Optimized (Xiaomi/Samsung/Vivo phones may delay 8 AM alerts unless set to Unrestricted)"}")
                    },
                    actionContent = {
                        OutlinedButton(
                            onClick = { openAppSettingsForBattery(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("open_battery_settings_btn")
                        ) {
                            Icon(Icons.Filled.BatterySaver, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Phone Battery / App Settings")
                        }
                    }
                )
            }

            // 4. Room v6 Database, Atomic Vault & CBT Draft Shield
            item {
                val backupStr = if (report.vaultBackupTimestampMillis > 0L) {
                    SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(report.vaultBackupTimestampMillis))
                } else {
                    "Initializing..."
                }
                DiagnosticSectionCard(
                    icon = Icons.Filled.Shield,
                    title = "Room v${report.roomSchemaVersion} & Atomic Self-Healing Vault",
                    badgeText = "${report.protectedRecordsCount} RECS",
                    badgeColor = EmeraldSuccess,
                    body = buildString {
                        append("Last Verified Local Snapshot: $backupStr\n")
                        append("Owner Custom PSU Alerts: ${report.customAlertsCount} saved\n")
                        append("CBT Mock Auto-Save Draft: ${if (report.hasInterruptedQuizDraft) "Saved draft ready (${report.interruptedDraftTitle})" else "No interrupted mock pending"}")
                    },
                    actionContent = {
                        FilledTonalButton(
                            onClick = onRunIntegrityRepair,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("health_run_integrity_btn")
                        ) {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Verify Integrity & Refresh Atomic Backup")
                        }
                    }
                )
            }

            // 5. Global Crash Shield Diagnostic Log
            item {
                val crash = report.lastCrashReport
                DiagnosticSectionCard(
                    icon = Icons.Filled.BugReport,
                    title = "Global Crash Recovery Shield",
                    badgeText = if (crash == null) "0 CRASHES" else "CAPTURED",
                    badgeColor = if (crash == null) EmeraldSuccess else MaterialTheme.colorScheme.error,
                    body = if (crash == null) {
                        "No unexpected crashes recorded. If an error ever happens, Crash Shield captures a private sanitized trace here (zero emails or keys)."
                    } else {
                        val timeStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(crash.timestampMillis))
                        "Last event ($timeStr) on thread '${crash.threadName}':\n${crash.exceptionClass}: ${crash.summaryMessage}"
                    },
                    actionContent = if (crash != null) {
                        {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val text = CrashShieldHandler.formatShareableReport(crash, report.appVersionLabel)
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("PSU Pulse Crash Report", text))
                                        copiedFeedback = true
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_crash_report_btn")
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (copiedFeedback) "Copied ✓" else "Copy Trace")
                                }
                                OutlinedButton(
                                    onClick = {
                                        copiedFeedback = false
                                        onClearCrashReport()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("clear_crash_report_btn")
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Clear Log")
                                }
                            }
                        }
                    } else null
                )
            }

            // 6. Free App Upgrades & GitHub Issue Support
            item {
                val updateInfo = updateState.info
                val updateBadge = when {
                    updateState.checking -> "CHECKING"
                    updateInfo?.updateAvailable == true -> "UPDATE"
                    updateState.checkedOnce && updateState.errorMessage == null -> "LATEST"
                    else -> "FREE CI"
                }
                val updateBadgeColor = when {
                    updateInfo?.updateAvailable == true -> AmberWarning
                    updateState.errorMessage != null -> MaterialTheme.colorScheme.error
                    else -> EmeraldSuccess
                }
                DiagnosticSectionCard(
                    icon = Icons.Filled.SystemUpdate,
                    title = "Free App Upgrades & GitHub Issues",
                    badgeText = updateBadge,
                    badgeColor = updateBadgeColor,
                    body = buildString {
                        append("Installed: ${report.appVersionLabel}\n")
                        append(updateState.statusMessage)
                        if (!updateState.errorMessage.isNullOrBlank()) {
                            append("\nNote: ${updateState.errorMessage}")
                        }
                        if (updateInfo != null && updateInfo.publishedAt.isNotBlank()) {
                            append("\nPublished: ${updateInfo.publishedAt.take(10)} • ${updateInfo.apkAssetName}")
                        }
                    },
                    actionContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = onCheckForUpdate,
                                enabled = !updateState.checking,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("check_github_update_btn")
                            ) {
                                if (updateState.checking) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Checking GitHub Releases...")
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Check Free GitHub Update")
                                }
                            }
                            if (updateInfo != null) {
                                Button(
                                    onClick = { openExternalUrl(context, updateInfo.downloadUrl) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("download_latest_apk_btn")
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Download ${updateInfo.apkAssetName} (${GitHubUpdateChecker.formatSizeMb(updateInfo.apkSizeBytes)})")
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val diagSummary = buildSanitizedDiagnosticsSummary(report)
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("PSU Pulse Diagnostics", diagSummary))
                                    issueCopiedFeedback = true
                                    openExternalUrl(context, GitHubUpdateChecker.NEW_ISSUE_URL)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("report_github_issue_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (issueCopiedFeedback) {
                                        "Diagnostics Copied ✓ Opening GitHub Issues"
                                    } else {
                                        "Copy Diagnostics & Open GitHub Issue"
                                    }
                                )
                            }
                        }
                    }
                )
            }

            // 7. Expandable Owner's Personal APK & Old-Phone Sideload Handbook
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showHandbook = !showHandbook }
                                .testTag("owner_handbook_toggle"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Owner's Free Personal APK Handbook",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Direct USB / single-APK sideloading on older phones ($0 cost)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showHandbook) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (showHandbook) "Collapse handbook" else "Expand handbook"
                            )
                        }

                        AnimatedVisibility(visible = showHandbook) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider()
                                HandbookBullet(
                                    title = "1. Export ONE Universal APK (Not AAB) — Free",
                                    body = "In AI Studio Settings, choose Generate APK (never AAB, which is only for paid Play Store). Or push to GitHub and download the single universal APK from the free GitHub Actions build."
                                )
                                HandbookBullet(
                                    title = "2. Copy via USB or Download Directly to Old Phone",
                                    body = "Connect phone via USB (File Transfer / MTP) and copy the .apk to Downloads — OR upload the .apk to your Google Drive / Telegram Saved Messages and download it on your old phone."
                                )
                                HandbookBullet(
                                    title = "3. Direct Sideload Install (Android 7.0+)",
                                    body = "Tap the .apk in your phone's Files app. Allow 'Install unknown apps' for Files/Chrome (Android 8+) or turn on 'Unknown sources' in Settings → Security (Android 7). If Play Protect prompts, tap 'More details → Install anyway'."
                                )
                                HandbookBullet(
                                    title = "4. Updating Later Without Losing Study Data",
                                    body = "Always install future APKs built from the same signing type (Debug APK over Debug APK). Android updates in-place while preserving 100% of your Room DB, and Google Cloud Sync keeps an off-device copy."
                                )
                                HandbookBullet(
                                    title = "5. Adding New PSU HR Notices Without Coding",
                                    body = "Tap '+ Add Alert' right inside the Today tab's PSU HR Recruitment Alerts section whenever a new BHEL, GAIL, IOCL, NTPC, or CWC notice drops."
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DiagnosticSectionCard(
    icon: ImageVector,
    title: String,
    badgeText: String,
    badgeColor: Color,
    body: String,
    actionContent: (@Composable () -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MonoLabelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            actionContent?.invoke()
        }
    }
}

@Composable
private fun HandbookBullet(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun openAppSettingsForBattery(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun openExternalUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}

private fun buildSanitizedDiagnosticsSummary(report: AppHealthDiagnosticsReport): String = buildString {
    appendLine("PSU Pulse Sanitized Diagnostics")
    appendLine("- App Version: ${report.appVersionLabel}")
    appendLine("- Room Schema: v${report.roomSchemaVersion}")
    appendLine("- Overall Grade: ${report.overallGrade}")
    appendLine("- Network: ${report.networkStatus.transportLabel} (Online=${report.networkStatus.isOnline})")
    appendLine("- Notifications Granted: ${report.notificationPermissionGranted}")
    appendLine("- Battery Unrestricted: ${report.batteryOptimizationIgnored}")
    appendLine("- Protected Records: ${report.protectedRecordsCount}")
    val crash = report.lastCrashReport
    if (crash != null) {
        appendLine("- Last Crash Shield Event: ${crash.exceptionClass}: ${crash.summaryMessage}")
    } else {
        appendLine("- Last Crash Shield Event: None")
    }
}
