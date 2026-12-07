package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.ui.theme.LocalStudiezColors

@Composable
fun StudiezSideDrawerContent(
    currentRoute: String,
    profile: UserProfile,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    val isPremium = profile.planTier.equals("Premium", ignoreCase = true)
    val drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)

    // Permanently frosted, opaque glass backing independent of the Liquid Glass slider
    // so the Home Dashboard never bleeds through or overlays the menu list.
    ModalDrawerSheet(
        modifier = Modifier
            .widthIn(max = 312.dp)
            .fillMaxHeight()
            .border(
                width = 1.dp,
                color = if (extended.isLight) {
                    Color(0xFF151517).copy(alpha = 0.14f)
                } else {
                    Color.White.copy(alpha = 0.12f)
                },
                shape = drawerShape,
            ),
        drawerContainerColor = extended.surfaceCard,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        drawerShape = drawerShape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (extended.isLight) {
                            listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.12f))
                        } else {
                            listOf(Color(0xFF1E1E22).copy(alpha = 0.16f), Color.Black.copy(alpha = 0.22f))
                        },
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Brand Header + Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extended.surfaceBlack)
                                .border(1.dp, extended.glassBorder, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            StudiezGeometricLogo(
                                modifier = Modifier.size(28.dp),
                                animated = false,
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.tagline_short),
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSurfaceMuted,
                            )
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("drawer_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_menu),
                            tint = extended.onSurfaceMuted,
                        )
                    }
                }

                HorizontalDivider(color = extended.glassDivider)

                // Navigation List
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DrawerNavItem(
                        label = stringResource(R.string.nav_dashboard),
                        icon = Icons.Outlined.GridView,
                        selected = currentRoute == "home",
                        onClick = { onNavigate("home") },
                        testTagName = "drawer_item_home",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_tasks),
                        icon = Icons.Outlined.CheckBox,
                        selected = currentRoute == "tasks",
                        onClick = { onNavigate("tasks") },
                        testTagName = "drawer_item_tasks",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_timetable),
                        icon = Icons.Outlined.CalendarViewWeek,
                        selected = currentRoute == "timetable" || currentRoute == "edit_timetable",
                        onClick = { onNavigate("timetable") },
                        testTagName = "drawer_item_timetable",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_calendar),
                        icon = Icons.Outlined.CalendarMonth,
                        selected = currentRoute == "calendar",
                        onClick = { onNavigate("calendar") },
                        testTagName = "drawer_item_calendar",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_focus_timer),
                        icon = Icons.Outlined.Timer,
                        selected = currentRoute == "focus",
                        onClick = { onNavigate("focus") },
                        testTagName = "drawer_item_focus",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_exams),
                        icon = Icons.Outlined.School,
                        selected = currentRoute == "exams",
                        onClick = { onNavigate("exams") },
                        testTagName = "drawer_item_exams",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_notes),
                        icon = Icons.Outlined.Description,
                        selected = currentRoute == "notes",
                        showPremiumBadge = !isPremium,
                        onClick = { onNavigate("notes") },
                        testTagName = "drawer_item_notes",
                    )
                    DrawerNavItem(
                        label = stringResource(R.string.nav_ai),
                        icon = Icons.Outlined.AutoAwesome,
                        selected = currentRoute == "ai_assistant",
                        showPremiumBadge = !isPremium,
                        onClick = { onNavigate("ai_assistant") },
                        testTagName = "drawer_item_ai",
                    )
                    if (!isPremium) {
                        DrawerNavItem(
                            label = stringResource(R.string.nav_pricing),
                            icon = Icons.Outlined.LocalOffer,
                            selected = currentRoute == "pricing",
                            onClick = { onNavigate("pricing") },
                            testTagName = "drawer_item_pricing",
                        )
                    }
                    DrawerNavItem(
                        label = stringResource(R.string.nav_settings),
                        icon = Icons.Outlined.Settings,
                        selected = currentRoute == "settings" || currentRoute == "account_security" || currentRoute == "themes",
                        onClick = { onNavigate("settings") },
                        testTagName = "drawer_item_settings",
                    )
                }
            }

            // User Footer
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(color = extended.glassDivider)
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
                        val initials = profile.displayName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifBlank { "ST" }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(extended.surfaceBlack)
                                .border(1.dp, extended.glassBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName.ifBlank { "Student" },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = profile.email.ifBlank { "Google Account" },
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.onSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (!isPremium) {
                        Spacer(Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(extended.neutralAccent.copy(alpha = 0.15f))
                                .border(1.dp, extended.glassBorder, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = profile.planTier,
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.neutralAccent,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    showPremiumBadge: Boolean = false,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTagName)
            .clip(shape)
            .background(if (selected) extended.surfaceElevated.copy(alpha = 0.85f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) extended.glassBorder else Color.Transparent,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onSurface else extended.onSurfaceMuted,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else extended.onSurfaceMuted,
            )
        }

        when {
            selected -> Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(primary),
            )

            showPremiumBadge -> Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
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
