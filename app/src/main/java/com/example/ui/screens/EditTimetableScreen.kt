package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TimetableDay
import com.example.data.TimetablePeriod
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezLiquidDropAnchor
import com.example.ui.components.StudiezLiquidDropItem
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors

@Composable
fun EditTimetableScreen(
    days: List<TimetableDay>,
    periods: List<TimetablePeriod>,
    onBack: () -> Unit,
    onAddDay: (customName: String?) -> Unit,
    onRenameDay: (dayId: String, newName: String) -> Unit,
    onDeleteDay: (dayId: String) -> Unit,
    onAddPeriod: (customTime: String?) -> Unit,
    onRenamePeriod: (periodId: String, newLabel: String, index: Int) -> Unit,
    onDeletePeriod: (periodId: String) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    val dayEdits = remember { mutableStateMapOf<String, String>() }
    val periodEdits = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(days) {
        days.forEach { day ->
            if (!dayEdits.containsKey(day.id)) {
                dayEdits[day.id] = day.name
            }
        }
    }

    LaunchedEffect(periods) {
        periods.forEach { period ->
            if (!periodEdits.containsKey(period.id)) {
                periodEdits[period.id] = period.label
            }
        }
    }

    fun commitAllChangesAndExit() {
        days.forEach { day ->
            val edited = dayEdits[day.id]?.trim()
            if (!edited.isNullOrEmpty() && edited != day.name) {
                onRenameDay(day.id, edited)
            }
        }
        periods.forEachIndexed { idx, period ->
            val edited = periodEdits[period.id]?.trim()
            if (!edited.isNullOrEmpty() && edited != period.label) {
                onRenamePeriod(period.id, edited, idx)
            }
        }
        onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        StudiezTopBar(
            title = stringResource(R.string.edit_table),
            onBackClick = { commitAllChangesAndExit() },
            trailingContent = {
                Box(
                    modifier = Modifier
                        .testTag("edit_timetable_done_button")
                        .clip(CircleShape)
                        .background(primary)
                        .clickable { commitAllChangesAndExit() }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.done),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            },
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Days (Rows)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Days (Rows)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        StudiezLiquidDropAnchor(
                            preferredAlignment = Alignment.TopEnd,
                            verticalGap = 8.dp,
                            headerLabel = "ADD DAY",
                            menuTestTag = "edit_timetable_add_day_menu",
                            items = listOf(
                                StudiezLiquidDropItem(
                                    label = "Next Weekday",
                                    icon = Icons.Rounded.CalendarToday,
                                    testTag = "add_day_option_next",
                                    onClick = { onAddDay(null) },
                                ),
                                StudiezLiquidDropItem(
                                    label = "Saturday",
                                    icon = Icons.Rounded.CalendarToday,
                                    testTag = "add_day_option_saturday",
                                    onClick = { onAddDay("Saturday") },
                                ),
                                StudiezLiquidDropItem(
                                    label = "Sunday",
                                    icon = Icons.Rounded.CalendarToday,
                                    testTag = "add_day_option_sunday",
                                    onClick = { onAddDay("Sunday") },
                                ),
                            ),
                        ) { openMenu ->
                            Row(
                                modifier = Modifier
                                    .testTag("edit_timetable_add_day")
                                    .clip(CircleShape)
                                    .background(primary.copy(alpha = 0.15f))
                                    .clickable(onClick = openMenu)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Add day",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = primary,
                                )
                            }
                        }
                    }

                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            days.forEach { day ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = dayEdits[day.id] ?: day.name,
                                        onValueChange = { dayEdits[day.id] = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                            focusedBorderColor = primary,
                                            unfocusedBorderColor = extended.glassBorder,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(extended.surfaceElevated.copy(alpha = 0.8f))
                                            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                                            .clickable(enabled = days.size > 1) {
                                                dayEdits.remove(day.id)
                                                onDeleteDay(day.id)
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Remove ${day.name}",
                                            tint = if (days.size > 1) extended.onSurfaceMuted else extended.onSurfaceMuted.copy(alpha = 0.3f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Periods (Columns)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Periods (Columns)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        StudiezLiquidDropAnchor(
                            preferredAlignment = Alignment.TopEnd,
                            verticalGap = 8.dp,
                            headerLabel = "ADD PERIOD",
                            menuTestTag = "edit_timetable_add_period_menu",
                            items = listOf(
                                StudiezLiquidDropItem(
                                    label = "Next Slot",
                                    icon = Icons.Rounded.Schedule,
                                    testTag = "add_period_option_next",
                                    onClick = { onAddPeriod(null) },
                                ),
                                StudiezLiquidDropItem(
                                    label = "Morning · 08:00",
                                    icon = Icons.Rounded.Schedule,
                                    testTag = "add_period_option_morning",
                                    onClick = { onAddPeriod("08:00") },
                                ),
                                StudiezLiquidDropItem(
                                    label = "Afternoon · 14:00",
                                    icon = Icons.Rounded.Schedule,
                                    testTag = "add_period_option_afternoon",
                                    onClick = { onAddPeriod("14:00") },
                                ),
                                StudiezLiquidDropItem(
                                    label = "Evening · 18:00",
                                    icon = Icons.Rounded.Schedule,
                                    testTag = "add_period_option_evening",
                                    onClick = { onAddPeriod("18:00") },
                                ),
                            ),
                        ) { openMenu ->
                            Row(
                                modifier = Modifier
                                    .testTag("edit_timetable_add_period")
                                    .clip(CircleShape)
                                    .background(primary.copy(alpha = 0.15f))
                                    .clickable(onClick = openMenu)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Add period",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = primary,
                                )
                            }
                        }
                    }

                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            periods.forEach { period ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = periodEdits[period.id] ?: period.label,
                                        onValueChange = { periodEdits[period.id] = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                            focusedBorderColor = primary,
                                            unfocusedBorderColor = extended.glassBorder,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(extended.surfaceElevated.copy(alpha = 0.8f))
                                            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                                            .clickable(enabled = periods.size > 1) {
                                                periodEdits.remove(period.id)
                                                onDeletePeriod(period.id)
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Remove ${period.label}",
                                            tint = if (periods.size > 1) extended.onSurfaceMuted else extended.onSurfaceMuted.copy(alpha = 0.3f),
                                            modifier = Modifier.size(18.dp),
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
