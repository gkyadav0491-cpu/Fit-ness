package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.Exercise3DPose
import com.example.data.Exercise3DSpec
import com.example.data.Vec3
import com.example.ui.theme.Environment3DStyle
import com.example.ui.theme.NexusCream
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusTheme
import com.example.ui.theme.TemplateVisualTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal data class ProjectedPoint3D(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

private data class LimbDrawCmd(
    val a: ProjectedPoint3D,
    val b: ProjectedPoint3D,
    val radiusWorld: Float,
    val baseColor: Color,
    val highlightColor: Color,
    val highlight: Boolean
) {
    val avgDepth: Float get() = (a.depth + b.depth) * 0.5f
}

/**
 * Convenience wrapper delegating exercise models to the reusable [Nexus3DModelViewer],
 * gaining automatic GPU capability detection and lightweight 2D fallback support.
 */
@Composable
fun Interactive3DExerciseViewer(
    exercise: Exercise3DSpec,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 320.dp,
    reducedMotion: Boolean = false,
    showControls: Boolean = true
) {
    Nexus3DModelViewer(
        model = Nexus3DModelSource.Exercise(exercise),
        modifier = modifier,
        stageHeight = stageHeight,
        reducedMotion = reducedMotion,
        showControls = showControls
    )
}

/**
 * Real-time interactive 3D articulated humanoid exercise & yoga stage rendered inside
 * the user's active Anime Franchise 3D World Environment.
 * Supports 360° touch-drag orbit & pitch tilt, Zoom in/out, Front/Side/Back/ISO/Top presets,
 * Play/Pause, Slow-Mo (0.35x/0.5x/1x/1.5x), active-muscle highlighting, dynamic ground shadows,
 * volumetric 3-point rim lighting, and frame scrubbing.
 */
@Composable
internal fun Interactive3DExerciseStage(
    exercise: Exercise3DSpec,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 320.dp,
    reducedMotion: Boolean = false,
    showControls: Boolean = true
) {
    val worldTheme = NexusTheme.templateTheme

    var yawDeg by remember(exercise.id) { mutableFloatStateOf(exercise.defaultYawDeg) }
    var pitchDeg by remember(exercise.id) { mutableFloatStateOf(exercise.defaultPitchDeg) }
    var zoom by remember(exercise.id) { mutableFloatStateOf(1.0f) }
    var playing by remember(exercise.id) { mutableStateOf(!reducedMotion) }
    var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
    var phase by remember(exercise.id) { mutableFloatStateOf(0f) }
    var ambientClock by remember { mutableFloatStateOf(0f) }
    var repCount by remember(exercise.id) { mutableIntStateOf(0) }

    LaunchedEffect(exercise.id, playing, speedMultiplier, reducedMotion) {
        var lastNanos = 0L
        val cycleSeconds = if (exercise.isYogaPose) 3.4f else 2.5f
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                    if (!reducedMotion) {
                        ambientClock = (ambientClock + dt * 0.65f) % 1000f
                    }
                    if (playing) {
                        val next = phase + (dt * speedMultiplier / cycleSeconds)
                        if (next >= 1f) {
                            phase = next - 1f
                            repCount += 1
                        } else {
                            phase = next
                        }
                    }
                }
                lastNanos = now
            }
        }
    }

    val pose = remember(exercise.id, phase) { exercise.poseAt(phase) }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .testTag("exercise_3d_canvas_${exercise.id}"),
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
            color = worldTheme.stageDarkBg,
            border = BorderStroke(1.5.dp, worldTheme.accent.copy(alpha = 0.65f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(exercise.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            yawDeg = (yawDeg + dragAmount.x * 0.55f + 360f) % 360f
                            pitchDeg = (pitchDeg + dragAmount.y * 0.35f).coerceIn(-12f, 64f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawAnime3DWorldBackdrop(
                        worldTheme = worldTheme,
                        ambientClock = ambientClock,
                        yawDeg = yawDeg
                    )
                    draw3DExerciseScene(
                        pose = pose,
                        activeSegments = exercise.activeSegmentKeys,
                        worldTheme = worldTheme,
                        yawDeg = yawDeg,
                        pitchDeg = pitchDeg,
                        zoom = zoom,
                        phase = phase,
                        ambientClock = ambientClock
                    )
                }

                // Top-left active Anime World Stage pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = worldTheme.stageDarkBg.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, worldTheme.accent.copy(alpha = 0.85f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = "3D Anime World Stage",
                            tint = worldTheme.tertiaryGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        NexusTypography.MonoLabel(
                            text = "${worldTheme.worldTitle.uppercase()} • 360°",
                            color = NexusOffWhite
                        )
                    }
                }

                // Top-right Rep, Angle & Zoom readout
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = worldTheme.stageDarkBg.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, worldTheme.secondaryAccent.copy(alpha = 0.75f))
                ) {
                    NexusTypography.MonoLabel(
                        text = if (exercise.isYogaPose) {
                            "BREATH $repCount • ${yawDeg.toInt()}° • ${(zoom * 100).toInt()}%"
                        } else {
                            "REPS $repCount • ${yawDeg.toInt()}° • ${(zoom * 100).toInt()}%"
                        },
                        color = NexusGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                // Bottom-left active muscle indicator
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = worldTheme.stageDarkBg.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, worldTheme.stageGridColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(worldTheme.accent)
                        )
                        NexusTypography.MonoLabel(
                            text = "FOCUS: ${exercise.targetMuscles.take(2).joinToString(" + ")}",
                            color = NexusCream
                        )
                    }
                }

                // Bottom-right drag cue
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = worldTheme.stageDarkBg.copy(alpha = 0.78f)
                ) {
                    NexusTypography.MonoLabel(
                        text = "DRAG TO ORBIT",
                        color = NexusOffWhite.copy(alpha = 0.72f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (showControls) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Play/Pause + Slow-Mo Speed + Zoom + Reset row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            NexusButton(
                                text = if (playing) "Pause" else "Play",
                                onClick = { playing = !playing },
                                variant = NexusButtonVariant.Primary,
                                size = NexusButtonSize.Compact,
                                leadingIcon = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                shape = RectangleShape,
                                testTag = "exercise_3d_play_pause"
                            )
                            listOf(0.35f to "0.35x", 0.5f to "0.5x", 1.0f to "1x", 1.5f to "1.5x").forEach { (spd, label) ->
                                FilterChip(
                                    selected = abs(speedMultiplier - spd) < 0.01f,
                                    onClick = { speedMultiplier = spd },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("exercise_3d_speed_$label")
                                )
                            }
                        }
                    }

                    // Camera Angle Presets + Zoom + Reset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val presets = listOf(
                            Triple("ISO", exercise.defaultYawDeg, exercise.defaultPitchDeg),
                            Triple("FRONT", 0f, 10f),
                            Triple("SIDE", 90f, 12f),
                            Triple("BACK", 180f, 12f),
                            Triple("TOP", 35f, 46f)
                        )
                        presets.forEach { (label, pYaw, pPitch) ->
                            val yawDiff = abs(((yawDeg - pYaw + 540f) % 360f) - 180f)
                            FilterChip(
                                selected = yawDiff < 10f && abs(pitchDeg - pPitch) < 10f,
                                onClick = {
                                    yawDeg = pYaw
                                    pitchDeg = pPitch
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cam_preset_${label.lowercase()}")
                            )
                        }
                    }

                    // Zoom Controls + Form Scrubber
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { zoom = (zoom - 0.14f).coerceAtLeast(0.75f) },
                            modifier = Modifier.testTag("exercise_3d_zoom_out")
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out 3D model")
                        }
                        IconButton(
                            onClick = { zoom = (zoom + 0.14f).coerceAtMost(1.55f) },
                            modifier = Modifier.testTag("exercise_3d_zoom_in")
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in 3D model")
                        }
                        IconButton(
                            onClick = {
                                yawDeg = exercise.defaultYawDeg
                                pitchDeg = exercise.defaultPitchDeg
                                zoom = 1.0f
                                phase = 0f
                                repCount = 0
                            },
                            modifier = Modifier.testTag("exercise_3d_reset_cam")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset 3D Camera",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Slider(
                            value = phase,
                            onValueChange = {
                                playing = false
                                phase = it
                            },
                            valueRange = 0f..0.999f,
                            colors = SliderDefaults.colors(
                                thumbColor = worldTheme.accent,
                                activeTrackColor = worldTheme.accent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("exercise_3d_phase_slider")
                        )
                        NexusTypography.MonoLabel(
                            text = "${(phase * 100).toInt()}%",
                            color = worldTheme.accent,
                            modifier = Modifier.width(38.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders an Anime-Franchise-specific 3D stage atmosphere behind both 3D exercises/yoga
 * and 3D character models so all 20 Anime worlds feel visually unmistakable.
 */
internal fun DrawScope.drawAnime3DWorldBackdrop(
    worldTheme: TemplateVisualTheme,
    ambientClock: Float,
    yawDeg: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val parallaxX = sin((yawDeg * PI / 180.0).toFloat()) * w * 0.08f

    // Vertical atmospheric gradient unique to the active franchise world
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                worldTheme.stageDarkBg,
                worldTheme.stageMidBg,
                worldTheme.stageDarkBg
            )
        )
    )

    // Key atmospheric light bloom behind the athlete
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                worldTheme.accent.copy(alpha = 0.28f),
                worldTheme.tertiaryGlow.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = Offset(w * 0.5f + parallaxX * 0.4f, h * 0.40f),
            radius = minOf(w, h) * 0.65f
        ),
        radius = minOf(w, h) * 0.65f,
        center = Offset(w * 0.5f + parallaxX * 0.4f, h * 0.40f)
    )

    // Franchise-specific 3D environment landmarks & ambiance
    when (worldTheme.environment3DStyle) {
        Environment3DStyle.SHADOW_DUNGEON -> {
            // Obsidian Shadow Monarch monolith pillars + rising violet/cyan shadow wisps
            val pillarXs = listOf(0.12f, 0.28f, 0.72f, 0.88f)
            pillarXs.forEachIndexed { idx, frac ->
                val px = w * frac + parallaxX * (if (idx == 0 || idx == 3) 0.9f else 0.5f)
                val pw = w * (if (idx == 0 || idx == 3) 0.075f else 0.048f)
                val ph = h * (if (idx == 0 || idx == 3) 0.72f else 0.54f)
                drawRect(
                    color = Color(0xFF05020C).copy(alpha = 0.82f),
                    topLeft = Offset(px - pw / 2f, h * 0.74f - ph),
                    size = Size(pw, ph)
                )
                drawLine(
                    color = worldTheme.accent.copy(alpha = 0.55f),
                    start = Offset(px, h * 0.72f - ph * 0.85f),
                    end = Offset(px, h * 0.66f),
                    strokeWidth = 2.2f
                )
            }
            // Rising shadow flame sparks
            for (i in 0 until 14) {
                val t = (ambientClock * 0.45f + i * 0.13f) % 1f
                val sx = w * (0.12f + (i * 0.062f) % 0.78f) + sin(ambientClock * 2f + i) * 10f
                val sy = h * (0.86f - t * 0.74f)
                drawCircle(
                    color = if (i % 3 == 0) worldTheme.tertiaryGlow else worldTheme.accent,
                    radius = (1f - t) * 4.2f + 1.2f,
                    center = Offset(sx, sy),
                    alpha = (1f - t) * 0.75f
                )
            }
        }

        Environment3DStyle.CURSED_DOMAIN, Environment3DStyle.PSYCHIC_DISTORTION_CITY -> {
            // Infinite Void cosmic singularity rings & orbiting domain orbs
            for (r in 1..4) {
                drawCircle(
                    color = if (r % 2 == 0) worldTheme.tertiaryGlow.copy(alpha = 0.22f) else worldTheme.accent.copy(alpha = 0.28f),
                    radius = minOf(w, h) * (0.16f + r * 0.11f),
                    center = Offset(w * 0.5f + parallaxX * 0.5f, h * 0.38f),
                    style = Stroke(width = if (r == 2) 2.5f else 1.4f)
                )
            }
            for (i in 0 until 12) {
                val ang = ambientClock * 1.1f + i * (2f * PI.toFloat() / 12f)
                val ox = w * 0.5f + parallaxX * 0.5f + cos(ang) * w * 0.34f
                val oy = h * 0.38f + sin(ang) * h * 0.20f
                drawCircle(
                    color = if (i % 2 == 0) worldTheme.secondaryAccent else worldTheme.tertiaryGlow,
                    radius = 3.6f,
                    center = Offset(ox, oy),
                    alpha = 0.72f
                )
            }
        }

        Environment3DStyle.GRAND_LINE_OCEAN_DECK -> {
            // Sunlit horizon sun + rolling ocean waves behind ship deck
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = 0.28f),
                radius = minOf(w, h) * 0.22f,
                center = Offset(w * 0.76f + parallaxX * 0.4f, h * 0.24f)
            )
            for (wave in 0..2) {
                val yBase = h * (0.50f + wave * 0.06f)
                val path = Path().apply {
                    moveTo(0f, yBase)
                    var x = 0f
                    while (x <= w + 24f) {
                        val y = yBase + sin(x * 0.03f + ambientClock * 2.2f + wave) * 6f
                        lineTo(x, y)
                        x += 24f
                    }
                }
                drawPath(
                    path = path,
                    color = worldTheme.stageGridColor.copy(alpha = 0.28f + wave * 0.08f),
                    style = Stroke(width = 2.2f)
                )
            }
        }

        Environment3DStyle.HYPERBOLIC_KI_CHAMBER, Environment3DStyle.MAGNOLIA_FLAME_GUILD,
        Environment3DStyle.INDUSTRIAL_CHAINSAW_YARD, Environment3DStyle.BOAR_HAT_HIGHLANDS -> {
            // Blazing golden/crimson Ki aura rays radiating upward behind the stage
            for (i in 0 until 10) {
                val bx = w * (0.08f + i * 0.095f) + parallaxX * 0.5f
                val flicker = (0.55f + 0.45f * sin(ambientClock * 3.5f + i * 0.9f))
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, worldTheme.secondaryAccent.copy(alpha = 0.32f * flicker), Color.Transparent)
                    ),
                    start = Offset(bx, h * 0.08f),
                    end = Offset(bx, h * 0.80f),
                    strokeWidth = 3.5f
                )
            }
        }

        Environment3DStyle.HIDDEN_LEAF_DOJO, Environment3DStyle.SOUL_SOCIETY_SHRINE,
        Environment3DStyle.WISTERIA_MIST_PEAK -> {
            // Traditional Torii / Dojo beam silhouette + drifting chakra/mist petals
            val beamY = h * 0.24f
            drawLine(
                color = worldTheme.accent.copy(alpha = 0.35f),
                start = Offset(w * 0.14f + parallaxX * 0.5f, beamY),
                end = Offset(w * 0.86f + parallaxX * 0.5f, beamY),
                strokeWidth = 6f
            )
            drawLine(
                color = worldTheme.accent.copy(alpha = 0.25f),
                start = Offset(w * 0.24f + parallaxX * 0.5f, beamY),
                end = Offset(w * 0.24f + parallaxX * 0.5f, h * 0.68f),
                strokeWidth = 5f
            )
            drawLine(
                color = worldTheme.accent.copy(alpha = 0.25f),
                start = Offset(w * 0.76f + parallaxX * 0.5f, beamY),
                end = Offset(w * 0.76f + parallaxX * 0.5f, h * 0.68f),
                strokeWidth = 5f
            )
            for (i in 0 until 12) {
                val drift = (ambientClock * 0.35f + i * 0.17f) % 1f
                val px = w * drift
                val py = h * (0.14f + (i * 0.065f) % 0.55f) + sin(ambientClock * 2f + i) * 8f
                drawCircle(
                    color = if (i % 2 == 0) worldTheme.tertiaryGlow else worldTheme.stageGridColor,
                    radius = 3.2f,
                    center = Offset(px, py),
                    alpha = 0.58f
                )
            }
        }

        else -> {
            // Urban skyline / Arena / Tech Lab / Forest architectural backdrop beams + sparks
            val heights = listOf(0.46f, 0.36f, 0.52f, 0.32f, 0.44f, 0.38f, 0.48f)
            heights.forEachIndexed { idx, hf ->
                val x = w * (idx / heights.size.toFloat()) + parallaxX * 0.45f
                val bw = w / heights.size.toFloat() * 0.78f
                drawRect(
                    color = Color.Black.copy(alpha = 0.28f),
                    topLeft = Offset(x, h * (0.68f - hf * 0.55f)),
                    size = Size(bw, h * hf * 0.55f)
                )
                drawLine(
                    color = worldTheme.stageGridColor.copy(alpha = 0.28f),
                    start = Offset(x, h * (0.68f - hf * 0.55f)),
                    end = Offset(x + bw, h * (0.68f - hf * 0.55f)),
                    strokeWidth = 1.8f
                )
            }
            for (i in 0 until 10) {
                val sx = w * (0.1f + (i * 0.09f))
                val sy = h * (0.20f + 0.45f * ((sin(ambientClock + i * 1.1f) + 1f) * 0.5f))
                drawCircle(
                    color = worldTheme.tertiaryGlow.copy(alpha = 0.48f),
                    radius = 2.6f,
                    center = Offset(sx, sy)
                )
            }
        }
    }
}

internal fun DrawScope.draw3DExerciseScene(
    pose: Exercise3DPose,
    activeSegments: Set<String>,
    worldTheme: TemplateVisualTheme,
    yawDeg: Float,
    pitchDeg: Float,
    zoom: Float,
    phase: Float,
    ambientClock: Float
) {
    val yawRad = (yawDeg * PI / 180.0).toFloat()
    val pitchRad = (pitchDeg * PI / 180.0).toFloat()
    val cosY = cos(yawRad)
    val sinY = sin(yawRad)
    val cosP = cos(pitchRad)
    val sinP = sin(pitchRad)

    val centerX = size.width * 0.5f
    val centerY = size.height * 0.61f
    val camDistance = 3.25f
    val focal = minOf(size.width, size.height) * 0.96f * zoom.coerceIn(0.70f, 1.65f)
    val pivotY = 0.72f

    fun project(v: Vec3): ProjectedPoint3D {
        val px = v.x
        val py = v.y - pivotY
        val pz = v.z

        val rx = px * cosY + pz * sinY
        val rz = -px * sinY + pz * cosY

        val ry = py * cosP - rz * sinP
        val rz2 = py * sinP + rz * cosP

        val depth = (camDistance - rz2).coerceAtLeast(0.65f)
        val scale = focal / depth
        return ProjectedPoint3D(
            x = centerX + rx * scale,
            y = centerY - ry * scale,
            depth = depth,
            scale = scale
        )
    }

    // 1. Perspective World Floor Grid & Glowing Anime Arena Circle
    val gridColor = worldTheme.stageGridColor.copy(alpha = 0.18f)
    for (i in -5..5) {
        val coord = i * 0.28f
        val p1 = project(Vec3(coord, 0f, -1.4f))
        val p2 = project(Vec3(coord, 0f, 1.4f))
        drawLine(gridColor, Offset(p1.x, p1.y), Offset(p2.x, p2.y), strokeWidth = 1.1f)

        val q1 = project(Vec3(-1.4f, 0f, coord))
        val q2 = project(Vec3(1.4f, 0f, coord))
        drawLine(gridColor, Offset(q1.x, q1.y), Offset(q2.x, q2.y), strokeWidth = 1.1f)
    }

    // Projected Glowing 3D Floor Aura Seal Ring
    val ringSegments = 36
    var prevRing: Offset? = null
    for (s in 0..ringSegments) {
        val theta = (s.toFloat() / ringSegments) * 2f * PI.toFloat() + ambientClock * 0.35f
        val pt = project(Vec3(cos(theta) * 0.92f, 0.006f, sin(theta) * 0.92f))
        val cur = Offset(pt.x, pt.y)
        prevRing?.let { prev ->
            drawLine(
                color = worldTheme.accent.copy(alpha = 0.55f),
                start = prev,
                end = cur,
                strokeWidth = 2.2f
            )
        }
        prevRing = cur
    }

    // Precision Training Mat tinted with the active Anime World accent
    val matCorners = listOf(
        project(Vec3(-0.54f, 0.004f, -1.08f)),
        project(Vec3(0.54f, 0.004f, -1.08f)),
        project(Vec3(0.54f, 0.004f, 1.08f)),
        project(Vec3(-0.54f, 0.004f, 1.08f))
    )
    val matPath = Path().apply {
        moveTo(matCorners[0].x, matCorners[0].y)
        lineTo(matCorners[1].x, matCorners[1].y)
        lineTo(matCorners[2].x, matCorners[2].y)
        lineTo(matCorners[3].x, matCorners[3].y)
        close()
    }
    drawPath(matPath, color = worldTheme.accent.copy(alpha = 0.16f))
    for (idx in matCorners.indices) {
        val next = (idx + 1) % matCorners.size
        drawLine(
            color = worldTheme.tertiaryGlow.copy(alpha = 0.58f),
            start = Offset(matCorners[idx].x, matCorners[idx].y),
            end = Offset(matCorners[next].x, matCorners[next].y),
            strokeWidth = 2f
        )
    }

    // 2. Dynamic Soft Ground Shadow Projection onto y = 0.01
    fun shadowPt(v: Vec3) = project(Vec3(v.x, 0.01f, v.z))
    val shadowColor = Color.Black.copy(alpha = 0.42f)
    listOf(
        pose.head to pose.pelvis,
        pose.shoulderL to pose.wristL,
        pose.shoulderR to pose.wristR,
        pose.hipL to pose.ankleL,
        pose.hipR to pose.ankleR
    ).forEach { (a, b) ->
        val sa = shadowPt(a)
        val sb = shadowPt(b)
        drawLine(
            color = shadowColor,
            start = Offset(sa.x, sa.y),
            end = Offset(sb.x, sb.y),
            strokeWidth = (0.10f * ((sa.scale + sb.scale) * 0.5f)).coerceIn(7f, 26f),
            cap = StrokeCap.Round
        )
    }

    // 3. Project all 16 articulated 3D joints
    val pHead = project(pose.head)
    val pNeck = project(pose.neck)
    val pChest = project(pose.chest)
    val pPelvis = project(pose.pelvis)
    val pShoulderL = project(pose.shoulderL)
    val pShoulderR = project(pose.shoulderR)
    val pElbowL = project(pose.elbowL)
    val pElbowR = project(pose.elbowR)
    val pWristL = project(pose.wristL)
    val pWristR = project(pose.wristR)
    val pHipL = project(pose.hipL)
    val pHipR = project(pose.hipR)
    val pKneeL = project(pose.kneeL)
    val pKneeR = project(pose.kneeR)
    val pAnkleL = project(pose.ankleL)
    val pAnkleR = project(pose.ankleR)

    val pulse = (0.76f + 0.24f * sin(phase * 4f * PI.toFloat())).coerceIn(0.70f, 1f)
    val activeGlow = worldTheme.accent.copy(alpha = pulse)
    val activeRim = worldTheme.tertiaryGlow.copy(alpha = 0.72f)
    val neutralSuit = Color(0xFFE2E8F0)
    val neutralRim = Color(0xFFFFFFFF).copy(alpha = 0.45f)

    val coreActive = "core" in activeSegments || "back" in activeSegments || "chest" in activeSegments
    val armsActive = "arms" in activeSegments
    val legsActive = "legs" in activeSegments || "glutes" in activeSegments

    // Build Z-sorted volumetric anatomical limbs (painter's algorithm: farthest first)
    val segments = listOf(
        LimbDrawCmd(pPelvis, pChest, 0.095f, if (coreActive) activeGlow else neutralSuit, if (coreActive) activeRim else neutralRim, coreActive),
        LimbDrawCmd(pChest, pNeck, 0.064f, neutralSuit, neutralRim, false),
        LimbDrawCmd(pShoulderL, pShoulderR, 0.070f, if ("chest" in activeSegments) activeGlow else neutralSuit, if ("chest" in activeSegments) activeRim else neutralRim, "chest" in activeSegments),
        LimbDrawCmd(pHipL, pHipR, 0.072f, if ("glutes" in activeSegments) activeGlow else neutralSuit, if ("glutes" in activeSegments) activeRim else neutralRim, "glutes" in activeSegments),
        // Left Arm
        LimbDrawCmd(pShoulderL, pElbowL, 0.056f, if (armsActive) activeGlow else neutralSuit, if (armsActive) activeRim else neutralRim, armsActive),
        LimbDrawCmd(pElbowL, pWristL, 0.044f, if (armsActive) activeGlow else neutralSuit, if (armsActive) activeRim else neutralRim, armsActive),
        // Right Arm
        LimbDrawCmd(pShoulderR, pElbowR, 0.056f, if (armsActive) activeGlow else neutralSuit, if (armsActive) activeRim else neutralRim, armsActive),
        LimbDrawCmd(pElbowR, pWristR, 0.044f, if (armsActive) activeGlow else neutralSuit, if (armsActive) activeRim else neutralRim, armsActive),
        // Left Leg
        LimbDrawCmd(pHipL, pKneeL, 0.072f, if (legsActive) activeGlow else neutralSuit, if (legsActive) activeRim else neutralRim, legsActive),
        LimbDrawCmd(pKneeL, pAnkleL, 0.052f, if ("legs" in activeSegments) activeGlow else neutralSuit, if ("legs" in activeSegments) activeRim else neutralRim, "legs" in activeSegments),
        // Right Leg
        LimbDrawCmd(pHipR, pKneeR, 0.072f, if (legsActive) activeGlow else neutralSuit, if (legsActive) activeRim else neutralRim, legsActive),
        LimbDrawCmd(pKneeR, pAnkleR, 0.052f, if ("legs" in activeSegments) activeGlow else neutralSuit, if ("legs" in activeSegments) activeRim else neutralRim, "legs" in activeSegments)
    ).sortedByDescending { it.avgDepth }

    // Sculpted Athletic Torso Armor / Jersey with directional key-to-shadow gradient
    val torsoPath = Path().apply {
        moveTo(pShoulderL.x, pShoulderL.y)
        lineTo(pShoulderR.x, pShoulderR.y)
        lineTo(pHipR.x, pHipR.y)
        lineTo(pHipL.x, pHipL.y)
        close()
    }
    drawPath(
        path = torsoPath,
        brush = Brush.linearGradient(
            colors = if (coreActive) {
                listOf(worldTheme.accent.copy(alpha = 0.85f), worldTheme.secondaryAccent.copy(alpha = 0.58f))
            } else {
                listOf(Color(0xFFF8FAFC).copy(alpha = 0.90f), Color(0xFF94A3B8).copy(alpha = 0.78f))
            },
            start = Offset(pShoulderL.x, pShoulderL.y),
            end = Offset(pHipR.x, pHipR.y)
        )
    )
    drawPath(
        path = torsoPath,
        color = worldTheme.tertiaryGlow.copy(alpha = 0.45f),
        style = Stroke(width = 2.0f)
    )

    // Draw Z-sorted volumetric capsules with dark silhouette edge + 3-point specular rim light
    segments.forEach { seg ->
        val avgScale = (seg.a.scale + seg.b.scale) * 0.5f
        val strokePx = (seg.radiusWorld * 2f * avgScale).coerceIn(6f, 48f)
        // Outer deep silhouette edge for crisp 3D depth separation
        drawLine(
            color = NexusInk.copy(alpha = 0.90f),
            start = Offset(seg.a.x, seg.a.y),
            end = Offset(seg.b.x, seg.b.y),
            strokeWidth = strokePx + 4f,
            cap = StrokeCap.Round
        )
        // Ambient active muscle aura halo
        if (seg.highlight) {
            drawLine(
                color = worldTheme.accent.copy(alpha = 0.25f),
                start = Offset(seg.a.x, seg.a.y),
                end = Offset(seg.b.x, seg.b.y),
                strokeWidth = strokePx + 9f,
                cap = StrokeCap.Round
            )
        }
        // Main shaded limb volume
        drawLine(
            color = seg.baseColor,
            start = Offset(seg.a.x, seg.a.y),
            end = Offset(seg.b.x, seg.b.y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        // Rim specular ridge light for 3D cylindrical form
        drawLine(
            color = seg.highlightColor,
            start = Offset(seg.a.x - 1.8f, seg.a.y - 1.8f),
            end = Offset(seg.b.x - 1.8f, seg.b.y - 1.8f),
            strokeWidth = (strokePx * 0.30f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    }

    // 4. Sculpted Articulated Joint Caps (depth-sorted)
    val joints = listOf(
        Triple(pShoulderL, 0.062f, worldTheme.secondaryAccent),
        Triple(pShoulderR, 0.062f, worldTheme.secondaryAccent),
        Triple(pElbowL, 0.046f, NexusOffWhite),
        Triple(pElbowR, 0.046f, NexusOffWhite),
        Triple(pWristL, 0.038f, worldTheme.tertiaryGlow),
        Triple(pWristR, 0.038f, worldTheme.tertiaryGlow),
        Triple(pHipL, 0.062f, worldTheme.secondaryAccent),
        Triple(pHipR, 0.062f, worldTheme.secondaryAccent),
        Triple(pKneeL, 0.052f, NexusOffWhite),
        Triple(pKneeR, 0.052f, NexusOffWhite),
        Triple(pAnkleL, 0.042f, worldTheme.tertiaryGlow),
        Triple(pAnkleR, 0.042f, worldTheme.tertiaryGlow)
    ).sortedByDescending { it.first.depth }

    joints.forEach { (pt, radiusW, tint) ->
        val r = (radiusW * pt.scale).coerceIn(3.8f, 20f)
        drawCircle(color = NexusInk, radius = r + 2.0f, center = Offset(pt.x, pt.y))
        drawCircle(color = tint, radius = r, center = Offset(pt.x, pt.y))
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = r * 0.35f,
            center = Offset(pt.x - r * 0.25f, pt.y - r * 0.25f)
        )
    }

    // 5. Stylized Anime Fighter 3D Head with Directional Lighting & Glowing Energy Visor
    val headRadius = (0.118f * pHead.scale).coerceIn(11f, 38f)
    // Rim glow behind head
    drawCircle(
        color = worldTheme.tertiaryGlow.copy(alpha = 0.28f),
        radius = headRadius * 1.38f,
        center = Offset(pHead.x, pHead.y)
    )
    drawCircle(
        color = NexusInk,
        radius = headRadius + 2.6f,
        center = Offset(pHead.x, pHead.y)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF64748B)),
            center = Offset(pHead.x - headRadius * 0.28f, pHead.y - headRadius * 0.28f),
            radius = headRadius * 1.35f
        ),
        radius = headRadius,
        center = Offset(pHead.x, pHead.y)
    )
    // Glowing anime headband / orientation visor band
    drawLine(
        color = worldTheme.accent,
        start = Offset(pHead.x - headRadius * 0.72f, pHead.y - headRadius * 0.14f),
        end = Offset(pHead.x + headRadius * 0.72f, pHead.y - headRadius * 0.14f),
        strokeWidth = (headRadius * 0.22f).coerceIn(2.5f, 7f),
        cap = StrokeCap.Round
    )
    drawCircle(
        color = worldTheme.tertiaryGlow,
        radius = headRadius * 0.22f,
        center = Offset(pHead.x - headRadius * 0.22f, pHead.y - headRadius * 0.26f)
    )
}
