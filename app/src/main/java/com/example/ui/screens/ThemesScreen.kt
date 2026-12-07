package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.StudiezThemePreset
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezOnSurface
import com.example.ui.theme.StudiezPrimary
import com.example.ui.theme.StudiezSurface
import com.example.ui.theme.StudiezSurfaceBlack

@Composable
fun ThemesScreen(
    activeThemeName: String,
    waitlistJoined: Boolean,
    onBack: () -> Unit,
    onSelectTheme: (StudiezThemePreset) -> Unit,
    onJoinWaitlist: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val activePreset = StudiezThemePreset.fromLabel(activeThemeName)

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = "Themes",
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Choose appearance",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Free themes and locked Premium previews.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                    )
                }

                StudiezThemePreset.entries.forEach { preset ->
                    val isActive = activePreset == preset && !preset.isPremium
                    val (outerBg, innerDot) = when (preset) {
                        StudiezThemePreset.CHARCOAL -> StudiezSurface to StudiezOnSurface
                        StudiezThemePreset.OFF_WHITE -> StudiezOnSurface to StudiezSurface
                        StudiezThemePreset.ORANGE_BLACK -> StudiezSurfaceBlack to StudiezPrimary
                        StudiezThemePreset.ORANGE_WHITE -> StudiezOnSurface to StudiezPrimary
                    }

                    StudiezGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("themes_card_${preset.name.lowercase()}"),
                        borderColor = if (isActive) primary else extended.glassBorder,
                        contentPadding = PaddingValues(16.dp),
                        onClick = { onSelectTheme(preset) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(outerBg)
                                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(innerDot),
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (preset.isPremium) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(primary.copy(alpha = 0.15f))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                            ) {
                                                Text(
                                                    text = "Premium",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = primary,
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (isActive) {
                                            "${preset.subtitle} · Active"
                                        } else {
                                            preset.themesPageSubtitle
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isActive) primary else extended.onSurfaceMuted,
                                    )
                                }
                            }

                            when {
                                isActive -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Active theme",
                                    tint = primary,
                                    modifier = Modifier.size(22.dp),
                                )

                                preset.isPremium -> Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(extended.surfaceElevated.copy(alpha = 0.85f))
                                        .border(1.dp, extended.glassBorder, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Premium locked",
                                        tint = extended.onSurfaceMuted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f, fill = true))
                Spacer(Modifier.height(12.dp))

                StudiezPrimaryButton(
                    text = if (waitlistJoined) "You're on the Premium waitlist" else "Join Premium waitlist",
                    enabled = !waitlistJoined,
                    onClick = onJoinWaitlist,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "themes_join_waitlist_button",
                )
            }
        }
    }
}
