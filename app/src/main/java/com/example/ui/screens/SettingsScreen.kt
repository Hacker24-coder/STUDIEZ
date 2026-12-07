package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.EXAM_REMINDER_OPTIONS
import com.example.data.StudiezDisplayPrefs
import com.example.data.StudiezThemePreset
import com.example.data.StudiezTransitionStyle
import com.example.data.TASK_REMINDER_OPTIONS
import com.example.data.UserProfile
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezLiquidDropAnchor
import com.example.ui.components.StudiezLiquidDropItem
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTextField
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezMonoStyles
import com.example.ui.theme.StudiezMotion
import com.example.ui.theme.StudiezOnSurface
import com.example.ui.theme.StudiezPrimary
import com.example.ui.theme.StudiezSurface
import com.example.ui.theme.StudiezSurfaceBlack

@Composable
fun SettingsScreen(
    profile: UserProfile,
    fontScale: Float,
    onUpdateFontScale: (Float) -> Unit,
    onBack: () -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateThemePreset: (String) -> Unit,
    onPreviewGlassOpacity: (Float) -> Unit,
    onUpdateGlassOpacity: (Float) -> Unit,
    onUpdateTransitionStyle: (StudiezTransitionStyle) -> Unit,
    onOpenThemes: () -> Unit,
    onUpdateTimerSignals: (soundEnabled: Boolean?, vibrationEnabled: Boolean?) -> Unit,
    onPreviewTimerSound: () -> Unit,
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
    onOpenPricing: () -> Unit,
    onExportData: () -> Unit,
    onResetData: () -> Unit,
    onLogout: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val isPremium = profile.planTier.equals("Premium", ignoreCase = true)
    val activePreset = StudiezThemePreset.resolveForTier(profile.themeName, isPremium)
    val activeTransition = StudiezTransitionStyle.fromLabel(profile.transitionStyle)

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
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Page Heading
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        text = "Profile, appearance, transitions, alerts, and data.",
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

                    Spacer(Modifier.height(14.dp))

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

                    Spacer(Modifier.height(18.dp))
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
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }

                    if (!isPremium) {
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
                }

                // 1b. FEATURES Card (Free vs Premium comparison table with active checkmarks)
                SettingsFeaturesTableCard(
                    isPremium = isPremium,
                    onOpenPricing = onOpenPricing,
                )

                // 2. SECURITY Card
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
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open account security",
                            tint = extended.onSurfaceMuted,
                        )
                    }
                }

                // 3. APPEARANCE Card (Themes + Live Liquid Glass + Transition Picker)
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

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudiezThemePreset.entries.forEach { preset ->
                            val isLocked = preset.isPremium && !isPremium
                            val isActive = activePreset == preset && !isLocked
                            val (swatchBg, swatchDot) = when (preset) {
                                StudiezThemePreset.CHARCOAL -> StudiezSurface to StudiezOnSurface
                                StudiezThemePreset.OFF_WHITE -> StudiezOnSurface to StudiezSurface
                                StudiezThemePreset.ORANGE_BLACK -> StudiezSurfaceBlack to Color(0xFFFF7A1A)
                                StudiezThemePreset.ORANGE_WHITE -> StudiezOnSurface to Color(0xFFFF7A1A)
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
                                        if (isLocked) {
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
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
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
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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

                                Spacer(Modifier.width(8.dp))

                                when {
                                    isActive -> Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected theme",
                                        tint = primary,
                                        modifier = Modifier.size(22.dp),
                                    )

                                    isLocked -> Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(primary.copy(alpha = 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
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

                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(16.dp))

                    // Liquid Glass Live Preview + Slider
                    val glassModeLabel = when {
                        glassSlider < 0.25f -> "Clear"
                        glassSlider < 0.70f -> "Balanced"
                        else -> "Frosted"
                    }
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
                            text = "$glassModeLabel · ${(glassSlider * 100).toInt()}%",
                            style = StudiezMonoStyles.LabelMedium,
                            color = primary,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Live swatch showing immediate refraction from 0% Clear to 100% Frosted
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 76.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = if (extended.isLight) {
                                        listOf(
                                            Color(0xFF000000),
                                            Color(0xFFDFDFE5),
                                            Color(0xFF222226),
                                            Color(0xFFFFFFFF),
                                        )
                                    } else {
                                        listOf(
                                            Color(0xFFFFFFFF).copy(alpha = 0.32f),
                                            Color(0xFF000000),
                                            Color(0xFFFFFFFF).copy(alpha = 0.24f),
                                            Color(0xFF0A0A0C),
                                        )
                                    },
                                ),
                            )
                            .padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        StudiezGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Live liquid glass preview",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${(glassSlider * 100).toInt()}%",
                                    style = StudiezMonoStyles.Small,
                                    color = primary,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Slider(
                        value = glassSlider,
                        onValueChange = { next ->
                            glassSlider = next
                            onPreviewGlassOpacity(next)
                        },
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

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(18.dp))

                    // Live Font Size Adjuster (Responsive across all screens)
                    val fontPercent = (fontScale * 100f).toInt()
                    val fontSizeLabel = when {
                        fontScale <= 0.90f -> "Small"
                        fontScale <= 1.05f -> "Default"
                        fontScale <= 1.17f -> "Medium"
                        else -> "Large"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Font size",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$fontSizeLabel · $fontPercent%",
                            style = StudiezMonoStyles.LabelMedium,
                            color = primary,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Live responsive sample box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(extended.surfaceElevated.copy(alpha = 0.62f))
                            .border(1.dp, extended.glassBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "PREVIEW",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = primary,
                        )
                        Text(
                            text = "Clear study schedule",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Cards, buttons, and labels adapt smoothly as you adjust text size.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Slider(
                        value = fontScale,
                        onValueChange = { next ->
                            val snapped = (kotlin.math.round(next * 100f) / 100f)
                            onUpdateFontScale(snapped)
                        },
                        valueRange = StudiezDisplayPrefs.MIN_FONT_SCALE..StudiezDisplayPrefs.MAX_FONT_SCALE,
                        colors = SliderDefaults.colors(
                            thumbColor = primary,
                            activeTrackColor = primary,
                            inactiveTrackColor = extended.surfaceElevated,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_font_scale_slider"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "A",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onSurfaceMuted,
                        )
                        Text(
                            text = "A",
                            style = MaterialTheme.typography.titleLarge,
                            color = extended.onSurfaceMuted,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    val fontPresets = listOf(
                        "Small" to 0.85f,
                        "Default" to 1.00f,
                        "Medium" to 1.12f,
                        "Large" to 1.25f,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        fontPresets.forEach { (presetLabel, presetScale) ->
                            val isSelected = kotlin.math.abs(fontScale - presetScale) < 0.03f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("settings_font_preset_${presetLabel.lowercase()}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) primary.copy(alpha = 0.16f)
                                        else extended.surfaceElevated.copy(alpha = 0.55f),
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) primary else extended.glassBorder,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onUpdateFontScale(presetScale) }
                                    .padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = presetLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(18.dp))

                    // Transition Customization Picker + Live Preview Stage
                    var previewStep by remember { mutableIntStateOf(0) }
                    val previewLabels = listOf("Dashboard", "Tasks", "Timetable", "Focus")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Animation,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Transition",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(primary.copy(alpha = 0.14f))
                                .border(1.dp, primary.copy(alpha = 0.34f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = activeTransition.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Tap any style below to preview and apply it live across screens.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                    )
                    Spacer(Modifier.height(14.dp))

                    // Live interactive motion stage (auto-height so text never collides at any font scale)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(extended.surfaceElevated.copy(alpha = 0.65f))
                            .border(1.dp, extended.glassBorder, RoundedCornerShape(16.dp))
                            .clickable { previewStep += 1 }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        AnimatedContent(
                            targetState = previewStep to activeTransition,
                            transitionSpec = {
                                StudiezMotion.enterTransition(targetState.second, direction = 1) togetherWith
                                    StudiezMotion.exitTransition(targetState.second, direction = 1)
                            },
                            label = "settingsTransitionPreview",
                        ) { (step, style) ->
                            val screenName = previewLabels[step % previewLabels.size]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "Preview · $screenName",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extended.onSurfaceMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Replay",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = primary,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        StudiezTransitionStyle.entries.forEach { styleOption ->
                            val isSelected = activeTransition == styleOption
                            val rowBg by animateColorAsState(
                                targetValue = if (isSelected) primary.copy(alpha = 0.13f) else extended.surfaceElevated.copy(alpha = 0.55f),
                                animationSpec = tween(durationMillis = 200),
                                label = "transitionRowBg",
                            )
                            val rowBorder by animateColorAsState(
                                targetValue = if (isSelected) primary else extended.glassBorder,
                                animationSpec = tween(durationMillis = 200),
                                label = "transitionRowBorder",
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_transition_${styleOption.name.lowercase()}")
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(rowBg)
                                    .border(1.dp, rowBorder, RoundedCornerShape(16.dp))
                                    .clickable {
                                        onUpdateTransitionStyle(styleOption)
                                        previewStep += 1
                                    }
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = styleOption.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (styleOption == StudiezTransitionStyle.FLUID_SLIDE_FADE) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(extended.surfaceElevated)
                                                    .border(1.dp, extended.glassBorder, CircleShape)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                            ) {
                                                Text(
                                                    text = "Default",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = extended.onSurfaceMuted,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = styleOption.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = extended.onSurfaceMuted,
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Active transition",
                                        tint = primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, extended.onSurfaceMuted.copy(alpha = 0.45f), CircleShape),
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. ALERTS · Timer signals Card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    SectionKicker("ALERTS · TIMER SIGNALS")
                    Spacer(Modifier.height(14.dp))

                    SettingsSwitchRow(
                        title = "Sound",
                        subtitle = "Play custom alert chime when focus timer ends",
                        checked = profile.timerSoundEnabled,
                        onCheckedChange = { onUpdateTimerSignals(it, null) },
                        testTagName = "settings_timer_sound_switch",
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(primary.copy(alpha = 0.14f))
                            .border(1.dp, primary.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onPreviewTimerSound)
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("settings_test_timer_sound_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Preview timer ending sound",
                            tint = primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Preview timer ending chime",
                            style = MaterialTheme.typography.labelLarge,
                            color = primary,
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(12.dp))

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
                    Spacer(Modifier.height(14.dp))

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

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(14.dp))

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

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(14.dp))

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

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(14.dp))

                    SettingsSwitchRow(
                        title = "Rescheduled exam alerts",
                        subtitle = "Notify whenever an exam date changes",
                        checked = profile.rescheduledExamAlertsEnabled,
                        onCheckedChange = { on ->
                            onUpdateReminderSettings(null, null, null, null, on)
                        },
                        testTagName = "settings_rescheduled_exam_switch",
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extended.surfaceElevated.copy(alpha = 0.55f))
                            .border(1.dp, extended.glassBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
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

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Resetting clears all tasks, exams, timetable classes, and focus logs. This cannot be undone.",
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

                Spacer(Modifier.height(20.dp))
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
                Text("This will permanently delete your tasks, exams, timetable classes, and focus sessions from your STUDIEZ account.")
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

private data class PlanFeatureItem(
    val title: String,
    val includedInFree: Boolean,
    val includedInPremium: Boolean = true,
)

private val PLAN_FEATURE_ROWS = listOf(
    PlanFeatureItem("Dashboard, Tasks & Calendar", includedInFree = true),
    PlanFeatureItem("Timetable & Exam Countdowns", includedInFree = true),
    PlanFeatureItem("Focus Timer (1 min – 24 hrs)", includedInFree = true),
    PlanFeatureItem("Orange & Black / Orange & White", includedInFree = true),
    PlanFeatureItem("Cloud Sync & Home Widgets", includedInFree = true),
    PlanFeatureItem("Notes Upload, Preview & Open", includedInFree = false),
    PlanFeatureItem("AI Assistant (Full App Access)", includedInFree = false),
    PlanFeatureItem("Charcoal & Off-white Themes", includedInFree = false),
)

@Composable
private fun SettingsFeaturesTableCard(
    isPremium: Boolean,
    onOpenPricing: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    StudiezGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_features_table_card"),
        contentPadding = PaddingValues(20.dp),
    ) {
        SectionKicker("FEATURES")
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isPremium) {
                "All features unlocked and active on your account."
            } else {
                "Compare what's included in Free and what unlocks after upgrading."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = extended.onSurfaceMuted,
        )

        Spacer(Modifier.height(14.dp))

        // Table Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(extended.surfaceElevated.copy(alpha = 0.55f))
                .border(1.dp, extended.glassBorder, RoundedCornerShape(16.dp)),
        ) {
            // Column Headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extended.surfaceElevated.copy(alpha = 0.85f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Feature",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (!isPremium) primary else extended.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(56.dp),
                )
                Text(
                    text = if (isPremium) "Unlocked" else "Premium",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isPremium) primary else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(72.dp),
                )
            }

            PLAN_FEATURE_ROWS.forEachIndexed { index, item ->
                HorizontalDivider(color = extended.glassDivider.copy(alpha = 0.72f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_feature_row_$index")
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier.width(56.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item.includedInFree) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Included in Free",
                                tint = if (!isPremium) primary else extended.onSurfaceMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = "—",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted.copy(alpha = 0.55f),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.width(72.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item.includedInPremium) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Included in upgraded plan",
                                tint = if (isPremium) primary else primary.copy(alpha = 0.78f),
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Text(
                                text = "—",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted.copy(alpha = 0.55f),
                            )
                        }
                    }
                }
            }
        }

        if (!isPremium) {
            Spacer(Modifier.height(14.dp))
            StudiezSecondaryButton(
                text = "View Plans & Pricing",
                onClick = onOpenPricing,
                modifier = Modifier.fillMaxWidth(),
                testTagName = "settings_features_view_pricing_button",
            )
        }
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
                .padding(end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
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

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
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

        StudiezLiquidDropAnchor(
            modifier = Modifier.fillMaxWidth(),
            preferredAlignment = Alignment.TopEnd,
            verticalGap = 8.dp,
            minWidth = 200.dp,
            maxWidth = 248.dp,
            menuTestTag = "${dropdownTestTag}_menu",
            items = options.mapIndexed { idx, option ->
                StudiezLiquidDropItem(
                    label = option,
                    selected = option == selectedOption,
                    testTag = "${dropdownTestTag}_option_$idx",
                    onClick = { onSelectOption(option) },
                )
            },
        ) { openMenu ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(dropdownTestTag)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extended.surfaceElevated.copy(alpha = if (enabled) 0.72f else 0.40f))
                    .border(1.dp, extended.glassBorder, RoundedCornerShape(14.dp))
                    .clickable(enabled = enabled, onClick = openMenu)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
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
        }
    }
}
