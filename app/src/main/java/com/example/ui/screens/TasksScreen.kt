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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudiezRepository
import com.example.data.StudyTask
import com.example.data.TaskPriority
import com.example.ui.components.StudiezFloatingAddButton
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.TasksEmptyStateCard
import com.example.ui.theme.LocalStudiezColors
import com.example.viewmodel.TaskFilter

@Composable
fun TasksScreen(
    tasks: List<StudyTask>,
    activeFilter: TaskFilter,
    onSelectFilter: (TaskFilter) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenAddTask: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val todayIso = StudiezRepository.todayIsoDate()

    val filteredTasks = when (activeFilter) {
        TaskFilter.ALL -> tasks
        TaskFilter.TODAY -> tasks.filter { !it.completed && it.dueDateIso == todayIso }
        TaskFilter.UPCOMING -> tasks.filter { !it.completed && it.dueDateIso > todayIso }
        TaskFilter.DONE -> tasks.filter { it.completed }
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
                top = 16.dp,
                bottom = 148.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Filter Chips Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TaskFilter.entries.forEach { filter ->
                        val isSelected = activeFilter == filter
                        Box(
                            modifier = Modifier
                                .testTag("task_filter_${filter.name.lowercase()}")
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) primary else extended.surfaceCard.copy(alpha = 0.78f),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primary else extended.glassBorder,
                                    shape = CircleShape,
                                )
                                .clickable { onSelectFilter(filter) }
                                .padding(horizontal = 18.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.onSurfaceMuted,
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    TasksEmptyStateCard(
                        onAddTask = onOpenAddTask,
                        modifier = Modifier.padding(top = 12.dp),
                        title = if (activeFilter == TaskFilter.ALL) "No tasks yet" else "No tasks in ${activeFilter.label}",
                        subtitle = "Add your first study task to build momentum.",
                    )
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    TaskGlassItemCard(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onDelete = { onDeleteTask(task.id) },
                    )
                }
            }
        }

        // Orange Floating Add Button
        StudiezFloatingAddButton(
            contentDescription = "Add task",
            onClick = onOpenAddTask,
            testTagName = "tasks_fab_add",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 96.dp),
        )
    }
}

@Composable
private fun TaskGlassItemCard(
    task: StudyTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val priority = task.priorityEnum

    StudiezGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_card_${task.id}"),
        borderColor = if (task.completed) Color.White.copy(alpha = 0.08f) else extended.glassBorder,
        onClick = onToggle,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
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
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = if (task.completed) extended.onSurfaceMuted else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(Modifier.size(8.dp))

                    val (badgeBg, badgeTextColor, badgeLabel) = when {
                        task.completed -> Triple(Color.White.copy(alpha = 0.06f), extended.onSurfaceMuted, "Done")
                        priority == TaskPriority.HIGH -> Triple(primary.copy(alpha = 0.15f), primary, "High")
                        priority == TaskPriority.MED -> Triple(extended.neutralAccent.copy(alpha = 0.15f), extended.neutralAccent, "Med")
                        else -> Triple(Color.White.copy(alpha = 0.08f), extended.onSurfaceMuted, "Low")
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeTextColor,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (task.subject.isNotBlank()) {
                            Text(
                                text = task.subject,
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                        if (task.dueDateLabel.isNotBlank()) {
                            Text(
                                text = task.dueDateLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = extended.onSurfaceMuted,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("delete_task_${task.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete task",
                            tint = extended.onSurfaceMuted.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
