package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Futuristic Dark Anime RPG Color Scheme (default dashboard appearance).
 * Pairs obsidian/charcoal surfaces with Hot Red (#EF493C), Deep Red (#B92725),
 * warm Cream (#E7E2D8), Dark Loam (#241A12), and crisp Off-White (#FFFDF8) ink.
 */
val NexusDarkColorScheme: ColorScheme = darkColorScheme(
    primary = NexusPalette.HotRed,
    onPrimary = NexusPalette.OffWhite,
    primaryContainer = NexusPalette.DeepRed,
    onPrimaryContainer = NexusPalette.OffWhite,
    secondary = NexusPalette.Cream,
    onSecondary = NexusPalette.Ink,
    secondaryContainer = NexusPalette.DarkLoam,
    onSecondaryContainer = NexusPalette.Cream,
    tertiary = NexusPalette.Gold,
    onTertiary = NexusPalette.Ink,
    tertiaryContainer = NexusPalette.DarkLoam,
    onTertiaryContainer = NexusPalette.Gold,
    background = NexusPalette.Obsidian,
    onBackground = NexusPalette.OffWhite,
    surface = NexusPalette.Charcoal,
    onSurface = NexusPalette.OffWhite,
    surfaceVariant = NexusPalette.Slate,
    onSurfaceVariant = NexusPalette.SubtleTextDark,
    surfaceDim = NexusPalette.DeepNight,
    surfaceBright = NexusPalette.Graphite,
    surfaceContainerLowest = NexusPalette.DeepNight,
    surfaceContainerLow = NexusPalette.Obsidian,
    surfaceContainer = NexusPalette.Charcoal,
    surfaceContainerHigh = NexusPalette.Slate,
    surfaceContainerHighest = NexusPalette.Graphite,
    inverseSurface = NexusPalette.Cream,
    inverseOnSurface = NexusPalette.Ink,
    inversePrimary = NexusPalette.DeepRed,
    outline = NexusPalette.MutedInk,
    outlineVariant = NexusPalette.DarkLoam,
    scrim = NexusPalette.DeepNight,
    error = NexusPalette.CrimsonGlow,
    onError = NexusPalette.Ink,
    errorContainer = NexusPalette.CrimsonContainerDark,
    onErrorContainer = NexusPalette.OffWhite
)

/**
 * Warm Editorial Light Color Scheme inspired by the Fallow Row editorial system.
 * Uses Cream (#E7E2D8) canvas, Off-White (#FFFDF8) elevated sheets, Ink (#171717) copy,
 * Dark Loam (#241A12) structural accents, and Hot Red / Deep Red kinetic callouts.
 */
val NexusLightColorScheme: ColorScheme = lightColorScheme(
    primary = NexusPalette.HotRed,
    onPrimary = NexusPalette.OffWhite,
    primaryContainer = NexusPalette.DeepRed,
    onPrimaryContainer = NexusPalette.OffWhite,
    secondary = NexusPalette.DarkLoam,
    onSecondary = NexusPalette.Cream,
    secondaryContainer = NexusPalette.WarmSand,
    onSecondaryContainer = NexusPalette.Ink,
    tertiary = NexusPalette.Sage,
    onTertiary = NexusPalette.OffWhite,
    tertiaryContainer = NexusPalette.SoftLinen,
    onTertiaryContainer = NexusPalette.DarkLoam,
    background = NexusPalette.Cream,
    onBackground = NexusPalette.Ink,
    surface = NexusPalette.OffWhite,
    onSurface = NexusPalette.Ink,
    surfaceVariant = NexusPalette.WarmSand,
    onSurfaceVariant = NexusPalette.SubtleTextLight,
    surfaceDim = NexusPalette.WarmSand,
    surfaceBright = NexusPalette.OffWhite,
    surfaceContainerLowest = NexusPalette.OffWhite,
    surfaceContainerLow = NexusPalette.Parchment,
    surfaceContainer = NexusPalette.SoftLinen,
    surfaceContainerHigh = NexusPalette.Cream,
    surfaceContainerHighest = NexusPalette.WarmSand,
    inverseSurface = NexusPalette.Ink,
    inverseOnSurface = NexusPalette.Cream,
    inversePrimary = NexusPalette.HotRed,
    outline = NexusPalette.MutedInk,
    outlineVariant = NexusPalette.SoftDividerLight,
    scrim = NexusPalette.Ink,
    error = NexusPalette.DeepRed,
    onError = NexusPalette.OffWhite,
    errorContainer = NexusPalette.CrimsonContainerLight,
    onErrorContainer = NexusPalette.DeepRed
)

/**
 * Zero-radius editorial print shapes applied consistently across Material 3 surfaces.
 */
val NexusShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

val LocalNexusColors = staticCompositionLocalOf { DarkNexusExtendedColors }
val LocalNexusTypographyTokens = staticCompositionLocalOf { DefaultNexusTypographyTokens }

/**
 * Unified accessor for Nexus Fitness AI semantic design tokens alongside [MaterialTheme].
 */
object NexusTheme {
    val colors: NexusExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNexusColors.current

    val typographyTokens: NexusTypographyTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalNexusTypographyTokens.current

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes
}

/**
 * Root Material 3 theme for Nexus Fitness AI.
 *
 * Defaults to the signature brand palette (Cream, Ink, Hot Red, Deep Red, Off-White, Dark Loam)
 * and Anton / Inter / Martian Mono typography tokens, with optional Android 12+ dynamic color.
 */
@Composable
fun NexusFitnessTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NexusDarkColorScheme
        else -> NexusLightColorScheme
    }
    val extendedColors = if (darkTheme) DarkNexusExtendedColors else LightNexusExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            runCatching {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !darkTheme
                    controller.isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalNexusColors provides extendedColors,
        LocalNexusTypographyTokens provides DefaultNexusTypographyTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexusTypography,
            shapes = NexusShapes,
            content = content
        )
    }
}
