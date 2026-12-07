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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExamStatus
import com.example.data.StudyExam
import com.example.ui.components.ExamsEmptyStateCard
import com.example.ui.components.StudiezFloatingAddButton
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import com.example.viewmodel.StudiezViewModel

@Composable
fun ExamsScreen(
    exams: List<StudyExam>,
    bottomContentPadding: Dp,
    onOpenDrawer: () -> Unit,
    onOpenPremiumSheet: () -> Unit,
    onAddExamClick: () -> Unit,
    onCycleStatus: (StudyExam) -> Unit,
    onDeleteExam: (String) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            StudiezTopBar(
                title = stringResource(R.string.nav_exams),
                onMenuClick = onOpenDrawer,
                onAiClick = onOpenPremiumSheet,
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
                        top = 20.dp,
                        bottom = bottomContentPadding + 84.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Text(
                                text = "Upcoming",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${exams.size} scheduled",
                                style = StudiezMonoStyles.LabelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                    }

                    if (exams.isEmpty()) {
                        item {
                            ExamsEmptyStateCard(onAddExam = onAddExamClick)
                        }
                    } else {
                        itemsIndexed(exams, key = { _, exam -> exam.id }) { index, exam ->
                            ExamGlassCard(
                                exam = exam,
                                isNextExam = index == 0,
                                onCycleStatus = { onCycleStatus(exam) },
                                onDelete = { onDeleteExam(exam.id) },
                            )
                        }
                    }
                }
            }
        }

        StudiezFloatingAddButton(
            contentDescription = stringResource(R.string.add_exam),
            onClick = onAddExamClick,
            testTagName = "exams_fab_add",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = bottomContentPadding + 14.dp),
        )
    }
}

@Composable
private fun ExamGlassCard(
    exam: StudyExam,
    isNextExam: Boolean,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val daysLeft = StudiezViewModel.computeDaysUntil(exam.examDateIso)
    val countdownLabel = when (daysLeft) {
        0 -> "Today"
        1 -> "1 day"
        else -> "${daysLeft}d"
    }
    val highlightCountdown = isNextExam || daysLeft <= 3

    val (statusBg, statusBorder, statusTextColor) = when (exam.statusEnum) {
        ExamStatus.IN_PROGRESS -> Triple(
            primary.copy(alpha = 0.16f),
            primary.copy(alpha = 0.35f),
            primary,
        )
        ExamStatus.READY -> Triple(
            Color(0xFF34D399).copy(alpha = 0.16f),
            Color(0xFF34D399).copy(alpha = 0.38f),
            Color(0xFF34D399),
        )
        ExamStatus.SCHEDULED -> Triple(
            extended.surfaceElevated.copy(alpha = 0.72f),
            extended.glassBorder,
            extended.onSurfaceMuted,
        )
    }

    StudiezGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_card_${exam.id}"),
        borderColor = if (isNextExam) primary.copy(alpha = 0.30f) else extended.glassBorder,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = exam.courseCode.ifBlank { "EXAM" },
                    style = StudiezMonoStyles.LabelMedium,
                    color = if (isNextExam) primary else extended.onSurfaceMuted,
                )
                Text(
                    text = exam.subject,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (highlightCountdown) primary.copy(alpha = 0.16f)
                        else extended.surfaceElevated.copy(alpha = 0.8f),
                    )
                    .border(
                        1.dp,
                        if (highlightCountdown) primary.copy(alpha = 0.38f) else extended.glassBorder,
                        CircleShape,
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = countdownLabel,
                    style = StudiezMonoStyles.Medium,
                    color = if (highlightCountdown) primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = extended.glassDivider)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Event,
                    contentDescription = null,
                    tint = extended.onSurfaceMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "${exam.examDateLabel} · ${exam.timeAndRoom}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .testTag("exam_status_pill_${exam.id}")
                        .clip(CircleShape)
                        .background(statusBg)
                        .border(1.dp, statusBorder, CircleShape)
                        .clickable(onClick = onCycleStatus)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = exam.statusEnum.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusTextColor,
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_exam_${exam.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = extended.onSurfaceMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
