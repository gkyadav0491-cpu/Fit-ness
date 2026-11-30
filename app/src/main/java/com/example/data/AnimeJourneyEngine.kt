package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusViolet
import kotlin.math.max
import kotlin.math.min

data class AnimeEvolutionTier(
    val stage: Int,
    val romanNumeral: String,
    val name: String,
    val rankTitle: String,
    val requiredXp: Int,
    val requiredMinutes: Int,
    val visualChanges: String,
    val auraColor: Color
)

data class AnimeStatPillar(
    val code: String,
    val label: String,
    val minutes: Int,
    val sessions: Int,
    val level: Int,
    val progress: Float,
    val accentColor: Color
)

data class AnimeJourneySnapshot(
    val characterSpec: AnimeCharacterSpec,
    val currentStage: Int,
    val currentTier: AnimeEvolutionTier,
    val nextTier: AnimeEvolutionTier?,
    val rpgLevel: Int,
    val totalXp: Int,
    val xpInCurrentLevel: Int,
    val xpPerLevel: Int,
    val levelProgress: Float,
    val stageProgress: Float,
    val xpToNextStage: Int,
    val minutesToNextStage: Int,
    val totalSessions: Int,
    val totalWorkoutMinutes: Int,
    val currentStreakDays: Int,
    val dominantAuraName: String,
    val dominantAuraColor: Color,
    val statPillars: List<AnimeStatPillar>,
    val canManualEvolve: Boolean,
    val nextManualStage: Int?
)

/**
 * Pure domain progression engine translating cumulative workout activity
 * (XP, completed sessions, cumulative training minutes, category distribution, and streak)
 * into an anime-style RPG hero's evolving visual stage and attribute pillars.
 */
object AnimeJourneyEngine {

    const val XP_PER_LEVEL = 120

    val evolutionTiers: List<AnimeEvolutionTier> = listOf(
        AnimeEvolutionTier(
            stage = 1,
            romanNumeral = "I",
            name = "Awakening",
            rankTitle = "Dojo Initiate",
            requiredXp = 0,
            requiredMinutes = 0,
            visualChanges = "Base Dojo Tunic • Hand Wraps • Ember Ground Ring",
            auraColor = NexusHotRed
        ),
        AnimeEvolutionTier(
            stage = 2,
            romanNumeral = "II",
            name = "Training",
            rankTitle = "Spirit Disciple",
            requiredXp = 150,
            requiredMinutes = 30,
            visualChanges = "Wind-Swept Scarf • Glowing Bracers • Dual Orbit Sigils",
            auraColor = NexusSky
        ),
        AnimeEvolutionTier(
            stage = 3,
            romanNumeral = "III",
            name = "Advanced",
            rankTitle = "Vanguard Tactician",
            requiredXp = 420,
            requiredMinutes = 90,
            visualChanges = "Armored Pauldrons • Battle Cape • Luminous Rune Halo",
            auraColor = NexusSage
        ),
        AnimeEvolutionTier(
            stage = 4,
            romanNumeral = "IV",
            name = "Elite",
            rankTitle = "Aura Sovereign",
            requiredXp = 760,
            requiredMinutes = 180,
            visualChanges = "Sovereign Crown Crest • Twin Energy Wings • Rising Flames",
            auraColor = NexusViolet
        ),
        AnimeEvolutionTier(
            stage = 5,
            romanNumeral = "V",
            name = "Legendary",
            rankTitle = "Celestial Monarch",
            requiredXp = 1200,
            requiredMinutes = 320,
            visualChanges = "Nexus Eclipse Halo • Starlight Wings • Lightning Arcs & Orbs",
            auraColor = NexusGold
        )
    )

    fun tierForStage(stage: Int): AnimeEvolutionTier =
        evolutionTiers.firstOrNull { it.stage == stage.coerceIn(1, 5) } ?: evolutionTiers.first()

    fun evaluate(
        profile: UserProfile,
        sessions: List<CompletedSession>,
        characters: List<CharacterProgress> = emptyList(),
        nowMillis: Long = System.currentTimeMillis()
    ): AnimeJourneySnapshot {
        val spec = CharacterCatalog.byKey(profile.selectedCharacterId)
        val safeXp = profile.totalXp.coerceAtLeast(0)
        val totalSessions = max(sessions.size, profile.completedSessionsCount.coerceAtLeast(0))
        val totalMinutes = sessions.sumOf { it.durationMin.coerceAtLeast(0) }
        val streak = WorkoutAnalyticsEngine.computeDailyStreak(
            sessions = sessions,
            nowMillis = nowMillis,
            checkInDateKeys = profile.checkInDates,
            lastCheckInDateKey = profile.lastCheckInDateKey
        ).currentStreakDays

        // Determine unlocked stage from cumulative XP OR cumulative workout minutes OR saved character stage
        val activityStage = evolutionTiers.lastOrNull { tier ->
            safeXp >= tier.requiredXp || totalMinutes >= tier.requiredMinutes
        }?.stage ?: 1
        val savedStage = characters.firstOrNull { it.characterKey == spec.key }?.evolutionStage ?: 1
        val currentStage = max(activityStage, savedStage).coerceIn(1, 5)

        val currentTier = tierForStage(currentStage)
        val nextTier = evolutionTiers.firstOrNull { it.stage == currentStage + 1 }

        // Smooth RPG Level calculation
        val rpgLevel = (safeXp / XP_PER_LEVEL) + 1
        val xpInLevel = safeXp % XP_PER_LEVEL
        val levelProgress = (xpInLevel.toFloat() / XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)

        // Progress toward the next visual evolution stage (takes the closer of XP progress or cumulative minutes progress)
        val stageProgress = if (nextTier == null) {
            1f
        } else {
            val xpSpan = (nextTier.requiredXp - currentTier.requiredXp).coerceAtLeast(1)
            val xpRatio = ((safeXp - currentTier.requiredXp).toFloat() / xpSpan.toFloat()).coerceIn(0f, 1f)
            val minSpan = (nextTier.requiredMinutes - currentTier.requiredMinutes).coerceAtLeast(1)
            val minRatio = ((totalMinutes - currentTier.requiredMinutes).toFloat() / minSpan.toFloat()).coerceIn(0f, 1f)
            max(xpRatio, minRatio).coerceIn(0f, 1f)
        }

        val xpToNext = if (nextTier == null) 0 else (nextTier.requiredXp - safeXp).coerceAtLeast(0)
        val minToNext = if (nextTier == null) 0 else (nextTier.requiredMinutes - totalMinutes).coerceAtLeast(0)

        // Category-derived RPG stat pillars
        val strSessions = sessions.filter { it.category.equals("fitness", ignoreCase = true) }
        val agiSessions = sessions.filter { it.category.equals("yoga", ignoreCase = true) }
        val staSessions = sessions.filter { it.category.equals("endurance", ignoreCase = true) }
        val spiSessions = sessions.filter { it.category.equals("recovery", ignoreCase = true) }

        fun buildPillar(
            code: String,
            label: String,
            list: List<CompletedSession>,
            color: Color
        ): AnimeStatPillar {
            val mins = list.sumOf { it.durationMin.coerceAtLeast(0) }
            val count = list.size
            val lvl = 1 + (mins / 25) + (count / 2)
            // Soft cap progress bar around 150 cumulative minutes per pillar
            val prog = min(1f, (mins.toFloat() + count * 8f) / 160f).coerceIn(0f, 1f)
            return AnimeStatPillar(
                code = code,
                label = label,
                minutes = mins,
                sessions = count,
                level = lvl,
                progress = prog,
                accentColor = color
            )
        }

        val pillars = listOf(
            buildPillar("STR", "Strength", strSessions, NexusHotRed),
            buildPillar("AGI", "Mobility", agiSessions, NexusSage),
            buildPillar("STA", "Stamina", staSessions, NexusGold),
            buildPillar("SPI", "Spirit", spiSessions, NexusSky)
        )

        val topPillar = pillars.maxByOrNull { it.minutes * 2 + it.sessions * 10 }
        val (auraName, auraColor) = when {
            sessions.isEmpty() -> "Awakening Spark" to spec.accentColor
            topPillar == null || topPillar.minutes == 0 -> "Balanced Nexus" to spec.accentColor
            topPillar.code == "STR" -> "Crimson Vanguard Aura" to NexusHotRed
            topPillar.code == "AGI" -> "Emerald Wind Aura" to NexusSage
            topPillar.code == "STA" -> "Solar Kinetic Aura" to NexusGold
            else -> "Azure Serenity Aura" to NexusSky
        }

        // Check whether user can also trigger a companion evolution record sync
        val nextSpecStage = spec.evolutionStages.firstOrNull { it.stage == savedStage + 1 }
        val canManualEvolve = nextSpecStage != null && safeXp >= nextSpecStage.requiredXp

        return AnimeJourneySnapshot(
            characterSpec = spec,
            currentStage = currentStage,
            currentTier = currentTier,
            nextTier = nextTier,
            rpgLevel = rpgLevel,
            totalXp = safeXp,
            xpInCurrentLevel = xpInLevel,
            xpPerLevel = XP_PER_LEVEL,
            levelProgress = levelProgress,
            stageProgress = stageProgress,
            xpToNextStage = xpToNext,
            minutesToNextStage = minToNext,
            totalSessions = totalSessions,
            totalWorkoutMinutes = totalMinutes,
            currentStreakDays = streak,
            dominantAuraName = auraName,
            dominantAuraColor = auraColor,
            statPillars = pillars,
            canManualEvolve = canManualEvolve,
            nextManualStage = if (canManualEvolve) nextSpecStage?.stage else null
        )
    }
}
