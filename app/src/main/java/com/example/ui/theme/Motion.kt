package com.example.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.StudiezTransitionStyle

/**
 * Centralized directional motion specs driven live by the user's selected Transition style in Settings.
 */
object StudiezMotion {

    private val routeIndices = mapOf(
        "home" to 0,
        "tasks" to 1,
        "timetable" to 2,
        "exams" to 3,
        "focus" to 4,
        "calendar" to 5,
        "notes" to 6,
    )

    /**
     * Returns +1 when moving forward (e.g. Home -> Tasks, or opening a secondary page)
     * and -1 when moving backward (e.g. Focus -> Home).
     */
    fun directionFor(fromRoute: String?, toRoute: String?): Int {
        val fromIdx = routeIndices[fromRoute] ?: 10
        val toIdx = routeIndices[toRoute] ?: 10
        return if (toIdx >= fromIdx) 1 else -1
    }

    fun enterTransition(
        style: StudiezTransitionStyle,
        direction: Int = 1,
    ): EnterTransition = when (style) {
        StudiezTransitionStyle.FLUID_SLIDE_FADE ->
            slideInHorizontally(
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                initialOffsetX = { width -> (width * 0.30f * direction).toInt() },
            ) + fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))

        StudiezTransitionStyle.SOFT_LIFT_FADE ->
            slideInVertically(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                initialOffsetY = { height -> (height * 0.07f).toInt() },
            ) + scaleIn(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                initialScale = 0.96f,
            ) + fadeIn(animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing))

        StudiezTransitionStyle.SNAPPY_SPRING ->
            slideInHorizontally(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                initialOffsetX = { width -> (width * 0.26f * direction).toInt() },
            ) + scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                initialScale = 0.92f,
            ) + fadeIn(animationSpec = tween(durationMillis = 180))
    }

    fun exitTransition(
        style: StudiezTransitionStyle,
        direction: Int = 1,
    ): ExitTransition = when (style) {
        StudiezTransitionStyle.FLUID_SLIDE_FADE ->
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                targetOffsetX = { width -> -(width * 0.16f * direction).toInt() },
            ) + fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))

        StudiezTransitionStyle.SOFT_LIFT_FADE ->
            scaleOut(
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                targetScale = 0.98f,
            ) + fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))

        StudiezTransitionStyle.SNAPPY_SPRING ->
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                targetOffsetX = { width -> -(width * 0.14f * direction).toInt() },
            ) + scaleOut(
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                targetScale = 0.95f,
            ) + fadeOut(animationSpec = tween(durationMillis = 180))
    }

    fun popEnterTransition(style: StudiezTransitionStyle): EnterTransition =
        enterTransition(style = style, direction = -1)

    fun popExitTransition(style: StudiezTransitionStyle): ExitTransition =
        exitTransition(style = style, direction = -1)

    fun contentSizeSpec(style: StudiezTransitionStyle): FiniteAnimationSpec<IntSize> = when (style) {
        StudiezTransitionStyle.FLUID_SLIDE_FADE -> tween(durationMillis = 280, easing = FastOutSlowInEasing)
        StudiezTransitionStyle.SOFT_LIFT_FADE -> tween(durationMillis = 320, easing = FastOutSlowInEasing)
        StudiezTransitionStyle.SNAPPY_SPRING -> spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        )
    }

    fun offsetSpec(style: StudiezTransitionStyle): FiniteAnimationSpec<IntOffset> = when (style) {
        StudiezTransitionStyle.FLUID_SLIDE_FADE -> tween(durationMillis = 280, easing = FastOutSlowInEasing)
        StudiezTransitionStyle.SOFT_LIFT_FADE -> tween(durationMillis = 300, easing = FastOutSlowInEasing)
        StudiezTransitionStyle.SNAPPY_SPRING -> spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        )
    }
}
