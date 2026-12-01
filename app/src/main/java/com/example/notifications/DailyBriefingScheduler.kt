package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object DailyBriefingScheduler {
    private const val REQUEST_CODE = 8080

    fun scheduleDailyBriefing(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        headline: String,
        body: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyBriefingReceiver::class.java).apply {
            putExtra(DailyBriefingReceiver.EXTRA_TITLE, headline)
            putExtra(DailyBriefingReceiver.EXTRA_BODY, body)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        if (!enabled) return

        DailyBriefingReceiver.ensureChannel(context)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // Uses Play-Policy-compliant setInexactRepeating (no SCHEDULE_EXACT_ALARM needed)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun scheduleDailyBriefing(context: Context, hour: Int, minute: Int) {
        scheduleDailyBriefing(
            context = context,
            enabled = true,
            hour = hour,
            minute = minute,
            headline = "8:00 AM PSU Pulse Dynamic Schedule",
            body = "Your non-repeating morning study blocks & 0–1+ yr full-time PSU HR openings are ready."
        )
    }

    fun cancelDailyBriefing(context: Context) {
        scheduleDailyBriefing(
            context = context,
            enabled = false,
            hour = 8,
            minute = 0,
            headline = "",
            body = ""
        )
    }

    fun requestCodeForAlert(alertId: String): Int {
        return 9100 + (alertId.hashCode() and 0x0FFF)
    }

    fun scheduleJobAlertReminder(
        context: Context,
        alertId: String,
        title: String,
        body: String,
        triggerAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val reqCode = requestCodeForAlert(alertId)
        val intent = Intent(context, DailyBriefingReceiver::class.java).apply {
            putExtra(DailyBriefingReceiver.EXTRA_TITLE, title)
            putExtra(DailyBriefingReceiver.EXTRA_BODY, body)
            putExtra(DailyBriefingReceiver.EXTRA_CHANNEL_ID, DailyBriefingReceiver.JOB_ALERT_CHANNEL_ID)
            putExtra(DailyBriefingReceiver.EXTRA_NOTIFICATION_ID, reqCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        DailyBriefingReceiver.ensureJobAlertChannel(context)
        // Uses Play-Policy-compliant inexact AlarmManager.set (no SCHEDULE_EXACT_ALARM needed)
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelJobAlertReminder(context: Context, alertId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val reqCode = requestCodeForAlert(alertId)
        val intent = Intent(context, DailyBriefingReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
