package com.example.data

import java.util.Locale

data class DailyQuestMeta(
    val isAiQuest: Boolean,
    val tier: String, // "BRONZE", "SILVER", "GOLD"
    val objectiveLine: String,
    val tip: String,
    val mapped3dExerciseId: String?
)

data class DailyQuestBoardSummary(
    val totalCount: Int,
    val completedCount: Int,
    val pendingCount: Int,
    val earnedXpToday: Int,
    val potentialXpToday: Int,
    val allCleared: Boolean
)

/**
 * Pure encoding, parsing, and board summary helpers for AI-generated Daily Quests
 * stored cleanly inside the verified `daily_tasks` Firestore collection.
 */
object DailyQuestParser {

    private val QUEST_PREFIX_REGEX = Regex("""^\[QUEST\|(BRONZE|SILVER|GOLD)]\s*(.*)$""")

    /**
     * Formats quest metadata into a Firestore-safe description (<= 300 chars).
     */
    fun formatQuestDescription(
        tier: String,
        objectiveLine: String,
        tip: String
    ): String {
        val cleanTier = when (tier.uppercase(Locale.US).trim()) {
            "GOLD" -> "GOLD"
            "SILVER" -> "SILVER"
            else -> "BRONZE"
        }
        val cleanObj = objectiveLine.trim().replace("\n", " ")
        val cleanTip = tip.trim().replace("\n", " ")
        val combined = if (cleanObj.isNotBlank() && cleanTip.isNotBlank()) {
            "[QUEST|$cleanTier] $cleanObj — $cleanTip"
        } else if (cleanObj.isNotBlank()) {
            "[QUEST|$cleanTier] $cleanObj"
        } else {
            "[QUEST|$cleanTier] $cleanTip"
        }
        return combined.take(300)
    }

    /**
     * Parses a [DailyTask] into structured quest metadata and matches any relevant
     * interactive 3D exercise model for instant form preview.
     */
    fun parseQuestMeta(task: DailyTask): DailyQuestMeta {
        val match = QUEST_PREFIX_REGEX.find(task.description.trim())
        val isQuest = match != null
        val tier = match?.groupValues?.getOrNull(1) ?: when {
            task.xpReward >= 70 -> "GOLD"
            task.xpReward >= 45 -> "SILVER"
            else -> "BRONZE"
        }
        val body = match?.groupValues?.getOrNull(2)?.trim() ?: task.description.trim()
        val parts = body.split(" — ", limit = 2)
        val objective = parts.getOrNull(0).orEmpty().trim()
        val tip = parts.getOrNull(1).orEmpty().trim()

        return DailyQuestMeta(
            isAiQuest = isQuest,
            tier = tier,
            objectiveLine = objective,
            tip = tip,
            mapped3dExerciseId = infer3dExerciseId("${task.title} $body")
        )
    }

    fun infer3dExerciseId(text: String): String? {
        val lower = text.lowercase(Locale.US)
        return when {
            "squat" in lower -> "squats"
            "push-up" in lower || "pushup" in lower || "push up" in lower -> "pushups"
            "plank" in lower -> "plank"
            "lunge" in lower -> "lunges"
            "mountain climber" in lower -> "mountain_climbers"
            "jumping jack" in lower || "star step" in lower -> "star_step"
            "glute bridge" in lower || "bridge" in lower -> "glute_bridge"
            "cobra" in lower || "downward dog" in lower || "stretch" in lower || "yoga" in lower -> "yoga_cobra_dog"
            "balance" in lower || "tree pose" in lower -> "tree_balance"
            "high knee" in lower || "march" in lower -> "high_knees"
            else -> null
        }
    }

    fun filterTodayQuests(tasks: List<DailyTask>, todayDateKey: String): List<DailyTask> {
        return tasks.filter { it.dateKey == todayDateKey || it.dateKey.isBlank() }
    }

    fun summarizeBoard(todayTasks: List<DailyTask>): DailyQuestBoardSummary {
        val completed = todayTasks.filter { it.status == "completed" }
        val pending = todayTasks.filter { it.status == "pending" }
        val earned = completed.sumOf { it.xpReward.coerceAtLeast(0) }
        val potential = todayTasks.filter { it.status != "skipped" }.sumOf { it.xpReward.coerceAtLeast(0) }
        return DailyQuestBoardSummary(
            totalCount = todayTasks.size,
            completedCount = completed.size,
            pendingCount = pending.size,
            earnedXpToday = earned,
            potentialXpToday = potential,
            allCleared = todayTasks.isNotEmpty() && pending.isEmpty() && completed.isNotEmpty()
        )
    }
}
