package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FocusSession
import com.example.data.StudiezRepository
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalGlassOpacity
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import com.example.viewmodel.FocusTimerState

@Composable
fun FocusTimerScreen(
    focusState: FocusTimerState,
    focusSessions: List<FocusSession>,
    bottomContentPadding: Dp,
    onOpenDrawer: () -> Unit,
    onOpenPremiumSheet: () -> Unit,
    onAdjustMinutes: (Int) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onLogEarly: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val glassAlpha = LocalGlassOpacity.current
    val primary = MaterialTheme.colorScheme.primary
    val breakColor = Color(0xFF34D399)
    val activeArcColor = if (focusState.isBreakPhase) breakColor else primary

    val todayIso = StudiezRepository.todayIsoDate()
    val todayMinutes = focusSessions
        .filter { it.dateIso == todayIso }
        .sumOf { it.durationMinutes }
    val elapsedSeconds = (focusState.totalPhaseSeconds - focusState.remainingSeconds).coerceAtLeast(0)
    val canLogEarly = !focusState.isBreakPhase && elapsedSeconds >= 60

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.nav_focus_timer),
            onMenuClick = onOpenDrawer,
            onAiClick = onOpenPremiumSheet,
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 28.dp, bottom = bottomContentPadding + 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Large Circular Glass Timer Dial matching 12___Focus_Timer.html
                Box(
                    modifier = Modifier
                        .size(256.dp)
                        .clip(CircleShape)
                        .background(extended.surfaceCard.copy(alpha = glassAlpha))
                        .border(1.dp, extended.glassBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    ) {
                        val strokePx = 7.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(inset, inset)

                        // Track ring
                        drawArc(
                            color = Color.White.copy(alpha = 0.08f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )

                        // Active orange (or break emerald) progress arc
                        drawArc(
                            color = activeArcColor,
                            startAngle = -90f,
                            sweepAngle = 360f * focusState.progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = focusState.formattedTime,
                            style = StudiezMonoStyles.DisplayTimer,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("focus_timer_readout"),
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(activeArcColor.copy(alpha = 0.14f))
                                .border(1.dp, activeArcColor.copy(alpha = 0.30f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = if (focusState.isBreakPhase) {
                                    stringResource(R.string.short_break)
                                } else {
                                    stringResource(R.string.deep_focus)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = activeArcColor,
                            )
                        }
                    }
                }

                // Manual minutes adjustment pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(extended.surfaceCard.copy(alpha = glassAlpha))
                        .border(1.dp, extended.glassBorder, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconButton(
                        onClick = { onAdjustMinutes(-5) },
                        enabled = !focusState.isRunning,
                        modifier = Modifier.testTag("focus_decrease_minutes"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease 5 minutes",
                            tint = if (focusState.isRunning) extended.onSurfaceMuted.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Text(
                        text = "${focusState.targetMinutes} min",
                        style = StudiezMonoStyles.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(68.dp),
                        textAlign = TextAlign.Center,
                    )

                    IconButton(
                        onClick = { onAdjustMinutes(5) },
                        enabled = !focusState.isRunning,
                        modifier = Modifier.testTag("focus_increase_minutes"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase 5 minutes",
                            tint = if (focusState.isRunning) extended.onSurfaceMuted.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                // Controls Row: Reset + Start/Pause
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StudiezSecondaryButton(
                        text = stringResource(R.string.reset),
                        onClick = onReset,
                        modifier = Modifier.weight(1f),
                        testTagName = "focus_reset_button",
                    )

                    if (focusState.isRunning) {
                        StudiezPrimaryButton(
                            text = stringResource(R.string.pause),
                            onClick = onPause,
                            leadingIcon = Icons.Rounded.Pause,
                            modifier = Modifier.weight(1.4f),
                            testTagName = "focus_pause_button",
                        )
                    } else {
                        StudiezPrimaryButton(
                            text = stringResource(R.string.start),
                            onClick = onStart,
                            leadingIcon = Icons.Rounded.PlayArrow,
                            modifier = Modifier.weight(1.4f),
                            testTagName = "focus_start_button",
                        )
                    }
                }

                if (canLogEarly) {
                    StudiezSecondaryButton(
                        text = "Finish & log ${elapsedSeconds / 60} min",
                        onClick = onLogEarly,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "focus_log_early_button",
                    )
                }

                Text(
                    text = stringResource(R.string.break_auto_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )

                // Logged focus history card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Today's focus",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${focusSessions.size} total sessions synced",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                        Text(
                            text = "${todayMinutes}m",
                            style = StudiezMonoStyles.Large,
                            color = primary,
                        )
                    }

                    if (focusSessions.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = extended.glassDivider)
                        Spacer(Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            focusSessions.take(4).forEach { session ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Column {
                                            Text(
                                                text = session.label.ifBlank { "Focus Session" },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = session.dateIso,
                                                style = StudiezMonoStyles.Small,
                                                color = extended.onSurfaceMuted,
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${session.durationMinutes} min",
                                        style = StudiezMonoStyles.LabelMedium,
                                        color = extended.onSurfaceMuted,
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
