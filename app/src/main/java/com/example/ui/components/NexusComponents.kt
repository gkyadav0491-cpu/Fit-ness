package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RankSystem
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.i18n.LocalStrings
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.LevelUpEvent
import kotlinx.coroutines.launch

@Composable
fun EditorialSectionHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            NexusTypography.MonoLabel(
                text = eyebrow,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(2.dp))
            NexusTypography.Headline(
                text = title,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (action != null) {
            Spacer(Modifier.width(8.dp))
            action()
        }
    }
}

@Composable
fun SafetyCharterNotice(modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    NexusCard(
        modifier = modifier,
        variant = NexusCardVariant.Tonal,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.HealthAndSafety,
                contentDescription = "Wellness safety information",
                tint = NexusTheme.colors.rpgSage,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            NexusTypography.Body(
                text = strings.safetyBannerText,
                small = true,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RankProgressStrip(
    totalXp: Int,
    language: String,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val rank = RankSystem.rankForXp(totalXp)
    val nextRank = RankSystem.nextRankForXp(totalXp)
    val progress = RankSystem.progressToNext(totalXp).coerceIn(0f, 1f)
    val templateTheme = NexusTheme.templateTheme

    NexusCard(
        modifier = modifier,
        variant = NexusCardVariant.Default,
        accentColor = templateTheme.accent,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Interactive3DRankCoreBadge(
                    templateTheme = templateTheme,
                    reducedMotion = reducedMotion,
                    size = 52.dp,
                    modifier = Modifier.testTag("rank_3d_core_badge")
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    NexusTypography.MonoLabel(
                        text = "${templateTheme.rankTitlePrefix.uppercase()} • ${templateTheme.auraName.uppercase()}",
                        color = templateTheme.accent
                    )
                    NexusTypography.Title(
                        text = if (language == "hi") rank.nameHi else rank.name.uppercase(),
                        fontWeight = FontWeight.ExtraBold
                    )
                    NexusTypography.MonoLabel(
                        text = rank.badgeTitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        uppercase = false
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            NexusTypography.MonoBadge(
                text = "$totalXp XP",
                accentColor = templateTheme.accent
            )
        }
        Spacer(Modifier.height(12.dp))
        // Dynamic per-template gradient XP progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(NexusTheme.colors.xpTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress.coerceAtLeast(0.03f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(templateTheme.accent, templateTheme.secondaryAccent)
                        )
                    )
            )
        }
        Spacer(Modifier.height(8.dp))
        NexusTypography.MonoLabel(
            text = if (nextRank != null) {
                "Next tier: ${nextRank.name} (${nextRank.minXp - totalXp} XP to go)"
            } else {
                "Maximum fictional rank achieved — Fit Ness Monarch Tier"
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            uppercase = false
        )
    }
}

@Composable
fun CategoryPill(
    category: String,
    modifier: Modifier = Modifier
) {
    NexusTypography.MonoBadge(
        text = category,
        accentColor = categoryAccentColor(category),
        modifier = modifier
    )
}

fun categoryAccentColor(category: String): Color = when (category.lowercase()) {
    "yoga" -> NexusSage
    "fitness" -> NexusHotRed
    "endurance" -> NexusGold
    "recovery", "rest" -> NexusSky
    else -> NexusHotRed
}

/**
 * Cinematic Bottom-to-Top Level-Up Dialog triggered strictly on genuine XP level or rank progression.
 * Launches smoothly upward from the bottom of the screen with rising glowing arrow trails,
 * an ascending energy beam, spring physics, and synchronized RPG level-up sound + haptic crescendo.
 */
@Composable
fun LevelUpDialog(
    newRankName: String = "",
    event: LevelUpEvent? = null,
    heroPosterRes: Int = 0,
    reducedMotion: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val templateTheme = NexusTheme.templateTheme
    val riseProgress = remember { Animatable(if (reducedMotion) 0f else 1f) }
    val arrowLaunchProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "level_up_arrow_loop")
    val arrowLoopPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrow_loop_phase"
    )
    val arrowPulseLift by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_pulse_lift"
    )

    LaunchedEffect(Unit) {
        RpgFeedbackManager.trigger(context, RpgFeedbackEvent.LEVEL_UP)
        if (!reducedMotion) {
            launch {
                arrowLaunchProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
                )
            }
            riseProgress.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val effectiveRank = event?.newRankName?.takeIf { it.isNotBlank() } ?: newRankName
    val showLevelTransition = event != null && event.newLevel > event.previousLevel

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Full-screen bottom-to-top rising arrows & energy surge behind the ascending dialog card
            RisingLevelUpArrowsCanvas(
                launchProgress = arrowLaunchProgress.value,
                loopPhase = if (reducedMotion) 0.5f else arrowLoopPhase,
                primaryAccent = templateTheme.accent,
                secondaryAccent = templateTheme.tertiaryGlow,
                goldAccent = NexusGold,
                reducedMotion = reducedMotion,
                modifier = Modifier
                    .matchParentSize()
                    .testTag("level_up_rising_arrows_canvas")
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val t = riseProgress.value
                        translationY = t * 640f
                        alpha = (1f - t * 0.72f).coerceIn(0f, 1f)
                        scaleX = 0.92f + (1f - t) * 0.08f
                        scaleY = 0.92f + (1f - t) * 0.08f
                    }
                    .testTag("level_up_dialog"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, templateTheme.accent)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Anime World Stage Header with Particle/Energy Aura, Rising Chevrons & Hero Artwork
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(templateTheme.stageDarkBg, templateTheme.stageMidBg)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CharacterLevelUpAuraCanvas(
                            auraStyle = templateTheme.auraStyle,
                            primaryAccent = templateTheme.accent,
                            secondaryAccent = templateTheme.tertiaryGlow,
                            reducedMotion = reducedMotion,
                            modifier = Modifier
                                .matchParentSize()
                                .testTag("level_up_aura_canvas")
                        )
                        // Subtle rising arrow overlay inside stage header
                        StageRisingChevronsCanvas(
                            loopPhase = if (reducedMotion) 0.45f else arrowLoopPhase,
                            accent = templateTheme.tertiaryGlow,
                            goldAccent = NexusGold,
                            modifier = Modifier.matchParentSize()
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Top glowing "LEVEL UP" upward arrow badge
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NexusGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.85f)),
                                modifier = Modifier.graphicsLayer {
                                    translationY = if (reducedMotion) 0f else arrowPulseLift * 0.55f
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardDoubleArrowUp,
                                        contentDescription = "Rising level up arrow",
                                        tint = NexusGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "LEVEL UP",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = NexusGold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardDoubleArrowUp,
                                        contentDescription = null,
                                        tint = NexusGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (heroPosterRes != 0) {
                                    Surface(
                                        modifier = Modifier.size(76.dp),
                                        shape = CircleShape,
                                        color = templateTheme.stageDarkBg,
                                        border = BorderStroke(2.5.dp, templateTheme.tertiaryGlow)
                                    ) {
                                        Image(
                                            painter = painterResource(id = heroPosterRes),
                                            contentDescription = "${templateTheme.heroName} emblem",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Interactive3DRankCoreBadge(
                                    templateTheme = templateTheme,
                                    reducedMotion = reducedMotion,
                                    size = 82.dp
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = templateTheme.accent.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, templateTheme.tertiaryGlow)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Anime World Level Up",
                                        tint = templateTheme.tertiaryGlow,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${templateTheme.worldTitle.uppercase()} • ${templateTheme.auraName.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NexusOffWhite
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NexusTypography.MonoLabel(
                            text = "${templateTheme.franchiseName.uppercase()} • ${templateTheme.rankTitlePrefix.uppercase()}",
                            color = templateTheme.accent
                        )
                        Spacer(Modifier.height(6.dp))

                        if (showLevelTransition && event != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "LVL ${event.previousLevel}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = templateTheme.accent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.5.dp, templateTheme.accent),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .graphicsLayer {
                                            translationY = if (reducedMotion) 0f else arrowPulseLift
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardDoubleArrowUp,
                                            contentDescription = "Leveled up arrow",
                                            tint = templateTheme.accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = templateTheme.accent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = NexusGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "LVL ${event.newLevel}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = NexusOffWhite
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }

                        Text(
                            text = when {
                                showLevelTransition && effectiveRank.isNotBlank() ->
                                    "LEVEL UP! RANK ${effectiveRank.uppercase()}"
                                effectiveRank.isNotBlank() ->
                                    "RANK ASCENDED: ${effectiveRank.uppercase()}"
                                event != null ->
                                    "LEVEL ${event.newLevel} ACHIEVED!"
                                else -> "LEVEL UP!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(8.dp))

                        if (event != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NexusGold.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = null,
                                            tint = NexusGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "+${event.xpEarned} XP EARNED",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NexusGold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = templateTheme.accent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, templateTheme.accent.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = templateTheme.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${event.totalXp} TOTAL XP",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = templateTheme.accent
                                        )
                                    }
                                }
                            }
                            if (event.achievementTitle.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = event.achievementTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = templateTheme.accent,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        NexusTypography.Body(
                            text = "Real training consistency powered up your ${templateTheme.heroName} path in FIT NESS. Keep building momentum at your own pace!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                        NexusButton(
                            text = "Continue",
                            onClick = onDismiss,
                            size = NexusButtonSize.Compact,
                            fullWidth = true,
                            shape = RoundedCornerShape(12.dp),
                            testTag = "dismiss_level_up_button"
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-viewport bottom-to-top animated rising arrows & energy surge behind the Level-Up modal.
 * Sweeps a bold upward arrow beam from bottom to top on entry and continuously launches
 * glowing upward chevron arrows across staggered vertical lanes.
 */
@Composable
private fun RisingLevelUpArrowsCanvas(
    launchProgress: Float,
    loopPhase: Float,
    primaryAccent: Color,
    secondaryAccent: Color,
    goldAccent: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // 1. Primary bottom-to-top energy surge arrow beam on initial launch
        if (!reducedMotion && launchProgress < 0.99f) {
            val beamHeadY = h * (1.05f - launchProgress * 1.18f)
            val beamTailY = (beamHeadY + h * 0.36f).coerceAtMost(h)
            val beamAlpha = ((1f - launchProgress) * 0.85f).coerceIn(0f, 0.85f)
            val cx = w * 0.5f

            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        goldAccent.copy(alpha = beamAlpha),
                        primaryAccent.copy(alpha = beamAlpha * 0.65f),
                        Color.Transparent
                    ),
                    startY = beamHeadY,
                    endY = beamTailY
                ),
                start = Offset(cx, beamHeadY),
                end = Offset(cx, beamTailY),
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )

            // Large luminous upward spearhead chevron sweeping bottom -> top
            val headSize = 54f
            val spearPath = Path().apply {
                moveTo(cx - headSize, beamHeadY + headSize * 0.82f)
                lineTo(cx, beamHeadY)
                lineTo(cx + headSize, beamHeadY + headSize * 0.82f)
            }
            drawPath(
                path = spearPath,
                color = goldAccent.copy(alpha = beamAlpha),
                style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val trailChevron = Path().apply {
                moveTo(cx - headSize * 0.72f, beamHeadY + headSize * 1.38f)
                lineTo(cx, beamHeadY + headSize * 0.64f)
                lineTo(cx + headSize * 0.72f, beamHeadY + headSize * 1.38f)
            }
            drawPath(
                path = trailChevron,
                color = secondaryAccent.copy(alpha = beamAlpha * 0.8f),
                style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // 2. Staggered glowing rising arrows floating smoothly bottom -> top across 7 lanes
        val lanes = listOf(
            Triple(0.10f, 0.00f, 1.00f),
            Triple(0.24f, 0.34f, 0.82f),
            Triple(0.38f, 0.66f, 0.92f),
            Triple(0.50f, 0.16f, 1.25f),
            Triple(0.64f, 0.52f, 0.92f),
            Triple(0.78f, 0.80f, 0.84f),
            Triple(0.90f, 0.26f, 1.00f)
        )

        lanes.forEachIndexed { idx, (xFrac, phaseOffset, scale) ->
            val t = (loopPhase + phaseOffset) % 1f
            val cx = w * xFrac
            // Travel strictly from bottom (1.06 * h) up to top (-0.06 * h)
            val y = h * (1.06f - t * 1.12f)
            val fadeIn = (t / 0.18f).coerceIn(0f, 1f)
            val fadeOut = ((1f - t) / 0.24f).coerceIn(0f, 1f)
            val alpha = fadeIn * fadeOut * if (idx == 3) 0.72f else 0.52f
            if (alpha <= 0.01f) return@forEachIndexed

            val arrowColor = when (idx % 3) {
                0 -> goldAccent
                1 -> secondaryAccent
                else -> primaryAccent
            }

            val chevronW = 24f * scale
            val chevronH = 19f * scale
            val shaftLen = 48f * scale

            // Rising trail shaft
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(arrowColor.copy(alpha = alpha), Color.Transparent),
                    startY = y,
                    endY = y + shaftLen
                ),
                start = Offset(cx, y + 3f),
                end = Offset(cx, y + shaftLen),
                strokeWidth = 4.5f * scale,
                cap = StrokeCap.Round
            )

            // Primary upward arrow head
            val headPath = Path().apply {
                moveTo(cx - chevronW, y + chevronH)
                lineTo(cx, y)
                lineTo(cx + chevronW, y + chevronH)
            }
            drawPath(
                path = headPath,
                color = arrowColor.copy(alpha = alpha),
                style = Stroke(width = 5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Secondary trailing chevron directly underneath for unmistakable upward motion
            val subY = y + chevronH * 0.92f
            val subPath = Path().apply {
                moveTo(cx - chevronW * 0.72f, subY + chevronH * 0.72f)
                lineTo(cx, subY)
                lineTo(cx + chevronW * 0.72f, subY + chevronH * 0.72f)
            }
            drawPath(
                path = subPath,
                color = arrowColor.copy(alpha = alpha * 0.6f),
                style = Stroke(width = 3.5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Compact rising chevron stream inside the Level-Up hero stage header so upward arrow motion
 * remains crisp and visible behind the character portrait & 3D rank core.
 */
@Composable
private fun StageRisingChevronsCanvas(
    loopPhase: Float,
    accent: Color,
    goldAccent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val columns = listOf(0.14f to 0.0f, 0.28f to 0.45f, 0.72f to 0.25f, 0.86f to 0.70f)
        columns.forEachIndexed { idx, (xFrac, offset) ->
            val t = (loopPhase + offset) % 1f
            val cx = w * xFrac
            val y = h * (1.02f - t * 1.08f)
            val fade = (t / 0.22f).coerceIn(0f, 1f) * ((1f - t) / 0.25f).coerceIn(0f, 1f)
            val alpha = fade * 0.55f
            if (alpha <= 0.01f) return@forEachIndexed

            val color = if (idx % 2 == 0) goldAccent else accent
            val path = Path().apply {
                moveTo(cx - 14f, y + 11f)
                lineTo(cx, y)
                lineTo(cx + 14f, y + 11f)
            }
            drawPath(
                path = path,
                color = color.copy(alpha = alpha),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val path2 = Path().apply {
                moveTo(cx - 10f, y + 20f)
                lineTo(cx, y + 11f)
                lineTo(cx + 10f, y + 20f)
            }
            drawPath(
                path = path2,
                color = color.copy(alpha = alpha * 0.55f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
