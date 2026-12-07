package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.StudiezDisplayPrefs
import com.example.data.StudiezThemePreset
import com.example.data.StudiezTransitionStyle

@Immutable
data class StudiezExtendedColors(
    val isLight: Boolean = false,
    val surfaceBlack: Color = StudiezSurfaceBlack,
    val surfaceCard: Color = StudiezSurfaceCard,
    val surfaceElevated: Color = StudiezSurfaceElevated,
    val onSurfaceMuted: Color = StudiezOnSurfaceMuted,
    val neutralAccent: Color = StudiezNeutralAccent,
    val onNeutralAccent: Color = StudiezOnNeutralAccent,
    val primarySoft: Color = StudiezPrimarySoft,
    val glassBorder: Color = StudiezGlassBorder,
    val glassHighlight: Color = StudiezGlassHighlight,
    val glassDivider: Color = StudiezGlassDivider,
)

val LocalStudiezColors = staticCompositionLocalOf { StudiezExtendedColors() }
val LocalGlassOpacity = staticCompositionLocalOf { 0.76f }
val LocalGlassLevel = staticCompositionLocalOf { 0.75f }
val LocalTransitionStyle = staticCompositionLocalOf { StudiezTransitionStyle.FLUID_SLIDE_FADE }
val LocalFontScale = staticCompositionLocalOf { StudiezDisplayPrefs.DEFAULT_FONT_SCALE }

val StudiezShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * Pure, clean canvas (pitch black in dark themes, pure white in light themes)
 * with zero orange haze, gray clouds, or muddy shadows behind frosted glass cards.
 */
fun Modifier.studiezAmbientBackdrop(
    surfaceColor: Color,
    primaryColor: Color,
    isLight: Boolean,
): Modifier = drawBehind {
    drawRect(color = surfaceColor)
}

@Composable
fun StudiezTheme(
    themeName: String = StudiezThemePreset.ORANGE_BLACK.label,
    glassOpacity: Float = 0.75f,
    transitionStyle: StudiezTransitionStyle = StudiezTransitionStyle.FLUID_SLIDE_FADE,
    fontScale: Float = StudiezDisplayPrefs.DEFAULT_FONT_SCALE,
    content: @Composable () -> Unit,
) {
    val preset = StudiezThemePreset.fromLabel(themeName)
    val isLightTheme = preset.isLight

    val (colorScheme, extendedColors) = when (preset) {
        StudiezThemePreset.ORANGE_BLACK -> darkColorScheme(
            primary = StudiezOrangeDarkPrimary,
            onPrimary = StudiezOrangeDarkOnPrimary,
            primaryContainer = StudiezOrangeDarkContainer,
            onPrimaryContainer = StudiezOrangeDarkOnContainer,
            secondary = StudiezNeutralAccent,
            onSecondary = StudiezOnNeutralAccent,
            background = StudiezSurface,
            onBackground = StudiezOnSurface,
            surface = StudiezSurface,
            onSurface = StudiezOnSurface,
            surfaceVariant = StudiezSurfaceCard,
            onSurfaceVariant = StudiezOnSurfaceMuted,
            outline = StudiezOutline,
            outlineVariant = StudiezOutlineSubtle,
            error = StudiezError,
            onError = StudiezOnError,
            errorContainer = StudiezErrorContainer,
            onErrorContainer = StudiezOnErrorContainer,
        ) to StudiezExtendedColors(
            isLight = false,
            primarySoft = StudiezOrangeDarkSoft,
        )

        StudiezThemePreset.ORANGE_WHITE -> lightColorScheme(
            primary = StudiezOrangeLightPrimary,
            onPrimary = StudiezOrangeLightOnPrimary,
            primaryContainer = StudiezOrangeLightContainer,
            onPrimaryContainer = StudiezOrangeLightOnContainer,
            secondary = OffWhiteNeutralAccent,
            onSecondary = OffWhiteOnNeutralAccent,
            background = OffWhiteSurface,
            onBackground = OffWhiteOnSurface,
            surface = OffWhiteSurface,
            onSurface = OffWhiteOnSurface,
            surfaceVariant = OffWhiteSurfaceCard,
            onSurfaceVariant = OffWhiteOnSurfaceMuted,
            outline = OffWhiteOutline,
            outlineVariant = OffWhiteOutlineSubtle,
            error = StudiezError,
            onError = Color.White,
            errorContainer = OffWhiteErrorContainer,
            onErrorContainer = OffWhiteOnErrorContainer,
        ) to StudiezExtendedColors(
            isLight = true,
            surfaceBlack = StudiezSurfaceBlack,
            surfaceCard = OffWhiteSurfaceCard,
            surfaceElevated = OffWhiteSurfaceElevated,
            onSurfaceMuted = OffWhiteOnSurfaceMuted,
            neutralAccent = OffWhiteNeutralAccent,
            onNeutralAccent = OffWhiteOnNeutralAccent,
            primarySoft = StudiezOrangeLightPrimary,
            glassBorder = OffWhiteGlassBorder,
            glassHighlight = OffWhiteGlassHighlight,
            glassDivider = OffWhiteGlassDivider,
        )

        StudiezThemePreset.OFF_WHITE -> lightColorScheme(
            primary = OffWhitePrimary,
            onPrimary = OffWhiteOnPrimary,
            primaryContainer = OffWhitePrimaryContainer,
            onPrimaryContainer = OffWhiteOnPrimaryContainer,
            secondary = OffWhiteNeutralAccent,
            onSecondary = OffWhiteOnNeutralAccent,
            background = OffWhiteSurface,
            onBackground = OffWhiteOnSurface,
            surface = OffWhiteSurface,
            onSurface = OffWhiteOnSurface,
            surfaceVariant = OffWhiteSurfaceCard,
            onSurfaceVariant = OffWhiteOnSurfaceMuted,
            outline = OffWhiteOutline,
            outlineVariant = OffWhiteOutlineSubtle,
            error = StudiezError,
            onError = Color.White,
            errorContainer = OffWhiteErrorContainer,
            onErrorContainer = OffWhiteOnErrorContainer,
        ) to StudiezExtendedColors(
            isLight = true,
            surfaceBlack = StudiezSurfaceBlack,
            surfaceCard = OffWhiteSurfaceCard,
            surfaceElevated = OffWhiteSurfaceElevated,
            onSurfaceMuted = OffWhiteOnSurfaceMuted,
            neutralAccent = OffWhiteNeutralAccent,
            onNeutralAccent = OffWhiteOnNeutralAccent,
            primarySoft = OffWhiteNeutralAccent,
            glassBorder = OffWhiteGlassBorder,
            glassHighlight = OffWhiteGlassHighlight,
            glassDivider = OffWhiteGlassDivider,
        )

        StudiezThemePreset.CHARCOAL -> darkColorScheme(
            primary = StudiezPrimary,
            onPrimary = StudiezOnPrimary,
            primaryContainer = StudiezPrimaryContainer,
            onPrimaryContainer = StudiezOnPrimaryContainer,
            secondary = StudiezNeutralAccent,
            onSecondary = StudiezOnNeutralAccent,
            background = StudiezSurface,
            onBackground = StudiezOnSurface,
            surface = StudiezSurface,
            onSurface = StudiezOnSurface,
            surfaceVariant = StudiezSurfaceCard,
            onSurfaceVariant = StudiezOnSurfaceMuted,
            outline = StudiezOutline,
            outlineVariant = StudiezOutlineSubtle,
            error = StudiezError,
            onError = StudiezOnError,
            errorContainer = StudiezErrorContainer,
            onErrorContainer = StudiezOnErrorContainer,
        ) to StudiezExtendedColors(isLight = false)
    }

    val clampedGlass = glassOpacity.coerceIn(0f, 1f)
    val resolvedCardAlpha = if (isLightTheme) {
        (0.28f + clampedGlass * 0.68f).coerceIn(0.28f, 0.96f)
    } else {
        (0.24f + clampedGlass * 0.70f).coerceIn(0.24f, 0.94f)
    }

    val clampedFontScale = fontScale.coerceIn(
        StudiezDisplayPrefs.MIN_FONT_SCALE,
        StudiezDisplayPrefs.MAX_FONT_SCALE,
    )
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * clampedFontScale,
    )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalStudiezColors provides extendedColors,
        LocalGlassOpacity provides resolvedCardAlpha,
        LocalGlassLevel provides clampedGlass,
        LocalTransitionStyle provides transitionStyle,
        LocalFontScale provides clampedFontScale,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudiezTypography,
            shapes = StudiezShapes,
            content = content,
        )
    }
}
