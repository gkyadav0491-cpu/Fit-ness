package com.example.data

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Effort tier of a completed workout used to scale XP and RPG attribute growth.
 */
enum class WorkoutIntensity(
    val key: String,
    val label: String,
    val xpMultiplier: Double,
    val attributeMultiplier: Double
) {
    LIGHT(
        key = "light",
        label = "Light",
        xpMultiplier = 0.85,
        attributeMultiplier = 0.80
    ),
    MODERATE(
        key = "moderate",
        label = "Moderate",
        xpMultiplier = 1.0,
        attributeMultiplier = 1.0
    ),
    INTENSE(
        key = "intense",
        label = "Intense",
        xpMultiplier = 1.35,
        attributeMultiplier = 1.40
    ),
    EXTREME(
        key = "extreme",
        label = "Extreme",
        xpMultiplier = 1.75,
        attributeMultiplier = 1.85
    );

    companion object {
        fun fromKey(key: String?): WorkoutIntensity {
            if (key.isNullOrBlank()) return MODERATE
            return entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: MODERATE
        }

        /**
         * Infers workout intensity from a persisted [CompletedSession] using explicit intensity
         * tags in notes when available, otherwise deriving from duration and XP density.
         */
        fun fromSession(session: CompletedSession): WorkoutIntensity {
            val notes = session.notes.lowercase()
            when {
                notes.contains("[intensity:extreme]") || notes.contains("extreme intensity") -> return EXTREME
                notes.contains("[intensity:intense]") || notes.contains("intense intensity") -> return INTENSE
                notes.contains("[intensity:light]") || notes.contains("light intensity") -> return LIGHT
                notes.contains("[intensity:moderate]") || notes.contains("moderate intensity") -> return MODERATE
            }

            if (session.category.equals("recovery", ignoreCase = true)) {
                return if (session.durationMin >= 25) MODERATE else LIGHT
            }

            val xpPerMin = if (session.durationMin > 0) {
                session.xpAwarded.toDouble() / session.durationMin.toDouble()
            } else {
                0.0
            }

            return when {
                session.durationMin >= 45 || session.xpAwarded >= 90 || xpPerMin >= 4.5 -> EXTREME
                session.durationMin >= 28 || session.xpAwarded >= 65 || xpPerMin >= 3.2 -> INTENSE
                session.durationMin <= 10 && session.xpAwarded < 35 -> LIGHT
                else -> MODERATE
            }
        }
    }
}

/**
 * Snapshot of XP and attribute gains awarded for a single completed workout.
 */
data class CompletedWorkoutRecord(
    val id: String = "",
    val title: String,
    val category: String,
    val durationMin: Int,
    val intensity: WorkoutIntensity,
    val xpAwarded: Int,
    val strengthGain: Int,
    val staminaGain: Int,
    val agilityGain: Int
)

/**
 * Core RPG player statistics tracked from completed workouts and profile XP.
 */
data class UserStats(
    val totalXp: Int = 0,
    val level: Int = 1,
    val xpIntoCurrentLevel: Int = 0,
    val xpForNextLevel: Int = UserStatsEngine.xpRequiredForLevel(1),
    val levelProgress: Float = 0f,
    val strength: Int = BASE_ATTRIBUTE,
    val stamina: Int = BASE_ATTRIBUTE,
    val agility: Int = BASE_ATTRIBUTE,
    val totalWorkouts: Int = 0,
    val totalMinutes: Int = 0,
    val lastWorkoutGain: CompletedWorkoutRecord? = null
) {
    val powerRating: Int
        get() = (strength + stamina + agility) * 10 + level * 25

    val dominantAttribute: String
        get() = when {
            strength == stamina && stamina == agility -> "Balanced"
            strength >= stamina && strength >= agility -> "Strength"
            stamina >= strength && stamina >= agility -> "Stamina"
            else -> "Agility"
        }

    companion object {
        const val BASE_ATTRIBUTE: Int = 10
    }
}

/**
 * Breakdown of level and progress within the current level.
 */
data class LevelProgressInfo(
    val level: Int,
    val xpIntoCurrentLevel: Int,
    val xpForNextLevel: Int,
    val progress: Float
)

/**
 * Pure, deterministic progression engine computing XP, RPG levels, and Strength / Stamina / Agility
 * attributes from completed workout intensity and training category.
 */
object UserStatsEngine {

    private const val BASE_LEVEL_XP = 150
    private const val LEVEL_XP_STEP = 75

    /**
     * Progressive XP threshold to advance from [level] to [level] + 1.
     */
    fun xpRequiredForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return BASE_LEVEL_XP + (safeLevel - 1) * LEVEL_XP_STEP
    }

    /**
     * Resolves current level and within-level XP progress from cumulative [totalXp].
     */
    fun calculateLevelInfo(totalXp: Int): LevelProgressInfo {
        var remaining = totalXp.coerceAtLeast(0)
        var currentLevel = 1
        while (true) {
            val needed = xpRequiredForLevel(currentLevel)
            if (remaining < needed) {
                val progress = (remaining.toFloat() / needed.toFloat()).coerceIn(0f, 1f)
                return LevelProgressInfo(
                    level = currentLevel,
                    xpIntoCurrentLevel = remaining,
                    xpForNextLevel = needed,
                    progress = progress
                )
            }
            remaining -= needed
            currentLevel++
        }
    }

    /**
     * Calculates XP and Strength / Stamina / Agility attribute points earned for a workout
     * based on its training category, duration, and intensity.
     */
    fun evaluateWorkout(
        title: String,
        category: String,
        durationMin: Int,
        intensity: WorkoutIntensity,
        baseXpOverride: Int? = null,
        recordId: String = ""
    ): CompletedWorkoutRecord {
        val safeDuration = durationMin.coerceIn(1, 240)
        val rawBaseXp = baseXpOverride?.coerceAtLeast(5)
            ?: (20 + safeDuration * 2)
        val xpAwarded = max(10, (rawBaseXp * intensity.xpMultiplier).roundToInt())

        // Attribute budget scales smoothly with duration and workout intensity
        val durationFactor = 0.65 + (safeDuration.coerceAtMost(90) / 30.0)
        val totalAttrPoints = max(3.0, 5.0 * durationFactor * intensity.attributeMultiplier)

        val (strWeight, staWeight, agiWeight) = attributeWeightsForCategory(category, title)
        val strengthGain = max(1, (totalAttrPoints * strWeight).roundToInt())
        val staminaGain = max(1, (totalAttrPoints * staWeight).roundToInt())
        val agilityGain = max(1, (totalAttrPoints * agiWeight).roundToInt())

        return CompletedWorkoutRecord(
            id = recordId,
            title = title.ifBlank { "Training Session" },
            category = category.ifBlank { "fitness" }.lowercase(),
            durationMin = safeDuration,
            intensity = intensity,
            xpAwarded = xpAwarded,
            strengthGain = strengthGain,
            staminaGain = staminaGain,
            agilityGain = agilityGain
        )
    }

    /**
     * Applies a single [CompletedWorkoutRecord] to [current] stats and returns the updated [UserStats].
     */
    fun applyWorkout(
        current: UserStats,
        workout: CompletedWorkoutRecord
    ): UserStats {
        val nextXp = current.totalXp + workout.xpAwarded
        val levelInfo = calculateLevelInfo(nextXp)
        return current.copy(
            totalXp = nextXp,
            level = levelInfo.level,
            xpIntoCurrentLevel = levelInfo.xpIntoCurrentLevel,
            xpForNextLevel = levelInfo.xpForNextLevel,
            levelProgress = levelInfo.progress,
            strength = current.strength + workout.strengthGain,
            stamina = current.stamina + workout.staminaGain,
            agility = current.agility + workout.agilityGain,
            totalWorkouts = current.totalWorkouts + 1,
            totalMinutes = current.totalMinutes + workout.durationMin,
            lastWorkoutGain = workout
        )
    }

    /**
     * Reconstructs [UserStats] deterministically from persisted [UserProfile] and [CompletedSession]
     * records so cloud-synced and offline sessions stay perfectly aligned.
     */
    fun fromProfileAndSessions(
        profile: UserProfile,
        sessions: List<CompletedSession>
    ): UserStats {
        var strength = UserStats.BASE_ATTRIBUTE
        var stamina = UserStats.BASE_ATTRIBUTE
        var agility = UserStats.BASE_ATTRIBUTE
        var sessionXpSum = 0
        var totalMinutes = 0
        var latestGain: CompletedWorkoutRecord? = null

        sessions.forEachIndexed { idx, session ->
            val intensity = WorkoutIntensity.fromSession(session)
            val record = evaluateWorkout(
                title = session.title,
                category = session.category,
                durationMin = session.durationMin.coerceAtLeast(1),
                intensity = intensity,
                baseXpOverride = session.xpAwarded.takeIf { it > 0 },
                recordId = session.id
            )
            strength += record.strengthGain
            stamina += record.staminaGain
            agility += record.agilityGain
            sessionXpSum += session.xpAwarded.coerceAtLeast(0)
            totalMinutes += session.durationMin.coerceAtLeast(0)
            if (idx == 0) {
                latestGain = record
            }
        }

        // Honor profile.totalXp (which also includes daily tasks / check-ins) when higher
        val effectiveXp = max(profile.totalXp.coerceAtLeast(0), sessionXpSum)
        val levelInfo = calculateLevelInfo(effectiveXp)

        return UserStats(
            totalXp = effectiveXp,
            level = levelInfo.level,
            xpIntoCurrentLevel = levelInfo.xpIntoCurrentLevel,
            xpForNextLevel = levelInfo.xpForNextLevel,
            levelProgress = levelInfo.progress,
            strength = strength,
            stamina = stamina,
            agility = agility,
            totalWorkouts = sessions.size,
            totalMinutes = totalMinutes,
            lastWorkoutGain = latestGain
        )
    }

    /**
     * Formats an intensity tag stored safely inside [CompletedSession.notes] without altering
     * Firestore schema constraints.
     */
    fun formatIntensityNote(intensity: WorkoutIntensity, baseNote: String = ""): String {
        val tag = "[intensity:${intensity.key}]"
        val clean = baseNote.trim()
        return if (clean.isBlank()) {
            "$tag ${intensity.label} intensity workout"
        } else {
            "$tag $clean".take(250)
        }
    }

    private fun attributeWeightsForCategory(
        category: String,
        title: String
    ): Triple<Double, Double, Double> {
        val key = category.trim().lowercase()
        val combined = "$key ${title.lowercase()}"
        return when {
            key == "strength" ||
                key == "fitness" ||
                combined.contains("push") ||
                combined.contains("pull") ||
                combined.contains("squat") ||
                combined.contains("dip") ||
                combined.contains("calisthenics") ||
                combined.contains("power") -> Triple(0.56, 0.26, 0.18)

            key == "endurance" ||
                key == "cardio" ||
                combined.contains("run") ||
                combined.contains("sprint") ||
                combined.contains("burpee") ||
                combined.contains("hiit") ||
                combined.contains("stamina") -> Triple(0.18, 0.56, 0.26)

            key == "yoga" ||
                key == "agility" ||
                key == "recovery" ||
                combined.contains("mobility") ||
                combined.contains("balance") ||
                combined.contains("martial") ||
                combined.contains("flex") ||
                combined.contains("flow") -> Triple(0.16, 0.28, 0.56)

            else -> Triple(0.34, 0.33, 0.33)
        }
    }
}
