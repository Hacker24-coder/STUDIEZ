package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FocusSession
import com.example.data.StudiezRepository
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalGlassOpacity
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import com.example.viewmodel.FocusTimerState

@Composable
fun FocusTimerScreen(
    focusState: FocusTimerState,
    focusSessions: List<FocusSession>,
    bottomContentPadding: Dp,
    aiLocked: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenPremiumSheet: () -> Unit,
    onAdjustMinutes: (Int) -> Unit,
    onSetMinutes: (Int) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onLogEarly: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val glassAlpha = LocalGlassOpacity.current
    val fontScale = LocalFontScale.current
    val dialSize = (256f * fontScale.coerceIn(0.95f, 1.18f)).dp
    val primary = MaterialTheme.colorScheme.primary
    val activeArcColor = if (focusState.isBreakPhase) extended.neutralAccent else primary

    val todayIso = StudiezRepository.todayIsoDate()
    val todayMinutes = focusSessions
        .filter { it.dateIso == todayIso }
        .sumOf { it.durationMinutes }
    val elapsedSeconds = (focusState.totalPhaseSeconds - focusState.remainingSeconds).coerceAtLeast(0)
    val canLogEarly = !focusState.isBreakPhase && elapsedSeconds >= 60

    val canDecrease = !focusState.isRunning && focusState.targetMinutes > FocusTimerState.MIN_FOCUS_MINUTES
    val canIncrease = !focusState.isRunning && focusState.targetMinutes < FocusTimerState.MAX_FOCUS_MINUTES

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.nav_focus_timer),
            onMenuClick = onOpenDrawer,
            onAiClick = onOpenPremiumSheet,
            aiLocked = aiLocked,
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
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                // Circular Monochrome Glass Timer Dial
                Box(
                    modifier = Modifier
                        .size(dialSize)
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
                            color = extended.glassBorder,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )

                        // Active monochrome progress arc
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = focusState.formattedTime,
                            style = if (focusState.showsHours) {
                                StudiezMonoStyles.DisplayTimer.copy(
                                    fontSize = 34.sp,
                                    lineHeight = 40.sp,
                                    letterSpacing = (-1).sp,
                                )
                            } else {
                                StudiezMonoStyles.DisplayTimer
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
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

                // Precision duration controls: 1 min to 24 hr
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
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
                            onClick = { onAdjustMinutes(-1) },
                            enabled = canDecrease,
                            modifier = Modifier.testTag("focus_decrease_minutes"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Decrease 1 minute",
                                tint = if (!canDecrease) extended.onSurfaceMuted.copy(alpha = 0.35f) else MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Text(
                            text = focusState.formattedDurationLabel,
                            style = StudiezMonoStyles.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .widthIn(min = (86f * fontScale.coerceAtLeast(1f)).dp)
                                .testTag("focus_duration_label"),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )

                        IconButton(
                            onClick = { onAdjustMinutes(1) },
                            enabled = canIncrease,
                            modifier = Modifier.testTag("focus_increase_minutes"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Increase 1 minute",
                                tint = if (!canIncrease) extended.onSurfaceMuted.copy(alpha = 0.35f) else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    // Fine & hour steppers (-1h, -5m, +5m, +1h)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        listOf(
                            -60 to "-1h",
                            -5 to "-5m",
                            5 to "+5m",
                            60 to "+1h",
                        ).forEach { (delta, label) ->
                            val enabled = if (delta < 0) canDecrease else canIncrease
                            Box(
                                modifier = Modifier
                                    .testTag("focus_step_${label.replace("+", "plus_").replace("-", "minus_")}")
                                    .clip(CircleShape)
                                    .background(extended.surfaceCard.copy(alpha = if (enabled) glassAlpha else 0.4f))
                                    .border(1.dp, extended.glassBorder, CircleShape)
                                    .clickable(enabled = enabled) { onAdjustMinutes(delta) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = StudiezMonoStyles.LabelMedium,
                                    color = if (enabled) MaterialTheme.colorScheme.onSurface else extended.onSurfaceMuted.copy(alpha = 0.4f),
                                )
                            }
                        }
                    }

                    // Quick duration presets spanning 1 min to 24 hr
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            1 to "1m",
                            5 to "5m",
                            15 to "15m",
                            25 to "25m",
                            45 to "45m",
                            60 to "1h",
                            120 to "2h",
                            240 to "4h",
                            480 to "8h",
                            720 to "12h",
                            1440 to "24h",
                        ).forEach { (mins, label) ->
                            val isSelected = focusState.targetMinutes == mins && !focusState.isBreakPhase
                            Box(
                                modifier = Modifier
                                    .testTag("focus_preset_$label")
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) primary else extended.surfaceCard.copy(alpha = glassAlpha),
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) primary else extended.glassBorder,
                                        CircleShape,
                                    )
                                    .clickable(enabled = !focusState.isRunning) { onSetMinutes(mins) }
                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = StudiezMonoStyles.LabelMedium,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        focusState.isRunning -> extended.onSurfaceMuted.copy(alpha = 0.4f)
                                        else -> extended.onSurfaceMuted
                                    },
                                )
                            }
                        }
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
                    contentPadding = PaddingValues(20.dp),
                ) {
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
                        Spacer(Modifier.width(12.dp))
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

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            focusSessions.take(4).forEach { session ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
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
                                    Spacer(Modifier.width(12.dp))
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
