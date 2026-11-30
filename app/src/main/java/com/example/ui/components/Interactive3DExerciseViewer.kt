package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ViewInAr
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.Exercise3DPose
import com.example.data.Exercise3DSpec
import com.example.data.Vec3
import com.example.ui.theme.NexusCream
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class ProjectedPoint(
    val x: Float,
    val y: Float,
    val depth: Float,
    val scale: Float
)

private data class LimbDrawCmd(
    val a: ProjectedPoint,
    val b: ProjectedPoint,
    val radiusWorld: Float,
    val color: Color,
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
    stageHeight: Dp = 300.dp,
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
 * Real-time interactive 3D articulated humanoid exercise model stage.
 * Supports 360° touch-drag orbit & pitch tilt, Play/Pause, 0.5x/1x/1.5x tempo,
 * camera angle presets, active-muscle highlighting, ground shadow projection, and frame scrubbing.
 */
@Composable
internal fun Interactive3DExerciseStage(
    exercise: Exercise3DSpec,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 300.dp,
    reducedMotion: Boolean = false,
    showControls: Boolean = true
) {
    var yawDeg by remember(exercise.id) { mutableFloatStateOf(exercise.defaultYawDeg) }
    var pitchDeg by remember(exercise.id) { mutableFloatStateOf(exercise.defaultPitchDeg) }
    var playing by remember(exercise.id) { mutableStateOf(!reducedMotion) }
    var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
    var phase by remember(exercise.id) { mutableFloatStateOf(0f) }
    var repCount by remember(exercise.id) { mutableIntStateOf(0) }

    LaunchedEffect(exercise.id, playing, speedMultiplier) {
        if (!playing) return@LaunchedEffect
        var lastNanos = 0L
        val cycleSeconds = 2.6f // calm, readable athletic rep cycle
        while (playing) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                    val next = phase + (dt * speedMultiplier / cycleSeconds)
                    if (next >= 1f) {
                        phase = next - 1f
                        repCount += 1
                    } else {
                        phase = next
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
            shape = RectangleShape,
            color = NexusDarkLoam,
            border = BorderStroke(1.5.dp, NexusInk)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(exercise.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            yawDeg = (yawDeg + dragAmount.x * 0.55f) % 360f
                            pitchDeg = (pitchDeg + dragAmount.y * 0.35f).coerceIn(-12f, 62f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    draw3DExerciseScene(
                        pose = pose,
                        activeSegments = exercise.activeSegmentKeys,
                        yawDeg = yawDeg,
                        pitchDeg = pitchDeg,
                        phase = phase
                    )
                }

                // Top-left live HUD label
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusInk.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, NexusHotRed)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = "3D Model",
                            tint = NexusHotRed,
                            modifier = Modifier.size(14.dp)
                        )
                        NexusTypography.MonoLabel(
                            text = "3D FORM • DRAG TO ORBIT",
                            color = NexusOffWhite
                        )
                    }
                }

                // Top-right Rep & Angle readout
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusInk.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.7f))
                ) {
                    NexusTypography.MonoLabel(
                        text = "REPS $repCount • ${yawDeg.toInt()}°",
                        color = NexusGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Bottom-left active muscle indicator
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusInk.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, NexusOffWhite.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(NexusHotRed)
                        )
                        NexusTypography.MonoLabel(
                            text = "ACTIVE: ${exercise.targetMuscles.take(2).joinToString(" + ")}",
                            color = NexusCream
                        )
                    }
                }
            }
        }

        if (showControls) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Play/Pause + Speed + Reset row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                            listOf(0.5f to "0.5x", 1.0f to "1x", 1.5f to "1.5x").forEach { (spd, label) ->
                                FilterChip(
                                    selected = speedMultiplier == spd,
                                    onClick = { speedMultiplier = spd },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("exercise_3d_speed_$label")
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                yawDeg = exercise.defaultYawDeg
                                pitchDeg = exercise.defaultPitchDeg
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
                    }

                    // Camera Angle Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            Triple("ISO 3D", exercise.defaultYawDeg, exercise.defaultPitchDeg),
                            Triple("SIDE", 90f, 12f),
                            Triple("FRONT", 0f, 10f),
                            Triple("TOP 3/4", 35f, 44f)
                        )
                        presets.forEach { (label, pYaw, pPitch) ->
                            FilterChip(
                                selected = kotlin.math.abs(yawDeg - pYaw) < 8f && kotlin.math.abs(pitchDeg - pPitch) < 8f,
                                onClick = {
                                    yawDeg = pYaw
                                    pitchDeg = pPitch
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cam_preset_${label.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    // Frame Scrubber for precise form inspection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NexusTypography.MonoLabel(
                            text = "FORM",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(46.dp)
                        )
                        Slider(
                            value = phase,
                            onValueChange = {
                                playing = false
                                phase = it
                            },
                            valueRange = 0f..0.999f,
                            colors = SliderDefaults.colors(
                                thumbColor = NexusHotRed,
                                activeTrackColor = NexusHotRed
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("exercise_3d_phase_slider")
                        )
                        NexusTypography.MonoLabel(
                            text = "${(phase * 100).toInt()}%",
                            color = NexusHotRed,
                            modifier = Modifier.width(38.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.draw3DExerciseScene(
    pose: Exercise3DPose,
    activeSegments: Set<String>,
    yawDeg: Float,
    pitchDeg: Float,
    phase: Float
) {
    val yawRad = (yawDeg * PI / 180.0).toFloat()
    val pitchRad = (pitchDeg * PI / 180.0).toFloat()
    val cosY = cos(yawRad)
    val sinY = sin(yawRad)
    val cosP = cos(pitchRad)
    val sinP = sin(pitchRad)

    val centerX = size.width * 0.5f
    val centerY = size.height * 0.62f
    val camDistance = 3.25f
    val focal = minOf(size.width, size.height) * 0.96f

    // Center figure vertically around waist/mid-height for balanced framing
    val pivotY = 0.72f

    fun project(v: Vec3): ProjectedPoint {
        val px = v.x
        val py = v.y - pivotY
        val pz = v.z

        // Yaw around Y
        val rx = px * cosY + pz * sinY
        val rz = -px * sinY + pz * cosY

        // Pitch around X
        val ry = py * cosP - rz * sinP
        val rz2 = py * sinP + rz * cosP

        val depth = (camDistance - rz2).coerceAtLeast(0.65f)
        val scale = focal / depth
        return ProjectedPoint(
            x = centerX + rx * scale,
            y = centerY - ry * scale,
            depth = depth,
            scale = scale
        )
    }

    // 1. Perspective Floor Grid & Training Mat
    val gridColor = NexusCream.copy(alpha = 0.14f)
    val gridLines = -5..5
    for (i in gridLines) {
        val coord = i * 0.28f
        val p1 = project(Vec3(coord, 0f, -1.4f))
        val p2 = project(Vec3(coord, 0f, 1.4f))
        drawLine(gridColor, Offset(p1.x, p1.y), Offset(p2.x, p2.y), strokeWidth = 1f)

        val q1 = project(Vec3(-1.4f, 0f, coord))
        val q2 = project(Vec3(1.4f, 0f, coord))
        drawLine(gridColor, Offset(q1.x, q1.y), Offset(q2.x, q2.y), strokeWidth = 1f)
    }

    // Crisp Nexus Crimson Training Mat on Floor (y = 0.005)
    val matCorners = listOf(
        project(Vec3(-0.52f, 0.004f, -1.08f)),
        project(Vec3(0.52f, 0.004f, -1.08f)),
        project(Vec3(0.52f, 0.004f, 1.08f)),
        project(Vec3(-0.52f, 0.004f, 1.08f))
    )
    val matPath = Path().apply {
        moveTo(matCorners[0].x, matCorners[0].y)
        lineTo(matCorners[1].x, matCorners[1].y)
        lineTo(matCorners[2].x, matCorners[2].y)
        lineTo(matCorners[3].x, matCorners[3].y)
        close()
    }
    drawPath(matPath, color = NexusHotRed.copy(alpha = 0.14f))
    for (idx in matCorners.indices) {
        val next = (idx + 1) % matCorners.size
        drawLine(
            color = NexusHotRed.copy(alpha = 0.52f),
            start = Offset(matCorners[idx].x, matCorners[idx].y),
            end = Offset(matCorners[next].x, matCorners[next].y),
            strokeWidth = 2f
        )
    }

    // 2. Dynamic Ground Shadow Projection (every joint projected onto y = 0.01)
    fun shadowPt(v: Vec3) = project(Vec3(v.x, 0.01f, v.z))
    val shadowColor = Color.Black.copy(alpha = 0.34f)
    val shadowPairs = listOf(
        pose.head to pose.pelvis,
        pose.shoulderL to pose.wristL,
        pose.shoulderR to pose.wristR,
        pose.hipL to pose.ankleL,
        pose.hipR to pose.ankleR
    )
    shadowPairs.forEach { (a, b) ->
        val sa = shadowPt(a)
        val sb = shadowPt(b)
        drawLine(
            color = shadowColor,
            start = Offset(sa.x, sa.y),
            end = Offset(sb.x, sb.y),
            strokeWidth = (0.09f * ((sa.scale + sb.scale) * 0.5f)).coerceIn(6f, 22f),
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

    val pulse = (0.72f + 0.28f * sin(phase * 4f * PI.toFloat())).coerceIn(0.65f, 1f)
    val activeRed = NexusHotRed.copy(alpha = pulse)
    val baseBody = NexusCream
    val coreActive = "core" in activeSegments || "back" in activeSegments || "chest" in activeSegments
    val armsActive = "arms" in activeSegments
    val legsActive = "legs" in activeSegments || "glutes" in activeSegments

    // Build Z-sorted volumetric segments (painter's algorithm: farthest first)
    val segments = listOf(
        // Spine & Collar
        LimbDrawCmd(pPelvis, pChest, 0.085f, if (coreActive) activeRed else baseBody, coreActive),
        LimbDrawCmd(pChest, pNeck, 0.065f, baseBody, false),
        LimbDrawCmd(pShoulderL, pShoulderR, 0.062f, if ("chest" in activeSegments) activeRed else baseBody, "chest" in activeSegments),
        LimbDrawCmd(pHipL, pHipR, 0.068f, if ("glutes" in activeSegments) activeRed else baseBody, "glutes" in activeSegments),
        // Left Arm
        LimbDrawCmd(pShoulderL, pElbowL, 0.052f, if (armsActive) activeRed else baseBody, armsActive),
        LimbDrawCmd(pElbowL, pWristL, 0.042f, if (armsActive) activeRed else baseBody, armsActive),
        // Right Arm
        LimbDrawCmd(pShoulderR, pElbowR, 0.052f, if (armsActive) activeRed else baseBody, armsActive),
        LimbDrawCmd(pElbowR, pWristR, 0.042f, if (armsActive) activeRed else baseBody, armsActive),
        // Left Leg
        LimbDrawCmd(pHipL, pKneeL, 0.068f, if (legsActive) activeRed else baseBody, legsActive),
        LimbDrawCmd(pKneeL, pAnkleL, 0.050f, if ("legs" in activeSegments) activeRed else baseBody, "legs" in activeSegments),
        // Right Leg
        LimbDrawCmd(pHipR, pKneeR, 0.068f, if (legsActive) activeRed else baseBody, legsActive),
        LimbDrawCmd(pKneeR, pAnkleR, 0.050f, if ("legs" in activeSegments) activeRed else baseBody, "legs" in activeSegments)
    ).sortedByDescending { it.avgDepth }

    // Draw Sculpted Torso Quad underneath closer limbs
    val torsoPath = Path().apply {
        moveTo(pShoulderL.x, pShoulderL.y)
        lineTo(pShoulderR.x, pShoulderR.y)
        lineTo(pHipR.x, pHipR.y)
        lineTo(pHipL.x, pHipL.y)
        close()
    }
    drawPath(
        path = torsoPath,
        color = if (coreActive) NexusHotRed.copy(alpha = 0.50f * pulse) else NexusCream.copy(alpha = 0.80f)
    )

    // Draw Z-sorted volumetric limbs with dark ink edge + bright core highlight
    segments.forEach { seg ->
        val avgScale = (seg.a.scale + seg.b.scale) * 0.5f
        val strokePx = (seg.radiusWorld * 2f * avgScale).coerceIn(5f, 44f)
        // Outer ink contour for crisp 3D depth separation
        drawLine(
            color = NexusInk.copy(alpha = 0.85f),
            start = Offset(seg.a.x, seg.a.y),
            end = Offset(seg.b.x, seg.b.y),
            strokeWidth = strokePx + 3.5f,
            cap = StrokeCap.Round
        )
        // Main volumetric capsule
        drawLine(
            color = seg.color,
            start = Offset(seg.a.x, seg.a.y),
            end = Offset(seg.b.x, seg.b.y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        // Specular ridge highlight for 3D cylindrical form
        drawLine(
            color = NexusOffWhite.copy(alpha = if (seg.highlight) 0.45f else 0.30f),
            start = Offset(seg.a.x - 1.5f, seg.a.y - 1.5f),
            end = Offset(seg.b.x - 1.5f, seg.b.y - 1.5f),
            strokeWidth = (strokePx * 0.28f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
        )
    }

    // 4. Articulated Joint Caps (depth-sorted)
    val joints = listOf(
        Triple(pShoulderL, 0.056f, NexusGold),
        Triple(pShoulderR, 0.056f, NexusGold),
        Triple(pElbowL, 0.044f, NexusOffWhite),
        Triple(pElbowR, 0.044f, NexusOffWhite),
        Triple(pWristL, 0.036f, NexusSage),
        Triple(pWristR, 0.036f, NexusSage),
        Triple(pHipL, 0.060f, NexusGold),
        Triple(pHipR, 0.060f, NexusGold),
        Triple(pKneeL, 0.052f, NexusOffWhite),
        Triple(pKneeR, 0.052f, NexusOffWhite),
        Triple(pAnkleL, 0.042f, NexusSage),
        Triple(pAnkleR, 0.042f, NexusSage)
    ).sortedByDescending { it.first.depth }

    joints.forEach { (pt, radiusW, tint) ->
        val r = (radiusW * pt.scale).coerceIn(3.5f, 18f)
        drawCircle(color = NexusInk, radius = r + 1.8f, center = Offset(pt.x, pt.y))
        drawCircle(color = tint, radius = r, center = Offset(pt.x, pt.y))
    }

    // 5. Sculpted 3D Head with Orientation Visor Ring
    val headRadius = (0.115f * pHead.scale).coerceIn(10f, 36f)
    drawCircle(
        color = NexusInk,
        radius = headRadius + 2.5f,
        center = Offset(pHead.x, pHead.y)
    )
    drawCircle(
        color = NexusOffWhite,
        radius = headRadius,
        center = Offset(pHead.x, pHead.y)
    )
    // Specular highlight dot on head
    drawCircle(
        color = NexusHotRed,
        radius = headRadius * 0.28f,
        center = Offset(pHead.x - headRadius * 0.24f, pHead.y - headRadius * 0.22f)
    )
}
