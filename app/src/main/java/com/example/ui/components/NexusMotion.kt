package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusOffWhite
import kotlinx.coroutines.delay

/**
 * Staggered spring reveal container for polished screen entrances.
 * Renders immediately without motion when [reducedMotion] is enabled.
 */
@Composable
fun AnimatedEntrance(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    if (reducedMotion) {
        Box(modifier = modifier) { content() }
        return
    }
    var visible by remember { mutableStateOf(delayMillis == 0) }
    LaunchedEffect(delayMillis) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { (it * 0.14f).toInt().coerceIn(14, 42) }
            )
    ) {
        content()
    }
}

/**
 * Isolated draw-phase animated AI core orb.
 * Keeps infinite animation scoped strictly to Canvas draw calls so parent screens
 * never recompose on every frame.
 */
@Composable
fun AiPulseOrb(
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    accentColor: Color = NexusHotRed,
    secondaryColor: Color = NexusGold,
    reducedMotion: Boolean = false
) {
    val transition = if (reducedMotion) null else rememberInfiniteTransition(label = "ai_orb")
    val pulse by if (transition != null) {
        transition.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (active) 780 else 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb_pulse"
        )
    } else {
        remember { mutableStateOf(0.92f) }
    }
    val rotation by if (transition != null) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (active) 1600 else 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_spin"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        // Outer ambient halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = if (active) 0.42f else 0.22f),
                    secondaryColor.copy(alpha = if (active) 0.14f else 0.06f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * pulse
            ),
            radius = radius * pulse,
            center = center
        )

        // Rotating precision energy arc
        val arcInset = radius * 0.2f
        val arcDiameter = (radius - arcInset) * 2f
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(accentColor, secondaryColor, accentColor.copy(alpha = 0.2f), accentColor)
            ),
            startAngle = rotation,
            sweepAngle = if (active) 250f else 170f,
            useCenter = false,
            topLeft = Offset(center.x - arcDiameter / 2f, center.y - arcDiameter / 2f),
            size = Size(arcDiameter, arcDiameter),
            style = Stroke(width = (radius * 0.11f).coerceAtLeast(2f), cap = StrokeCap.Round)
        )

        // Core nucleus
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NexusOffWhite, accentColor),
                center = center,
                radius = radius * 0.42f
            ),
            radius = radius * 0.34f * (0.9f + 0.1f * pulse),
            center = center
        )
    }
}

/**
 * Animated two-option segmented switcher with spring-sliding indicator pill and 48dp touch targets.
 */
@Composable
fun AnimatedSegmentedToggle(
    firstLabel: String,
    secondLabel: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = NexusHotRed,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    firstTestTag: String? = null,
    secondTestTag: String? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RectangleShape,
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val segmentWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = if (selectedIndex == 0) 0.dp else segmentWidth,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "segment_slide"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                val firstTextColor by animateColorAsState(
                    targetValue = if (selectedIndex == 0) NexusOffWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "seg_first_color"
                )
                val secondTextColor by animateColorAsState(
                    targetValue = if (selectedIndex == 1) NexusOffWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "seg_second_color"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (firstTestTag != null) Modifier.testTag(firstTestTag) else Modifier)
                        .clickable(role = Role.Tab) { onSelect(0) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = firstLabel.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = firstTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .then(if (secondTestTag != null) Modifier.testTag(secondTestTag) else Modifier)
                        .clickable(role = Role.Tab) { onSelect(1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = secondLabel.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = secondTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Smoothly animates integer telemetry counters (XP, streaks, sessions) when values change.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val displayed by if (reducedMotion) {
        remember(targetValue) { mutableStateOf(targetValue) }
    } else {
        animateIntAsState(
            targetValue = targetValue,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            label = "counter_anim"
        )
    }
    Text(
        text = "$displayed$suffix",
        style = style,
        color = color,
        modifier = modifier
    )
}

/**
 * Unique, character-themed 60–90 FPS GPU-accelerated Level-Up aura animation tailored to
 * the user's active Anime Protocol template ([com.example.ui.theme.LevelUpAuraStyle]).
 * Pauses automatically when [reducedMotion] is enabled.
 */
@Composable
fun CharacterLevelUpAuraCanvas(
    auraStyle: com.example.ui.theme.LevelUpAuraStyle,
    primaryAccent: Color,
    secondaryAccent: Color,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = if (reducedMotion) null else rememberInfiniteTransition(label = "levelup_aura")
    val phase by if (transition != null) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "aura_phase"
        )
    } else {
        remember { mutableStateOf(0.45f) }
    }
    val pulse by if (transition != null) {
        transition.animateFloat(
            initialValue = 0.84f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aura_pulse"
        )
    } else {
        remember { mutableStateOf(0.95f) }
    }

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val maxR = size.minDimension * 0.48f

        // Base radiant glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryAccent.copy(alpha = 0.38f),
                    secondaryAccent.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = maxR * pulse
            ),
            radius = maxR * pulse,
            center = Offset(cx, cy)
        )

        when (auraStyle) {
            com.example.ui.theme.LevelUpAuraStyle.SHADOW_MONARCH_RISE,
            com.example.ui.theme.LevelUpAuraStyle.CRIMSON_GHOUL_MIST,
            com.example.ui.theme.LevelUpAuraStyle.ANTI_MAGIC_VORTEX -> {
                // Rising dark shadow wisps + glowing monarch sigil ring
                for (i in 0 until 10) {
                    val norm = (phase + i * 0.1f) % 1f
                    val xOff = (kotlin.math.sin((i * 1.3 + phase * 6.28).toDouble()).toFloat()) * maxR * 0.68f
                    val yPos = size.height * (1.05f - norm * 1.15f)
                    val alpha = (1f - kotlin.math.abs(norm - 0.5f) * 2f).coerceIn(0f, 0.88f)
                    drawCircle(
                        color = if (i % 2 == 0) primaryAccent.copy(alpha = alpha) else secondaryAccent.copy(alpha = alpha),
                        radius = (5.5f + (1f - norm) * 8.5f),
                        center = Offset(cx + xOff, yPos)
                    )
                }
                drawCircle(
                    brush = Brush.sweepGradient(listOf(primaryAccent, secondaryAccent, NexusOffWhite, primaryAccent)),
                    radius = maxR * 0.72f * pulse,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.5f)
                )
            }

            com.example.ui.theme.LevelUpAuraStyle.LIGHTNING_SURGE,
            com.example.ui.theme.LevelUpAuraStyle.CHAINSAW_SPARK_ROAR,
            com.example.ui.theme.LevelUpAuraStyle.KARMA_SEAL_SURGE -> {
                // High-voltage branching energy bolts radiating outward
                for (b in 0 until 7) {
                    val angle = (b * (360f / 7f) + phase * 360f) * (kotlin.math.PI / 180.0)
                    val r1 = maxR * 0.24f
                    val r2 = maxR * 0.58f
                    val r3 = maxR * 0.94f
                    val jitter = if ((b + (phase * 10).toInt()) % 2 == 0) 0.19 else -0.19
                    val p0 = Offset(cx + (kotlin.math.cos(angle) * r1).toFloat(), cy + (kotlin.math.sin(angle) * r1).toFloat())
                    val p1 = Offset(cx + (kotlin.math.cos(angle + jitter) * r2).toFloat(), cy + (kotlin.math.sin(angle + jitter) * r2).toFloat())
                    val p2 = Offset(cx + (kotlin.math.cos(angle - jitter * 0.6) * r3).toFloat(), cy + (kotlin.math.sin(angle - jitter * 0.6) * r3).toFloat())
                    drawLine(secondaryAccent.copy(alpha = 0.92f), p0, p1, strokeWidth = 3.2f, cap = StrokeCap.Round)
                    drawLine(primaryAccent.copy(alpha = 0.86f), p1, p2, strokeWidth = 2.4f, cap = StrokeCap.Round)
                }
            }

            com.example.ui.theme.LevelUpAuraStyle.FLAME_AURA_BURST,
            com.example.ui.theme.LevelUpAuraStyle.KI_SUPER_FLARE,
            com.example.ui.theme.LevelUpAuraStyle.HERO_LIMIT_BREAK,
            com.example.ui.theme.LevelUpAuraStyle.DRAGON_SIN_FLARE -> {
                // Expanding burst shockwaves + blazing rising Ki/flame embers
                for (ring in 0 until 3) {
                    val t = (phase + ring * 0.33f) % 1f
                    drawCircle(
                        color = primaryAccent.copy(alpha = (1f - t) * 0.78f),
                        radius = maxR * (0.24f + t * 0.76f),
                        center = Offset(cx, cy),
                        style = Stroke(width = (5f * (1f - t)).coerceAtLeast(1.5f))
                    )
                }
                for (s in 0 until 12) {
                    val t = (phase * 1.4f + s * 0.083f) % 1f
                    val ang = s * 0.523f
                    val sx = cx + kotlin.math.cos(ang.toDouble()).toFloat() * maxR * 0.64f * t
                    val sy = cy - t * maxR * 0.88f + 16f
                    drawCircle(
                        color = secondaryAccent.copy(alpha = (1f - t) * 0.92f),
                        radius = (5f * (1f - t) + 2f),
                        center = Offset(sx, sy)
                    )
                }
            }

            com.example.ui.theme.LevelUpAuraStyle.SOUL_REAPER_SLASH,
            com.example.ui.theme.LevelUpAuraStyle.SCOUT_BLADE_WIND,
            com.example.ui.theme.LevelUpAuraStyle.BREATHING_SLASH_FLOW -> {
                // Sweeping diagonal crescent blade arcs + swift wind ribbons
                for (arc in 0 until 3) {
                    val startAng = phase * 360f + arc * 120f
                    val arcR = maxR * (0.48f + arc * 0.16f)
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Color.Transparent, primaryAccent, secondaryAccent, NexusOffWhite)),
                        startAngle = startAng,
                        sweepAngle = 115f,
                        useCenter = false,
                        topLeft = Offset(cx - arcR, cy - arcR),
                        size = Size(arcR * 2f, arcR * 2f),
                        style = Stroke(width = 4.2f - arc * 0.8f, cap = StrokeCap.Round)
                    )
                }
            }

            com.example.ui.theme.LevelUpAuraStyle.CURSED_DOMAIN_VORTEX,
            com.example.ui.theme.LevelUpAuraStyle.CHAKRA_SPIRAL_SURGE,
            com.example.ui.theme.LevelUpAuraStyle.OCEAN_ADVENTURE_WAVE,
            com.example.ui.theme.LevelUpAuraStyle.NEN_FOREST_PULSE,
            com.example.ui.theme.LevelUpAuraStyle.TACTICIAN_SCALES,
            com.example.ui.theme.LevelUpAuraStyle.SCIENCE_MATRIX,
            com.example.ui.theme.LevelUpAuraStyle.PSYCHIC_DISTORTION,
            com.example.ui.theme.LevelUpAuraStyle.ENERGY_SHOCKWAVE -> {
                // Concentric precision domain/chakra rings + orbiting energy satellites
                for (r in 0 until 3) {
                    val wave = (phase + r * 0.33f) % 1f
                    drawCircle(
                        color = primaryAccent.copy(alpha = (1f - wave) * 0.75f),
                        radius = maxR * (0.28f + wave * 0.70f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.8f)
                    )
                }
                for (n in 0 until 6) {
                    val theta = (phase * 360f + n * 60f) * (kotlin.math.PI / 180.0)
                    val nx = cx + (kotlin.math.cos(theta) * maxR * 0.70f).toFloat()
                    val ny = cy + (kotlin.math.sin(theta) * maxR * 0.38f).toFloat()
                    drawCircle(
                        color = if (n % 2 == 0) secondaryAccent else NexusOffWhite,
                        radius = 5.2f,
                        center = Offset(nx, ny)
                    )
                }
            }
        }
    }
}

/**
 * Lightweight, low-draw-call 3D perspective faceted XP Core / Rank Badge.
 * Rotates smoothly on GPU Canvas at 60–90 FPS, tinted by the active Anime Protocol theme,
 * and pauses automatically when [reducedMotion] is active.
 */
@Composable
fun Interactive3DRankCoreBadge(
    templateTheme: com.example.ui.theme.TemplateVisualTheme,
    reducedMotion: Boolean = false,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val transition = if (reducedMotion) null else rememberInfiniteTransition(label = "rank_3d_core")
    val yaw by if (transition != null) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "core_yaw"
        )
    } else {
        remember { mutableStateOf(28f) }
    }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = this.size.minDimension * 0.34f
        val rad = yaw * (kotlin.math.PI / 180.0)
        val cosY = kotlin.math.cos(rad).toFloat()
        val sinY = kotlin.math.sin(rad).toFloat()

        // Outer ambient protocol aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    templateTheme.accent.copy(alpha = 0.32f),
                    templateTheme.secondaryAccent.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r * 1.48f
            ),
            radius = r * 1.48f,
            center = Offset(cx, cy)
        )

        // 3D Octahedron vertices projected with crisp perspective
        val top = Offset(cx, cy - r * 1.15f)
        val bottom = Offset(cx, cy + r * 1.15f)
        val ringPts = listOf(
            Pair(cosY, sinY),
            Pair(-sinY, cosY),
            Pair(-cosY, -sinY),
            Pair(sinY, -cosY)
        ).map { (rx, rz) ->
            val persp = 1f / (2.4f - rz * 0.55f) * 2.15f
            Offset(cx + rx * r * persp, cy + rz * r * 0.32f * persp)
        }

        // Draw front/back translucent crystal facets & crisp wireframe edges
        val edges = buildList {
            for (i in 0 until 4) {
                val p = ringPts[i]
                val next = ringPts[(i + 1) % 4]
                add(top to p)
                add(bottom to p)
                add(p to next)
            }
        }
        edges.forEachIndexed { idx, (a, b) ->
            drawLine(
                color = if (idx % 3 == 0) templateTheme.accent else templateTheme.secondaryAccent.copy(alpha = 0.85f),
                start = a,
                end = b,
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }
        // Center glowing core spark
        drawCircle(
            color = NexusOffWhite,
            radius = r * 0.22f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = templateTheme.accent,
            radius = r * 0.13f,
            center = Offset(cx, cy)
        )
    }
}

