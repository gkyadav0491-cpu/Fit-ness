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
 * Optional Dark Mode Color Scheme for Fit Ness.
 */
fun buildFitNessDarkColorScheme(templateTheme: TemplateVisualTheme): ColorScheme = darkColorScheme(
    primary = templateTheme.accent,
    onPrimary = NexusPalette.LightSurface,
    primaryContainer = templateTheme.secondaryAccent,
    onPrimaryContainer = NexusPalette.LightSurface,
    secondary = NexusPalette.LightSurfaceTonal,
    onSecondary = NexusPalette.LightInk,
    secondaryContainer = NexusPalette.Charcoal,
    onSecondaryContainer = NexusPalette.LightSurfaceTonal,
    tertiary = NexusPalette.Gold,
    onTertiary = NexusPalette.LightInk,
    tertiaryContainer = NexusPalette.Charcoal,
    onTertiaryContainer = NexusPalette.Gold,
    background = NexusPalette.Obsidian,
    onBackground = NexusPalette.LightSurface,
    surface = NexusPalette.Charcoal,
    onSurface = NexusPalette.LightSurface,
    surfaceVariant = NexusPalette.Slate,
    onSurfaceVariant = NexusPalette.SubtleTextDark,
    surfaceDim = NexusPalette.DeepNight,
    surfaceBright = NexusPalette.Graphite,
    surfaceContainerLowest = NexusPalette.DeepNight,
    surfaceContainerLow = NexusPalette.Obsidian,
    surfaceContainer = NexusPalette.Charcoal,
    surfaceContainerHigh = NexusPalette.Slate,
    surfaceContainerHighest = NexusPalette.Graphite,
    inverseSurface = NexusPalette.LightBackground,
    inverseOnSurface = NexusPalette.LightInk,
    inversePrimary = templateTheme.secondaryAccent,
    outline = NexusPalette.MutedInk,
    outlineVariant = NexusPalette.SoftDividerDark,
    scrim = NexusPalette.DeepNight,
    error = NexusPalette.CrimsonGlow,
    onError = NexusPalette.LightInk,
    errorContainer = NexusPalette.CrimsonContainerDark,
    onErrorContainer = NexusPalette.LightSurface
)

/**
 * Strict Default Modern Light Color Scheme for Fit Ness.
 * Crisp #F8FAFC canvas, #FFFFFF pure white elevated cards, #0F172A dark slate typography,
 * soft #E2E8F0 hairline borders, and dynamic per-template accent customization.
 */
fun buildFitNessLightColorScheme(templateTheme: TemplateVisualTheme): ColorScheme = lightColorScheme(
    primary = templateTheme.accent,
    onPrimary = NexusPalette.LightSurface,
    primaryContainer = templateTheme.containerTint,
    onPrimaryContainer = NexusPalette.LightInk,
    secondary = templateTheme.secondaryAccent,
    onSecondary = NexusPalette.LightSurface,
    secondaryContainer = NexusPalette.LightSurfaceTonal,
    onSecondaryContainer = NexusPalette.LightInk,
    tertiary = NexusPalette.Sage,
    onTertiary = NexusPalette.LightSurface,
    tertiaryContainer = NexusPalette.LightSurfaceTonal,
    onTertiaryContainer = NexusPalette.LightInk,
    background = NexusPalette.LightBackground,
    onBackground = NexusPalette.LightInk,
    surface = NexusPalette.LightSurface,
    onSurface = NexusPalette.LightInk,
    surfaceVariant = NexusPalette.LightSurfaceTonal,
    onSurfaceVariant = NexusPalette.LightSubtleInk,
    surfaceDim = NexusPalette.LightSurfaceHigh,
    surfaceBright = NexusPalette.LightSurface,
    surfaceContainerLowest = NexusPalette.LightSurface,
    surfaceContainerLow = NexusPalette.LightBackground,
    surfaceContainer = NexusPalette.LightSurfaceTonal,
    surfaceContainerHigh = NexusPalette.LightSurfaceHigh,
    surfaceContainerHighest = NexusPalette.LightBorderStrong,
    inverseSurface = NexusPalette.LightInk,
    inverseOnSurface = NexusPalette.LightBackground,
    inversePrimary = templateTheme.accent,
    outline = NexusPalette.LightBorderStrong,
    outlineVariant = NexusPalette.LightBorder,
    scrim = NexusPalette.LightInk,
    error = NexusPalette.DeepRed,
    onError = NexusPalette.LightSurface,
    errorContainer = NexusPalette.CrimsonContainerLight,
    onErrorContainer = NexusPalette.DeepRed
)

val NexusDarkColorScheme: ColorScheme = buildFitNessDarkColorScheme(templateVisualThemeFor("jinwoo_protocol"))
val NexusLightColorScheme: ColorScheme = buildFitNessLightColorScheme(templateVisualThemeFor("default"))

/**
 * Crisp modern geometric shapes for Fit Ness Material 3 surfaces.
 */
val NexusShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

val LocalNexusColors = staticCompositionLocalOf { LightNexusExtendedColors }
val LocalNexusTypographyTokens = staticCompositionLocalOf { DefaultNexusTypographyTokens }
val LocalActiveTemplateTheme = staticCompositionLocalOf { templateVisualThemeFor("jinwoo_protocol") }

/**
 * Unified accessor for Fit Ness semantic design tokens alongside [MaterialTheme].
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

    val templateTheme: TemplateVisualTheme
        @Composable
        @ReadOnlyComposable
        get() = LocalActiveTemplateTheme.current

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes
}

/**
 * Root Material 3 theme for Fit Ness.
 *
 * Strictly defaults to the modern Light Theme (`darkTheme = false`) with crisp #F8FAFC / #FFFFFF
 * surfaces and dynamic accent adaptation driven by the user's active Anime Protocol template.
 */
@Composable
fun NexusFitnessTheme(
    darkTheme: Boolean = false,
    activeTemplateId: String = "jinwoo_protocol",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activeTemplateTheme = templateVisualThemeFor(activeTemplateId)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> buildFitNessDarkColorScheme(activeTemplateTheme)
        else -> buildFitNessLightColorScheme(activeTemplateTheme)
    }
    val baseExtended = if (darkTheme) DarkNexusExtendedColors else LightNexusExtendedColors
    val extendedColors = baseExtended.copy(
        editorialHotRed = activeTemplateTheme.accent,
        editorialDeepRed = activeTemplateTheme.secondaryAccent
    )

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
        LocalNexusTypographyTokens provides DefaultNexusTypographyTokens,
        LocalActiveTemplateTheme provides activeTemplateTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexusTypography,
            shapes = NexusShapes,
            content = content
        )
    }
}
