package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.DailyStudyPlanWidgetEngine
import com.example.data.DateUtil
import com.example.data.GeminiAiRepository
import com.example.data.StudyLocalRepository
import com.example.data.UserProfile
import com.example.widget.StudyPlanWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class DailyBriefingReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val fallbackTitle = intent.getStringExtra(EXTRA_TITLE)
            ?: "8:00 AM PSU Pulse Briefing"
        val fallbackBody = intent.getStringExtra(EXTRA_BODY)
            ?: "Time for your morning HR & CWC PG study sprint! Review your weak areas, check today's visual lesson, and inspect new 1+ yr HR PSU job alerts."
        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: CHANNEL_ID
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, NOTIFICATION_ID)
        if (channelId == JOB_ALERT_CHANNEL_ID) {
            postJobAlertNotification(context, notificationId, fallbackTitle, fallbackBody)
            return
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                var liveTitle = fallbackTitle
                var liveBody = fallbackBody
                withTimeoutOrNull(8_000L) {
                    val repo = StudyLocalRepository(appContext)
                    val todayKey = DateUtil.todayKey()
                    val snapshot = repo.getWidgetSnapshot(todayKey)
                    val profile = snapshot.profile ?: UserProfile()
                    val briefing = if (snapshot.todayBriefing == null || snapshot.todayBriefing.studyItems.isEmpty()) {
                        val seeded = GeminiAiRepository.buildDeterministicMorningSchedule(
                            profile = profile,
                            topics = repo.getSyllabusTopicsOnce(),
                            recentMocks = snapshot.mocks,
                            todayKey = todayKey
                        )
                        repo.saveDailyBriefing(seeded)
                        seeded
                    } else {
                        snapshot.todayBriefing
                    }

                    val widgetState = DailyStudyPlanWidgetEngine.computeState(
                        profile = profile,
                        todayBriefing = briefing,
                        mocks = snapshot.mocks,
                        todayKey = todayKey
                    )

                    liveTitle = "${briefing.headline} (${widgetState.progressPercent}% Goal)"
                    val topJob = briefing.jobAlerts.firstOrNull()?.let {
                        "Job Watch: ${it.organization} — ${it.roleTitle}"
                    } ?: "0–1+ Yr PSU HR Job Watch Active"
                    liveBody = "Next: ${widgetState.nextTaskTimeSlot} • ${widgetState.nextTaskTitle}\n" +
                        "Daily Goal: ${widgetState.completedMinutesToday}/${widgetState.dailyGoalMinutes} min • Streak: ${widgetState.currentStreak}d\n$topJob"

                    StudyPlanWidgetUpdater.requestUpdate(appContext)
                }
                postBriefingNotification(appContext, liveTitle, liveBody)
            } catch (_: Exception) {
                postBriefingNotification(appContext, fallbackTitle, fallbackBody)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "psu_pulse_daily_briefing"
        const val JOB_ALERT_CHANNEL_ID = "psu_pulse_job_alerts"
        const val NOTIFICATION_ID = 8001
        const val EXTRA_TITLE = "extra_briefing_title"
        const val EXTRA_BODY = "extra_briefing_body"
        const val EXTRA_CHANNEL_ID = "extra_channel_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun ensureJobAlertChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    JOB_ALERT_CHANNEL_ID,
                    context.getString(R.string.job_alert_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.job_alert_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun hasNotificationPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        fun postBriefingNotification(context: Context, title: String, body: String): Boolean {
            ensureChannel(context)
            return postNotificationInternal(context, CHANNEL_ID, NOTIFICATION_ID, title, body)
        }

        fun postJobAlertNotification(
            context: Context,
            notificationId: Int,
            title: String,
            body: String
        ): Boolean {
            ensureJobAlertChannel(context)
            return postNotificationInternal(context, JOB_ALERT_CHANNEL_ID, notificationId, title, body)
        }

        private fun postNotificationInternal(
            context: Context,
            channelId: String,
            notificationId: Int,
            title: String,
            body: String
        ): Boolean {
            if (!hasNotificationPermission(context)) return false

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(contentPendingIntent)
                .setAutoCancel(true)
                .build()

            return try {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }

        fun showBriefingNotification(context: Context, title: String, body: String): Boolean {
            return postBriefingNotification(context, title, body)
        }
    }
}
