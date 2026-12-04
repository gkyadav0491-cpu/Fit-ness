package com.example.ui.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.data.DailyStreakSummary
import com.example.data.DayStreakCell
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.ui.theme.NexusCream
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusTheme

/**
 * Snapshot emitted whenever the user completes a workout session, driving the
 * Lottie celebration animation sequence and daily streak spotlight modal.
 */
data class WorkoutCelebrationEvent(
    val sessionTitle: String,
    val category: String,
    val durationMin: Int,
    val xpAwarded: Int,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val nextMilestoneDays: Int,
    val last7Days: List<DayStreakCell>,
    val newRankName: String? = null
)

/**
 * Celebratory modal powered by a bundled Lottie JSON animation sequence
 * ([R.raw.lottie_workout_celebration]), highlighting the user's live daily streak,
 * 7-day consistency cadence, XP earned, and next streak milestone.
 */
@Composable
fun WorkoutCelebrationDialog(
    event: WorkoutCelebrationEvent,
    reducedMotion: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var replaySeed by remember { mutableIntStateOf(0) }
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.RawRes(R.raw.lottie_workout_celebration)
    )
    LaunchedEffect(Unit) {
        RpgFeedbackManager.trigger(context, RpgFeedbackEvent.WORKOUT_COMPLETE)
    }

    val templateTheme = NexusTheme.templateTheme
    val animatedStreak by animateIntAsState(
        targetValue = event.currentStreakDays,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 700),
        label = "streak_counter"
    )
    val milestoneProgress = (event.currentStreakDays.toFloat() / event.nextMilestoneDays.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val daysToMilestone = (event.nextMilestoneDays - event.currentStreakDays).coerceAtLeast(0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("workout_celebration_dialog"),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, templateTheme.accent)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Character-Themed Aura + Lottie Celebration Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .background(NexusDarkLoam),
                    contentAlignment = Alignment.Center
                ) {
                    CharacterLevelUpAuraCanvas(
                        auraStyle = templateTheme.auraStyle,
                        primaryAccent = templateTheme.accent,
                        secondaryAccent = templateTheme.secondaryAccent,
                        reducedMotion = reducedMotion,
                        modifier = Modifier.matchParentSize()
                    )
                    androidx.compose.runtime.key(replaySeed) {
                        val activeProgress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = 1,
                            isPlaying = !reducedMotion,
                            restartOnPlay = true
                        )
                        LottieAnimation(
                            composition = composition,
                            progress = { if (reducedMotion) 0.85f else activeProgress },
                            modifier = Modifier
                                .size(176.dp)
                                .testTag("workout_celebration_lottie")
                        )
                    }

                    // Top-left stamp
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        shape = RectangleShape,
                        color = NexusInk,
                        border = BorderStroke(1.dp, templateTheme.secondaryAccent)
                    ) {
                        NexusTypography.MonoLabel(
                            text = "${templateTheme.auraName.uppercase()} // +${event.xpAwarded} XP",
                            color = templateTheme.secondaryAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Top-right replay button
                    if (!reducedMotion) {
                        IconButton(
                            onClick = {
                                RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                                replaySeed += 1
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .testTag("celebration_replay_lottie_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = "Replay celebration animation",
                                tint = NexusCream
                            )
                        }
                    }
                }

                // Body content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NexusTypography.MonoLabel(
                        text = "${event.category.uppercase()} • ${event.durationMin} MIN COMPLETED",
                        color = templateTheme.accent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "WORKOUT COMPLETE",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = event.sessionTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(14.dp))

                    // Daily Streak Spotlight Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("celebration_streak_highlight"),
                        shape = RectangleShape,
                        color = NexusInk,
                        border = BorderStroke(1.5.dp, NexusGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                AnimatedStreakFlameCanvas(
                                    streakDays = event.currentStreakDays,
                                    activeToday = true,
                                    flameTier = com.example.data.WorkoutAnalyticsEngine.flameTierForStreak(
                                        event.currentStreakDays,
                                        true
                                    ),
                                    ignitionBurstSeed = replaySeed + 1,
                                    reducedMotion = reducedMotion,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$animatedStreak DAY STREAK",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    color = NexusOffWhite
                                )
                            }

                            Spacer(Modifier.height(4.dp))
                            NexusTypography.MonoLabel(
                                text = "BEST STREAK: ${event.longestStreakDays} DAYS • NEXT MILESTONE: ${event.nextMilestoneDays}D",
                                color = NexusGold
                            )

                            Spacer(Modifier.height(10.dp))

                            // Rolling 7-Day Activity Strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                event.last7Days.forEach { cell ->
                                    DayStreakPill(
                                        cell = cell,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { milestoneProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp),
                                color = templateTheme.accent,
                                trackColor = NexusOffWhite.copy(alpha = 0.2f)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (daysToMilestone == 0) {
                                    "Milestone reached! Every steady day builds lasting momentum."
                                } else {
                                    "$daysToMilestone more active ${if (daysToMilestone == 1) "day" else "days"} to unlock your ${event.nextMilestoneDays}-day streak milestone."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusCream.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Optional Rank Ascended callout when session also unlocked a new rank
                    if (!event.newRankName.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RectangleShape,
                            color = NexusGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NexusGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Rank Up",
                                    tint = NexusGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "RANK ASCENDED: ${event.newRankName.uppercase()}!",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NexusGold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Spacer(Modifier.height(12.dp))

                    NexusButton(
                        text = "Keep Momentum",
                        onClick = onDismiss,
                        variant = NexusButtonVariant.Primary,
                        fullWidth = true,
                        shape = RectangleShape,
                        testTag = "dismiss_workout_celebration_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun DayStreakPill(
    cell: DayStreakCell,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        cell.active && cell.isToday -> NexusHotRed
        cell.active -> NexusSage
        cell.isToday -> NexusGold.copy(alpha = 0.22f)
        else -> NexusDarkLoam
    }
    val borderColor = when {
        cell.isToday -> NexusGold
        cell.active -> NexusSage
        else -> NexusOffWhite.copy(alpha = 0.18f)
    }
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = cell.shortLabel.take(2),
                style = MaterialTheme.typography.labelSmall,
                color = if (cell.active) NexusOffWhite else NexusCream.copy(alpha = 0.7f),
                fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(Modifier.height(2.dp))
            if (cell.active) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "${cell.shortLabel} completed",
                    tint = NexusOffWhite,
                    modifier = Modifier.size(12.dp)
                )
            } else {
                Text(
                    text = if (cell.isToday) "•" else "-",
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusCream.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * Compact Dashboard Daily Streak Strip showing live streak count, best streak,
 * and 7-day cadence. Tapping when today's workout is logged replays the Lottie celebration.
 */
@Composable
fun DailyStreakBannerCard(
    streak: DailyStreakSummary,
    onReplayCelebration: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (streak.trainedToday) Modifier.clickable(onClick = onReplayCelebration)
                else Modifier
            )
            .testTag("dashboard_daily_streak_card"),
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (streak.trainedToday) NexusHotRed else NexusGold.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedStreakFlameCanvas(
                        streakDays = streak.currentStreakDays,
                        activeToday = streak.trainedToday,
                        flameTier = streak.flameTier,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${streak.currentStreakDays} DAY STREAK",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (streak.trainedToday) {
                                "${streak.flameTier.label} • Tap to replay celebration"
                            } else {
                                "Best: ${streak.longestStreakDays} days • Check in or train to light today's flame"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                NexusTypography.MonoBadge(
                    text = "GOAL ${streak.nextMilestoneDays}D",
                    accentColor = NexusGold
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                streak.last7Days.forEach { cell ->
                    DayStreakPill(
                        cell = cell,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
