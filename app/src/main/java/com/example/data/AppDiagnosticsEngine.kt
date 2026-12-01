package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.example.BuildConfig

data class AppHealthDiagnosticsReport(
    val appVersionLabel: String = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
    val roomSchemaVersion: Int = 6,
    val networkStatus: NetworkStatus = NetworkStatus(),
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val notificationPermissionGranted: Boolean = true,
    val batteryOptimizationIgnored: Boolean = false,
    val activeRemindersCount: Int = 0,
    val customAlertsCount: Int = 0,
    val hasInterruptedQuizDraft: Boolean = false,
    val interruptedDraftTitle: String = "",
    val vaultBackupTimestampMillis: Long = 0L,
    val protectedRecordsCount: Int = 0,
    val lastCrashReport: CrashReportRecord? = null,
    val overallGrade: String = "HEALTHY" // "HEALTHY", "ATTENTION", "OFFLINE"
)

/**
 * Aggregates live device, permission, battery, database, cloud sync, and crash shield telemetry
 * into a plain-English Owner Health & Diagnostic Report.
 */
object AppDiagnosticsEngine {

    fun collectReport(
        context: Context,
        networkStatus: NetworkStatus,
        cloudSyncState: CloudSyncState,
        activeRemindersCount: Int,
        customAlertsCount: Int,
        savedQuizDraft: ActiveQuizSession?,
        vaultBackupTimestampMillis: Long,
        protectedRecordsCount: Int
    ): AppHealthDiagnosticsReport {
        val appCtx = context.applicationContext

        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appCtx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val batteryExempt = runCatching {
            val pm = appCtx.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(appCtx.packageName) ?: false
        }.getOrDefault(false)

        val crashReport = CrashShieldHandler.getLastCrashReport(appCtx)

        val grade = when {
            !networkStatus.isOnline -> "OFFLINE"
            crashReport != null || !notificationGranted || cloudSyncState.lastError != null -> "ATTENTION"
            else -> "HEALTHY"
        }

        return AppHealthDiagnosticsReport(
            appVersionLabel = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
            roomSchemaVersion = 6,
            networkStatus = networkStatus,
            cloudSyncState = cloudSyncState,
            notificationPermissionGranted = notificationGranted,
            batteryOptimizationIgnored = batteryExempt,
            activeRemindersCount = activeRemindersCount,
            customAlertsCount = customAlertsCount,
            hasInterruptedQuizDraft = savedQuizDraft != null,
            interruptedDraftTitle = savedQuizDraft?.title.orEmpty(),
            vaultBackupTimestampMillis = vaultBackupTimestampMillis,
            protectedRecordsCount = protectedRecordsCount,
            lastCrashReport = crashReport,
            overallGrade = grade
        )
    }
}
