package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class FitnessGoalOption(
    val key: String,
    val label: String,
    val subtitle: String
)

data class BmiBand(
    val label: String,
    val guidance: String,
    val accentColor: Color
)

data class BodyMetricPoint(
    val id: String,
    val dateKey: String,
    val shortLabel: String,
    val weightKg: Double,
    val heightCm: Double,
    val bmi: Double,
    val note: String
)

data class BodyMetricsSummary(
    val points: List<BodyMetricPoint>,
    val latestWeightKg: Double?,
    val latestBmi: Double?,
    val bmiBand: BmiBand?,
    val weightDeltaKg: Double?,
    val distanceToTargetKg: Double?,
    val weeklySessionsCompleted: Int,
    val weeklySessionsGoal: Int,
    val weeklyGoalProgress: Float
)

/**
 * Pure domain calculations for Weight, BMI trends, and Fitness Goals.
 * Keeps copy supportive, neutral, and wellness-first.
 */
object BodyMetricsEngine {

    val fitnessGoals: List<FitnessGoalOption> = listOf(
        FitnessGoalOption("build_strength", "Build Strength", "Progressive bodyweight & resistance power"),
        FitnessGoalOption("improve_endurance", "Endurance", "Steady stamina & aerobic capacity"),
        FitnessGoalOption("flexibility_mobility", "Mobility & Yoga", "Fluid joints, posture & calm recovery"),
        FitnessGoalOption("steady_weight", "Balanced Weight", "Sustainable weight stability & energy"),
        FitnessGoalOption("lean_tone", "Lean Conditioning", "Athletic tone & consistent movement"),
        FitnessGoalOption("daily_consistency", "Daily Rhythm", "Show up gently every week, zero guilt")
    )

    fun goalLabelFor(key: String): String =
        fitnessGoals.firstOrNull { it.key == key }?.label ?: "Not Set Yet"

    /**
     * Computes BMI = weightKg / (heightMeters^2), rounded to 1 decimal place.
     * Returns 0.0 when inputs are outside realistic physiological bounds.
     */
    fun computeBmi(weightKg: Double, heightCm: Double): Double {
        if (!weightKg.isFinite() || !heightCm.isFinite()) return 0.0
        if (weightKg < 25.0 || weightKg > 350.0 || heightCm < 80.0 || heightCm > 250.0) return 0.0
        val heightM = heightCm / 100.0
        val raw = weightKg / (heightM * heightM)
        return ((raw * 10.0).roundToInt() / 10.0).coerceIn(10.0, 80.0)
    }

    fun classifyBmi(bmi: Double): BmiBand {
        return when {
            bmi < 18.5 -> BmiBand(
                label = "Below 18.5",
                guidance = "Focus on nourishing meals, strength basics, and restorative rest.",
                accentColor = NexusSky
            )
            bmi < 25.0 -> BmiBand(
                label = "Balanced Range",
                guidance = "Great baseline — keep pairing steady training with recovery.",
                accentColor = NexusSage
            )
            bmi < 30.0 -> BmiBand(
                label = "Elevated Range",
                guidance = "Build sustainable momentum with enjoyable movement and sleep.",
                accentColor = NexusGold
            )
            else -> BmiBand(
                label = "Higher Range",
                guidance = "Joint-friendly low-impact movement & steady habits build lasting energy.",
                accentColor = NexusHotRed
            )
        }
    }

    fun formatShortDateLabel(dateKey: String, fallbackMillis: Long? = null): String {
        val trimmed = dateKey.trim()
        if (trimmed.length >= 10) {
            val parts = trimmed.substring(0, 10).split("-")
            if (parts.size == 3) {
                val month = parts[1].toIntOrNull()
                val day = parts[2].toIntOrNull()
                val monthNames = listOf(
                    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
                )
                if (month != null && month in 1..12 && day != null && day in 1..31) {
                    return "${monthNames[month - 1]} $day"
                }
            }
        }
        if (fallbackMillis != null && fallbackMillis > 0L) {
            return SimpleDateFormat("MMM d", Locale.US).format(Date(fallbackMillis))
        }
        return trimmed.ifBlank { "Log" }
    }

    fun buildSummary(
        entries: List<BodyMetricEntry>,
        targetWeightKg: Double,
        currentWeekSessions: Int,
        weeklySessionsGoal: Int
    ): BodyMetricsSummary {
        val chronological = entries
            .filter { it.weightKg >= 25.0 && it.heightCm >= 80.0 }
            .sortedWith(
                compareBy<BodyMetricEntry>(
                    { it.recordedAt?.toDate()?.time ?: Long.MAX_VALUE },
                    { it.dateKey }
                )
            )

        val points = chronological.map { e ->
            val bmi = if (e.bmi >= 10.0) ((e.bmi * 10.0).roundToInt() / 10.0) else computeBmi(e.weightKg, e.heightCm)
            BodyMetricPoint(
                id = e.id,
                dateKey = e.dateKey,
                shortLabel = formatShortDateLabel(e.dateKey, e.recordedAt?.toDate()?.time),
                weightKg = (e.weightKg * 10.0).roundToInt() / 10.0,
                heightCm = (e.heightCm * 10.0).roundToInt() / 10.0,
                bmi = bmi,
                note = e.note
            )
        }

        val latest = points.lastOrNull()
        val first = points.firstOrNull()
        val weightDelta = if (latest != null && first != null && points.size >= 2) {
            ((latest.weightKg - first.weightKg) * 10.0).roundToInt() / 10.0
        } else null

        val distanceToTarget = if (latest != null && targetWeightKg >= 25.0) {
            ((latest.weightKg - targetWeightKg) * 10.0).roundToInt() / 10.0
        } else null

        val safeGoal = weeklySessionsGoal.coerceIn(1, 14)
        val safeDone = currentWeekSessions.coerceAtLeast(0)
        val progress = (safeDone.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)

        return BodyMetricsSummary(
            points = points,
            latestWeightKg = latest?.weightKg,
            latestBmi = latest?.bmi,
            bmiBand = latest?.bmi?.let { classifyBmi(it) },
            weightDeltaKg = weightDelta,
            distanceToTargetKg = distanceToTarget,
            weeklySessionsCompleted = safeDone,
            weeklySessionsGoal = safeGoal,
            weeklyGoalProgress = progress
        )
    }
}
