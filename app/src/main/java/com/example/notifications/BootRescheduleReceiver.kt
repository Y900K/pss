package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.local.PsuPulseDao
import com.example.data.local.PsuPulseDatabase
import com.example.widget.StudyPlanWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Restores all scheduled Daily 8 AM Briefing and PSU HR Job Alert alarms after a phone reboot
 * or APK update (since Android clears AlarmManager registrations on reboot/reinstall).
 */
class BootRescheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                withTimeoutOrNull(8_000L) {
                    val dao = PsuPulseDatabase.getInstance(appContext).dao()
                    val count = rescheduleAllPendingAlarms(appContext, dao, System.currentTimeMillis())
                    StudyPlanWidgetUpdater.requestUpdate(appContext)
                    Log.i(TAG, "Boot/Update alarm recovery & widget refresh completed: $count alarm(s) restored.")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Boot alarm recovery skipped: ${e.localizedMessage}")
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "BootRescheduleReceiver"

        /**
         * Reads persisted user profile and future job alert reminders from Room and
         * re-registers their Play-Policy-compliant inexact alarms.
         * Returns the total number of alarms re-scheduled.
         */
        suspend fun rescheduleAllPendingAlarms(
            context: Context,
            dao: PsuPulseDao,
            nowMillis: Long = System.currentTimeMillis()
        ): Int {
            var restoredCount = 0

            val profile = dao.getProfileOnce()
            if (profile != null && profile.briefingEnabled) {
                DailyBriefingScheduler.scheduleDailyBriefing(
                    context = context,
                    hour = profile.briefingHour.toInt().coerceIn(0, 23),
                    minute = profile.briefingMinute.toInt().coerceIn(0, 59)
                )
                restoredCount++
            }

            val reminders = dao.getJobAlertRemindersOnce()
            reminders.forEach { r ->
                if (r.remindAtMillis > nowMillis) {
                    DailyBriefingScheduler.scheduleJobAlertReminder(
                        context = context,
                        alertId = r.alertId,
                        title = "PSU HR Deadline: ${r.organization}",
                        body = "${r.roleTitle} — closes ${r.deadlineDate} (${r.reminderLabel}).",
                        triggerAtMillis = r.remindAtMillis
                    )
                    restoredCount++
                }
            }
            return restoredCount
        }
    }
}
