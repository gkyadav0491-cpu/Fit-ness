package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserStats
import com.example.data.WorkoutIntensity
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusTheme

/**
 * Displays live player XP, RPG level progress, and Strength / Stamina / Agility attributes
 * with an interactive workout-intensity quick logger.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserStatsCard(
    stats: UserStats,
    leveledUpTo: Int? = null,
    onDismissLevelUp: () -> Unit = {},
    onQuickLogWorkout: ((title: String, category: String, durationMin: Int, intensity: WorkoutIntensity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val activeAccent = NexusTheme.templateTheme.accent
    val animatedXpProgress by animateFloatAsState(
        targetValue = stats.levelProgress.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "user_stats_xp_progress"
    )

    var selectedIntensity by remember { mutableStateOf(WorkoutIntensity.MODERATE) }
    var selectedCategory by remember { mutableStateOf("fitness") }

    val maxStat = maxOf(stats.strength, stats.stamina, stats.agility, 30).toFloat()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, activeAccent.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("user_stats_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Level badge + Power Rating + Dominant Style
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = activeAccent,
                        modifier = Modifier.testTag("user_stats_level_badge")
                    ) {
                        Text(
                            text = "LV. ${stats.level}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "PLAYER ATTRIBUTES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = activeAccent
                        )
                        Text(
                            text = "${stats.dominantAttribute} Build • ${stats.totalWorkouts} Workouts",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = NexusGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "PWR ${stats.powerRating}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Optional Level-Up Banner
            AnimatedVisibility(visible = leveledUpTo != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexusGold.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, NexusGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Level up",
                                tint = activeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Level Up! Reached Level ${leveledUpTo ?: stats.level}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = onDismissLevelUp) {
                            Text("Nice")
                        }
                    }
                }
            }

            // XP Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TOTAL XP: ${stats.totalXp}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${stats.xpIntoCurrentLevel} / ${stats.xpForNextLevel} XP to Lv.${stats.level + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedXpProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = activeAccent,
                    trackColor = activeAccent.copy(alpha = 0.16f)
                )
            }

            // Strength, Stamina, Agility Attribute Bars
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AttributeStatRow(
                    label = "Strength",
                    value = stats.strength,
                    gainDelta = stats.lastWorkoutGain?.strengthGain,
                    maxReference = maxStat,
                    icon = Icons.Default.FitnessCenter,
                    accent = NexusHotRed,
                    testTag = "user_stat_strength"
                )
                AttributeStatRow(
                    label = "Stamina",
                    value = stats.stamina,
                    gainDelta = stats.lastWorkoutGain?.staminaGain,
                    maxReference = maxStat,
                    icon = Icons.Default.LocalFireDepartment,
                    accent = NexusSage,
                    testTag = "user_stat_stamina"
                )
                AttributeStatRow(
                    label = "Agility",
                    value = stats.agility,
                    gainDelta = stats.lastWorkoutGain?.agilityGain,
                    maxReference = maxStat,
                    icon = Icons.Default.Bolt,
                    accent = NexusSky,
                    testTag = "user_stat_agility"
                )
            }

            // Last workout summary pill
            stats.lastWorkoutGain?.let { last ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Last: ${last.title} (${last.intensity.label}) • +${last.xpAwarded} XP | STR +${last.strengthGain} • STA +${last.staminaGain} • AGI +${last.agilityGain}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Quick Log Workout by Intensity
            if (onQuickLogWorkout != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Log Completed Workout Intensity",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "fitness" to "Strength",
                            "endurance" to "Stamina",
                            "yoga" to "Agility"
                        ).forEach { (catKey, catLabel) ->
                            FilterChip(
                                selected = selectedCategory == catKey,
                                onClick = { selectedCategory = catKey },
                                label = { Text(catLabel) },
                                modifier = Modifier.testTag("stats_cat_$catKey")
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WorkoutIntensity.entries.forEach { tier ->
                            FilterChip(
                                selected = selectedIntensity == tier,
                                onClick = { selectedIntensity = tier },
                                label = { Text(tier.label) },
                                modifier = Modifier.testTag("stats_intensity_${tier.key}")
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val workoutTitle = when (selectedCategory) {
                                "endurance" -> "${selectedIntensity.label} Stamina Circuit"
                                "yoga" -> "${selectedIntensity.label} Agility & Flow"
                                else -> "${selectedIntensity.label} Strength Training"
                            }
                            val defaultMinutes = when (selectedIntensity) {
                                WorkoutIntensity.LIGHT -> 12
                                WorkoutIntensity.MODERATE -> 20
                                WorkoutIntensity.INTENSE -> 30
                                WorkoutIntensity.EXTREME -> 45
                            }
                            onQuickLogWorkout(
                                workoutTitle,
                                selectedCategory,
                                defaultMinutes,
                                selectedIntensity
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = activeAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("stats_quick_log_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Log ${selectedIntensity.label} Workout & Boost Stats")
                    }
                }
            }
        }
    }
}

@Composable
private fun AttributeStatRow(
    label: String,
    value: Int,
    gainDelta: Int?,
    maxReference: Float,
    icon: ImageVector,
    accent: Color,
    testTag: String
) {
    val targetFraction = (value.toFloat() / maxReference.coerceAtLeast(1f)).coerceIn(0.08f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(),
        label = "attr_bar_$label"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (gainDelta != null && gainDelta > 0) {
                    Text(
                        text = "+$gainDelta",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        LinearProgressIndicator(
            progress = { animatedFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = accent,
            trackColor = accent.copy(alpha = 0.14f)
        )
    }
}
