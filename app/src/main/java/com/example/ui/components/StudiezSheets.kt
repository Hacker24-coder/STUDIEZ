package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExamStatus
import com.example.data.StudiezRepository
import com.example.data.TaskPriority
import com.example.ui.theme.LocalStudiezColors

@Composable
fun AddTaskBottomSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, subject: String, dueDateLabel: String, dueDateIso: String, priority: TaskPriority) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var selectedDayOffset by remember { mutableIntStateOf(0) }
    var dueLabel by remember { mutableStateOf("Today · 18:00") }
    var priority by remember { mutableStateOf(TaskPriority.HIGH) }

    StudiezLiquidDropPanel(
        onDismissRequest = onDismiss,
        panelTestTag = "add_task_liquid_panel",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.add_task),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            StudiezCircularIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onDismiss,
                testTagName = "close_add_task_sheet",
            )
        }

        StudiezTextField(
            value = title,
            onValueChange = { title = it },
            label = "Task title",
            placeholder = "What do you need to study?",
            testTagName = "add_task_title_input",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudiezTextField(
                value = subject,
                onValueChange = { subject = it },
                label = "Subject",
                placeholder = "e.g. MATH 204",
                modifier = Modifier.weight(1f),
                testTagName = "add_task_subject_input",
            )
            StudiezTextField(
                value = dueLabel,
                onValueChange = { dueLabel = it },
                label = "Due date",
                placeholder = "Today · 17:00",
                modifier = Modifier.weight(1f),
                testTagName = "add_task_due_input",
            )
        }

        // Quick schedule presets for accurate ISO calendar mapping
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                0 to "Today",
                1 to "Tomorrow",
                3 to StudiezRepository.shortDateLabel(3),
            ).forEach { (offset, chipLabel) ->
                val selected = selectedDayOffset == offset
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .border(
                            1.dp,
                            if (selected) primary.copy(alpha = 0.45f) else extended.glassBorder,
                            CircleShape,
                        )
                        .clickable {
                            selectedDayOffset = offset
                            dueLabel = when (offset) {
                                0 -> "Today · 18:00"
                                1 -> "Tomorrow · 17:00"
                                else -> "$chipLabel · 17:00"
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = chipLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) primary else extended.onSurfaceMuted,
                    )
                }
            }
        }

        // Priority 3-column selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Priority",
                style = MaterialTheme.typography.labelMedium,
                color = extended.onSurfaceMuted,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskPriority.entries.forEach { option ->
                    val isSelected = priority == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("priority_chip_${option.name.lowercase()}")
                            .clip(CircleShape)
                            .background(if (isSelected) primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .border(
                                1.dp,
                                if (isSelected) primary else extended.glassBorder,
                                CircleShape,
                            )
                            .clickable { priority = option }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.displayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.onSurfaceMuted,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudiezSecondaryButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                testTagName = "cancel_add_task_button",
            )
            StudiezPrimaryButton(
                text = stringResource(R.string.save_task),
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        title.trim(),
                        subject.trim().ifBlank { "GENERAL" },
                        dueLabel.trim().ifBlank { "Today" },
                        StudiezRepository.offsetIsoDate(selectedDayOffset),
                        priority,
                    )
                },
                modifier = Modifier.weight(1f),
                testTagName = "save_task_button",
            )
        }
    }
}

@Composable
fun AddExamBottomSheet(
    onDismiss: () -> Unit,
    onSave: (
        courseCode: String,
        subject: String,
        examDateLabel: String,
        examDateIso: String,
        timeAndRoom: String,
        status: ExamStatus,
    ) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    var subject by remember { mutableStateOf("") }
    var courseCode by remember { mutableStateOf("") }
    var selectedOffset by remember { mutableIntStateOf(7) }
    var examDateLabel by remember { mutableStateOf(StudiezRepository.shortDateLabel(7)) }
    var timeAndRoom by remember { mutableStateOf("09:30 · Rm 202") }
    var status by remember { mutableStateOf(ExamStatus.IN_PROGRESS) }

    StudiezLiquidDropPanel(
        onDismissRequest = onDismiss,
        panelTestTag = "add_exam_liquid_panel",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.add_exam),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            StudiezCircularIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onDismiss,
                testTagName = "close_add_exam_sheet",
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudiezTextField(
                value = subject,
                onValueChange = { subject = it },
                label = "Subject",
                placeholder = "e.g. Physics 101",
                modifier = Modifier.weight(1.4f),
                testTagName = "add_exam_subject_input",
            )
            StudiezTextField(
                value = courseCode,
                onValueChange = { courseCode = it },
                label = "Code",
                placeholder = "PHYS 101",
                modifier = Modifier.weight(1f),
                testTagName = "add_exam_code_input",
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudiezTextField(
                value = examDateLabel,
                onValueChange = { examDateLabel = it },
                label = "Exam date",
                placeholder = "Dec 24",
                modifier = Modifier.weight(1f),
                testTagName = "add_exam_date_input",
            )
            StudiezTextField(
                value = timeAndRoom,
                onValueChange = { timeAndRoom = it },
                label = "Time & Room",
                placeholder = "09:30 · Rm 202",
                modifier = Modifier.weight(1f),
                testTagName = "add_exam_room_input",
            )
        }

        // Quick date offset presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(3 to "+3d", 7 to "+1w", 14 to "+2w", 21 to "+3w").forEach { (days, tag) ->
                val selected = selectedOffset == days
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .border(
                            1.dp,
                            if (selected) primary.copy(alpha = 0.45f) else extended.glassBorder,
                            CircleShape,
                        )
                        .clickable {
                            selectedOffset = days
                            examDateLabel = StudiezRepository.shortDateLabel(days)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "${StudiezRepository.shortDateLabel(days)} ($tag)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) primary else extended.onSurfaceMuted,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Preparation status",
                style = MaterialTheme.typography.labelMedium,
                color = extended.onSurfaceMuted,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ExamStatus.entries.forEach { option ->
                    val isSelected = status == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("exam_status_${option.name.lowercase()}")
                            .clip(CircleShape)
                            .background(if (isSelected) primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .border(
                                1.dp,
                                if (isSelected) primary else extended.glassBorder,
                                CircleShape,
                            )
                            .clickable { status = option }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.displayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.onSurfaceMuted,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudiezSecondaryButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                testTagName = "cancel_add_exam_button",
            )
            StudiezPrimaryButton(
                text = stringResource(R.string.save_exam),
                enabled = subject.isNotBlank(),
                onClick = {
                    onSave(
                        courseCode.trim().ifBlank { subject.trim().take(4).uppercase() },
                        subject.trim(),
                        examDateLabel.trim().ifBlank { StudiezRepository.shortDateLabel(selectedOffset) },
                        StudiezRepository.offsetIsoDate(selectedOffset),
                        timeAndRoom.trim().ifBlank { "09:00 · Hall A" },
                        status,
                    )
                },
                modifier = Modifier.weight(1f),
                testTagName = "save_exam_button",
            )
        }
    }
}

@Composable
fun EditTimetableCellSheet(
    dayName: String,
    periodLabel: String,
    initialSubject: String,
    initialRoom: String,
    initialHighlighted: Boolean,
    onDismiss: () -> Unit,
    onSave: (subject: String, room: String, highlighted: Boolean) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    var subject by remember(initialSubject) { mutableStateOf(initialSubject) }
    var room by remember(initialRoom) { mutableStateOf(initialRoom) }
    var highlighted by remember(initialHighlighted) { mutableStateOf(initialHighlighted) }

    StudiezLiquidDropPanel(
        onDismissRequest = onDismiss,
        panelTestTag = "edit_timetable_cell_liquid_panel",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Edit class slot",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$dayName · $periodLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary,
                )
            }
            StudiezCircularIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onDismiss,
            )
        }

        StudiezTextField(
            value = subject,
            onValueChange = { subject = it },
            label = "Class / Subject (leave empty for Free)",
            placeholder = "e.g. Organic Chem",
            testTagName = "edit_cell_subject_input",
        )

        StudiezTextField(
            value = room,
            onValueChange = { room = it },
            label = "Room / Location",
            placeholder = "e.g. Rm 304",
            testTagName = "edit_cell_room_input",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Accent highlight",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Emphasize this class on your weekly grid",
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.onSurfaceMuted,
                )
            }
            Switch(
                checked = highlighted,
                onCheckedChange = { highlighted = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = primary,
                ),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudiezSecondaryButton(
                text = "Set Free",
                onClick = { onSave("", "", false) },
                modifier = Modifier.weight(1f),
                testTagName = "clear_cell_button",
            )
            StudiezPrimaryButton(
                text = "Save slot",
                onClick = { onSave(subject, room, highlighted) },
                modifier = Modifier.weight(1f),
                testTagName = "save_cell_button",
            )
        }
    }
}

@Composable
fun NotificationPromptDialog(
    onEnable: () -> Unit,
    onDismiss: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    StudiezLiquidDropPanel(
        onDismissRequest = onDismiss,
        panelTestTag = "notification_prompt_liquid_panel",
        contentPadding = PaddingValues(24.dp),
        scrollable = false,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(primary.copy(alpha = 0.15f))
                    .border(1.dp, primary.copy(alpha = 0.30f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(32.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.notif_prompt_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.notif_prompt_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StudiezPrimaryButton(
                    text = stringResource(R.string.enable),
                    onClick = onEnable,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "notif_prompt_enable_button",
                )
                StudiezSecondaryButton(
                    text = stringResource(R.string.not_now),
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "notif_prompt_not_now_button",
                )
            }
        }
    }
}

@Composable
fun PremiumPlansBottomSheet(
    onDismiss: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    StudiezLiquidDropPanel(
        onDismissRequest = onDismiss,
        panelTestTag = "premium_plans_liquid_panel",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(primary.copy(alpha = 0.16f))
                        .border(1.dp, primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = "STUDIEZ Plans",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Currently on Free Plan",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary,
                    )
                }
            }
            StudiezCircularIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onDismiss,
            )
        }

        StudiezGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
        ) {
            Text(
                text = "Included in Free",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(10.dp))
            listOf(
                "Unlimited tasks, priorities, and filters",
                "Custom weekly timetable grid & inline editing",
                "Exam countdowns & unified calendar agenda",
                "Deep focus timer with automatic 5-min breaks",
                "Real-time cloud sync across devices",
            ).forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                    )
                }
            }
        }

        StudiezGlassCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = primary.copy(alpha = 0.35f),
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "STUDIEZ Pro",
                    style = MaterialTheme.typography.titleMedium,
                    color = primary,
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "Coming soon",
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Rich lecture notes, AI study assistant, and smart exam revision schedules are on the roadmap.",
                style = MaterialTheme.typography.bodyMedium,
                color = extended.onSurfaceMuted,
            )
        }

        StudiezPrimaryButton(
            text = "Got it",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            testTagName = "close_plans_sheet_button",
        )
    }
}
