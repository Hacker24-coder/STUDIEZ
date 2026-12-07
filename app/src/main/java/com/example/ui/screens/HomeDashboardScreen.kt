package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.components.StudiezLiquidDropAnchor
import com.example.ui.components.StudiezLiquidDropItem
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.LocalTransitionStyle
import com.example.ui.theme.StudiezMonoStyles
import com.example.ui.theme.StudiezMotion
import com.example.viewmodel.StudiezDashboardData
import com.example.viewmodel.StudiezViewModel
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    data: StudiezDashboardData,
    onQuickAddTask: () -> Unit,
    onQuickAddExam: () -> Unit,
    onQuickEditTimetable: () -> Unit,
    onQuickOpenCalendar: () -> Unit,
    onQuickStartFocus: () -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onOpenTasks: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenTimetable: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val transitionStyle = LocalTransitionStyle.current
    val fontScale = LocalFontScale.current
    val primary = MaterialTheme.colorScheme.primary
    val todayIso = StudiezRepository.todayIsoDate()
    val circleBadgeSize = (72f * fontScale.coerceIn(0.95f, 1.22f)).dp

    val firstName = data.profile.displayName.trim().substringBefore(" ").ifBlank { "Student" }
    val activeTasks = data.tasks.filter { !it.completed }
    val completedCount = data.tasks.count { it.completed }
    val totalTasks = data.tasks.size
    val taskUnit = if (totalTasks == 1) "task" else "tasks"
    val completionFraction = if (totalTasks > 0) {
        (completedCount.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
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
                top = 22.dp,
                bottom = 132.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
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
                        verticalArrangement = Arrangement.spacedBy(4.dp),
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

                    Spacer(Modifier.width(12.dp))

                    StudiezLiquidDropAnchor(
                        preferredAlignment = Alignment.TopEnd,
                        verticalGap = 10.dp,
                        headerLabel = "QUICK ADD",
                        menuTestTag = "quick_add_liquid_menu",
                        items = listOf(
                            StudiezLiquidDropItem(
                                label = "Add Task",
                                icon = Icons.Rounded.CheckCircleOutline,
                                testTag = "quick_add_option_task",
                                onClick = onQuickAddTask,
                            ),
                            StudiezLiquidDropItem(
                                label = "Add Exam",
                                icon = Icons.Rounded.School,
                                testTag = "quick_add_option_exam",
                                onClick = onQuickAddExam,
                            ),
                            StudiezLiquidDropItem(
                                label = "Edit Timetable",
                                icon = Icons.Rounded.CalendarViewWeek,
                                testTag = "quick_add_option_timetable",
                                onClick = onQuickEditTimetable,
                            ),
                            StudiezLiquidDropItem(
                                label = "Open Calendar",
                                icon = Icons.Rounded.CalendarMonth,
                                testTag = "quick_add_option_calendar",
                                onClick = onQuickOpenCalendar,
                            ),
                            StudiezLiquidDropItem(
                                label = "Start Focus Timer",
                                icon = Icons.Rounded.Timer,
                                testTag = "quick_add_option_focus",
                                onClick = onQuickStartFocus,
                            ),
                        ),
                    ) { openMenu ->
                        StudiezPrimaryButton(
                            text = stringResource(R.string.quick_add),
                            leadingIcon = Icons.Rounded.Add,
                            onClick = openMenu,
                            testTagName = "dashboard_quick_add_button",
                        )
                    }
                }
            }

            // Weekly Goal Horizontal Rectangular Card (ring on left, text on right)
            item {
                StudiezGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_weekly_goal_card"),
                    onClick = onOpenTasks,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(circleBadgeSize),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 7.dp.toPx()
                                drawArc(
                                    color = extended.glassBorder,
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
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "WEEKLY GOAL",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = primary,
                            )
                            Text(
                                text = "$completedCount of $totalTasks $taskUnit",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = when {
                                    totalTasks == 0 -> "Add a task to start"
                                    activeTasks.isEmpty() -> "All tasks done"
                                    activeTasks.size == 1 -> "1 task remaining"
                                    else -> "${activeTasks.size} tasks remaining"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Focus Timer Horizontal Rectangular Card (timer circle on left, stats on right)
            item {
                StudiezGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_focus_card"),
                    onClick = onOpenFocus,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(circleBadgeSize)
                                .clip(CircleShape)
                                .background(primary.copy(alpha = 0.14f))
                                .border(1.5.dp, primary.copy(alpha = 0.36f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Focus timer",
                                tint = primary,
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "FOCUS TIMER",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = primary,
                                )
                                Text(
                                    text = "Today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                            Text(
                                text = "${todayFocusMinutes}m focused",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (todaySessions.isNotEmpty()) {
                                    "${todaySessions.size} ${if (todaySessions.size == 1) "session" else "sessions"} logged"
                                } else {
                                    "Tap to start"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (todaySessions.isNotEmpty()) extended.onSurfaceMuted else primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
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
                    contentPadding = PaddingValues(20.dp),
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
                                verticalArrangement = Arrangement.spacedBy(6.dp),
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

                            Spacer(Modifier.width(14.dp))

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
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "NEXT EXAM",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = primary,
                            )
                            Text(
                                text = "No exams scheduled",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Tap to add an exam",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                    }
                }
            }

            // Today's Tasks Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(StudiezMotion.contentSizeSpec(transitionStyle)),
                        contentPadding = PaddingValues(20.dp),
                    ) {
                        val previewTasks = activeTasks.take(3)
                        if (previewTasks.isEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (data.tasks.isEmpty()) "No tasks yet" else "All caught up",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tap Quick add to plan your day.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                        } else {
                            previewTasks.forEachIndexed { index, task ->
                                DashboardTaskRow(
                                    task = task,
                                    onToggle = { onToggleTask(task) },
                                )
                                if (index < previewTasks.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 14.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            contentPadding = PaddingValues(20.dp),
                        ) {
                            Text(
                                text = "No classes today · Tap to edit timetable",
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
                            else -> extended.onSurfaceMuted.copy(alpha = 0.35f)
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

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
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

        Spacer(Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    when (priority) {
                        TaskPriority.HIGH -> extended.neutralAccent.copy(alpha = 0.15f)
                        TaskPriority.MED -> extended.surfaceElevated.copy(alpha = 0.72f)
                        TaskPriority.LOW -> extended.surfaceElevated.copy(alpha = 0.54f)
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
