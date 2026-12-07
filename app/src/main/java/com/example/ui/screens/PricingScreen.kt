package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors

@Composable
fun PricingScreen(
    isPremium: Boolean,
    waitlistJoined: Boolean,
    onBack: () -> Unit,
    onJoinWaitlist: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenAiAssistant: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.nav_pricing),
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Heading
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Plans",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Start free. Unlock AI study tools when Premium launches.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted,
                    )
                }

                // Free Card
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Free",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isPremium) "Included" else "Your current plan",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                        Text(
                            text = "$0",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlanFeatureItem(
                            text = "Unlimited tasks, exams & timetable",
                            iconColor = extended.neutralAccent,
                        )
                        PlanFeatureItem(
                            text = "Focus timer with automatic 5m break",
                            iconColor = extended.neutralAccent,
                        )
                        PlanFeatureItem(
                            text = "Charcoal & Off-white liquid glass themes",
                            iconColor = extended.neutralAccent,
                        )
                    }
                }

                // Premium Card (Coming soon, no payment fields)
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = primary.copy(alpha = 0.42f),
                    contentPadding = PaddingValues(24.dp),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Premium",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(primary.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = if (isPremium) "Active" else "Paid plan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = primary,
                                    )
                                }
                            }
                            Text(
                                text = "AI study assistant & custom themes",
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlanFeatureItem(
                            text = "Private Notes with PDF & image upload",
                            iconColor = primary,
                        )
                        PlanFeatureItem(
                            text = "AI study assistant & smart summaries",
                            iconColor = primary,
                        )
                        PlanFeatureItem(
                            text = "Orange & Black and Orange & White themes",
                            iconColor = primary,
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    if (isPremium) {
                        StudiezPrimaryButton(
                            text = "Open AI Study Assistant",
                            onClick = onOpenAiAssistant,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "pricing_open_ai_button",
                        )
                        Spacer(Modifier.height(10.dp))
                        StudiezSecondaryButton(
                            text = "Browse themes",
                            onClick = onOpenThemes,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "pricing_preview_themes_button",
                        )
                    } else {
                        StudiezPrimaryButton(
                            text = if (waitlistJoined) "You're on the Premium waitlist" else "Join Paid Premium waitlist",
                            enabled = !waitlistJoined,
                            onClick = onJoinWaitlist,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "pricing_join_waitlist_button",
                        )

                        Spacer(Modifier.height(10.dp))

                        StudiezSecondaryButton(
                            text = "Preview themes",
                            onClick = onOpenThemes,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "pricing_preview_themes_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanFeatureItem(
    text: String,
    iconColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
