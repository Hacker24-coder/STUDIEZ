package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalStudiezColors

/**
 * Empty State cards with custom minimal line-art vectors and anchored Liquid-Drop add menus
 * so every Add / Plan CTA across the app consistently unfurls a frosted dropdown menu.
 */
@Composable
fun TasksEmptyStateCard(
    onAddTask: () -> Unit,
    onAddExam: () -> Unit = {},
    onEditTimetable: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    modifier: Modifier = Modifier,
    title: String = "No tasks yet",
    subtitle: String = "Add your first study task to build momentum.",
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = extended.onSurfaceMuted

    StudiezGlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extended.surfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, extended.glassBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(28.dp)) {
                    val s = size.width / 32f
                    val stroke = Stroke(width = 1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = onSurface,
                        topLeft = Offset(6f * s, 5f * s),
                        size = Size(20f * s, 22f * s),
                        cornerRadius = CornerRadius(4f * s, 4f * s),
                        style = stroke,
                    )
                    val checkPath = Path().apply {
                        moveTo(11f * s, 13f * s)
                        lineTo(14.5f * s, 16.5f * s)
                        lineTo(21f * s, 10f * s)
                    }
                    drawPath(path = checkPath, color = primary, style = stroke)
                    drawLine(
                        color = muted,
                        start = Offset(11f * s, 21f * s),
                        end = Offset(21f * s, 21f * s),
                        strokeWidth = 1.8f * s,
                        cap = StrokeCap.Round,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                    textAlign = TextAlign.Center,
                )
            }

            StudiezLiquidDropAnchor(
                preferredAlignment = Alignment.TopCenter,
                verticalGap = 10.dp,
                headerLabel = "QUICK ADD",
                menuTestTag = "empty_tasks_liquid_menu",
                items = listOf(
                    StudiezLiquidDropItem(
                        label = "Add Task",
                        icon = Icons.Rounded.CheckCircleOutline,
                        testTag = "empty_tasks_menu_task",
                        onClick = onAddTask,
                    ),
                    StudiezLiquidDropItem(
                        label = "Add Exam",
                        icon = Icons.Rounded.School,
                        testTag = "empty_tasks_menu_exam",
                        onClick = onAddExam,
                    ),
                    StudiezLiquidDropItem(
                        label = "Edit Timetable",
                        icon = Icons.Rounded.CalendarViewWeek,
                        testTag = "empty_tasks_menu_timetable",
                        onClick = onEditTimetable,
                    ),
                    StudiezLiquidDropItem(
                        label = "Open Calendar",
                        icon = Icons.Rounded.CalendarMonth,
                        testTag = "empty_tasks_menu_calendar",
                        onClick = onOpenCalendar,
                    ),
                    StudiezLiquidDropItem(
                        label = "Start Focus Timer",
                        icon = Icons.Rounded.Timer,
                        testTag = "empty_tasks_menu_focus",
                        onClick = onOpenFocus,
                    ),
                ),
            ) { openMenu ->
                StudiezPrimaryButton(
                    text = stringResource(R.string.add_task),
                    onClick = openMenu,
                    testTagName = "empty_tasks_add_button",
                )
            }
        }
    }
}

@Composable
fun ExamsEmptyStateCard(
    onAddExam: () -> Unit,
    onAddTask: () -> Unit = {},
    onEditTimetable: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = extended.onSurfaceMuted

    StudiezGlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extended.surfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, extended.glassBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(28.dp)) {
                    val s = size.width / 32f
                    val stroke = Stroke(width = 1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val capPath = Path().apply {
                        moveTo(16f * s, 6f * s)
                        lineTo(4f * s, 12f * s)
                        lineTo(16f * s, 18f * s)
                        lineTo(28f * s, 12f * s)
                        close()
                    }
                    drawPath(path = capPath, color = onSurface, style = stroke)
                    val basePath = Path().apply {
                        moveTo(9f * s, 15f * s)
                        lineTo(9f * s, 22f * s)
                        cubicTo(9f * s, 24f * s, 12.1f * s, 26f * s, 16f * s, 26f * s)
                        cubicTo(19.9f * s, 26f * s, 23f * s, 24f * s, 23f * s, 22f * s)
                        lineTo(23f * s, 15f * s)
                    }
                    drawPath(path = basePath, color = primary, style = stroke)
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "No exams scheduled",
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Track exam dates and see daily countdowns here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                    textAlign = TextAlign.Center,
                )
            }

            StudiezLiquidDropAnchor(
                preferredAlignment = Alignment.TopCenter,
                verticalGap = 10.dp,
                headerLabel = "QUICK ADD",
                menuTestTag = "empty_exams_liquid_menu",
                items = listOf(
                    StudiezLiquidDropItem(
                        label = "Add Exam",
                        icon = Icons.Rounded.School,
                        testTag = "empty_exams_menu_exam",
                        onClick = onAddExam,
                    ),
                    StudiezLiquidDropItem(
                        label = "Add Task",
                        icon = Icons.Rounded.CheckCircleOutline,
                        testTag = "empty_exams_menu_task",
                        onClick = onAddTask,
                    ),
                    StudiezLiquidDropItem(
                        label = "Edit Timetable",
                        icon = Icons.Rounded.CalendarViewWeek,
                        testTag = "empty_exams_menu_timetable",
                        onClick = onEditTimetable,
                    ),
                    StudiezLiquidDropItem(
                        label = "Open Calendar",
                        icon = Icons.Rounded.CalendarMonth,
                        testTag = "empty_exams_menu_calendar",
                        onClick = onOpenCalendar,
                    ),
                    StudiezLiquidDropItem(
                        label = "Start Focus Timer",
                        icon = Icons.Rounded.Timer,
                        testTag = "empty_exams_menu_focus",
                        onClick = onOpenFocus,
                    ),
                ),
            ) { openMenu ->
                StudiezPrimaryButton(
                    text = stringResource(R.string.add_exam),
                    onClick = openMenu,
                    testTagName = "empty_exams_add_button",
                )
            }
        }
    }
}

@Composable
fun CalendarEmptyStateCard(
    onPlanDay: () -> Unit,
    onAddExam: () -> Unit = {},
    onEditTimetable: () -> Unit = {},
    onOpenFocus: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = extended.onSurfaceMuted

    StudiezGlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(extended.surfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, extended.glassBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(28.dp)) {
                    val s = size.width / 32f
                    val stroke = Stroke(width = 1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawRoundRect(
                        color = onSurface,
                        topLeft = Offset(5f * s, 7f * s),
                        size = Size(22f * s, 20f * s),
                        cornerRadius = CornerRadius(4f * s, 4f * s),
                        style = stroke,
                    )
                    drawLine(
                        color = muted,
                        start = Offset(5f * s, 13f * s),
                        end = Offset(27f * s, 13f * s),
                        strokeWidth = 1.8f * s,
                    )
                    drawCircle(
                        color = primary,
                        radius = 2.5f * s,
                        center = Offset(16f * s, 20f * s),
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Clear day ahead",
                    style = MaterialTheme.typography.titleLarge,
                    color = onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Nothing planned for this date yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                    textAlign = TextAlign.Center,
                )
            }

            StudiezLiquidDropAnchor(
                preferredAlignment = Alignment.TopCenter,
                verticalGap = 10.dp,
                headerLabel = "PLAN DAY",
                menuTestTag = "empty_calendar_liquid_menu",
                items = listOf(
                    StudiezLiquidDropItem(
                        label = "Add Task",
                        icon = Icons.Rounded.CheckCircleOutline,
                        testTag = "empty_calendar_menu_task",
                        onClick = onPlanDay,
                    ),
                    StudiezLiquidDropItem(
                        label = "Add Exam",
                        icon = Icons.Rounded.School,
                        testTag = "empty_calendar_menu_exam",
                        onClick = onAddExam,
                    ),
                    StudiezLiquidDropItem(
                        label = "Edit Timetable",
                        icon = Icons.Rounded.CalendarViewWeek,
                        testTag = "empty_calendar_menu_timetable",
                        onClick = onEditTimetable,
                    ),
                    StudiezLiquidDropItem(
                        label = "Start Focus Timer",
                        icon = Icons.Rounded.Timer,
                        testTag = "empty_calendar_menu_focus",
                        onClick = onOpenFocus,
                    ),
                ),
            ) { openMenu ->
                StudiezPrimaryButton(
                    text = "Plan day",
                    onClick = openMenu,
                    testTagName = "calendar_empty_add_task",
                )
            }
        }
    }
}
