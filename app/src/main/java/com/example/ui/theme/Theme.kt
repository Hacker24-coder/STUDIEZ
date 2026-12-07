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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
val LocalGlassOpacity = staticCompositionLocalOf { 0.75f }

val StudiezShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun StudiezTheme(
    themeName: String = "Charcoal",
    glassOpacity: Float = 0.75f,
    content: @Composable () -> Unit,
) {
    val isOffWhite = themeName.equals("Off-white", ignoreCase = true)

    val (colorScheme, extendedColors) = if (isOffWhite) {
        lightColorScheme(
            primary = StudiezPrimary,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFE4D3),
            onPrimaryContainer = Color(0xFF3A1600),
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
            primarySoft = StudiezPrimarySoft,
            glassBorder = OffWhiteGlassBorder,
            glassHighlight = OffWhiteGlassHighlight,
            glassDivider = OffWhiteGlassDivider,
        )
    } else {
        darkColorScheme(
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
        ) to StudiezExtendedColors()
    }

    val clampedGlass = glassOpacity.coerceIn(0f, 1f)
    // When user slides glass opacity to 0 ("Clear / off"), render solid flat cards (alpha = 1.0f);
    // otherwise interpolate glass card translucency between 0.45f and 0.96f.
    val resolvedCardAlpha = if (clampedGlass <= 0.01f) 1f else (0.45f + clampedGlass * 0.50f).coerceIn(0.45f, 0.96f)

    CompositionLocalProvider(
        LocalStudiezColors provides extendedColors,
        LocalGlassOpacity provides resolvedCardAlpha,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StudiezTypography,
            shapes = StudiezShapes,
            content = content,
        )
    }
}
