package com.example.data

import java.util.Calendar
import java.util.Locale

data class ActivityLoadSnapshot(
    val last7DaysSessions: Int,
    val last7DaysMinutes: Int,
    val currentStreakDays: Int,
    val recentCategories: List<String>,
    val dominantRecentCategory: String,
    val undertrainedCategory: String,
    val recommendedIntensity: String, // "RESTORATIVE", "LIGHT", "MODERATE", "PROGRESSIVE"
    val readinessLabel: String,
    val weeklySessionsGoal: Int,
    val sessionsRemainingForGoal: Int,
    val recentSessionTitles: List<String>,
    val promptContextBlock: String
)

/**
 * Pure domain analyzer that summarizes the user's recent 7-day activity load,
 * streak, fitness goals, and check-in energy so Gemini generates genuinely
 * adaptive daily workout routines.
 */
object DailyWorkoutPlannerEngine {

    private val CORE_CATEGORIES = listOf("fitness", "yoga", "endurance", "recovery")

    fun todayDayOfWeek(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "MON"
            Calendar.TUESDAY -> "TUE"
            Calendar.WEDNESDAY -> "WED"
            Calendar.THURSDAY -> "THU"
            Calendar.FRIDAY -> "FRI"
            Calendar.SATURDAY -> "SAT"
            else -> "SUN"
        }
    }

    fun analyzeActivity(
        profile: UserProfile,
        sessions: List<CompletedSession>,
        latestBmi: Double? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): ActivityLoadSnapshot {
        val sevenDaysAgo = nowMillis - 7L * 86_400_000L
        val recent7 = sessions.filter { s ->
            val ts = s.completedAt?.toDate()?.time ?: nowMillis
            ts in sevenDaysAgo..(nowMillis + 60_000L)
        }
        val last7Count = recent7.size
        val last7Min = recent7.sumOf { it.durationMin.coerceAtLeast(0) }
        val streak = WorkoutAnalyticsEngine.computeDailyStreak(sessions, nowMillis).currentStreakDays

        val catCounts = CORE_CATEGORIES.associateWith { cat -> recent7.count { it.category == cat } }
        val dominant = catCounts.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key ?: "none"
        val undertrained = catCounts.minByOrNull { it.value }?.key ?: "yoga"

        val recentCats = recent7.map { it.category }.distinct()
        val recentTitles = sessions.take(5).map { it.title }.filter { it.isNotBlank() }

        val checkIn = profile.dailyCheckIn.lowercase(Locale.US)
        val (intensity, readiness) = when {
            checkIn == "rest" || last7Count >= 6 ->
                "RESTORATIVE" to "Active Recovery Recommended"
            checkIn == "low_energy" || checkIn == "gentle" || last7Min >= 180 ->
                "LIGHT" to "Gentle Recharge & Mobility"
            last7Count == 0 ->
                "MODERATE" to "Fresh Start • Steady Pace"
            last7Count in 1..2 ->
                "MODERATE" to "Building Momentum"
            else ->
                "PROGRESSIVE" to "Strong Rhythm • Progressive Focus"
        }

        val weeklyGoal = profile.weeklySessionsGoal.coerceIn(1, 14)
        val remaining = (weeklyGoal - last7Count).coerceAtLeast(0)
        val goalLabel = BodyMetricsEngine.goalLabelFor(profile.fitnessGoal)

        val contextBlock = buildString {
            appendLine("- User Alias: ${profile.displayName} (Experience: ${profile.experienceLevel})")
            appendLine("- Primary Fitness Goal: $goalLabel${if (profile.goalSummary.isNotBlank()) " — Personal target: \"${profile.goalSummary}\"" else ""}")
            appendLine("- Weekly Workout Goal: $last7Count / $weeklyGoal sessions completed in the last 7 days ($remaining remaining)")
            appendLine("- 7-Day Activity Volume: $last7Min total minutes across $last7Count sessions (Current streak: $streak days)")
            appendLine("- Recent Categories: ${recentCats.joinToString().ifBlank { "none logged yet" }} | Most trained: $dominant | Undertrained area to balance: $undertrained")
            appendLine("- Recent Completed Sessions: ${recentTitles.joinToString("; ").ifBlank { "none yet" }}")
            appendLine("- Today's Energy Check-In: ${profile.dailyCheckIn.ifBlank { "steady" }} -> Recommended Intensity: $intensity ($readiness)")
            appendLine("- Preferred Training Modes: ${profile.preferredModes.joinToString().ifBlank { "yoga, fitness" }}")
            if (profile.avoidMovements.isNotBlank()) {
                appendLine("- Movements/Limitations to Strictly Avoid: ${profile.avoidMovements}")
            }
            if (latestBmi != null && latestBmi in 10.0..80.0) {
                appendLine("- Joint-Safety Note: Keep impact comfortable and scalable (never comment negatively on weight or body).")
            }
        }.trim()

        return ActivityLoadSnapshot(
            last7DaysSessions = last7Count,
            last7DaysMinutes = last7Min,
            currentStreakDays = streak,
            recentCategories = recentCats,
            dominantRecentCategory = dominant,
            undertrainedCategory = undertrained,
            recommendedIntensity = intensity,
            readinessLabel = readiness,
            weeklySessionsGoal = weeklyGoal,
            sessionsRemainingForGoal = remaining,
            recentSessionTitles = recentTitles,
            promptContextBlock = contextBlock
        )
    }
}
