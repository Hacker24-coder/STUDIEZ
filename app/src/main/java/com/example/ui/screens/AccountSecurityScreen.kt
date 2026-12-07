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
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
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
import com.example.data.UserProfile
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezTopBar
import com.example.ui.theme.LocalStudiezColors

@Composable
fun AccountSecurityScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onLogout: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val verifiedGreen = Color(0xFF34D399)

    Column(modifier = Modifier.fillMaxSize()) {
        StudiezTopBar(
            title = stringResource(R.string.account_security),
            onBackClick = onBack,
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
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StudiezGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(verifiedGreen.copy(alpha = 0.14f))
                                .border(1.dp, verifiedGreen.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = verifiedGreen,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Google Sign-In Active",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Identity verified & cloud-encrypted",
                                style = MaterialTheme.typography.labelMedium,
                                color = verifiedGreen,
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    HorizontalDivider(color = extended.glassDivider)
                    Spacer(Modifier.height(14.dp))

                    SecurityDetailRow(label = "Display name", value = profile.displayName.ifBlank { "Student" })
                    Spacer(Modifier.height(10.dp))
                    SecurityDetailRow(label = "Google account", value = profile.email.ifBlank { "Connected" })
                    Spacer(Modifier.height(10.dp))
                    SecurityDetailRow(label = "Plan tier", value = profile.planTier)
                    Spacer(Modifier.height(10.dp))
                    SecurityDetailRow(label = "Authentication", value = "Credential Manager (OAuth 2.0)")

                    Spacer(Modifier.height(18.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(primary.copy(alpha = 0.10f))
                            .border(1.dp, primary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                    ) {
                        Text(
                            text = "Your password, passkeys, and 2-step verification are protected directly by Google. STUDIEZ never stores or asks for your password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.onSurfaceMuted,
                        )
                    }
                }

                StudiezSecondaryButton(
                    text = "Sign out of STUDIEZ",
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "security_logout_button",
                )
            }
        }
    }
}

@Composable
private fun SecurityDetailRow(
    label: String,
    value: String,
) {
    val extended = LocalStudiezColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = extended.onSurfaceMuted,
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(extended.surfaceElevated.copy(alpha = 0.65f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
