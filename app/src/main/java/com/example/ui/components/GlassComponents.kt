package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalGlassOpacity
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezLogoFill

enum class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector,
) {
    HOME("home", R.string.nav_home, Icons.Outlined.Home, Icons.Rounded.Home),
    TASKS("tasks", R.string.nav_tasks, Icons.Outlined.CheckCircle, Icons.Rounded.CheckCircle),
    TIMETABLE("timetable", R.string.nav_timetable, Icons.Outlined.CalendarViewWeek, Icons.Rounded.CalendarViewWeek),
    EXAMS("exams", R.string.nav_exams, Icons.Outlined.School, Icons.Rounded.School),
    FOCUS("focus", R.string.nav_focus, Icons.Outlined.Timer, Icons.Rounded.Timer),
}

@Composable
fun StudiezGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    alphaOverride: Float? = null,
    borderColor: Color = LocalStudiezColors.current.glassBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extended = LocalStudiezColors.current
    val glassAlpha = alphaOverride ?: LocalGlassOpacity.current
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(extended.surfaceCard.copy(alpha = glassAlpha))
        .border(1.dp, borderColor, shape)
        .drawBehind {
            // Subtle top specular highlight simulating inset 0 1px 0 rgba(255,255,255,0.08)
            drawLine(
                color = extended.glassHighlight,
                start = Offset(cornerRadius.toPx() * 0.4f, 1.dp.toPx()),
                end = Offset(size.width - cornerRadius.toPx() * 0.4f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content,
    )
}

@Composable
fun StudiezCircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    testTagName: String? = null,
) {
    val extended = LocalStudiezColors.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .let { if (testTagName != null) it.testTag(testTagName) else it }
            .size(40.dp)
            .clip(CircleShape)
            .background(extended.surfaceElevated.copy(alpha = 0.72f))
            .border(1.dp, extended.glassBorder, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun StudiezTopBar(
    title: String,
    onMenuClick: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    onAiClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val extended = LocalStudiezColors.current
    val glassAlpha = LocalGlassOpacity.current
    val shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(extended.surfaceCard.copy(alpha = (glassAlpha + 0.08f).coerceAtMost(0.95f)))
            .border(1.dp, extended.glassBorder, shape)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            when {
                onBackClick != null -> StudiezCircularIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onBackClick,
                    testTagName = "top_bar_back_button",
                )

                onMenuClick != null -> StudiezCircularIconButton(
                    icon = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    onClick = onMenuClick,
                    testTagName = "top_bar_menu_button",
                )

                else -> Spacer(Modifier.size(40.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            when {
                trailingContent != null -> trailingContent()
                onAiClick != null -> StudiezAiBadge(onClick = onAiClick)
                else -> Spacer(Modifier.size(40.dp))
            }
        }
    }
}

@Composable
fun StudiezAiBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("ai_premium_badge")
            .clip(CircleShape)
            .background(primary.copy(alpha = 0.16f))
            .border(1.dp, primary.copy(alpha = 0.42f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = stringResource(R.string.cd_ai_premium),
            tint = primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "AI",
            style = MaterialTheme.typography.labelMedium,
            color = primary,
        )
    }
}

@Composable
fun StudiezBottomNavBar(
    currentRoute: String,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalStudiezColors.current
    val glassAlpha = LocalGlassOpacity.current
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(extended.surfaceCard.copy(alpha = (glassAlpha + 0.14f).coerceAtMost(0.96f)))
                .border(1.dp, extended.glassBorder, CircleShape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavTab.entries.forEach { tab ->
                val isSelected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bottom_nav_${tab.route}")
                        .clip(CircleShape)
                        .background(if (isSelected) primary.copy(alpha = 0.15f) else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelectTab(tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.filledIcon else tab.outlinedIcon,
                        contentDescription = stringResource(tab.labelRes),
                        tint = if (isSelected) primary else extended.onSurfaceMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) primary else extended.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun StudiezFloatingAddButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "floating_add_button",
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .testTag(testTagName)
            .size(56.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 8.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = contentDescription,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
fun StudiezPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    testTagName: String = "primary_button",
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .testTag(testTagName)
            .defaultMinSize(minHeight = 48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun StudiezSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagName: String = "secondary_button",
) {
    val extended = LocalStudiezColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .testTag(testTagName)
            .defaultMinSize(minHeight = 48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = extended.surfaceElevated.copy(alpha = 0.80f),
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, extended.glassBorder),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun StudiezTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTagName: String = "studiez_text_field",
) {
    val extended = LocalStudiezColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = extended.onSurfaceMuted,
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onSurfaceMuted.copy(alpha = 0.6f),
                    )
                }
            } else null,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = extended.glassBorder,
                cursorColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTagName),
        )
    }
}

/**
 * Exact geometric S monogram from 01___Splash.html (viewBox="-180 -180 360 360"),
 * supporting both static rendering and the animated outline draw-on + fill fade + diagonal shine sweep.
 */
@Composable
fun StudiezGeometricLogo(
    modifier: Modifier = Modifier,
    animated: Boolean = false,
) {
    val progress = remember { Animatable(if (animated) 0f else 1f) }
    val shineProgress = remember { Animatable(if (animated) 0f else 1f) }

    LaunchedEffect(animated) {
        if (animated) {
            progress.snapTo(0f)
            shineProgress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            )
            shineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            )
        }
    }

    val lowerRibbon = remember {
        listOf(
            141.47f to 33.11f, 138.96f to 24.08f, 133.95f to 15.05f, 126.92f to 7.53f,
            120.4f to 3.01f, 75.75f to -18.06f, -0.5f to -55.69f, -5.52f to -56.19f,
            -46.15f to -33.61f, 81.77f to 29.6f, 84.28f to 32.11f, 85.28f to 35.12f,
            84.28f to 38.63f, 81.77f to 41.14f, -12.54f to 93.31f, -16.05f to 92.31f,
            -92.31f to 56.19f, -93.81f to 56.19f, -150f to 87.29f, -22.58f to 145.48f,
            -17.06f to 146.99f, -11.54f to 146.99f, -7.53f to 145.99f, 55.69f to 110.37f,
            91.3f to 90.8f, 117.89f to 77.26f, 123.91f to 73.24f, 133.44f to 64.21f,
            138.46f to 55.69f, 141.47f to 45.65f,
        )
    }

    val upperRibbon = remember {
        listOf(
            150f to -79.26f, 66.72f to -118.9f, 13.04f to -145.48f, 7.53f to -146.99f,
            -1f to -146.99f, -5.02f to -145.99f, -54.18f to -117.89f, -123.41f to -81.27f,
            -131.44f to -76.25f, -135.95f to -72.74f, -141.97f to -66.22f, -147.49f to -56.69f,
            -150f to -47.66f, -150f to -35.62f, -147.99f to -28.09f, -143.98f to -20.07f,
            -135.95f to -11.04f, -128.93f to -6.02f, -11.04f to 51.67f, -5.02f to 53.68f,
            39.63f to 28.6f, -88.8f to -35.62f, -91.81f to -40.13f, -91.3f to -44.15f,
            -89.3f to -46.66f, 2.01f to -96.82f, 28.6f to -84.78f, 98.33f to -51.17f,
            99.83f to -51.17f,
        )
    }

    Canvas(modifier = modifier) {
        val scale = minOf(size.width, size.height) / 360f
        val cx = size.width / 2f
        val cy = size.height / 2f

        fun buildPolygonPath(points: List<Pair<Float, Float>>): Path {
            return Path().apply {
                points.forEachIndexed { i, (px, py) ->
                    val x = cx + px * scale
                    val y = cy + py * scale
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
        }

        val path1 = buildPolygonPath(lowerRibbon)
        val path2 = buildPolygonPath(upperRibbon)
        val combinedPath = Path().apply {
            addPath(path1)
            addPath(path2)
        }

        val p = progress.value
        val fillAlpha = if (!animated) 1f else ((p - 0.45f) / 0.55f).coerceIn(0f, 1f)
        val outlineAlpha = if (!animated) 0f else if (p < 0.7f) 1f else (1f - (p - 0.7f) / 0.3f).coerceIn(0f, 1f)
        val outlineFraction = (p / 0.72f).coerceIn(0f, 1f)

        if (fillAlpha > 0f) {
            drawPath(path = path1, color = StudiezLogoFill.copy(alpha = fillAlpha))
            drawPath(path = path2, color = StudiezLogoFill.copy(alpha = fillAlpha))
        }

        if (animated && outlineAlpha > 0f) {
            listOf(path1, path2).forEach { polyPath ->
                val measure = PathMeasure()
                measure.setPath(polyPath, true)
                val segment = Path()
                measure.getSegment(0f, measure.length * outlineFraction, segment, true)
                drawPath(
                    path = segment,
                    color = StudiezLogoFill.copy(alpha = outlineAlpha),
                    style = Stroke(
                        width = (5f * scale).coerceAtLeast(1.5f),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }

        // Diagonal shine sweep
        val s = shineProgress.value
        if (animated && s > 0f && s < 1f) {
            val shineAlpha = (1f - kotlin.math.abs(s - 0.5f) * 2f).coerceIn(0f, 1f) * 0.48f
            val sweepX = (-180f + 360f * s) * scale
            clipPath(combinedPath) {
                rotate(degrees = 20f, pivot = Offset(cx, cy)) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = shineAlpha), Color.Transparent),
                            startX = cx + sweepX - 24f * scale,
                            endX = cx + sweepX + 24f * scale,
                        ),
                        topLeft = Offset(cx + sweepX - 24f * scale, cy - 220f * scale),
                        size = Size(48f * scale, 440f * scale),
                    )
                }
            }
        }
    }
}
