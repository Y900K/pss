package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyStudyPlanWidgetState
import com.example.data.VisualMediaCatalog
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonoLabelSmall
import com.example.viewmodel.AiTaskState

/**
 * In-app "8 AM AI Study Plan & Daily Goal" home screen widget card driven directly
 * by StudyHubViewModel.dailyGoalWidgetState (shared state engine with the Android desktop widget).
 */
@Composable
fun StudyPlanDailyGoalWidgetCard(
    state: DailyStudyPlanWidgetState,
    briefingAiState: AiTaskState,
    onRefreshPlan: () -> Unit,
    onToggleNextTask: (String) -> Unit,
    onOpenScoreTrend: () -> Unit,
    onOpenPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val adaptive = LocalAdaptiveSpacing.current
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        label = "daily_goal_widget_progress"
    )
    val accentColor = if (state.goalAchieved) EmeraldSuccess else MaterialTheme.colorScheme.primary
    val isLoading = briefingAiState is AiTaskState.Loading

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (state.goalAchieved) {
                EmeraldSuccess.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("study_plan_daily_goal_widget_card")
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(adaptive.cardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Weighted Title + Non-Wrapping AI Provider Pill + Streak + Refresh
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${state.planTimeLabel} AI Study Plan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    NonWrappingPill(
                        text = state.aiProviderBadge,
                        containerColor = if (state.aiProviderBadge == "NVIDIA") {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (state.aiProviderBadge == "NVIDIA") {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }

                Spacer(Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    NonWrappingPill(
                        text = "${state.currentStreak}d",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        icon = Icons.Filled.LocalFireDepartment
                    )

                    IconButton(
                        onClick = onRefreshPlan,
                        enabled = !isLoading,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("widget_refresh_plan_btn")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh 8 AM AI Study Plan",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 8 AM Plan Summary Headline
            Text(
                text = state.headline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Daily Goal Progress Section
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.goalAchieved) {
                            if (state.overachievedMinutes > 0) {
                                "Daily Goal Met • ${state.completedMinutesToday}/${state.dailyGoalMinutes} min (+${state.overachievedMinutes}m)"
                            } else {
                                "Daily Goal Met • ${state.completedMinutesToday}/${state.dailyGoalMinutes} min"
                            }
                        } else {
                            "Daily Goal • ${state.completedMinutesToday} / ${state.dailyGoalMinutes} min"
                        },
                        style = MonoLabelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Text(
                        text = "${state.progressPercent}%",
                        style = MonoLabelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .testTag("widget_daily_goal_progress_bar"),
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.totalTasks > 0) {
                            "${state.completedTasks}/${state.totalTasks} plan blocks • ${state.lockedExamShort}"
                        } else {
                            "Target: ${state.lockedExamShort}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.mockMinutesToday > 0 || state.briefingCompletedMinutes > 0) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Plan ${state.briefingCompletedMinutes}m + Mocks ${state.mockMinutesToday}m",
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Compact Next-Action Strip with 1-Tap Complete Toggle
            val cleanNextTitle = VisualMediaCatalog.parseTopicScopePrefix(state.nextTaskTitle, "").third
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = state.nextTaskId != null || !state.hasPlan) {
                        val nextId = state.nextTaskId
                        if (nextId != null) {
                            onToggleNextTask(nextId)
                        } else if (!state.hasPlan && !isLoading) {
                            onRefreshPlan()
                        }
                    }
                    .testTag("widget_next_task_row")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            state.nextTaskId != null -> Icons.Filled.RadioButtonUnchecked
                            state.hasPlan && state.totalTasks > 0 -> Icons.Filled.CheckCircle
                            else -> Icons.Filled.AutoAwesome
                        },
                        contentDescription = if (state.nextTaskId != null) "Complete next task" else "Plan status",
                        tint = when {
                            state.hasPlan && state.nextTaskId == null && state.totalTasks > 0 -> EmeraldSuccess
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (state.nextTaskId != null) {
                                buildString {
                                    append("UP NEXT")
                                    if (state.nextTaskTimeSlot.isNotBlank()) append(" • ${state.nextTaskTimeSlot}")
                                    if (state.nextTaskMinutes > 0) append(" (${state.nextTaskMinutes}m)")
                                }
                            } else {
                                "TODAY'S FOCUS"
                            },
                            style = MonoLabelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cleanNextTitle,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (state.nextTaskId != null) {
                        Spacer(Modifier.width(8.dp))
                        NonWrappingPill(
                            text = "Done",
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Quick Action Footer: Score Trend Explorer + Practice Drill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenScoreTrend,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .testTag("widget_open_score_trend_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ShowChart,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Score Trend",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenPractice,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .testTag("widget_open_practice_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CBT Mock",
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
