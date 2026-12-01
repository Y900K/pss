package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.DailyStudyPlanWidgetEngine
import com.example.data.DateUtil
import com.example.data.StudyLocalRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

object StudyPlanWidgetUpdater {
    const val ACTION_REFRESH_WIDGET = "com.example.widget.ACTION_REFRESH_STUDY_PLAN_WIDGET"

    fun requestUpdate(context: Context) {
        runCatching {
            val appCtx = context.applicationContext
            val manager = AppWidgetManager.getInstance(appCtx)
            val component = ComponentName(appCtx, StudyPlanAppWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val intent = Intent(appCtx, StudyPlanAppWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            appCtx.sendBroadcast(intent)
        }
    }
}

class StudyPlanAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        refreshWidgetsAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == StudyPlanWidgetUpdater.ACTION_REFRESH_WIDGET) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, StudyPlanAppWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                refreshWidgetsAsync(context, manager, ids)
            }
        }
    }

    private fun refreshWidgetsAsync(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appCtx = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val widgetState = withTimeoutOrNull(6_000L) {
                    val repo = StudyLocalRepository(appCtx)
                    val todayKey = DateUtil.todayKey()
                    val snapshot = repo.getWidgetSnapshot(todayKey)
                    DailyStudyPlanWidgetEngine.computeState(
                        profile = snapshot.profile,
                        todayBriefing = snapshot.todayBriefing,
                        mocks = snapshot.mocks,
                        todayKey = todayKey
                    )
                } ?: DailyStudyPlanWidgetEngine.computeState(null, null, emptyList())

                val views = buildRemoteViews(appCtx, widgetState)
                appWidgetIds.forEach { widgetId ->
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } catch (_: Throwable) {
                // Never crash Launcher host process
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildRemoteViews(
        context: Context,
        state: com.example.data.DailyStudyPlanWidgetState
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_study_plan)

        val titleText = "${state.planTimeLabel} AI Study Plan • ${state.lockedExamShort}"
        views.setTextViewText(R.id.widget_title, titleText)
        views.setTextViewText(R.id.widget_streak_badge, "${state.currentStreak}d 🔥")
        views.setTextViewText(R.id.widget_headline, state.headline)

        val nextLine = when {
            state.totalTasks > 0 && state.nextTaskId != null ->
                "Next (${state.completedTasks}/${state.totalTasks}): ${state.nextTaskTitle}"
            state.totalTasks > 0 ->
                "Done (${state.completedTasks}/${state.totalTasks}): ${state.nextTaskTitle}"
            else -> state.nextTaskTitle
        }
        views.setTextViewText(R.id.widget_next_task, nextLine)

        val goalLabel = if (state.goalAchieved && state.overachievedMinutes > 0) {
            "Goal Met: ${state.completedMinutesToday}/${state.dailyGoalMinutes} min (+${state.overachievedMinutes}m)"
        } else {
            "Daily Goal: ${state.completedMinutesToday} / ${state.dailyGoalMinutes} min"
        }
        views.setTextViewText(R.id.widget_goal_label, goalLabel)
        views.setTextViewText(R.id.widget_goal_percent, "${state.progressPercent}%")
        views.setProgressBar(R.id.widget_goal_progress, 100, state.progressPercent, false)

        // Tap card -> launch PSU Pulse
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            401,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)

        // Tap refresh button -> re-read Room snapshot immediately
        val refreshIntent = Intent(context, StudyPlanAppWidgetProvider::class.java).apply {
            action = StudyPlanWidgetUpdater.ACTION_REFRESH_WIDGET
        }
        val refreshPendingIntent = PendingIntent.getBroadcast(
            context,
            402,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)

        return views
    }
}
