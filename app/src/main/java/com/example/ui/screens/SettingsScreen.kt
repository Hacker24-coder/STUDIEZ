package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.EXAM_REMINDER_OPTIONS
import com.example.data.StudiezThemePreset
import com.example.data.TASK_REMINDER_OPTIONS
import com.example.data.UserProfile
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTextField
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import com.example.ui.theme.StudiezOnSurface
import com.example.ui.theme.StudiezPrimary
import com.example.ui.theme.StudiezSurface
import com.example.ui.theme.StudiezSurfaceBlack

@Composable
fun SettingsScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateThemePreset: (String) -> Unit,
    onUpdateGlassOpacity: (Float) -> Unit,
    onOpenThemes: () -> Unit,
    onUpdateTimerSignals: (soundEnabled: Boolean?, vibrationEnabled: Boolean?) -> Unit,
    onUpdateNotifications: (Boolean) -> Unit,
    onShowNotificationPrompt: () -> Unit,
    onUpdateReminderSettings: (
        taskRemindersEnabled: Boolean?,
        taskReminderLead: String?,
        examRemindersEnabled: Boolean?,
        examReminderLead: String?,
        rescheduledExamAlertsEnabled: Boolean?,
    ) -> Unit,
    onOpenAccountSecurity: () -> Unit,
    onExportData: () -> Unit,
    onResetData: () -> Unit,
    onLogout: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val activePreset = StudiezThemePreset.fromLabel(profile.themeName)

    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var glassSlider by remember { mutableFloatStateOf(profile.glassOpacity.toFloat().coerceIn(0f, 1f)) }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profile.glassOpacity) {
        glassSlider = profile.glassOpacity.toFloat().coerceIn(0f, 1f)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.nav_settings),
            onBackClick = onBack,
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Page Heading matching redesigned 14 · Settings
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "YOUR ACCOUNT",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = extended.onSurfaceMuted,
                    )
                    Text(
                        text = stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Profile, appearance, alerts, and data.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                    )
                }

                // 1. PROFILE Card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    SectionKicker("PROFILE")
                    Spacer(Modifier.height(14.dp))

                    StudiezTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = stringResource(R.string.display_name),
                        placeholder = "Your name",
                        testTagName = "settings_display_name_input",
                    )

                    Spacer(Modifier.height(12.dp))

                    val nameValid = nameInput.trim().isNotEmpty()
                    Button(
                        onClick = { onUpdateDisplayName(nameInput.trim()) },
                        enabled = nameValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_save_name_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.neutralAccent,
                            contentColor = extended.onNeutralAccent,
                            disabledContainerColor = extended.neutralAccent.copy(alpha = 0.4f),
                            disabledContentColor = extended.onNeutralAccent.copy(alpha = 0.6f),
                        ),
                    ) {
                        Text(text = "Save", style = MaterialTheme.typography.labelLarge)
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Email",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = profile.email.ifBlank { "Google Account" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Plan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(extended.surfaceElevated.copy(alpha = 0.85f))
                                .border(1.dp, extended.glassBorder, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = profile.planTier,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // 2. SECURITY Card (Google Sign-In Account Security)
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    SectionKicker("SECURITY")
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_account_security_row")
                            .clip(RoundedCornerShape(16.dp))
                            .background(extended.surfaceElevated.copy(alpha = 0.55f))
                            .border(1.dp, extended.glassBorder, RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAccountSecurity)
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.account_security),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Protected by Google Sign-In",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open account security",
                            tint = extended.onSurfaceMuted,
                        )
                    }
                }

                // 3. APPEARANCE Card (Charcoal, Off-white, locked Premium themes + Liquid glass slider)
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionKicker("APPEARANCE")
                        Text(
                            text = "All themes",
                            style = MaterialTheme.typography.labelMedium,
                            color = primary,
                            modifier = Modifier
                                .testTag("settings_all_themes_link")
                                .clip(CircleShape)
                                .clickable(onClick = onOpenThemes)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudiezThemePreset.entries.forEach { preset ->
                            val isActive = activePreset == preset && !preset.isPremium
                            val (swatchBg, swatchDot) = when (preset) {
                                StudiezThemePreset.CHARCOAL -> StudiezSurface to StudiezOnSurface
                                StudiezThemePreset.OFF_WHITE -> StudiezOnSurface to StudiezSurface
                                StudiezThemePreset.ORANGE_BLACK -> StudiezSurfaceBlack to StudiezPrimary
                                StudiezThemePreset.ORANGE_WHITE -> StudiezOnSurface to StudiezPrimary
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_theme_${preset.name.lowercase()}")
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isActive) primary.copy(alpha = 0.12f)
                                        else extended.surfaceElevated.copy(alpha = 0.55f),
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) primary else extended.glassBorder,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable {
                                        if (preset.isPremium) {
                                            onOpenThemes()
                                        } else {
                                            onUpdateThemePreset(preset.label)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(swatchBg)
                                            .border(1.dp, extended.glassBorder, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(swatchDot),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.onSurfaceMuted,
                                        )
                                    }
                                }

                                when {
                                    isActive -> Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected theme",
                                        tint = primary,
                                        modifier = Modifier.size(22.dp),
                                    )

                                    preset.isPremium -> Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(primary.copy(alpha = 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Locked",
                                            tint = primary,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = "Premium",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = primary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Liquid glass",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${(glassSlider * 100).toInt()}%",
                            style = StudiezMonoStyles.LabelMedium,
                            color = primary,
                        )
                    }

                    Slider(
                        value = glassSlider,
                        onValueChange = { glassSlider = it },
                        onValueChangeFinished = { onUpdateGlassOpacity(glassSlider) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = primary,
                            activeTrackColor = primary,
                            inactiveTrackColor = extended.surfaceElevated,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_glass_opacity_slider"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "CLEAR",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = extended.onSurfaceMuted,
                        )
                        Text(
                            text = "FROSTED",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = extended.onSurfaceMuted,
                        )
                    }
                }

                // 4. ALERTS · Timer signals Card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    SectionKicker("ALERTS · TIMER SIGNALS")
                    Spacer(Modifier.height(12.dp))

                    SettingsSwitchRow(
                        title = "Sound",
                        subtitle = "Play a chime when focus timer ends",
                        checked = profile.timerSoundEnabled,
                        onCheckedChange = { onUpdateTimerSignals(it, null) },
                        testTagName = "settings_timer_sound_switch",
                    )

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(10.dp))

                    SettingsSwitchRow(
                        title = "Vibration",
                        subtitle = "Gentle buzz on session complete",
                        checked = profile.timerVibrationEnabled,
                        onCheckedChange = { onUpdateTimerSignals(null, it) },
                        testTagName = "settings_timer_vibration_switch",
                    )
                }

                // 5. ALERTS · Notifications Card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    SectionKicker("ALERTS · NOTIFICATIONS")
                    Spacer(Modifier.height(12.dp))

                    SettingsSwitchRow(
                        title = "Notifications",
                        subtitle = "Reminders for tasks & exam countdowns",
                        checked = profile.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                onShowNotificationPrompt()
                            } else {
                                onUpdateNotifications(false)
                            }
                        },
                        testTagName = "settings_notifications_switch",
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(12.dp))

                    ReminderDropdownRow(
                        title = "Task reminders",
                        selectedOption = profile.taskReminderLead,
                        options = TASK_REMINDER_OPTIONS,
                        enabled = profile.taskRemindersEnabled && profile.notificationsEnabled,
                        switchChecked = profile.taskRemindersEnabled,
                        onSelectOption = { lead ->
                            onUpdateReminderSettings(null, lead, null, null, null)
                        },
                        onToggle = { on ->
                            onUpdateReminderSettings(on, null, null, null, null)
                        },
                        dropdownTestTag = "settings_task_reminder_dropdown",
                        switchTestTag = "settings_task_reminder_switch",
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(12.dp))

                    ReminderDropdownRow(
                        title = "Exam reminders",
                        selectedOption = profile.examReminderLead,
                        options = EXAM_REMINDER_OPTIONS,
                        enabled = profile.examRemindersEnabled && profile.notificationsEnabled,
                        switchChecked = profile.examRemindersEnabled,
                        onSelectOption = { lead ->
                            onUpdateReminderSettings(null, null, null, lead, null)
                        },
                        onToggle = { on ->
                            onUpdateReminderSettings(null, null, on, null, null)
                        },
                        dropdownTestTag = "settings_exam_reminder_dropdown",
                        switchTestTag = "settings_exam_reminder_switch",
                    )

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(12.dp))

                    SettingsSwitchRow(
                        title = "Rescheduled exam alerts",
                        subtitle = "Notify whenever an exam date changes",
                        checked = profile.rescheduledExamAlertsEnabled,
                        onCheckedChange = { on ->
                            onUpdateReminderSettings(null, null, null, null, on)
                        },
                        testTagName = "settings_rescheduled_exam_switch",
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extended.surfaceElevated.copy(alpha = 0.55f))
                            .border(1.dp, extended.glassBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = extended.onSurfaceMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Reminder preferences sync with your STUDIEZ account across devices.",
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onSurfaceMuted,
                        )
                    }
                }

                // 6. YOUR DATA · Export or reset Card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    SectionKicker("YOUR DATA · EXPORT OR RESET")
                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = onExportData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_export_data_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.surfaceElevated.copy(alpha = 0.80f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        border = BorderStroke(1.dp, extended.glassBorder),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(text = "Export my data", style = MaterialTheme.typography.labelLarge)
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_reset_data_button"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.42f)),
                    ) {
                        Text(text = "Reset my data", style = MaterialTheme.typography.labelLarge)
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Resetting clears all tasks, exams, timetable entries, and focus logs. This cannot be undone.",
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.onSurfaceMuted,
                    )
                }

                // Log out Button
                StudiezSecondaryButton(
                    text = stringResource(R.string.log_out),
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "settings_logout_button",
                )

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = extended.surfaceCard,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = extended.onSurfaceMuted,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { Text("Reset all study data?") },
            text = {
                Text("This will permanently delete your tasks, exams, timetable entries, and focus sessions from your STUDIEZ account.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetData()
                    },
                    modifier = Modifier.testTag("confirm_reset_data_button"),
                ) {
                    Text(
                        text = "Reset",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
        )
    }
}

@Composable
private fun SectionKicker(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
        color = LocalStudiezColors.current.onSurfaceMuted,
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = extended.onSurfaceMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = primary,
                uncheckedThumbColor = extended.onSurfaceMuted,
                uncheckedTrackColor = extended.surfaceElevated,
                uncheckedBorderColor = extended.glassBorder,
            ),
            modifier = Modifier.testTag(testTagName),
        )
    }
}

@Composable
private fun ReminderDropdownRow(
    title: String,
    selectedOption: String,
    options: List<String>,
    enabled: Boolean,
    switchChecked: Boolean,
    onSelectOption: (String) -> Unit,
    onToggle: (Boolean) -> Unit,
    dropdownTestTag: String,
    switchTestTag: String,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Switch(
                checked = switchChecked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = primary,
                    uncheckedThumbColor = extended.onSurfaceMuted,
                    uncheckedTrackColor = extended.surfaceElevated,
                    uncheckedBorderColor = extended.glassBorder,
                ),
                modifier = Modifier.testTag(switchTestTag),
            )
        }

        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(dropdownTestTag)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extended.surfaceElevated.copy(alpha = if (enabled) 0.72f else 0.40f))
                    .border(1.dp, extended.glassBorder, RoundedCornerShape(14.dp))
                    .clickable(enabled = enabled) { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selectedOption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else extended.onSurfaceMuted,
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose reminder timing",
                    tint = extended.onSurfaceMuted,
                    modifier = Modifier.size(18.dp),
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = extended.surfaceCard,
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (option == selectedOption) primary else MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelectOption(option)
                        },
                    )
                }
            }
        }
    }
}
