package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Aggregated workout volume metrics for a single calendar week (Monday–Sunday).
 */
data class WeeklyVolumePoint(
    val weekLabel: String,
    val totalMinutes: Int,
    val strengthMinutes: Int,
    val sessionCount: Int,
    val totalXp: Int
)

/**
 * Progressive strength & conditioning gain point for a calendar week.
 */
data class StrengthGainPoint(
    val weekLabel: String,
    val strengthIndex: Float,
    val weeklyGainDelta: Float
)

/**
 * Complete analytics snapshot rendered by MPAndroidChart on the Profile & Dashboard screens.
 */
data class WorkoutAnalyticsSummary(
    val weeklyVolume: List<WeeklyVolumePoint>,
    val strengthProgression: List<StrengthGainPoint>,
    val currentWeekMinutes: Int,
    val peakWeekMinutes: Int,
    val totalMinutesAllTime: Int,
    val currentStrengthIndex: Float,
    val windowStrengthGain: Float,
    val strengthGainPercent: Int,
    val activeWeeksCount: Int,
    val hasData: Boolean
)

/**
 * Pure, deterministic analytics engine transforming real [CompletedSession] logs into
 * weekly workout volume buckets and progressive strength gain series.
 */
object WorkoutAnalyticsEngine {

    private const val MILLIS_PER_DAY = 86_400_000L
    private const val MILLIS_PER_WEEK = 7L * MILLIS_PER_DAY

    /**
     * Computes a [weeksCount]-week (default 6, supports 4..16) breakdown ending with the current week.
     * Sessions whose Firestore `@ServerTimestamp` is still pending locally (`completedAt == null`)
     * are assigned to [nowMillis] so newly completed workouts appear immediately in the chart.
     */
    fun compute(
        sessions: List<CompletedSession>,
        weeksCount: Int = 6,
        nowMillis: Long = System.currentTimeMillis()
    ): WorkoutAnalyticsSummary {
        val safeWeeks = weeksCount.coerceIn(4, 16)
        val currentWeekStart = startOfWeekMillis(nowMillis)
        val firstWindowStart = currentWeekStart - (safeWeeks - 1L) * MILLIS_PER_WEEK

        val labelFormatter = SimpleDateFormat("MMM d", Locale.US)

        // Baseline strength accumulated from sessions older than the chart window
        var baselineStrength = 0f
        val bucketsMinutes = IntArray(safeWeeks)
        val bucketsStrengthMin = IntArray(safeWeeks)
        val bucketsSessions = IntArray(safeWeeks)
        val bucketsXp = IntArray(safeWeeks)
        val bucketsStrengthGain = FloatArray(safeWeeks)

        sessions.forEach { session ->
            val tsMillis = session.completedAt?.toDate()?.time ?: nowMillis
            val gainContribution = sessionStrengthContribution(session)

            if (tsMillis < firstWindowStart) {
                baselineStrength += gainContribution
            } else {
                val weekOffset = ((tsMillis - firstWindowStart) / MILLIS_PER_WEEK)
                    .toInt()
                    .coerceIn(0, safeWeeks - 1)
                bucketsMinutes[weekOffset] += session.durationMin.coerceAtLeast(0)
                if (isStrengthCategory(session.category)) {
                    bucketsStrengthMin[weekOffset] += session.durationMin.coerceAtLeast(0)
                }
                bucketsSessions[weekOffset] += 1
                bucketsXp[weekOffset] += session.xpAwarded.coerceAtLeast(0)
                bucketsStrengthGain[weekOffset] += gainContribution
            }
        }

        val volumePoints = mutableListOf<WeeklyVolumePoint>()
        val strengthPoints = mutableListOf<StrengthGainPoint>()
        var runningStrength = baselineStrength

        for (i in 0 until safeWeeks) {
            val weekStart = firstWindowStart + i * MILLIS_PER_WEEK
            val label = if (i == safeWeeks - 1) {
                "Now"
            } else {
                labelFormatter.format(Date(weekStart))
            }

            volumePoints += WeeklyVolumePoint(
                weekLabel = label,
                totalMinutes = bucketsMinutes[i],
                strengthMinutes = bucketsStrengthMin[i],
                sessionCount = bucketsSessions[i],
                totalXp = bucketsXp[i]
            )

            val delta = bucketsStrengthGain[i]
            runningStrength += delta
            strengthPoints += StrengthGainPoint(
                weekLabel = label,
                strengthIndex = (runningStrength * 10f).roundToInt() / 10f,
                weeklyGainDelta = (delta * 10f).roundToInt() / 10f
            )
        }

        val currentWeekMin = volumePoints.lastOrNull()?.totalMinutes ?: 0
        val peakWeekMin = volumePoints.maxOfOrNull { it.totalMinutes } ?: 0
        val totalMinAllTime = sessions.sumOf { it.durationMin.coerceAtLeast(0) }
        val finalStrength = strengthPoints.lastOrNull()?.strengthIndex ?: 0f
        val windowGain = (finalStrength - baselineStrength).coerceAtLeast(0f)
        val gainPct = when {
            baselineStrength > 0.5f -> ((windowGain / baselineStrength) * 100f).roundToInt()
            windowGain > 0f -> 100
            else -> 0
        }

        return WorkoutAnalyticsSummary(
            weeklyVolume = volumePoints,
            strengthProgression = strengthPoints,
            currentWeekMinutes = currentWeekMin,
            peakWeekMinutes = peakWeekMin,
            totalMinutesAllTime = totalMinAllTime,
            currentStrengthIndex = finalStrength,
            windowStrengthGain = (windowGain * 10f).roundToInt() / 10f,
            strengthGainPercent = gainPct,
            activeWeeksCount = volumePoints.count { it.sessionCount > 0 },
            hasData = sessions.isNotEmpty()
        )
    }

    /**
     * Weighted strength & conditioning score contribution per logged workout session.
     */
    internal fun sessionStrengthContribution(session: CompletedSession): Float {
        val dur = session.durationMin.coerceAtLeast(1).toFloat()
        val xp = session.xpAwarded.coerceAtLeast(0).toFloat()
        return when (session.category.lowercase(Locale.US)) {
            "fitness", "strength" -> dur * 1.4f + xp * 0.25f
            "endurance", "cardio" -> dur * 0.9f + xp * 0.18f
            "yoga", "mobility" -> dur * 0.65f + xp * 0.14f
            else -> dur * 0.45f + xp * 0.10f
        }
    }

    private fun isStrengthCategory(category: String): Boolean {
        val lower = category.lowercase(Locale.US)
        return lower == "fitness" || lower == "strength"
    }

    private fun startOfWeekMillis(timestampMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestampMillis
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Calendar.set(DAY_OF_WEEK, MONDAY) can jump forward if current day is Sunday
        if (cal.timeInMillis > timestampMillis) {
            cal.add(Calendar.DAY_OF_YEAR, -7)
        }
        return cal.timeInMillis
    }

    /**
     * Computes consecutive daily streak metrics and a rolling 7-day activity strip
     * from both logged [CompletedSession] entries and persisted daily check-in date keys.
     */
    fun computeDailyStreak(
        sessions: List<CompletedSession>,
        nowMillis: Long = System.currentTimeMillis(),
        includeTodaySession: Boolean = false,
        checkInDateKeys: List<String> = emptyList(),
        lastCheckInDateKey: String = ""
    ): DailyStreakSummary {
        val dayFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val shortDayFormatter = SimpleDateFormat("EEE", Locale.US)

        val todayStart = startOfDayMillis(nowMillis)
        val todayKey = dayFormatter.format(Date(todayStart))
        val workoutDayStarts = mutableSetOf<Long>()
        val checkInDayStarts = mutableSetOf<Long>()

        sessions.forEach { session ->
            val ts = session.completedAt?.toDate()?.time ?: nowMillis
            workoutDayStarts += startOfDayMillis(ts)
        }
        if (includeTodaySession) {
            workoutDayStarts += todayStart
        }

        val combinedCheckInKeys = buildSet {
            addAll(checkInDateKeys)
            if (lastCheckInDateKey.isNotBlank()) add(lastCheckInDateKey)
        }
        combinedCheckInKeys.forEach { rawKey ->
            val key = rawKey.trim()
            if (key.length == 10) {
                try {
                    val parsed = dayFormatter.parse(key)
                    if (parsed != null) {
                        checkInDayStarts += startOfDayMillis(parsed.time)
                    }
                } catch (_: Exception) {
                    // Ignore malformed keys safely
                }
            }
        }

        val activeDayStarts = workoutDayStarts + checkInDayStarts
        val workoutLoggedToday = todayStart in workoutDayStarts
        val checkedInToday = (todayStart in checkInDayStarts) || (lastCheckInDateKey.trim() == todayKey)
        val activeToday = todayStart in activeDayStarts
        val yesterdayStart = todayStart - MILLIS_PER_DAY

        // Current streak counts backward from today if active today, else from yesterday
        val anchorDay = when {
            activeToday -> todayStart
            yesterdayStart in activeDayStarts -> yesterdayStart
            else -> null
        }

        var currentStreak = 0
        if (anchorDay != null) {
            var cursor = anchorDay
            while (cursor in activeDayStarts) {
                currentStreak += 1
                cursor -= MILLIS_PER_DAY
            }
        }

        // Longest streak across all distinct active calendar days
        val sortedDays = activeDayStarts.sorted()
        var longestStreak = 0
        var run = 0
        var prevDay: Long? = null
        sortedDays.forEach { day ->
            val previous = prevDay
            if (previous != null && (day - previous) in (MILLIS_PER_DAY - 3_600_000L)..(MILLIS_PER_DAY + 3_600_000L)) {
                run += 1
            } else {
                run = 1
            }
            if (run > longestStreak) longestStreak = run
            prevDay = day
        }

        val last7Days = (6 downTo 0).map { daysAgo ->
            val dayStart = todayStart - daysAgo * MILLIS_PER_DAY
            val date = Date(dayStart)
            DayStreakCell(
                dateKey = dayFormatter.format(date),
                shortLabel = shortDayFormatter.format(date).uppercase(Locale.US).take(3),
                active = dayStart in activeDayStarts,
                isToday = daysAgo == 0
            )
        }

        val milestones = listOf(3, 7, 14, 21, 30, 60, 100)
        val nextMilestone = milestones.firstOrNull { it > currentStreak } ?: (currentStreak + 30)

        val flameTier = flameTierForStreak(currentStreak, activeToday)

        return DailyStreakSummary(
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            trainedToday = activeToday,
            nextMilestoneDays = nextMilestone,
            last7Days = last7Days,
            checkedInToday = checkedInToday,
            workoutLoggedToday = workoutLoggedToday,
            flameTierLabel = flameTierFor(currentStreak),
            flameTier = flameTier
        )
    }

    fun flameTierFor(streakDays: Int): String = when {
        streakDays <= 0 -> "Dormant Ember"
        streakDays <= 2 -> "Spark Flame"
        streakDays <= 6 -> "Blazing Flame"
        streakDays <= 13 -> "Inferno Flame"
        else -> "Solar Legend"
    }

    fun flameTierForStreak(streakDays: Int, activeToday: Boolean): StreakFlameTier = when {
        streakDays >= 14 -> StreakFlameTier.CELESTIAL
        streakDays >= 7 -> StreakFlameTier.INFERNO
        streakDays >= 3 -> StreakFlameTier.BLAZING
        streakDays >= 1 || activeToday -> StreakFlameTier.IGNITED
        else -> StreakFlameTier.EMBER
    }

    private fun startOfDayMillis(timestampMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestampMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}

enum class StreakFlameTier(val label: String, val intensityLevel: Int) {
    EMBER("DORMANT EMBER", 0),
    IGNITED("SPARK LIT", 1),
    BLAZING("BLAZING FLAME", 2),
    INFERNO("INFERNO STREAK", 3),
    CELESTIAL("SOLAR LEGEND", 4)
}

data class DayStreakCell(
    val dateKey: String,
    val shortLabel: String,
    val active: Boolean,
    val isToday: Boolean
)

data class DailyStreakSummary(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val trainedToday: Boolean,
    val nextMilestoneDays: Int,
    val last7Days: List<DayStreakCell>,
    val checkedInToday: Boolean = false,
    val workoutLoggedToday: Boolean = false,
    val flameTierLabel: String = "Dormant Ember",
    val flameTier: StreakFlameTier = StreakFlameTier.EMBER
)

