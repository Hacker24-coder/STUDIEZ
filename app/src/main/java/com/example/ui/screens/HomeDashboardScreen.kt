package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StudiezRepository
import com.example.data.StudyTask
import com.example.data.TaskPriority
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import com.example.viewmodel.StudiezDashboardData
import com.example.viewmodel.StudiezViewModel
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    data: StudiezDashboardData,
    onQuickAddTask: () -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onOpenTasks: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenTimetable: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val todayIso = StudiezRepository.todayIsoDate()

    val firstName = data.profile.displayName.trim().substringBefore(" ").ifBlank { "Student" }
    val activeTasks = data.tasks.filter { !it.completed }
    val completedCount = data.tasks.count { it.completed }
    val totalGoal = maxOf(data.tasks.size, data.profile.weeklyTaskGoal.toInt().coerceAtLeast(1))
    val completionFraction = if (totalGoal > 0) (completedCount.toFloat() / totalGoal.toFloat()).coerceIn(0f, 1f) else 0f
    // When starter data is present with 1 completed task, show real ratio cleanly
    val displayPercent = (completionFraction * 100).toInt()
    val animatedSweep by animateFloatAsState(
        targetValue = 360f * completionFraction,
        animationSpec = tween(durationMillis = 700),
        label = "goalRing",
    )

    val todaySessions = data.focusSessions.filter { it.dateIso == todayIso }
    val todayFocusMinutes = todaySessions.sumOf { it.durationMinutes }

    val nextExam = data.exams.firstOrNull()

    // Determine today's classes from timetable matching current weekday (fallback to first day if weekend)
    val todayDayIndex = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        else -> 0
    }
    val activeDay = data.days.getOrNull(todayDayIndex) ?: data.days.firstOrNull()
    val periodMap = data.periods.associateBy { it.id }
    val todaysClasses = if (activeDay != null) {
        data.entries
            .filter { it.dayId == activeDay.id && it.subject.isNotBlank() }
            .sortedBy { periodMap[it.periodId]?.sortOrder ?: Long.MAX_VALUE }
    } else {
        emptyList()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 20.dp,
                bottom = 112.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Greeting & Quick Add
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = StudiezViewModel.formatTodayHeader(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                        Text(
                            text = "Hey, $firstName",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    StudiezPrimaryButton(
                        text = stringResource(R.string.quick_add),
                        leadingIcon = Icons.Rounded.Add,
                        onClick = onQuickAddTask,
                        testTagName = "dashboard_quick_add_button",
                    )
                }
            }

            // Weekly Progress Ring + Focus Minutes 2-Column Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Weekly Goal Card
                    StudiezGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = onOpenTasks,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier.size(96.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 8.dp.toPx()
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.10f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth),
                                    )
                                    drawArc(
                                        color = primary,
                                        startAngle = -90f,
                                        sweepAngle = animatedSweep.coerceAtLeast(if (completedCount > 0) 12f else 0f),
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    )
                                }
                                Text(
                                    text = "$displayPercent%",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Weekly goal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "$completedCount of $totalGoal tasks",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = extended.onSurfaceMuted,
                                )
                            }
                        }
                    }

                    // Focus Minutes Card
                    StudiezGlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        onClick = onOpenFocus,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = "Today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.onSurfaceMuted,
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${todayFocusMinutes}m",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Focus minutes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }

                            Text(
                                text = if (todaySessions.isNotEmpty()) {
                                    "${todaySessions.size} ${if (todaySessions.size == 1) "session" else "sessions"} logged"
                                } else {
                                    "Tap to start focus"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = primary,
                            )
                        }
                    }
                }
            }

            // Next Exam Countdown Card
            item {
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenExams,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    if (nextExam != null) {
                        val daysLeft = StudiezViewModel.computeDaysUntil(nextExam.examDateIso)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "NEXT EXAM",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = primary,
                                )
                                Text(
                                    text = nextExam.subject,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${nextExam.examDateLabel} · ${nextExam.timeAndRoom}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.onSurfaceMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(primary.copy(alpha = 0.15f))
                                    .border(1.dp, primary.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${daysLeft}d",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = primary,
                                    )
                                    Text(
                                        text = "left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extended.onSurfaceMuted,
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "NEXT EXAM",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = primary,
                                )
                                Text(
                                    text = "No upcoming exams",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tap to schedule your next exam countdown",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                        }
                    }
                }
            }

            // Today's Tasks Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Today's tasks",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${activeTasks.size} remaining",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = extended.onSurfaceMuted,
                            modifier = Modifier.clickable(onClick = onOpenTasks),
                        )
                    }

                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        val previewTasks = activeTasks.take(3)
                        if (previewTasks.isEmpty()) {
                            Text(
                                text = "All caught up for today! Tap Quick add to plan your next study task.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                            )
                        } else {
                            previewTasks.forEachIndexed { index, task ->
                                DashboardTaskRow(
                                    task = task,
                                    onToggle = { onToggleTask(task) },
                                )
                                if (index < previewTasks.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = extended.glassDivider,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Today's Classes Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Today's classes",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = activeDay?.name ?: "Timetable",
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onSurfaceMuted,
                            modifier = Modifier.clickable(onClick = onOpenTimetable),
                        )
                    }

                    if (todaysClasses.isEmpty()) {
                        StudiezGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onOpenTimetable,
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Text(
                                text = "No classes scheduled today. Tap to configure your weekly timetable.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                    } else {
                        val pairs = todaysClasses.take(4).chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            pairs.forEach { rowEntries ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowEntries.forEachIndexed { colIdx, entry ->
                                        val period = periodMap[entry.periodId]
                                        val isAccent = entry.highlighted || (colIdx == 0 && pairs.first() == rowEntries)
                                        StudiezGlassCard(
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenTimetable,
                                            contentPadding = PaddingValues(14.dp),
                                        ) {
                                            Text(
                                                text = period?.timeLabel?.ifBlank { period.shortCode } ?: "Class",
                                                style = StudiezMonoStyles.Small,
                                                color = if (isAccent) primary else extended.onSurfaceMuted,
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = entry.subject,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = entry.room.ifBlank { "Room TBA" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = extended.onSurfaceMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    if (rowEntries.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTaskRow(
    task: StudyTask,
    onToggle: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val priority = task.priorityEnum

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (task.completed) primary else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = when {
                            task.completed -> primary
                            priority == TaskPriority.HIGH -> primary
                            else -> Color.White.copy(alpha = 0.30f)
                        },
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (task.completed) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOf(task.subject, task.dueDateLabel).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    when (priority) {
                        TaskPriority.HIGH -> extended.neutralAccent.copy(alpha = 0.15f)
                        TaskPriority.MED -> Color.White.copy(alpha = 0.08f)
                        TaskPriority.LOW -> Color.White.copy(alpha = 0.06f)
                    },
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = priority.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (priority == TaskPriority.HIGH) extended.neutralAccent else extended.onSurfaceMuted,
            )
        }
    }
}
