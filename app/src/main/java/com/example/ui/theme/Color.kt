package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Core Editorial & Futuristic Anime RPG Color Palette for Nexus Fitness AI.
 *
 * Signature Editorial Tokens:
 * - Cream:     #E7E2D8
 * - Ink:       #171717
 * - Hot Red:   #EF493C
 * - Deep Red:  #B92725
 * - Off-White: #FFFDF8
 * - Dark Loam: #241A12
 */
object NexusPalette {
    // Primary Editorial Brand Palette
    val Cream = Color(0xFFE7E2D8)
    val Ink = Color(0xFF171717)
    val HotRed = Color(0xFFEF493C)
    val DeepRed = Color(0xFFB92725)
    val OffWhite = Color(0xFFFFFDF8)
    val DarkLoam = Color(0xFF241A12)

    // Futuristic Dark Dashboard Surface Ramp
    val Obsidian = Color(0xFF111114)
    val Charcoal = Color(0xFF1B1B20)
    val Slate = Color(0xFF26262E)
    val Graphite = Color(0xFF32323D)
    val DeepNight = Color(0xFF0B0B0E)

    // Warm Editorial Light Surface Ramp
    val WarmSand = Color(0xFFD8D0C2)
    val Parchment = Color(0xFFF3EFE6)
    val SoftLinen = Color(0xFFEEE9DF)
    val MutedInk = Color(0xFF3A3530)
    val SubtleTextDark = Color(0xFFB8B2A8)
    val SubtleTextLight = Color(0xFF5A534A)
    val SoftDividerDark = Color(0xFF2F2B28)
    val SoftDividerLight = Color(0xFFCFC6B7)

    // Anime RPG & Wellness Semantic Accents
    val Gold = Color(0xFFE5A93C)
    val Sage = Color(0xFF4CA67A)
    val Sky = Color(0xFF4D9DE0)
    val Violet = Color(0xFF8E6CEF)
    val CrimsonGlow = Color(0xFFFF6B5E)
    val CrimsonContainerDark = Color(0xFF5C1513)
    val CrimsonContainerLight = Color(0xFFFFDAD6)
}

// Top-level aliases for concise, direct access across screens and Canvas drawings
val NexusCream = NexusPalette.Cream
val NexusInk = NexusPalette.Ink
val NexusHotRed = NexusPalette.HotRed
val NexusDeepRed = NexusPalette.DeepRed
val NexusOffWhite = NexusPalette.OffWhite
val NexusDarkLoam = NexusPalette.DarkLoam

val NexusObsidian = NexusPalette.Obsidian
val NexusCharcoal = NexusPalette.Charcoal
val NexusSlate = NexusPalette.Slate
val NexusGraphite = NexusPalette.Graphite
val NexusMutedInk = NexusPalette.MutedInk
val NexusWarmSand = NexusPalette.WarmSand
val NexusSubtleTextDark = NexusPalette.SubtleTextDark
val NexusSubtleTextLight = NexusPalette.SubtleTextLight
val NexusGold = NexusPalette.Gold
val NexusSage = NexusPalette.Sage
val NexusSky = NexusPalette.Sky
val NexusViolet = NexusPalette.Violet

/**
 * Extended theme-aware color tokens supplementing Material 3's [androidx.compose.material3.ColorScheme]
 * for editorial panels, anime HUD accents, RPG progression meters, and Canvas surfaces.
 */
@Immutable
data class NexusExtendedColors(
    val editorialCream: Color,
    val editorialInk: Color,
    val editorialHotRed: Color,
    val editorialDeepRed: Color,
    val editorialOffWhite: Color,
    val editorialDarkLoam: Color,
    val rpgGold: Color,
    val rpgSage: Color,
    val rpgSky: Color,
    val rpgViolet: Color,
    val hudGridLine: Color,
    val cardBorder: Color,
    val xpTrack: Color,
    val heroScrim: Color,
    val subtleLabel: Color
)

val DarkNexusExtendedColors = NexusExtendedColors(
    editorialCream = NexusPalette.Cream,
    editorialInk = NexusPalette.Ink,
    editorialHotRed = NexusPalette.HotRed,
    editorialDeepRed = NexusPalette.DeepRed,
    editorialOffWhite = NexusPalette.OffWhite,
    editorialDarkLoam = NexusPalette.DarkLoam,
    rpgGold = NexusPalette.Gold,
    rpgSage = NexusPalette.Sage,
    rpgSky = NexusPalette.Sky,
    rpgViolet = NexusPalette.Violet,
    hudGridLine = NexusPalette.HotRed.copy(alpha = 0.14f),
    cardBorder = NexusPalette.SoftDividerDark,
    xpTrack = NexusPalette.Slate,
    heroScrim = NexusPalette.DeepNight.copy(alpha = 0.72f),
    subtleLabel = NexusPalette.SubtleTextDark
)

val LightNexusExtendedColors = NexusExtendedColors(
    editorialCream = NexusPalette.Cream,
    editorialInk = NexusPalette.Ink,
    editorialHotRed = NexusPalette.HotRed,
    editorialDeepRed = NexusPalette.DeepRed,
    editorialOffWhite = NexusPalette.OffWhite,
    editorialDarkLoam = NexusPalette.DarkLoam,
    rpgGold = NexusPalette.Gold,
    rpgSage = NexusPalette.Sage,
    rpgSky = NexusPalette.Sky,
    rpgViolet = NexusPalette.Violet,
    hudGridLine = NexusPalette.DarkLoam.copy(alpha = 0.10f),
    cardBorder = NexusPalette.SoftDividerLight,
    xpTrack = NexusPalette.WarmSand,
    heroScrim = NexusPalette.Ink.copy(alpha = 0.56f),
    subtleLabel = NexusPalette.SubtleTextLight
)
