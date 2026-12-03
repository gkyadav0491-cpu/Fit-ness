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
    CURSED_DOMAIN_VORTEX,
    HERO_LIMIT_BREAK,
    KI_SUPER_FLARE,
    CHAKRA_SPIRAL_SURGE,
    BREATHING_SLASH_FLOW,
    SCOUT_BLADE_WIND,
    SOUL_REAPER_SLASH,
    OCEAN_ADVENTURE_WAVE,
    ANTI_MAGIC_VORTEX,
    FLAME_AURA_BURST,
    NEN_FOREST_PULSE,
    LIGHTNING_SURGE,
    TACTICIAN_SCALES,
    CRIMSON_GHOUL_MIST,
    CHAINSAW_SPARK_ROAR,
    KARMA_SEAL_SURGE,
    SCIENCE_MATRIX,
    DRAGON_SIN_FLARE,
    PSYCHIC_DISTORTION,
    ENERGY_SHOCKWAVE
}

/**
 * Anime-specific 3D stage environments rendered behind the 3D exercise/yoga/character models
 * so each of the 20 franchises lives in its own unmistakable world.
 */
enum class Environment3DStyle {
    SHADOW_DUNGEON,
    CURSED_DOMAIN,
    CITY_HERO_ARENA,
    HYPERBOLIC_KI_CHAMBER,
    HIDDEN_LEAF_DOJO,
    WISTERIA_MIST_PEAK,
    SCOUT_WALL_SKYLINE,
    SOUL_SOCIETY_SHRINE,
    GRAND_LINE_OCEAN_DECK,
    CLOVER_GRIMOIRE_TOWER,
    MAGNOLIA_FLAME_GUILD,
    WHALE_ISLAND_FOREST,
    UA_TRAINING_GROUND,
    MIDNIGHT_TACTICIAN_DESK,
    TOKYO_NEON_ALLEY,
    INDUSTRIAL_CHAINSAW_YARD,
    SHINOBI_TECH_ARENA,
    STONE_WORLD_LAB,
    BOAR_HAT_HIGHLANDS,
    PSYCHIC_DISTORTION_CITY
}

/**
 * Dynamic per-franchise world theme that customizes accent colors, XP progress gradients,
 * card borders/auras, 3D stage backdrops, mission framing, rank titles, and level-up effects
 * while keeping crisp Light Theme readability across the app.
 */
@Immutable
data class TemplateVisualTheme(
    val templateId: String,
    val accent: Color,
    val secondaryAccent: Color,
    val containerTint: Color,
    val rankTitlePrefix: String,
    val auraName: String,
    val auraStyle: LevelUpAuraStyle,
    val franchiseName: String = "Solo Leveling",
    val heroName: String = "Sung Jin-Woo",
    val worldTitle: String = "Shadow Monarch Dungeon",
    val missionLabel: String = "System Daily Quest",
    val stageDarkBg: Color = Color(0xFF090616),
    val stageMidBg: Color = Color(0xFF171036),
    val stageGridColor: Color = Color(0xFF8B5CF6),
    val tertiaryGlow: Color = Color(0xFF38BDF8),
    val environment3DStyle: Environment3DStyle = Environment3DStyle.SHADOW_DUNGEON
)

fun templateVisualThemeFor(templateId: String): TemplateVisualTheme {
    val key = templateId.lowercase()
    return when {
        // 1. Solo Leveling — Sung Jin-Woo (Shadow Monarch dark dungeon + glowing purple/cyan aura)
        key.contains("jinwoo") || key.contains("shadow") || key.contains("sung") || key.contains("ashborn") || key.contains("50day") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF7C3AED),
                secondaryAccent = Color(0xFF38BDF8),
                containerTint = Color(0xFFEDE9FE),
                rankTitlePrefix = "Shadow Monarch",
                auraName = "Shadow Monarch Rise",
                auraStyle = LevelUpAuraStyle.SHADOW_MONARCH_RISE,
                franchiseName = "Solo Leveling",
                heroName = "Sung Jin-Woo",
                worldTitle = "Shadow Monarch Dungeon",
                missionLabel = "System Daily Quest",
                stageDarkBg = Color(0xFF070414),
                stageMidBg = Color(0xFF1A103D),
                stageGridColor = Color(0xFF8B5CF6),
                tertiaryGlow = Color(0xFF38BDF8),
                environment3DStyle = Environment3DStyle.SHADOW_DUNGEON
            )

        // 2. Jujutsu Kaisen — Satoru Gojo (Limitless cyan/violet cursed domain)
        key.contains("limitless") || key.contains("gojo") || key.contains("toji") || key.contains("maki") || key.contains("jjk") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF0284C7),
                secondaryAccent = Color(0xFF9333EA),
                containerTint = Color(0xFFE0F2FE),
                rankTitlePrefix = "Special Grade",
                auraName = "Infinite Void Vortex",
                auraStyle = LevelUpAuraStyle.CURSED_DOMAIN_VORTEX,
                franchiseName = "Jujutsu Kaisen",
                heroName = "Satoru Gojo",
                worldTitle = "Infinite Void Domain",
                missionLabel = "Jujutsu Grade Trial",
                stageDarkBg = Color(0xFF050B1C),
                stageMidBg = Color(0xFF102048),
                stageGridColor = Color(0xFF38BDF8),
                tertiaryGlow = Color(0xFFC084FC),
                environment3DStyle = Environment3DStyle.CURSED_DOMAIN
            )

        // 3. One Punch Man — Saitama (Bold hero crimson/gold city arena)
        key.contains("hero_steady") || key.contains("saitama") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFDC2626),
                secondaryAccent = Color(0xFFEAB308),
                containerTint = Color(0xFFFEF3C7),
                rankTitlePrefix = "Class-S Hero",
                auraName = "Limiter Break Impact",
                auraStyle = LevelUpAuraStyle.HERO_LIMIT_BREAK,
                franchiseName = "One Punch Man",
                heroName = "Saitama",
                worldTitle = "City-Z Hero Arena",
                missionLabel = "Daily Limiter Challenge",
                stageDarkBg = Color(0xFF1B120C),
                stageMidBg = Color(0xFF3D1D14),
                stageGridColor = Color(0xFFFACC15),
                tertiaryGlow = Color(0xFFEF4444),
                environment3DStyle = Environment3DStyle.CITY_HERO_ARENA
            )

        // 4. Dragon Ball — Goku (Blazing orange/gold Super Ki chamber)
        key.contains("goku") || key.contains("gohan") || key.contains("vegeta") || key.contains("saiyan") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFEA580C),
                secondaryAccent = Color(0xFFFACC15),
                containerTint = Color(0xFFFFEDD5),
                rankTitlePrefix = "Super Warrior",
                auraName = "Super Ki Flare",
                auraStyle = LevelUpAuraStyle.KI_SUPER_FLARE,
                franchiseName = "Dragon Ball",
                heroName = "Goku",
                worldTitle = "Hyperbolic Ki Chamber",
                missionLabel = "Gravity Chamber Set",
                stageDarkBg = Color(0xFF1C1004),
                stageMidBg = Color(0xFF422006),
                stageGridColor = Color(0xFFF59E0B),
                tertiaryGlow = Color(0xFF38BDF8),
                environment3DStyle = Environment3DStyle.HYPERBOLIC_KI_CHAMBER
            )

        // 5. Naruto — Naruto Uzumaki (Vibrant orange/amber/blue shinobi chakra dojo)
        key.contains("naruto") || key.contains("rock_lee") || key.contains("chakra") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFF97316),
                secondaryAccent = Color(0xFF0EA5E9),
                containerTint = Color(0xFFFFF7ED),
                rankTitlePrefix = "Hidden Leaf Hokage",
                auraName = "Spiral Chakra Surge",
                auraStyle = LevelUpAuraStyle.CHAKRA_SPIRAL_SURGE,
                franchiseName = "Naruto",
                heroName = "Naruto Uzumaki",
                worldTitle = "Hidden Leaf Shinobi Dojo",
                missionLabel = "Shinobi Rank Mission",
                stageDarkBg = Color(0xFF1A1109),
                stageMidBg = Color(0xFF3B210B),
                stageGridColor = Color(0xFFFB923C),
                tertiaryGlow = Color(0xFF38BDF8),
                environment3DStyle = Environment3DStyle.HIDDEN_LEAF_DOJO
            )

        // 6. Demon Slayer — Tanjiro Kamado (Emerald & flowing water teal mountain mist)
        key.contains("breath") || key.contains("tanjiro") || key.contains("tanjirou") || key.contains("violet") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF0D9488),
                secondaryAccent = Color(0xFF2563EB),
                containerTint = Color(0xFFCCFBF1),
                rankTitlePrefix = "Hashira Breath",
                auraName = "Total Concentration Wave",
                auraStyle = LevelUpAuraStyle.BREATHING_SLASH_FLOW,
                franchiseName = "Demon Slayer",
                heroName = "Tanjiro Kamado",
                worldTitle = "Wisteria Mist Peak",
                missionLabel = "Breathing Form Practice",
                stageDarkBg = Color(0xFF071A1A),
                stageMidBg = Color(0xFF0F3538),
                stageGridColor = Color(0xFF2DD4BF),
                tertiaryGlow = Color(0xFF60A5FA),
                environment3DStyle = Environment3DStyle.WISTERIA_MIST_PEAK
            )

        // 7. Attack on Titan — Eren Yeager (Founding Titan crimson-steel & scout emerald)
        key.contains("levi") || key.contains("eren") || key.contains("mikasa") || key.contains("scout") || key.contains("yor") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFB91C1C),
                secondaryAccent = Color(0xFF15803D),
                containerTint = Color(0xFFFEE2E2),
                rankTitlePrefix = "Founding Scout",
                auraName = "Omni-Directional Gale",
                auraStyle = LevelUpAuraStyle.SCOUT_BLADE_WIND,
                franchiseName = "Attack on Titan",
                heroName = "Eren Yeager",
                worldTitle = "Survey Corps Wall Skyline",
                missionLabel = "Scout Regiment Drill",
                stageDarkBg = Color(0xFF14090A),
                stageMidBg = Color(0xFF2E1215),
                stageGridColor = Color(0xFFEF4444),
                tertiaryGlow = Color(0xFF4ADE80),
                environment3DStyle = Environment3DStyle.SCOUT_WALL_SKYLINE
            )

        // 8. Bleach — Ichigo Kurosaki (Soul obsidian & Getsuga crimson-orange slash)
        key.contains("ichigo") || key.contains("reaper") || key.contains("bleach") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFE11D48),
                secondaryAccent = Color(0xFF0F172A),
                containerTint = Color(0xFFFFE4E6),
                rankTitlePrefix = "Soul Captain",
                auraName = "Getsuga Spirit Slash",
                auraStyle = LevelUpAuraStyle.SOUL_REAPER_SLASH,
                franchiseName = "Bleach",
                heroName = "Ichigo Kurosaki",
                worldTitle = "Soul Society Shrine",
                missionLabel = "Bankai Spirit Trial",
                stageDarkBg = Color(0xFF13080D),
                stageMidBg = Color(0xFF2E0D19),
                stageGridColor = Color(0xFFFB7185),
                tertiaryGlow = Color(0xFFFB923C),
                environment3DStyle = Environment3DStyle.SOUL_SOCIETY_SHRINE
            )

        // 9. One Piece — Monkey D. Luffy (Sunlit ocean azure, straw-hat gold & red)
        key.contains("luffy") || key.contains("zoro") || key.contains("pirate") || key.contains("one_piece") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF0284C7),
                secondaryAccent = Color(0xFFF59E0B),
                containerTint = Color(0xFFE0F2FE),
                rankTitlePrefix = "Grand Line Captain",
                auraName = "Gear Liberation Wave",
                auraStyle = LevelUpAuraStyle.OCEAN_ADVENTURE_WAVE,
                franchiseName = "One Piece",
                heroName = "Monkey D. Luffy",
                worldTitle = "Grand Line Sun Deck",
                missionLabel = "Voyage Crew Training",
                stageDarkBg = Color(0xFF082038),
                stageMidBg = Color(0xFF0F3D63),
                stageGridColor = Color(0xFF38BDF8),
                tertiaryGlow = Color(0xFFFBBF24),
                environment3DStyle = Environment3DStyle.GRAND_LINE_OCEAN_DECK
            )

        // 10. Black Clover — Asta (Anti-magic obsidian slate & scarlet clover crest)
        key.contains("asta") || key.contains("clover") || key.contains("grappler") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF991B1B),
                secondaryAccent = Color(0xFF334155),
                containerTint = Color(0xFFFEE2E2),
                rankTitlePrefix = "Magic Knight",
                auraName = "Anti-Magic Vortex",
                auraStyle = LevelUpAuraStyle.ANTI_MAGIC_VORTEX,
                franchiseName = "Black Clover",
                heroName = "Asta",
                worldTitle = "Five-Leaf Grimoire Tower",
                missionLabel = "Black Bulls Squad Set",
                stageDarkBg = Color(0xFF110B0E),
                stageMidBg = Color(0xFF2B1218),
                stageGridColor = Color(0xFFEF4444),
                tertiaryGlow = Color(0xFF94A3B8),
                environment3DStyle = Environment3DStyle.CLOVER_GRIMOIRE_TOWER
            )

        // 11. Fairy Tail — Natsu Dragneel (Fiery guild rose-orange & golden dragon flame)
        key.contains("natsu") || key.contains("fairy") || key.contains("dragon") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFEA580C),
                secondaryAccent = Color(0xFFEC4899),
                containerTint = Color(0xFFFFEDD5),
                rankTitlePrefix = "Dragon Slayer",
                auraName = "Fire Dragon Roar",
                auraStyle = LevelUpAuraStyle.FLAME_AURA_BURST,
                franchiseName = "Fairy Tail",
                heroName = "Natsu Dragneel",
                worldTitle = "Magnolia Flame Guild",
                missionLabel = "Guild Quest Board",
                stageDarkBg = Color(0xFF1F0D09),
                stageMidBg = Color(0xFF471811),
                stageGridColor = Color(0xFFFB923C),
                tertiaryGlow = Color(0xFFF472B6),
                environment3DStyle = Environment3DStyle.MAGNOLIA_FLAME_GUILD
            )

        // 12. Hunter x Hunter — Gon Freecss (Wild emerald forest & golden Jajanken Nen)
        key.contains("gon") || key.contains("kurapika") || key.contains("nen") || key.contains("hunter") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF059669),
                secondaryAccent = Color(0xFFF59E0B),
                containerTint = Color(0xFFD1FAE5),
                rankTitlePrefix = "Star Hunter",
                auraName = "Jajanken Nen Pulse",
                auraStyle = LevelUpAuraStyle.NEN_FOREST_PULSE,
                franchiseName = "Hunter x Hunter",
                heroName = "Gon Freecss",
                worldTitle = "Whale Island Nen Forest",
                missionLabel = "Hunter Exam Conditioning",
                stageDarkBg = Color(0xFF061A12),
                stageMidBg = Color(0xFF0D3826),
                stageGridColor = Color(0xFF34D399),
                tertiaryGlow = Color(0xFFFBBF24),
                environment3DStyle = Environment3DStyle.WHALE_ISLAND_FOREST
            )

        // 13. My Hero Academia — Izuku Midoriya (One For All emerald lightning & teal)
        key.contains("deku") || key.contains("midoriya") || key.contains("ofa") || key.contains("hero_academia") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF10B981),
                secondaryAccent = Color(0xFF06B6D4),
                containerTint = Color(0xFFD1FAE5),
                rankTitlePrefix = "Plus Ultra Hero",
                auraName = "Full Cowling Surge",
                auraStyle = LevelUpAuraStyle.LIGHTNING_SURGE,
                franchiseName = "My Hero Academia",
                heroName = "Izuku Midoriya",
                worldTitle = "U.A. Hero Training Ground",
                missionLabel = "Plus Ultra Hero Drill",
                stageDarkBg = Color(0xFF061B17),
                stageMidBg = Color(0xFF0E3B33),
                stageGridColor = Color(0xFF34D399),
                tertiaryGlow = Color(0xFF22D3EE),
                environment3DStyle = Environment3DStyle.UA_TRAINING_GROUND
            )

        // 14. Death Note — Light Yagami (Midnight tactical charcoal, crimson seal & gold)
        key.contains("light") || key.contains("yagami") || key.contains("tactician") || key.contains("death_note") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF475569),
                secondaryAccent = Color(0xFFB91C1C),
                containerTint = Color(0xFFF1F5F9),
                rankTitlePrefix = "Master Tactician",
                auraName = "Precision Strategy Pulse",
                auraStyle = LevelUpAuraStyle.TACTICIAN_SCALES,
                franchiseName = "Death Note",
                heroName = "Light Yagami",
                worldTitle = "Midnight Tactician Study",
                missionLabel = "Precision Focus Protocol",
                stageDarkBg = Color(0xFF0B0E14),
                stageMidBg = Color(0xFF1E2430),
                stageGridColor = Color(0xFFCBD5E1),
                tertiaryGlow = Color(0xFFEF4444),
                environment3DStyle = Environment3DStyle.MIDNIGHT_TACTICIAN_DESK
            )

        // 15. Tokyo Ghoul — Ken Kaneki (Noir crimson & silver-white Tokyo neon)
        key.contains("kaneki") || key.contains("ghoul") || key.contains("tokyo") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFBE123C),
                secondaryAccent = Color(0xFF64748B),
                containerTint = Color(0xFFFFE4E6),
                rankTitlePrefix = "Awakened Striker",
                auraName = "Crimson Kagune Mist",
                auraStyle = LevelUpAuraStyle.CRIMSON_GHOUL_MIST,
                franchiseName = "Tokyo Ghoul",
                heroName = "Ken Kaneki",
                worldTitle = "20th Ward Neon Rain",
                missionLabel = "Endurance Resolve Session",
                stageDarkBg = Color(0xFF14070B),
                stageMidBg = Color(0xFF330C17),
                stageGridColor = Color(0xFFF43F5E),
                tertiaryGlow = Color(0xFFE2E8F0),
                environment3DStyle = Environment3DStyle.TOKYO_NEON_ALLEY
            )

        // 16. Chainsaw Man — Denji (Industrial hazard amber-orange & metallic crimson)
        key.contains("denji") || key.contains("chainsaw") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFD97706),
                secondaryAccent = Color(0xFFDC2626),
                containerTint = Color(0xFFFEF3C7),
                rankTitlePrefix = "Turbo Hunter",
                auraName = "Ripcord Spark Roar",
                auraStyle = LevelUpAuraStyle.CHAINSAW_SPARK_ROAR,
                franchiseName = "Chainsaw Man",
                heroName = "Denji",
                worldTitle = "Industrial Spark Yard",
                missionLabel = "High-Rev Power Circuit",
                stageDarkBg = Color(0xFF1A1107),
                stageMidBg = Color(0xFF3A200B),
                stageGridColor = Color(0xFFF59E0B),
                tertiaryGlow = Color(0xFFEF4444),
                environment3DStyle = Environment3DStyle.INDUSTRIAL_CHAINSAW_YARD
            )

        // 17. Boruto — Boruto Uzumaki (Electric cyan Karma seal & neon magenta)
        key.contains("boruto") || key.contains("karma") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF0EA5E9),
                secondaryAccent = Color(0xFFEC4899),
                containerTint = Color(0xFFE0F2FE),
                rankTitlePrefix = "Next-Gen Shinobi",
                auraName = "Karma Seal Resonance",
                auraStyle = LevelUpAuraStyle.KARMA_SEAL_SURGE,
                franchiseName = "Boruto",
                heroName = "Boruto Uzumaki",
                worldTitle = "Shinobi Tech Arena",
                missionLabel = "Next-Gen Agility Drill",
                stageDarkBg = Color(0xFF071324),
                stageMidBg = Color(0xFF0F2B4D),
                stageGridColor = Color(0xFF38BDF8),
                tertiaryGlow = Color(0xFFF472B6),
                environment3DStyle = Environment3DStyle.SHINOBI_TECH_ARENA
            )

        // 18. Dr. Stone — Senku Ishigami (Kingdom of Science emerald-lime & laboratory amber)
        key.contains("senku") || key.contains("stone") || key.contains("science") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFF16A34A),
                secondaryAccent = Color(0xFF0284C7),
                containerTint = Color(0xFFDCFCE7),
                rankTitlePrefix = "Chief Scientist",
                auraName = "Ten-Billion-Percent Spark",
                auraStyle = LevelUpAuraStyle.SCIENCE_MATRIX,
                franchiseName = "Dr. Stone",
                heroName = "Senku Ishigami",
                worldTitle = "Kingdom of Science Lab",
                missionLabel = "Calculated Formula Plan",
                stageDarkBg = Color(0xFF091A10),
                stageMidBg = Color(0xFF133622),
                stageGridColor = Color(0xFF4ADE80),
                tertiaryGlow = Color(0xFF38BDF8),
                environment3DStyle = Environment3DStyle.STONE_WORLD_LAB
            )

        // 19. The Seven Deadly Sins — Meliodas (Golden highland sun & royal violet crest)
        key.contains("meliodas") || key.contains("wrath") || key.contains("sins") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFCA8A04),
                secondaryAccent = Color(0xFF7E22CE),
                containerTint = Color(0xFFFEF9C3),
                rankTitlePrefix = "Dragon Captain",
                auraName = "Full Counter Flare",
                auraStyle = LevelUpAuraStyle.DRAGON_SIN_FLARE,
                franchiseName = "The Seven Deadly Sins",
                heroName = "Meliodas",
                worldTitle = "Britannia Highland Ridge",
                missionLabel = "Captain Power Trial",
                stageDarkBg = Color(0xFF19110A),
                stageMidBg = Color(0xFF362212),
                stageGridColor = Color(0xFFFACC15),
                tertiaryGlow = Color(0xFFA855F7),
                environment3DStyle = Environment3DStyle.BOAR_HAT_HIGHLANDS
            )

        // 16. Dandadan — Okarun (Turbo-Possessed crimson-magenta & psychic violet surge; keeps legacy Mob alias)
        key.contains("dandadan") || key.contains("okarun") || key.contains("turbo") || key.contains("mob") || key.contains("shigeo") || key.contains("psychic") ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = Color(0xFFD946EF),
                secondaryAccent = Color(0xFFEF4444),
                containerTint = Color(0xFFFAE8FF),
                rankTitlePrefix = "Turbo-Possessed",
                auraName = "Turbo Spirit Surge",
                auraStyle = LevelUpAuraStyle.PSYCHIC_DISTORTION,
                franchiseName = "Dandadan",
                heroName = "Okarun",
                worldTitle = "Turbo Spirit Torii Shrine",
                missionLabel = "All-Out Sprint Trial",
                stageDarkBg = Color(0xFF160821),
                stageMidBg = Color(0xFF34104A),
                stageGridColor = Color(0xFFE879F9),
                tertiaryGlow = Color(0xFFF43F5E),
                environment3DStyle = Environment3DStyle.PSYCHIC_DISTORTION_CITY
            )

        else ->
            TemplateVisualTheme(
                templateId = templateId,
                accent = NexusPalette.Violet,
                secondaryAccent = NexusPalette.Sky,
                containerTint = Color(0xFFEDE9FE),
                rankTitlePrefix = "Shadow Monarch",
                auraName = "Shadow Monarch Rise",
                auraStyle = LevelUpAuraStyle.SHADOW_MONARCH_RISE,
                franchiseName = "Solo Leveling",
                heroName = "Sung Jin-Woo",
                worldTitle = "Shadow Monarch Dungeon",
                missionLabel = "System Daily Quest",
                stageDarkBg = Color(0xFF070414),
                stageMidBg = Color(0xFF1A103D),
                stageGridColor = Color(0xFF8B5CF6),
                tertiaryGlow = Color(0xFF38BDF8),
                environment3DStyle = Environment3DStyle.SHADOW_DUNGEON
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
