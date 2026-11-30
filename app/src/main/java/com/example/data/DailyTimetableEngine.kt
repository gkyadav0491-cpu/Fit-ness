package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.Locale

enum class BatteryLevelTier {
    HEALTHY, // > 50% (Green)
    CAUTION, // 20..50% (Yellow)
    LOW      // < 20% (Red)
}

data class DeviceBatteryState(
    val percent: Int = 100,
    val isCharging: Boolean = false,
    val tier: BatteryLevelTier = BatteryLevelTier.HEALTHY,
    val statusText: String = "Charged"
)

fun classifyBatteryTier(percent: Int): BatteryLevelTier = when {
    percent > 50 -> BatteryLevelTier.HEALTHY
    percent >= 20 -> BatteryLevelTier.CAUTION
    else -> BatteryLevelTier.LOW
}

private fun parseBatteryIntent(intent: Intent?): DeviceBatteryState {
    if (intent == null) return DeviceBatteryState()
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    val percent = if (level >= 0 && scale > 0) {
        ((level * 100f) / scale.toFloat()).toInt().coerceIn(0, 100)
    } else {
        100
    }
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL ||
        plugged != 0
    val statusText = when {
        status == BatteryManager.BATTERY_STATUS_FULL -> "Full"
        isCharging -> "Charging"
        percent < 20 -> "Low"
        else -> "Battery"
    }
    return DeviceBatteryState(
        percent = percent,
        isCharging = isCharging,
        tier = classifyBatteryTier(percent),
        statusText = statusText
    )
}

/**
 * Observes real-time Android device battery percentage and charging status via
 * [Intent.ACTION_BATTERY_CHANGED] sticky broadcast (requires zero runtime permissions).
 */
@Composable
fun rememberDeviceBatteryState(): State<DeviceBatteryState> {
    val context = LocalContext.current.applicationContext
    val state = remember(context) {
        val initialIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        mutableStateOf(parseBatteryIntent(initialIntent))
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                state.value = parseBatteryIntent(intent)
            }
        }
        val sticky = runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }.getOrNull()
        if (sticky != null) {
            state.value = parseBatteryIntent(sticky)
        }
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return state
}

enum class TimetableSlotStatus {
    COMPLETED,
    IN_PROGRESS,
    UPCOMING,
    PAST
}

enum class TimetableSourceType {
    DAILY_CHECK_IN,
    WEEKLY_PLAN,
    DAILY_TASK,
    SUGGESTED_ANCHOR
}

data class TimetableEntry(
    val id: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val startTimeLabel: String,
    val endTimeLabel: String,
    val timeRangeLabel: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val xpReward: Int,
    val completed: Boolean,
    val status: TimetableSlotStatus,
    val sourceType: TimetableSourceType,
    val sourceTask: DailyTask? = null,
    val sourcePlan: WeeklyPlanItem? = null
)

object DailyTimetableEngine {

    private val TIME_TAG_REGEX = Regex("""^\[TIME\|(\d{2}):(\d{2})-(\d{2}):(\d{2})\]\s*(.*)$""")

    /**
     * Encodes a start/end minute range into a compact description prefix that fits Firestore rules (<= 300 chars).
     */
    fun encodeTimeTag(startMinute: Int, endMinute: Int, note: String = ""): String {
        val s = startMinute.coerceIn(0, 1435)
        val e = endMinute.coerceIn(s + 5, 1440)
        val prefix = String.format(
            Locale.US,
            "[TIME|%02d:%02d-%02d:%02d]",
            s / 60,
            s % 60,
            e / 60,
            e % 60
        )
        val cleanNote = note.trim()
        val combined = if (cleanNote.isBlank()) prefix else "$prefix $cleanNote"
        return combined.take(300)
    }

    /**
     * Parses an optional `[TIME|HH:mm-HH:mm]` prefix from a task description.
     */
    fun parseTimeTag(description: String): Pair<Pair<Int, Int>?, String> {
        val trimmed = description.trim()
        val match = TIME_TAG_REGEX.matchEntire(trimmed) ?: return null to trimmed
        val sh = match.groupValues[1].toIntOrNull() ?: return null to trimmed
        val sm = match.groupValues[2].toIntOrNull() ?: return null to trimmed
        val eh = match.groupValues[3].toIntOrNull() ?: return null to trimmed
        val em = match.groupValues[4].toIntOrNull() ?: return null to trimmed
        val startMin = (sh * 60 + sm).coerceIn(0, 1435)
        val endMin = (eh * 60 + em).coerceIn(startMin + 5, 1440)
        val cleanNote = match.groupValues[5].trim()
        return (startMin to endMin) to cleanNote
    }

    /**
     * Formats minute of day (0..1440) into crisp 12-hour clock label like "07:30 AM".
     */
    fun formatMinuteOfDay(minuteOfDay: Int): String {
        val clamped = minuteOfDay.coerceIn(0, 1439)
        val hour24 = clamped / 60
        val minute = clamped % 60
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm)
    }

    fun todayDayOfWeekCode(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "MON"
            Calendar.TUESDAY -> "TUE"
            Calendar.WEDNESDAY -> "WED"
            Calendar.THURSDAY -> "THU"
            Calendar.FRIDAY -> "FRI"
            Calendar.SATURDAY -> "SAT"
            Calendar.SUNDAY -> "SUN"
            else -> "MON"
        }
    }

    fun currentMinuteOfDay(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    /**
     * Builds the unified chronological daily vertical timetable for today from:
     * 1) Daily Check-In streak anchor
     * 2) Today's Weekly Planner items
     * 3) Today's Daily Tasks & Timed Timetable Events
     * 4) Gentle optional wellness anchors when the day has sparse scheduled slots
     */
    fun buildTodayTimeline(
        weeklyPlan: List<WeeklyPlanItem>,
        dailyTasks: List<DailyTask>,
        profile: UserProfile,
        todayDayOfWeek: String = todayDayOfWeekCode(),
        todayDateKey: String,
        currentMinuteOfDay: Int = currentMinuteOfDay()
    ): List<TimetableEntry> {
        val raw = mutableListOf<TimetableEntry>()

        // 1. Morning Check-In Anchor (07:00 – 07:30)
        val checkedInToday = (profile.lastCheckInDateKey == todayDateKey) || (todayDateKey in profile.checkInDates)
        raw += makeEntry(
            id = "anchor_checkin_$todayDateKey",
            startMin = 7 * 60,
            endMin = 7 * 60 + 30,
            title = "Morning Energy Check-In & Flame Ignition",
            subtitle = if (checkedInToday) {
                "Checked in (${profile.dailyCheckIn.ifBlank { "steady" }}) — daily streak flame is lit."
            } else {
                "Log today's energy pace to ignite your streak flame (+15 XP)."
            },
            category = "wellness",
            xpReward = 15,
            completed = checkedInToday,
            currentMinuteOfDay = currentMinuteOfDay,
            sourceType = TimetableSourceType.DAILY_CHECK_IN
        )

        // 2. Today's Weekly Plan Items
        val todayPlanItems = weeklyPlan.filter { it.dayOfWeek.equals(todayDayOfWeek, ignoreCase = true) }
        val defaultPlanStarts = listOf(8 * 60, 12 * 60 + 30, 17 * 60 + 30, 19 * 60 + 30)
        todayPlanItems.forEachIndexed { index, plan ->
            val startMin = defaultPlanStarts.getOrElse(index) { (8 * 60 + index * 90).coerceAtMost(21 * 60) }
            val dur = if (plan.restDay) 30 else plan.durationMin.coerceIn(15, 120)
            raw += makeEntry(
                id = "plan_${plan.id}",
                startMin = startMin,
                endMin = (startMin + dur).coerceAtMost(23 * 60 + 45),
                title = plan.title,
                subtitle = if (plan.restDay) {
                    "Scheduled recovery & zero-guilt recharge block"
                } else {
                    "${plan.durationMin} min planned session • $todayDayOfWeek schedule"
                },
                category = plan.category.ifBlank { if (plan.restDay) "recovery" else "fitness" },
                xpReward = if (plan.restDay) 20 else 45,
                completed = plan.completed,
                currentMinuteOfDay = currentMinuteOfDay,
                sourceType = TimetableSourceType.WEEKLY_PLAN,
                sourcePlan = plan
            )
        }

        // 3. Today's Daily Tasks (explicit timed events + AI Daily Quests + custom habits)
        val todayTasks = dailyTasks.filter {
            (it.dateKey.isBlank() || it.dateKey == todayDateKey) && it.status != "skipped"
        }
        val defaultTaskStarts = listOf(9 * 60 + 30, 11 * 60, 14 * 60, 16 * 60, 18 * 60 + 30, 20 * 60)
        var untimedIndex = 0
        todayTasks.forEach { task ->
            val (parsedRange, cleanNote) = parseTimeTag(task.description)
            val startMin: Int
            val endMin: Int
            if (parsedRange != null) {
                startMin = parsedRange.first
                endMin = parsedRange.second
            } else {
                startMin = defaultTaskStarts.getOrElse(untimedIndex) {
                    (10 * 60 + untimedIndex * 60).coerceAtMost(21 * 60 + 30)
                }
                val dur = task.estimatedMin.coerceIn(10, 90)
                endMin = (startMin + dur).coerceAtMost(23 * 60 + 45)
                untimedIndex++
            }

            val questMeta = DailyQuestParser.parseQuestMeta(task)
            val subtitle = when {
                questMeta.isAiQuest && questMeta.objectiveLine.isNotBlank() -> questMeta.objectiveLine
                cleanNote.isNotBlank() -> cleanNote
                else -> "${task.estimatedMin} min • +${task.xpReward} XP"
            }

            raw += makeEntry(
                id = "task_${task.id}",
                startMin = startMin,
                endMin = endMin,
                title = task.title,
                subtitle = subtitle,
                category = task.category.ifBlank { "wellness" },
                xpReward = task.xpReward,
                completed = task.status == "completed",
                currentMinuteOfDay = currentMinuteOfDay,
                sourceType = TimetableSourceType.DAILY_TASK,
                sourceTask = task
            )
        }

        // 4. Helpful default anchors when the user has a light schedule today
        if (todayPlanItems.isEmpty()) {
            raw += makeEntry(
                id = "anchor_midday_move_$todayDateKey",
                startMin = 12 * 60 + 30,
                endMin = 13 * 60,
                title = "Midday Mobility & Posture Flow",
                subtitle = "15–30 min screen break, shoulder rolls, and hydration boost",
                category = "yoga",
                xpReward = 25,
                completed = false,
                currentMinuteOfDay = currentMinuteOfDay,
                sourceType = TimetableSourceType.SUGGESTED_ANCHOR
            )
            raw += makeEntry(
                id = "anchor_afternoon_train_$todayDateKey",
                startMin = 17 * 60 + 30,
                endMin = 18 * 60 + 15,
                title = "Primary Strength or Cardio Block",
                subtitle = "Run your suggested session or customize with + Add Event above",
                category = "fitness",
                xpReward = 45,
                completed = false,
                currentMinuteOfDay = currentMinuteOfDay,
                sourceType = TimetableSourceType.SUGGESTED_ANCHOR
            )
        }

        if (raw.none { it.startMinuteOfDay >= 20 * 60 }) {
            raw += makeEntry(
                id = "anchor_evening_recovery_$todayDateKey",
                startMin = 20 * 60 + 30,
                endMin = 21 * 60,
                title = "Evening Recovery Stretch & Breath Reset",
                subtitle = "Decompress spine, hydrate, and prepare for restful sleep",
                category = "recovery",
                xpReward = 20,
                completed = false,
                currentMinuteOfDay = currentMinuteOfDay,
                sourceType = TimetableSourceType.SUGGESTED_ANCHOR
            )
        }

        val sorted = raw.sortedWith(compareBy<TimetableEntry> { it.startMinuteOfDay }.thenBy { it.endMinuteOfDay })

        // If no entry is strictly inside [start, end) right now, highlight the closest upcoming (or active window) uncompleted block
        // only when currentMinuteOfDay actually overlaps an active block — or if none overlaps, keep exact time accuracy.
        val hasExactInProgress = sorted.any { it.status == TimetableSlotStatus.IN_PROGRESS }
        if (hasExactInProgress || sorted.isEmpty()) return sorted

        // Find if the user is within a 45-minute grace window of an active uncompleted slot, or highlight the next active slot
        val activeFallbackIdx = sorted.indexOfFirst { !it.completed && it.endMinuteOfDay >= currentMinuteOfDay }
        if (activeFallbackIdx >= 0) {
            val candidate = sorted[activeFallbackIdx]
            if (currentMinuteOfDay >= candidate.startMinuteOfDay - 45) {
                return sorted.mapIndexed { idx, item ->
                    if (idx == activeFallbackIdx) item.copy(status = TimetableSlotStatus.IN_PROGRESS) else item
                }
            }
        }
        return sorted
    }

    /**
     * Returns the best item index to auto-scroll to when opening the Vertical Timetable screen.
     */
    fun findAutoFocusIndex(entries: List<TimetableEntry>, currentMinuteOfDay: Int): Int {
        if (entries.isEmpty()) return 0
        val inProgressIdx = entries.indexOfFirst { it.status == TimetableSlotStatus.IN_PROGRESS }
        if (inProgressIdx >= 0) return inProgressIdx
        val nextUpcomingIdx = entries.indexOfFirst { it.status == TimetableSlotStatus.UPCOMING }
        if (nextUpcomingIdx >= 0) return nextUpcomingIdx
        val nearestOngoingOrAfter = entries.indexOfFirst { it.endMinuteOfDay >= currentMinuteOfDay }
        if (nearestOngoingOrAfter >= 0) return nearestOngoingOrAfter
        return entries.lastIndex
    }

    private fun makeEntry(
        id: String,
        startMin: Int,
        endMin: Int,
        title: String,
        subtitle: String,
        category: String,
        xpReward: Int,
        completed: Boolean,
        currentMinuteOfDay: Int,
        sourceType: TimetableSourceType,
        sourceTask: DailyTask? = null,
        sourcePlan: WeeklyPlanItem? = null
    ): TimetableEntry {
        val status = when {
            completed -> TimetableSlotStatus.COMPLETED
            currentMinuteOfDay in startMin until endMin -> TimetableSlotStatus.IN_PROGRESS
            currentMinuteOfDay >= endMin -> TimetableSlotStatus.PAST
            else -> TimetableSlotStatus.UPCOMING
        }
        val startLabel = formatMinuteOfDay(startMin)
        val endLabel = formatMinuteOfDay(endMin)
        return TimetableEntry(
            id = id,
            startMinuteOfDay = startMin,
            endMinuteOfDay = endMin,
            startTimeLabel = startLabel,
            endTimeLabel = endLabel,
            timeRangeLabel = "$startLabel – $endLabel",
            title = title,
            subtitle = subtitle,
            category = category,
            xpReward = xpReward,
            completed = completed,
            status = status,
            sourceType = sourceType,
            sourceTask = sourceTask,
            sourcePlan = sourcePlan
        )
    }
}
