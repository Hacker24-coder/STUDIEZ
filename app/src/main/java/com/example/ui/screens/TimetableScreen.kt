package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TimetableDay
import com.example.data.TimetableEntry
import com.example.data.TimetablePeriod
import com.example.ui.components.StudiezCircularIconButton
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezLiquidDropAnchor
import com.example.ui.components.StudiezLiquidDropItem
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import java.util.Calendar

@Composable
fun TimetableScreen(
    days: List<TimetableDay>,
    periods: List<TimetablePeriod>,
    entries: List<TimetableEntry>,
    onEditTableClick: () -> Unit,
    onAddTaskClick: () -> Unit,
    onAddExamClick: () -> Unit,
    onOpenCalendarClick: () -> Unit,
    onOpenFocusClick: () -> Unit,
    onCellClick: (day: TimetableDay, period: TimetablePeriod, entry: TimetableEntry?) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val hScroll = rememberScrollState()
    val entryLookup = entries.associateBy { "${it.dayId}_${it.periodId}" }

    val todayDayIdx = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        else -> 0
    }

    val fontScale = LocalFontScale.current.coerceAtLeast(1f)
    val dayColWidth = (72f * fontScale).dp
    val periodColWidth = (140f * fontScale).dp
    val rowHeight = (82f * fontScale).dp
    val headerHeight = (60f * fontScale).dp

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 132.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Header row + Edit Table + Liquid-Drop Quick Add button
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
                        text = "Weekly grid",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Swipe sideways · Tap any slot to edit",
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.onSurfaceMuted,
                    )
                }

                Spacer(Modifier.width(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("timetable_edit_table_button")
                            .clip(CircleShape)
                            .background(extended.surfaceCard.copy(alpha = 0.80f))
                            .border(1.dp, extended.glassBorder, CircleShape)
                            .clickable(onClick = onEditTableClick)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.edit_table),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    StudiezLiquidDropAnchor(
                        preferredAlignment = Alignment.TopEnd,
                        verticalGap = 10.dp,
                        headerLabel = "TIMETABLE · QUICK ADD",
                        menuTestTag = "timetable_liquid_add_menu",
                        items = listOf(
                            StudiezLiquidDropItem(
                                label = "Edit Timetable",
                                icon = Icons.Rounded.Edit,
                                testTag = "timetable_menu_edit",
                                onClick = onEditTableClick,
                            ),
                            StudiezLiquidDropItem(
                                label = "Add Task",
                                icon = Icons.Rounded.CheckCircleOutline,
                                testTag = "timetable_menu_add_task",
                                onClick = onAddTaskClick,
                            ),
                            StudiezLiquidDropItem(
                                label = "Add Exam",
                                icon = Icons.Rounded.School,
                                testTag = "timetable_menu_add_exam",
                                onClick = onAddExamClick,
                            ),
                            StudiezLiquidDropItem(
                                label = "Open Calendar",
                                icon = Icons.Rounded.CalendarMonth,
                                testTag = "timetable_menu_open_calendar",
                                onClick = onOpenCalendarClick,
                            ),
                            StudiezLiquidDropItem(
                                label = "Start Focus Timer",
                                icon = Icons.Rounded.Timer,
                                testTag = "timetable_menu_start_focus",
                                onClick = onOpenFocusClick,
                            ),
                        ),
                    ) { openMenu ->
                        StudiezCircularIconButton(
                            icon = Icons.Rounded.Add,
                            contentDescription = "Quick add",
                            onClick = openMenu,
                            testTagName = "timetable_quick_add_button",
                        )
                    }
                }
            }

            if (days.isEmpty() || periods.isEmpty()) {
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Text(
                        text = "Your timetable grid is empty. Tap Edit table to add days and periods.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                    )
                }
            } else {
                // Sticky Left Day Column + Horizontally Scrollable Periods Grid
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Sticky Day Header + Rows Column
                        Column(
                            modifier = Modifier
                                .width(dayColWidth)
                                .background(extended.surfaceElevated.copy(alpha = 0.94f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(headerHeight)
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = "Day",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                            HorizontalDivider(color = extended.glassBorder)
                            days.forEachIndexed { idx, day ->
                                val isToday = idx == todayDayIdx
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(rowHeight)
                                        .background(if (isToday) primary.copy(alpha = 0.08f) else Color.Transparent)
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(
                                        text = day.shortLabel.ifBlank { day.name.take(3) },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isToday) primary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                if (idx < days.lastIndex) {
                                    HorizontalDivider(color = extended.glassDivider)
                                }
                            }
                        }

                        // Scrollable Period Columns
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(hScroll),
                        ) {
                            // Period Header Row
                            Row(
                                modifier = Modifier.height(headerHeight),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                periods.forEach { period ->
                                    Column(
                                        modifier = Modifier
                                            .width(periodColWidth)
                                            .height(headerHeight)
                                            .border(0.5.dp, extended.glassDivider)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = period.shortCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.onSurfaceMuted,
                                        )
                                        if (period.timeLabel.isNotBlank()) {
                                            Text(
                                                text = period.timeLabel,
                                                style = StudiezMonoStyles.Small,
                                                color = extended.onSurfaceMuted,
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = extended.glassBorder)

                            // Day Rows
                            days.forEachIndexed { idx, day ->
                                val isToday = idx == todayDayIdx
                                Row(
                                    modifier = Modifier
                                        .height(rowHeight)
                                        .background(if (isToday) primary.copy(alpha = 0.05f) else Color.Transparent),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    periods.forEach { period ->
                                        val entry = entryLookup["${day.id}_${period.id}"]
                                        val hasClass = entry != null && entry.subject.isNotBlank()
                                        val highlighted = entry?.highlighted == true

                                        Box(
                                            modifier = Modifier
                                                .width(periodColWidth)
                                                .height(rowHeight)
                                                .border(0.5.dp, extended.glassDivider)
                                                .clickable { onCellClick(day, period, entry) }
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (hasClass) {
                                                val cellShape = RoundedCornerShape(14.dp)
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(cellShape)
                                                        .background(
                                                            if (highlighted) primary.copy(alpha = 0.15f)
                                                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                                        )
                                                        .border(
                                                            1.dp,
                                                            if (highlighted) primary.copy(alpha = 0.35f)
                                                            else extended.glassBorder,
                                                            cellShape,
                                                        )
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                                                ) {
                                                    Text(
                                                        text = entry!!.subject,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = entry.room.ifBlank { "Room TBA" },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (highlighted) primary else extended.onSurfaceMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.40f)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = "Free",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = extended.onSurfaceMuted,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (idx < days.lastIndex) {
                                    HorizontalDivider(color = extended.glassDivider)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
