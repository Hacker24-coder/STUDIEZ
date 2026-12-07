package com.example.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalFontScale
import com.example.ui.theme.LocalStudiezColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Shared reference-counted backdrop blur state coordinated across the unified
 * Liquid-Drop dropdown controller and floating Liquid-Drop modal panels.
 */
@Stable
class LiquidBackdropBlurState {
    private var activeCount by mutableIntStateOf(0)
    val isBlurred: Boolean get() = activeCount > 0

    fun acquire() {
        activeCount += 1
    }

    fun release() {
        activeCount = (activeCount - 1).coerceAtLeast(0)
    }
}

val LocalLiquidBackdropBlur = staticCompositionLocalOf<LiquidBackdropBlurState?> { null }

@Immutable
data class StudiezLiquidDropItem(
    val label: String,
    val icon: ImageVector? = null,
    val selected: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit,
)

/**
 * Immutable descriptor for a floating Liquid-Drop menu rendered inside the root overlay host.
 */
@Immutable
data class LiquidDropMenuRequest(
    val anchorRectInRoot: Rect,
    val items: List<StudiezLiquidDropItem>,
    val preferredAlignment: Alignment = Alignment.TopEnd,
    val verticalGap: Dp = 8.dp,
    val minWidth: Dp = 216.dp,
    val maxWidth: Dp = 264.dp,
    val headerLabel: String? = null,
    val menuTestTag: String = "liquid_drop_menu",
)

private val LiquidDropOpenSpring = spring<Float>(
    dampingRatio = 0.76f,
    stiffness = 680f,
)

private val LiquidDropDismissTween = tween<Float>(
    durationMillis = 110,
    easing = FastOutSlowInEasing,
)

private fun performLightDropHaptic(view: View) {
    runCatching {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }
}

/**
 * Single unified animation controller for every Quick Add and dropdown menu across STUDIEZ.
 * Owns one active menu descriptor, one shared render-thread Animatable, and blur coordination,
 * eliminating per-screen Android Popup sub-windows, frame hitches, and spring overshoot clipping.
 */
@Stable
class StudiezLiquidDropController(
    private val scope: CoroutineScope,
    private val blurState: LiquidBackdropBlurState,
) {
    var activeRequest by mutableStateOf<LiquidDropMenuRequest?>(null)
        private set

    var isExpanded by mutableStateOf(false)
        private set

    val progress = Animatable(0f)

    private var animationJob: Job? = null
    private var holdsBlur: Boolean = false

    val isVisible: Boolean
        get() = activeRequest != null

    fun show(request: LiquidDropMenuRequest) {
        animationJob?.cancel()
        if (!holdsBlur) {
            holdsBlur = true
            blurState.acquire()
        }
        activeRequest = request
        isExpanded = true
        animationJob = scope.launch {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = LiquidDropOpenSpring,
            )
        }
    }

    fun dismiss(immediate: Boolean = false) {
        if (activeRequest == null) return
        animationJob?.cancel()
        isExpanded = false
        if (immediate) {
            releaseBlurIfHeld()
            activeRequest = null
            animationJob = scope.launch {
                progress.snapTo(0f)
            }
            return
        }
        animationJob = scope.launch {
            try {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = LiquidDropDismissTween,
                )
            } finally {
                if (!isExpanded) {
                    releaseBlurIfHeld()
                    activeRequest = null
                }
            }
        }
    }

    fun selectItem(item: StudiezLiquidDropItem) {
        dismiss(immediate = false)
        item.onClick()
    }

    fun dispose() {
        animationJob?.cancel()
        isExpanded = false
        activeRequest = null
        releaseBlurIfHeld()
    }

    private fun releaseBlurIfHeld() {
        if (holdsBlur) {
            holdsBlur = false
            blurState.release()
        }
    }
}

val LocalLiquidDropController = staticCompositionLocalOf<StudiezLiquidDropController?> { null }

@Composable
fun rememberStudiezLiquidDropController(
    blurState: LiquidBackdropBlurState,
): StudiezLiquidDropController {
    val scope = rememberCoroutineScope()
    val controller = remember(scope, blurState) {
        StudiezLiquidDropController(scope = scope, blurState = blurState)
    }
    DisposableEffect(controller) {
        onDispose { controller.dispose() }
    }
    return controller
}

/**
 * Lightweight trigger anchor wrapper. Records its exact root-window bounds via
 * onGloballyPositioned and opens the floating Liquid-Drop menu inside the single
 * root-level overlay host with light haptic feedback and zero Popup allocation overhead.
 */
@Composable
fun StudiezLiquidDropAnchor(
    items: List<StudiezLiquidDropItem>,
    modifier: Modifier = Modifier,
    preferredAlignment: Alignment = Alignment.TopEnd,
    verticalGap: Dp = 8.dp,
    minWidth: Dp = 216.dp,
    maxWidth: Dp = 264.dp,
    headerLabel: String? = null,
    menuTestTag: String = "liquid_drop_menu",
    trigger: @Composable (openMenu: () -> Unit) -> Unit,
) {
    val controller = LocalLiquidDropController.current
    val view = LocalView.current
    val latestItems by rememberUpdatedState(items)
    val latestHeader by rememberUpdatedState(headerLabel)
    val latestTestTag by rememberUpdatedState(menuTestTag)
    var anchorRect by remember { mutableStateOf(Rect.Zero) }

    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            anchorRect = coords.boundsInRoot()
        },
        contentAlignment = preferredAlignment,
    ) {
        trigger {
            val activeController = controller ?: return@trigger
            performLightDropHaptic(view)
            activeController.show(
                LiquidDropMenuRequest(
                    anchorRectInRoot = anchorRect,
                    items = latestItems,
                    preferredAlignment = preferredAlignment,
                    verticalGap = verticalGap,
                    minWidth = minWidth,
                    maxWidth = maxWidth,
                    headerLabel = latestHeader,
                    menuTestTag = latestTestTag,
                ),
            )
        }
    }
}

/**
 * Single full-screen unclipped root overlay host mounted above NavHost, TopBar, BottomNavBar,
 * and Drawer. Measures the frosted menu in a single Layout pass so Frame 0 placement and
 * dynamic TransformOrigin are pixel-exact with zero layout jump and zero spring clipping.
 */
@Composable
fun StudiezLiquidDropOverlayHost(
    controller: StudiezLiquidDropController,
    modifier: Modifier = Modifier,
) {
    val request = controller.activeRequest ?: return
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary
    val fontScale = LocalFontScale.current.coerceAtLeast(1f)
    val density = LocalDensity.current
    val view = LocalView.current
    val safeInsets = WindowInsets.safeDrawing

    var hostOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    BackHandler(enabled = controller.isVisible) {
        controller.dismiss()
    }

    val shape = remember { RoundedCornerShape(22.dp) }
    val resolvedMinWidth = (request.minWidth.value * fontScale.coerceIn(1f, 1.16f)).dp
    val resolvedMaxWidth = (request.maxWidth.value * fontScale.coerceIn(1f, 1.18f)).dp

    val rimBrush = remember(extended.isLight) {
        if (extended.isLight) {
            Brush.linearGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.20f),
                    Color.Black.copy(alpha = 0.09f),
                    Color.Black.copy(alpha = 0.18f),
                ),
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.13f),
                    Color.White.copy(alpha = 0.24f),
                ),
            )
        }
    }
    val glassFillBrush = remember(extended.isLight) {
        Brush.verticalGradient(
            colors = if (extended.isLight) {
                listOf(
                    Color.White.copy(alpha = 0.56f),
                    Color(0xFFECECF0).copy(alpha = 0.32f),
                )
            } else {
                listOf(
                    Color(0xFF1A1A1E).copy(alpha = 0.42f),
                    Color.Black.copy(alpha = 0.40f),
                )
            },
        )
    }

    val topSafePx = safeInsets.getTop(density) + with(density) { 8.dp.roundToPx() }
    val bottomSafePx = safeInsets.getBottom(density) + with(density) { 12.dp.roundToPx() }
    val horizontalMarginPx = with(density) { 14.dp.roundToPx() }
    val gapPx = with(density) { request.verticalGap.roundToPx() }
    val travelMaxPx = with(density) { 12.dp.toPx() }
    val scrimTint = if (extended.isLight) Color.White else Color.Black

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                hostOriginInRoot = coords.positionInRoot()
            }
            .drawBehind {
                val p = controller.progress.value.coerceIn(0f, 1f)
                if (p > 0.005f) {
                    val maxAlpha = if (extended.isLight) 0.18f else 0.26f
                    drawRect(color = scrimTint.copy(alpha = maxAlpha * p))
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { controller.dismiss() },
            ),
    ) {
        Layout(
            content = {
                Column(
                    modifier = Modifier
                        .widthIn(min = resolvedMinWidth, max = resolvedMaxWidth)
                        .clip(shape)
                        .background(extended.surfaceCard.copy(alpha = if (extended.isLight) 0.96f else 0.94f))
                        .background(brush = glassFillBrush)
                        .border(width = 1.1.dp, brush = rimBrush, shape = shape)
                        .drawBehind {
                            val r = 22.dp.toPx()
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = if (extended.isLight) 0.85f else 0.28f),
                                        Color.Transparent,
                                    ),
                                ),
                                start = Offset(r * 0.30f, 1.1.dp.toPx()),
                                end = Offset(size.width - r * 0.30f, 1.1.dp.toPx()),
                                strokeWidth = 1.2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag(request.menuTestTag)
                        .padding(vertical = 6.dp),
                ) {
                    if (!request.headerLabel.isNullOrBlank()) {
                        Text(
                            text = request.headerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onSurfaceMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                        HorizontalDivider(
                            color = extended.glassDivider,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }

                    request.items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(item.testTag)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    performLightDropHaptic(view)
                                    controller.selectItem(item)
                                }
                                .defaultMinSize(minHeight = 48.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (item.icon != null) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (item.selected) primary.copy(alpha = 0.22f)
                                            else primary.copy(alpha = 0.13f),
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = primary.copy(alpha = if (item.selected) 0.45f else 0.26f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = primary,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }

                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (item.selected) primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )

                            if (item.selected) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        if (index < request.items.lastIndex) {
                            HorizontalDivider(
                                color = extended.glassDivider.copy(alpha = 0.72f),
                                modifier = Modifier.padding(horizontal = 14.dp),
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
            val maxW = constraints.maxWidth
            val maxH = constraints.maxHeight
            val availableWidth = (maxW - horizontalMarginPx * 2).coerceAtLeast(0)
            val availableHeight = (maxH - topSafePx - bottomSafePx).coerceAtLeast(0)

            val placeable = measurables.first().measure(
                Constraints(
                    minWidth = 0,
                    maxWidth = availableWidth,
                    minHeight = 0,
                    maxHeight = availableHeight,
                ),
            )

            val anchor = if (request.anchorRectInRoot != Rect.Zero) {
                request.anchorRectInRoot.translate(-hostOriginInRoot)
            } else {
                Rect(
                    left = (maxW - horizontalMarginPx - 56f).coerceAtLeast(0f),
                    top = topSafePx.toFloat(),
                    right = (maxW - horizontalMarginPx).toFloat(),
                    bottom = topSafePx + 56f,
                )
            }

            val prefersUpward = request.preferredAlignment == Alignment.BottomEnd ||
                request.preferredAlignment == Alignment.BottomStart ||
                request.preferredAlignment == Alignment.BottomCenter

            val idealX = when (request.preferredAlignment) {
                Alignment.TopStart, Alignment.BottomStart -> anchor.left.roundToInt()
                Alignment.TopCenter, Alignment.BottomCenter ->
                    (anchor.center.x - placeable.width / 2f).roundToInt()
                else -> (anchor.right - placeable.width).roundToInt()
            }
            val maxAllowedX = (maxW - horizontalMarginPx - placeable.width).coerceAtLeast(horizontalMarginPx)
            val placedX = idealX.coerceIn(horizontalMarginPx, maxAllowedX)

            val bottomLimit = maxH - bottomSafePx
            val spaceBelow = bottomLimit - (anchor.bottom + gapPx)
            val spaceAbove = (anchor.top - gapPx) - topSafePx
            val placeAbove = if (prefersUpward) {
                spaceAbove >= placeable.height || spaceAbove >= spaceBelow
            } else {
                spaceBelow < placeable.height && spaceAbove > spaceBelow
            }

            val idealY = if (placeAbove) {
                (anchor.top - gapPx - placeable.height).roundToInt()
            } else {
                (anchor.bottom + gapPx).roundToInt()
            }
            val maxAllowedY = (bottomLimit - placeable.height).coerceAtLeast(topSafePx)
            val placedY = idealY.coerceIn(topSafePx, maxAllowedY)

            val pivotX = if (placeable.width > 0) {
                ((anchor.center.x - placedX) / placeable.width.toFloat()).coerceIn(0.08f, 0.92f)
            } else {
                0.5f
            }
            val pivotY = if (placeAbove) 1f else 0f

            layout(maxW, maxH) {
                placeable.placeWithLayer(x = placedX, y = placedY) {
                    val p = controller.progress.value
                    transformOrigin = TransformOrigin(pivotX, pivotY)
                    scaleX = (0.76f + 0.24f * p).coerceAtLeast(0.01f)
                    scaleY = (0.64f + 0.36f * p).coerceAtLeast(0.01f)
                    val travel = travelMaxPx * (1f - p)
                    translationY = if (placeAbove) travel else -travel
                    alpha = (p * 1.45f).coerceIn(0f, 1f)
                }
            }
        }
    }
}

/**
 * Zero-recomposition floating frosted Liquid-Drop modal panel used across Add Task, Add Exam,
 * Edit Timetable Slot, Notification Prompt, and Plans — shares the exact same crisp iOS spring
 * physics and coordinated backdrop blur as StudiezLiquidDropOverlayHost.
 */
@Composable
fun StudiezLiquidDropPanel(
    onDismissRequest: () -> Unit,
    panelTestTag: String = "liquid_drop_panel",
    alignment: Alignment = Alignment.Center,
    maxWidth: Dp = 420.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extended = LocalStudiezColors.current
    val blurState = LocalLiquidBackdropBlur.current
    val dropletProgress = remember { Animatable(0f) }

    DisposableEffect(Unit) {
        blurState?.acquire()
        onDispose { blurState?.release() }
    }

    LaunchedEffect(Unit) {
        dropletProgress.snapTo(0f)
        dropletProgress.animateTo(
            targetValue = 1f,
            animationSpec = LiquidDropOpenSpring,
        )
    }

    val shape = remember { RoundedCornerShape(26.dp) }
    val rimBrush = remember(extended.isLight) {
        if (extended.isLight) {
            Brush.linearGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.20f),
                    Color.Black.copy(alpha = 0.09f),
                    Color.Black.copy(alpha = 0.18f),
                ),
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.13f),
                    Color.White.copy(alpha = 0.24f),
                ),
            )
        }
    }
    val glassFillBrush = remember(extended.isLight) {
        Brush.verticalGradient(
            colors = if (extended.isLight) {
                listOf(
                    Color.White.copy(alpha = 0.56f),
                    Color(0xFFECECF0).copy(alpha = 0.32f),
                )
            } else {
                listOf(
                    Color(0xFF1A1A1E).copy(alpha = 0.42f),
                    Color.Black.copy(alpha = 0.40f),
                )
            },
        )
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = alignment,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .heightIn(max = 620.dp)
                    .graphicsLayer {
                        val p = dropletProgress.value
                        transformOrigin = TransformOrigin(0.5f, 0.25f)
                        scaleX = (0.86f + 0.14f * p).coerceAtLeast(0.01f)
                        scaleY = (0.80f + 0.20f * p).coerceAtLeast(0.01f)
                        translationY = (-12.dp.toPx()) * (1f - p)
                        alpha = (p * 1.45f).coerceIn(0f, 1f)
                    }
                    .clip(shape)
                    .background(extended.surfaceCard.copy(alpha = if (extended.isLight) 0.96f else 0.94f))
                    .background(brush = glassFillBrush)
                    .border(width = 1.1.dp, brush = rimBrush, shape = shape)
                    .drawBehind {
                        val r = 26.dp.toPx()
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (extended.isLight) 0.85f else 0.28f),
                                    Color.Transparent,
                                ),
                            ),
                            start = Offset(r * 0.30f, 1.1.dp.toPx()),
                            end = Offset(size.width - r * 0.30f, 1.1.dp.toPx()),
                            strokeWidth = 1.2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .testTag(panelTestTag)
                    .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it }
                    .padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                content = content,
            )
        }
    }
}
