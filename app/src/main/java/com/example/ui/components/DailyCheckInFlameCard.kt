package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyStreakSummary
import com.example.data.DayStreakCell
import com.example.data.StreakFlameTier
import com.example.data.TrainingSessionTemplate
import com.example.data.UserProfile
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.i18n.LocalStrings
import com.example.ui.theme.NexusCream
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusViolet
import kotlin.math.PI
import kotlin.math.sin

/**
 * Multi-layered procedural Compose Canvas Flame animation whose height, color spectrum,
 * heat aura, and rising ember sparks dynamically intensify with the user's daily streak.
 * Supports ignition flare bursts on check-in and respects accessibility [reducedMotion].
 */
@Composable
fun AnimatedStreakFlameCanvas(
    streakDays: Int,
    activeToday: Boolean,
    flameTier: StreakFlameTier = StreakFlameTier.EMBER,
    ignitionBurstSeed: Int = 0,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = if (reducedMotion) null else rememberInfiniteTransition(label = "streak_flame_loop")
    val flickerState = infinite?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_flicker"
    )
    val swayState = infinite?.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_sway"
    )
    val emberState = infinite?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_rise"
    )

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(ignitionBurstSeed) {
        if (ignitionBurstSeed > 0 && !reducedMotion) {
            burstProgress.snapTo(1f)
            burstProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
        }
    }

    val isLit = activeToday || streakDays > 0
    val outerColor = when {
        !isLit -> Color(0xFF47434A)
        flameTier == StreakFlameTier.CELESTIAL -> NexusViolet
        flameTier == StreakFlameTier.INFERNO -> Color(0xFFD62828)
        else -> NexusHotRed
    }
    val midColor = when {
        !isLit -> Color(0xFF6B5B53)
        flameTier == StreakFlameTier.CELESTIAL -> NexusSky
        flameTier == StreakFlameTier.INFERNO -> Color(0xFFFF6B2B)
        else -> Color(0xFFFF7A29)
    }
    val coreColor = when {
        !isLit -> Color(0xFF9C8472)
        flameTier == StreakFlameTier.CELESTIAL -> Color(0xFFFFF8E1)
        else -> NexusGold
    }
    val outerPath = remember { Path() }
    val leftTongue = remember { Path() }
    val rightTongue = remember { Path() }
    val midPath = remember { Path() }
    val corePath = remember { Path() }

    Canvas(
        modifier = modifier
            .semantics {
                contentDescription = "Animated streak flame: $streakDays day streak, ${flameTier.label}"
            }
            .testTag("animated_streak_flame_canvas")
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val liveFlicker = flickerState?.value ?: 0.5f
        val liveSway = swayState?.value ?: 0f
        val liveEmber = emberState?.value ?: 0.35f
        val burst = burstProgress.value
        val cx = w * 0.5f
        val baseY = h * 0.88f

        // Intensity scale grows smoothly with streak tier
        val tierScale = when (flameTier) {
            StreakFlameTier.EMBER -> if (isLit) 0.72f else 0.52f
            StreakFlameTier.IGNITED -> 0.78f
            StreakFlameTier.BLAZING -> 0.88f
            StreakFlameTier.INFERNO -> 0.96f
            StreakFlameTier.CELESTIAL -> 1.04f
        } + burst * 0.22f

        // 1. Heat aura radial glow behind flame
        val auraRadius = (minOf(w, h) * (0.42f + (if (isLit) 0.12f * liveFlicker else 0f) + burst * 0.24f))
            .coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    outerColor.copy(alpha = if (isLit) 0.42f + burst * 0.35f else 0.14f),
                    midColor.copy(alpha = if (isLit) 0.18f else 0.04f),
                    Color.Transparent
                ),
                center = Offset(cx, baseY - h * 0.34f),
                radius = auraRadius
            ),
            center = Offset(cx, baseY - h * 0.34f),
            radius = auraRadius
        )

        // Ignition shockwave ring when user just checked in
        if (burst > 0.02f) {
            val ringR = minOf(w, h) * (0.24f + (1f - burst) * 0.42f)
            drawCircle(
                color = NexusGold.copy(alpha = burst * 0.85f),
                radius = ringR,
                center = Offset(cx, baseY - h * 0.32f),
                style = Stroke(width = (2.5f * burst).dp.toPx())
            )
        }

        // Base ember coal bed
        drawOval(
            color = outerColor.copy(alpha = if (isLit) 0.45f else 0.22f),
            topLeft = Offset(cx - w * 0.28f, baseY - h * 0.05f),
            size = Size(w * 0.56f, h * 0.10f)
        )

        val flameHeight = h * 0.70f * tierScale * (0.94f + liveFlicker * 0.08f)
        val flameHalfW = w * 0.32f * tierScale.coerceAtMost(1.06f)
        val tipSwayX = liveSway * w * 0.07f

        // 2. Outer Flame Tongue
        outerPath.reset()
        outerPath.apply {
            moveTo(cx, baseY)
            cubicTo(
                cx - flameHalfW * 1.15f, baseY - flameHeight * 0.18f,
                cx - flameHalfW * 0.92f, baseY - flameHeight * 0.62f,
                cx + tipSwayX, baseY - flameHeight
            )
            cubicTo(
                cx + flameHalfW * 0.42f, baseY - flameHeight * 0.68f,
                cx + flameHalfW * 1.15f, baseY - flameHeight * 0.28f,
                cx, baseY
            )
            close()
        }
        drawPath(
            path = outerPath,
            brush = Brush.verticalGradient(
                colors = listOf(midColor, outerColor),
                startY = baseY - flameHeight,
                endY = baseY
            )
        )

        // Side flickering tongues for Blazing / Inferno / Celestial streaks
        if (isLit && flameTier.intensityLevel >= 2) {
            leftTongue.reset()
            leftTongue.apply {
                moveTo(cx - flameHalfW * 0.35f, baseY - flameHeight * 0.12f)
                quadraticTo(
                    cx - flameHalfW * 1.18f, baseY - flameHeight * 0.48f,
                    cx - flameHalfW * 0.65f - tipSwayX * 0.6f, baseY - flameHeight * (0.72f + liveFlicker * 0.10f)
                )
                quadraticTo(
                    cx - flameHalfW * 0.35f, baseY - flameHeight * 0.42f,
                    cx - flameHalfW * 0.10f, baseY - flameHeight * 0.15f
                )
                close()
            }
            rightTongue.reset()
            rightTongue.apply {
                moveTo(cx + flameHalfW * 0.35f, baseY - flameHeight * 0.12f)
                quadraticTo(
                    cx + flameHalfW * 1.15f, baseY - flameHeight * 0.45f,
                    cx + flameHalfW * 0.68f + tipSwayX * 0.5f, baseY - flameHeight * (0.68f + (1f - liveFlicker) * 0.12f)
                )
                quadraticTo(
                    cx + flameHalfW * 0.35f, baseY - flameHeight * 0.40f,
                    cx + flameHalfW * 0.10f, baseY - flameHeight * 0.15f
                )
                close()
            }
            drawPath(leftTongue, color = outerColor.copy(alpha = 0.85f))
            drawPath(rightTongue, color = midColor.copy(alpha = 0.85f))
        }

        // 3. Middle Radiant Flame Tongue
        val midH = flameHeight * 0.72f
        val midHalfW = flameHalfW * 0.65f
        midPath.reset()
        midPath.apply {
            moveTo(cx, baseY - h * 0.02f)
            cubicTo(
                cx - midHalfW * 1.05f, baseY - midH * 0.22f,
                cx - midHalfW * 0.70f, baseY - midH * 0.68f,
                cx - tipSwayX * 0.5f, baseY - midH
            )
            cubicTo(
                cx + midHalfW * 0.65f, baseY - midH * 0.62f,
                cx + midHalfW * 1.05f, baseY - midH * 0.22f,
                cx, baseY - h * 0.02f
            )
            close()
        }
        drawPath(
            path = midPath,
            brush = Brush.verticalGradient(
                colors = listOf(coreColor, midColor),
                startY = baseY - midH,
                endY = baseY
            )
        )

        // 4. Incandescent Inner Core
        val coreH = flameHeight * 0.42f
        val coreHalfW = flameHalfW * 0.34f
        corePath.reset()
        corePath.apply {
            moveTo(cx, baseY - h * 0.03f)
            cubicTo(
                cx - coreHalfW, baseY - coreH * 0.25f,
                cx - coreHalfW * 0.6f, baseY - coreH * 0.75f,
                cx + tipSwayX * 0.25f, baseY - coreH
            )
            cubicTo(
                cx + coreHalfW * 0.6f, baseY - coreH * 0.75f,
                cx + coreHalfW, baseY - coreH * 0.25f,
                cx, baseY - h * 0.03f
            )
            close()
        }
        drawPath(
            path = corePath,
            color = if (isLit) Color(0xFFFFFDF8) else coreColor.copy(alpha = 0.6f)
        )

        // 5. Rising Glowing Ember Sparks
        val sparkCount = if (!isLit) 2 else (4 + flameTier.intensityLevel * 2)
        for (i in 0 until sparkCount) {
            val phase = (liveEmber + i * (1f / sparkCount)) % 1f
            val drift = sin((phase * 2.0 * PI + i * 1.7)).toFloat() * w * 0.20f
            val sx = cx + drift + ((i % 3) - 1) * w * 0.09f
            val sy = baseY - flameHeight * 0.28f - phase * h * 0.62f
            val alpha = ((1f - phase) * if (isLit) 0.92f else 0.35f).coerceIn(0f, 1f)
            val radius = ((1.4f + (i % 3) * 0.7f) * (1f - phase * 0.5f)).dp.toPx()
            drawCircle(
                color = if (i % 2 == 0) coreColor.copy(alpha = alpha) else outerColor.copy(alpha = alpha),
                radius = radius,
                center = Offset(sx, sy)
            )
        }
    }
}

/**
 * Unified Daily Check-In & Streak Flame card combining a live procedural Flame animation,
 * consecutive streak tracker, 7-day cadence strip, and 1-tap energy check-in (+15 XP daily ignition).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyCheckInFlameCard(
    profile: UserProfile,
    streak: DailyStreakSummary,
    suggestedSession: TrainingSessionTemplate,
    onCheckIn: (String) -> Unit,
    onSkipCheckIn: () -> Unit,
    onReplayCelebration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    var selectedEnergy by remember(profile.dailyCheckIn) {
        mutableStateOf(profile.dailyCheckIn.ifBlank { "steady" })
    }
    var ignitionSeed by remember { mutableIntStateOf(0) }

    val animatedStreakCount by animateIntAsState(
        targetValue = streak.currentStreakDays,
        animationSpec = tween(durationMillis = if (profile.reducedMotion) 0 else 550),
        label = "checkin_streak_count"
    )
    val milestoneProgress by animateFloatAsState(
        targetValue = (streak.currentStreakDays.toFloat() / streak.nextMilestoneDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "checkin_milestone_progress"
    )
    val frameAccent by animateColorAsState(
        targetValue = when {
            streak.flameTier == StreakFlameTier.CELESTIAL -> NexusViolet
            streak.trainedToday -> NexusHotRed
            else -> NexusGold
        },
        label = "flame_frame_accent"
    )

    val daysToMilestone = (streak.nextMilestoneDays - streak.currentStreakDays).coerceAtLeast(0)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_daily_streak_card"),
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, frameAccent)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Dark Editorial Flame Showcase Stage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusInk)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .background(NexusDarkLoam)
                        .clickable {
                            RpgFeedbackManager.trigger(context, RpgFeedbackEvent.DAILY_CHECK_IN)
                            ignitionSeed += 1
                            if (streak.trainedToday) onReplayCelebration()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedStreakFlameCanvas(
                        streakDays = streak.currentStreakDays,
                        activeToday = streak.trainedToday,
                        flameTier = streak.flameTier,
                        ignitionBurstSeed = ignitionSeed,
                        reducedMotion = profile.reducedMotion,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = streak.flameTier.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (streak.trainedToday) NexusGold else NexusCream.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Surface(
                            shape = RectangleShape,
                            color = frameAccent.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, frameAccent)
                        ) {
                            Text(
                                text = "GOAL ${streak.nextMilestoneDays}D",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusOffWhite,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$animatedStreakCount DAY STREAK",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NexusOffWhite,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = when {
                            streak.checkedInToday && streak.workoutLoggedToday ->
                                "Check-in & workout complete today • Best: ${streak.longestStreakDays}d"
                            streak.checkedInToday ->
                                "Checked in today! Flame is lit • Best: ${streak.longestStreakDays}d"
                            streak.workoutLoggedToday ->
                                "Workout logged today! Add your energy check-in for +15 XP"
                            streak.currentStreakDays > 0 ->
                                "Check in or train today to keep your ${streak.currentStreakDays}-day flame burning!"
                            else ->
                                "Best: ${streak.longestStreakDays}d • Check in now to ignite Day 1!"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusCream.copy(alpha = 0.85f)
                    )

                    Spacer(Modifier.height(8.dp))
                    // Milestone Flame Heat Meter
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    ) {
                        drawRect(color = NexusOffWhite.copy(alpha = 0.16f), size = size)
                        val w = size.width * milestoneProgress.coerceIn(0f, 1f)
                        if (w > 0f) {
                            drawRect(
                                brush = Brush.horizontalGradient(listOf(NexusHotRed, NexusGold)),
                                size = Size(w, size.height)
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (daysToMilestone == 0) {
                            "Milestone unlocked! Keep the flame burning."
                        } else {
                            "$daysToMilestone more ${if (daysToMilestone == 1) "day" else "days"} to ${streak.nextMilestoneDays}-day milestone"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = NexusGold
                    )
                }
            }

            // 2. Daily Status + 30-Day Active + Milestone Badges + Rolling 7-Day Flame Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RectangleShape,
                        color = if (streak.workoutLoggedToday) NexusSage.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            1.dp,
                            if (streak.workoutLoggedToday) NexusSage else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (streak.workoutLoggedToday) Icons.Default.CheckCircle else Icons.Default.Bolt,
                                contentDescription = null,
                                tint = if (streak.workoutLoggedToday) NexusSage else NexusGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (streak.workoutLoggedToday) "Workout Done Today" else "Ready to Train",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (streak.workoutLoggedToday) NexusSage else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RectangleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "30D: ${streak.activeDaysLast30}d",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "BEST: ${streak.longestStreakDays}d",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NexusGold
                            )
                        }
                    }
                }

                // Streak Milestone Badges (3d / 7d / 14d / 30d / 60d / 100d)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val milestones = listOf(3, 7, 14, 30, 60, 100)
                    milestones.forEach { m ->
                        val unlocked = m in streak.unlockedMilestones || streak.longestStreakDays >= m
                        val isNext = !unlocked && m == streak.nextMilestoneDays
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RectangleShape,
                            color = when {
                                unlocked -> NexusGold.copy(alpha = 0.22f)
                                isNext -> NexusHotRed.copy(alpha = 0.12f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    unlocked -> NexusGold
                                    isNext -> NexusHotRed.copy(alpha = 0.7f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                }
                            )
                        ) {
                            Text(
                                text = "${m}d",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (unlocked || isNext) FontWeight.ExtraBold else FontWeight.Medium,
                                color = when {
                                    unlocked -> NexusGold
                                    isNext -> NexusHotRed
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(vertical = 4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    streak.last7Days.forEach { cell ->
                        FlameDayCell(cell = cell, modifier = Modifier.weight(1f))
                    }
                }

                // Daily Check-In Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.dailyCheckInTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = onSkipCheckIn,
                        modifier = Modifier.testTag("checkin_skip_button")
                    ) {
                        Text(strings.skipCheckIn)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = listOf(
                        "steady" to strings.checkInSteady,
                        "low_energy" to strings.checkInLowEnergy,
                        "gentle" to strings.checkInGentle,
                        "rest" to strings.checkInRest
                    )
                    options.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedEnergy == key,
                            onClick = {
                                RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                                selectedEnergy = key
                                if (streak.checkedInToday) {
                                    onCheckIn(key)
                                }
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("checkin_$key")
                        )
                    }
                }

                // Primary Ignite Flame / Checked-In Action Bar
                if (!streak.checkedInToday) {
                    Button(
                        onClick = {
                            RpgFeedbackManager.trigger(context, RpgFeedbackEvent.DAILY_CHECK_IN)
                            ignitionSeed += 1
                            onCheckIn(selectedEnergy)
                        },
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("daily_checkin_ignite_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Check In & Light Today's Flame (+15 XP)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RectangleShape,
                        color = NexusSage.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NexusSage)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Checked in today",
                                    tint = NexusSage,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Today's Check-In Complete • Flame Lit!",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NexusSage
                                )
                            }
                            TextButton(
                                onClick = {
                                    RpgFeedbackManager.trigger(context, RpgFeedbackEvent.DAILY_CHECK_IN)
                                    ignitionSeed += 1
                                    onReplayCelebration()
                                },
                                modifier = Modifier.testTag("daily_checkin_replay_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = "Replay celebration",
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Celebrate", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Contextual zero-guilt rest / suggested session note
                if (profile.dailyCheckIn == "rest" || selectedEnergy == "rest") {
                    Surface(
                        shape = RectangleShape,
                        color = NexusSky.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NexusSky.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Nightlight, contentDescription = "Rest day", tint = NexusSky)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.restRecommendationNote,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = NexusGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Today's general suggestion: ${suggestedSession.title} (${suggestedSession.durationMin} min)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlameDayCell(
    cell: DayStreakCell,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        cell.active && cell.isToday -> NexusHotRed
        cell.active -> NexusSage
        cell.isToday -> NexusGold.copy(alpha = 0.18f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val borderColor = when {
        cell.isToday -> NexusGold
        cell.active -> NexusSage
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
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
                color = if (cell.active) NexusOffWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(Modifier.height(2.dp))
            if (cell.active) {
                Icon(
                    imageVector = if (cell.isToday) Icons.Default.LocalFireDepartment else Icons.Default.Check,
                    contentDescription = "${cell.shortLabel} flame active",
                    tint = NexusOffWhite,
                    modifier = Modifier.size(13.dp)
                )
            } else {
                Text(
                    text = if (cell.isToday) "•" else "-",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            }
        }
    }
}
