package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Core Palette for Fit Ness.
 *
 * Strict Light Theme Default Tokens:
 * - Canvas Background: #F8FAFC (Crisp Slate Ice)
 * - Elevated Card:     #FFFFFF (Pure White)
 * - Tonal Surface:     #F1F5F9 (Soft Slate Mist)
 * - Primary Ink:       #0F172A (Deep Slate)
 * - Secondary Ink:     #475569 (Muted Slate)
 * - Crisp Border:      #E2E8F0 (Hairline Slate)
 * - Brand Accent:      #EF493C (Vibrant Fit Red)
 */
object NexusPalette {
    // Crisp Light Theme Base Ramp
    val LightBackground = Color(0xFFF8FAFC)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceTonal = Color(0xFFF1F5F9)
    val LightSurfaceHigh = Color(0xFFE2E8F0)
    val LightInk = Color(0xFF0F172A)
    val LightSubtleInk = Color(0xFF475569)
    val LightBorder = Color(0xFFE2E8F0)
    val LightBorderStrong = Color(0xFFCBD5E1)

    // Primary Brand & Editorial Tokens (retained for backward compatibility across views)
    val Cream = Color(0xFFF8FAFC)
    val Ink = Color(0xFF0F172A)
    val HotRed = Color(0xFFEF493C)
    val DeepRed = Color(0xFFDC2626)
    val OffWhite = Color(0xFFFFFFFF)
    val DarkLoam = Color(0xFF1E293B)

    // Optional Dark Dashboard Surface Ramp
    val Obsidian = Color(0xFF0F172A)
    val Charcoal = Color(0xFF1E293B)
    val Slate = Color(0xFF334155)
    val Graphite = Color(0xFF475569)
    val DeepNight = Color(0xFF020617)

    // Warm Secondary Helpers
    val WarmSand = Color(0xFFE2E8F0)
    val Parchment = Color(0xFFF8FAFC)
    val SoftLinen = Color(0xFFF1F5F9)
    val MutedInk = Color(0xFF64748B)
    val SubtleTextDark = Color(0xFFCBD5E1)
    val SubtleTextLight = Color(0xFF475569)
    val SoftDividerDark = Color(0xFF334155)
    val SoftDividerLight = Color(0xFFE2E8F0)

    // Vibrant Semantic & Anime Protocol Accents
    val Gold = Color(0xFFF59E0B)
    val Sage = Color(0xFF10B981)
    val Sky = Color(0xFF0EA5E9)
    val Violet = Color(0xFF7C3AED)
    val Indigo = Color(0xFF4F46E5)
    val FlameOrange = Color(0xFFF97316)
    val Rose = Color(0xFFE11D48)
    val Teal = Color(0xFF0D9488)
    val CrimsonGlow = Color(0xFFFF6B5E)
    val CrimsonContainerDark = Color(0xFF7F1D1D)
    val CrimsonContainerLight = Color(0xFFFEE2E2)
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

// Crisp Light Theme aliases for Fit Ness surfaces & slate typography
val FitNessLightBg = NexusPalette.LightBackground
val FitNessLightCard = NexusPalette.LightSurface
val FitNessLightSurfaceAlt = NexusPalette.LightSurfaceTonal
val FitNessLightBorder = NexusPalette.LightBorder
val FitNessSlateInk = NexusPalette.LightInk
val FitNessSlateMuted = NexusPalette.LightSubtleInk

/**
 * Character-themed GPU-accelerated Level-Up animation styles triggered when leveling up
 * or activating an Anime Protocol template.
 */
enum class LevelUpAuraStyle {
    SHADOW_MONARCH_RISE,
    LIGHTNING_SURGE,
    FLAME_AURA_BURST,
    ENERGY_SHOCKWAVE
}

/**
 * Dynamic per-template theme overlay that customizes accent colors, XP progress bar gradients,
 * card borders/auras, rank titles, and level-up animations while preserving the crisp Light Theme.
 */
@Immutable
data class TemplateVisualTheme(
    val templateId: String,
    val accent: Color,
    val secondaryAccent: Color,
    val containerTint: Color,
    val rankTitlePrefix: String,
    val auraName: String,
    val auraStyle: LevelUpAuraStyle
)

fun templateVisualThemeFor(templateId: String): TemplateVisualTheme {
    val key = templateId.lowercase()
    return when {
        key.contains("jinwoo") || key.contains("shadow") || key.contains("sung") || key.contains("beru") || key.contains("igris") || key.contains("itachi") || key.contains("sasuke") || key.contains("levi") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = NexusPalette.Violet,
                secondaryAccent = NexusPalette.Indigo,
                containerTint = Color(0xFFEDE9FE),
                rankTitlePrefix = "Shadow Monarch",
                auraName = "Shadow Monarch Rise",
                auraStyle = LevelUpAuraStyle.SHADOW_MONARCH_RISE
            )
        key.contains("toji") || key.contains("baki") || key.contains("mikasa") || key.contains("maki") || key.contains("guts") || key.contains("yujiro") || key.contains("zoro") || key.contains("eren") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = NexusPalette.HotRed,
                secondaryAccent = NexusPalette.FlameOrange,
                containerTint = Color(0xFFFEE2E2),
                rankTitlePrefix = "Crimson Vanguard",
                auraName = "Flame Aura Burst",
                auraStyle = LevelUpAuraStyle.FLAME_AURA_BURST
            )
        key.contains("goku") || key.contains("vegeta") || key.contains("saitama") || key.contains("naruto") || key.contains("zenitsu") || key.contains("killua") || key.contains("deku") || key.contains("allmight") || key.contains("luffy") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = NexusPalette.FlameOrange,
                secondaryAccent = NexusPalette.Gold,
                containerTint = Color(0xFFFFEDD5),
                rankTitlePrefix = "Thunder Striker",
                auraName = "Lightning Surge",
                auraStyle = LevelUpAuraStyle.LIGHTNING_SURGE
            )
        key.contains("gojo") || key.contains("limitless") || key.contains("violet") || key.contains("breath") || key.contains("tanjiro") || key.contains("yoga") || key.contains("recovery") || key.contains("yor") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = NexusPalette.Sky,
                secondaryAccent = NexusPalette.Teal,
                containerTint = Color(0xFFE0F2FE),
                rankTitlePrefix = "Limitless Sage",
                auraName = "Energy Shockwave",
                auraStyle = LevelUpAuraStyle.ENERGY_SHOCKWAVE
            )
        else ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = NexusPalette.HotRed,
                secondaryAccent = NexusPalette.FlameOrange,
                containerTint = Color(0xFFFEE2E2),
                rankTitlePrefix = "Fit Ness Striker",
                auraName = "Flame Aura Burst",
                auraStyle = LevelUpAuraStyle.FLAME_AURA_BURST
            )
    }
}

/**
 * Extended theme-aware color tokens supplementing Material 3's [androidx.compose.material3.ColorScheme].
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
    editorialCream = NexusPalette.LightBackground,
    editorialInk = NexusPalette.LightInk,
    editorialHotRed = NexusPalette.HotRed,
    editorialDeepRed = NexusPalette.DeepRed,
    editorialOffWhite = NexusPalette.LightSurface,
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
    editorialCream = NexusPalette.LightBackground,
    editorialInk = NexusPalette.LightInk,
    editorialHotRed = NexusPalette.HotRed,
    editorialDeepRed = NexusPalette.DeepRed,
    editorialOffWhite = NexusPalette.LightSurface,
    editorialDarkLoam = NexusPalette.DarkLoam,
    rpgGold = NexusPalette.Gold,
    rpgSage = NexusPalette.Sage,
    rpgSky = NexusPalette.Sky,
    rpgViolet = NexusPalette.Violet,
    hudGridLine = NexusPalette.LightInk.copy(alpha = 0.06f),
    cardBorder = NexusPalette.LightBorder,
    xpTrack = NexusPalette.LightSurfaceHigh,
    heroScrim = NexusPalette.LightInk.copy(alpha = 0.45f),
    subtleLabel = NexusPalette.LightSubtleInk
)
