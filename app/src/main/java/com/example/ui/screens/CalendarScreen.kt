package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FocusSession
import com.example.data.StudiezRepository
import com.example.data.StudyExam
import com.example.data.StudyTask
import com.example.data.TimetableDay
import com.example.data.TimetableEntry
import com.example.data.TimetablePeriod
import com.example.ui.components.CalendarEmptyStateCard
import com.example.ui.components.StudiezCircularIconButton
import com.example.ui.components.StudiezFloatingAddButton
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezLiquidDropAnchor
import com.example.ui.components.StudiezLiquidDropItem
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class CalendarDayCell(
    val dayNumber: Int,
    val isoDate: String,
)

@Composable
fun CalendarScreen(
    yearMonth: Pair<Int, Int>,
    selectedDateIso: String,
    tasks: List<StudyTask>,
    exams: List<StudyExam>,
    days: List<TimetableDay>,
    periods: List<TimetablePeriod>,
    entries: List<TimetableEntry>,
    focusSessions: List<FocusSession>,
    bottomContentPadding: Dp,
    aiLocked: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenPremiumSheet: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onSelectDate: (String) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onAddTaskClick: () -> Unit,
    onAddExamClick: () -> Unit,
    onEditTimetableClick: () -> Unit,
    onOpenFocusClick: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val fontScale = LocalFontScale.current.coerceAtLeast(1f)
    val dayCellHeight = (44f * fontScale).dp
    val dayBubbleSize = (38f * fontScale).dp
    val primary = MaterialTheme.colorScheme.primary
    val todayIso = remember { StudiezRepository.todayIsoDate() }

    val (year, monthZeroBased) = yearMonth
    val monthTitle = remember(year, monthZeroBased) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }

    val calendarRows = remember(year, monthZeroBased) {
        buildMonthGridRows(year, monthZeroBased)
    }

    val datesWithActivity = remember(tasks, exams, focusSessions) {
        buildSet {
            tasks.forEach { if (it.dueDateIso.isNotBlank()) add(it.dueDateIso) }
            exams.forEach { if (it.examDateIso.isNotBlank()) add(it.examDateIso) }
            focusSessions.forEach { if (it.dateIso.isNotBlank()) add(it.dateIso) }
        }
    }

    val selectedDateFormatted = remember(selectedDateIso) {
        formatIsoHeader(selectedDateIso)
    }

    val selectedDayClasses = remember(selectedDateIso, days, periods, entries) {
        val weekdayShort = weekdayShortFromIso(selectedDateIso)
        val matchedDay = days.firstOrNull {
            it.shortLabel.equals(weekdayShort, ignoreCase = true) ||
                it.name.startsWith(weekdayShort, ignoreCase = true)
        }
        if (matchedDay == null) {
            emptyList()
        } else {
            val periodById = periods.associateBy { it.id }
            entries
                .filter { it.dayId == matchedDay.id && it.subject.isNotBlank() }
                .sortedBy { periodById[it.periodId]?.sortOrder ?: Long.MAX_VALUE }
                .map { entry -> entry to periodById[entry.periodId] }
        }
    }

    val selectedDayTasks = remember(selectedDateIso, tasks) {
        tasks.filter { it.dueDateIso == selectedDateIso }
    }
    val selectedDayExams = remember(selectedDateIso, exams) {
        exams.filter { it.examDateIso == selectedDateIso }
    }
    val selectedDaySessions = remember(selectedDateIso, focusSessions) {
        focusSessions.filter { it.dateIso == selectedDateIso }
    }

    val totalAgendaCount =
        selectedDayClasses.size + selectedDayTasks.size + selectedDayExams.size + selectedDaySessions.size

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            StudiezTopBar(
                title = stringResource(R.string.nav_calendar),
                onMenuClick = onOpenDrawer,
                onAiClick = onOpenPremiumSheet,
                aiLocked = aiLocked,
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 22.dp,
                        bottom = bottomContentPadding + 88.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                // Month Grid Glass Card
                item {
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = monthTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudiezCircularIconButton(
                                    icon = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Previous month",
                                    onClick = { onShiftMonth(-1) },
                                    testTagName = "calendar_prev_month",
                                )
                                StudiezCircularIconButton(
                                    icon = Icons.Rounded.ChevronRight,
                                    contentDescription = "Next month",
                                    onClick = { onShiftMonth(1) },
                                    testTagName = "calendar_next_month",
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Weekday headers (Monday-first matching 11___Calendar.html)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLetter ->
                                Text(
                                    text = dayLetter,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.onSurfaceMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            calendarRows.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    week.forEach { cell ->
                                        if (cell == null) {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(dayCellHeight),
                                            )
                                        } else {
                                            val isSelected = cell.isoDate == selectedDateIso
                                            val isToday = cell.isoDate == todayIso
                                            val hasDot = cell.isoDate in datesWithActivity

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(dayCellHeight)
                                                    .testTag("calendar_day_${cell.isoDate}")
                                                    .clip(CircleShape)
                                                    .clickable { onSelectDate(cell.isoDate) },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(dayBubbleSize)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) primary else Color.Transparent,
                                                        )
                                                        .border(
                                                            width = if (isToday && !isSelected) 1.dp else 0.dp,
                                                            color = if (isToday && !isSelected) primary.copy(alpha = 0.7f) else Color.Transparent,
                                                            shape = CircleShape,
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                    ) {
                                                        Text(
                                                            text = cell.dayNumber.toString(),
                                                            style = StudiezMonoStyles.LabelMedium,
                                                            color = when {
                                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                                isToday -> primary
                                                                else -> MaterialTheme.colorScheme.onSurface
                                                            },
                                                        )
                                                        if (hasDot) {
                                                            Spacer(Modifier.height(2.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.dp)
                                                                    .clip(CircleShape)
                                                                    .background(
                                                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                        else primary,
                                                                    ),
                                                            )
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
                }

                // Daily Agenda Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = selectedDateFormatted,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (selectedDateIso == todayIso) "Today's unified agenda" else "Daily agenda",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(extended.surfaceElevated.copy(alpha = 0.8f))
                                .border(1.dp, extended.glassBorder, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "$totalAgendaCount items",
                                style = StudiezMonoStyles.Small,
                                color = primary,
                            )
                        }
                    }
                }

                if (totalAgendaCount == 0) {
                    item {
                        CalendarEmptyStateCard(
                            onPlanDay = onAddTaskClick,
                            onAddExam = onAddExamClick,
                            onEditTimetable = onEditTimetableClick,
                            onOpenFocus = onOpenFocusClick,
                        )
                    }
                }

                // Exams for selected date
                items(selectedDayExams, key = { "cal_exam_${it.id}" }) { exam ->
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = primary.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${exam.courseCode} · Exam",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                )
                                Text(
                                    text = exam.subject,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = exam.timeAndRoom,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                        }
                    }
                }

                // Tasks for selected date
                items(selectedDayTasks, key = { "cal_task_${it.id}" }) { task ->
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        onClick = { onToggleTask(task) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (task.completed) primary else Color.Transparent)
                                    .border(
                                        1.5.dp,
                                        if (task.completed) primary else extended.onSurfaceMuted.copy(alpha = 0.5f),
                                        CircleShape,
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
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                                    ),
                                    color = if (task.completed) extended.onSurfaceMuted else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${task.subject} · ${task.dueDateLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                        }
                    }
                }

                // Timetable classes for that weekday
                items(selectedDayClasses, key = { (entry, _) -> "cal_class_${entry.id}" }) { (entry, period) ->
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(extended.surfaceElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarViewWeek,
                                    contentDescription = null,
                                    tint = if (entry.highlighted) primary else extended.onSurfaceMuted,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.subject,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = buildString {
                                        if (period != null) append(period.timeLabel)
                                        if (entry.room.isNotBlank()) {
                                            if (isNotEmpty()) append(" · ")
                                            append(entry.room)
                                        }
                                    }.ifBlank { "Scheduled class" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                            if (period != null) {
                                Text(
                                    text = period.shortCode,
                                    style = StudiezMonoStyles.Small,
                                    color = primary,
                                )
                            }
                        }
                    }
                }

                // Logged focus sessions for selected date
                items(selectedDaySessions, key = { "cal_session_${it.id}" }) { session ->
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = session.label.ifBlank { "Focus session" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Completed focus block",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extended.onSurfaceMuted,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "${session.durationMinutes} min",
                                style = StudiezMonoStyles.Medium,
                                color = primary,
                            )
                        }
                    }
                }
            }
        }
        }

        StudiezLiquidDropAnchor(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = bottomContentPadding + 14.dp),
            preferredAlignment = Alignment.BottomEnd,
            verticalGap = 12.dp,
            headerLabel = "CALENDAR · QUICK ADD",
            menuTestTag = "calendar_liquid_add_menu",
            items = listOf(
                StudiezLiquidDropItem(
                    label = "Add Task",
                    icon = Icons.Rounded.CheckCircleOutline,
                    testTag = "calendar_menu_add_task",
                    onClick = onAddTaskClick,
                ),
                StudiezLiquidDropItem(
                    label = "Add Exam",
                    icon = Icons.Rounded.School,
                    testTag = "calendar_menu_add_exam",
                    onClick = onAddExamClick,
                ),
                StudiezLiquidDropItem(
                    label = "Edit Timetable",
                    icon = Icons.Rounded.CalendarViewWeek,
                    testTag = "calendar_menu_edit_timetable",
                    onClick = onEditTimetableClick,
                ),
                StudiezLiquidDropItem(
                    label = "Start Focus Timer",
                    icon = Icons.Rounded.Timer,
                    testTag = "calendar_menu_start_focus",
                    onClick = onOpenFocusClick,
                ),
            ),
        ) { openMenu ->
            StudiezFloatingAddButton(
                contentDescription = "Quick add",
                onClick = openMenu,
                testTagName = "calendar_fab_add",
            )
        }
    }
}

private fun buildMonthGridRows(year: Int, monthZeroBased: Int): List<List<CalendarDayCell?>> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Convert Sunday=1..Saturday=7 into Monday=0..Sunday=6
    val firstDayOffset = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val cells = mutableListOf<CalendarDayCell?>()
    repeat(firstDayOffset) { cells.add(null) }
    val monthNumber = monthZeroBased + 1
    for (day in 1..daysInMonth) {
        val iso = String.format(Locale.US, "%04d-%02d-%02d", year, monthNumber, day)
        cells.add(CalendarDayCell(dayNumber = day, isoDate = iso))
    }
    while (cells.size % 7 != 0) {
        cells.add(null)
    }
    return cells.chunked(7)
}

private fun formatIsoHeader(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(isoDate) ?: return isoDate
        SimpleDateFormat("EEEE, MMM d", Locale.US).format(parsed)
    } catch (_: Exception) {
        isoDate
    }
}

private fun weekdayShortFromIso(isoDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(isoDate) ?: return ""
        SimpleDateFormat("EEE", Locale.US).format(parsed)
    } catch (_: Exception) {
        ""
    }
}
