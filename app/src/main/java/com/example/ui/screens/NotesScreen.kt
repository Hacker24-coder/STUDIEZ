package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezPrimaryButton
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors

@Composable
fun NotesScreen(
    waitlistJoined: Boolean,
    onOpenDrawer: () -> Unit,
    onJoinWaitlist: () -> Unit,
    onOpenAiAssistant: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.nav_notes),
            onMenuClick = onOpenDrawer,
            trailingContent = {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "Premium",
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                    )
                }
            },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            // Blurred background preview matching 19 · Notes (Premium Locked)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .blur(3.dp)
                    .alpha(0.55f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Private notes",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(primary)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Upload PDF / Image",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Organic_Chem_Ch5_Summary.pdf",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "PDF · 12 pages",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = extended.onSurfaceMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    StudiezGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Whiteboard_Eigenvalues.jpg",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Image · Dec 5",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.onSurfaceMuted,
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = null,
                                tint = extended.onSurfaceMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "AI Study Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "Quiz me on nucleophilic substitution from my uploaded PDF...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                    }
                }
            }

            // Centered Frosted Glass Locked Card
            StudiezGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 20.dp),
                alphaOverride = 0.94f,
                contentPadding = PaddingValues(24.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(primary.copy(alpha = 0.15f))
                            .border(1.dp, primary.copy(alpha = 0.30f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Notes & AI Assistant",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Upload PDFs and lecture photos, then chat with your notes. Included in STUDIEZ Premium.",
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
                            text = if (waitlistJoined) "You're on the Premium waitlist" else "Join Premium waitlist",
                            enabled = !waitlistJoined,
                            onClick = onJoinWaitlist,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "notes_join_waitlist_button",
                        )
                        StudiezSecondaryButton(
                            text = "Try Gemini Study Assistant",
                            onClick = onOpenAiAssistant,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "notes_try_gemini_button",
                        )
                    }
                }
            }
        }
    }
}
