package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AnimeCharacterSpec
import com.example.data.Exercise3DPose
import com.example.data.Vec3
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Convenience wrapper delegating character models to the reusable [Nexus3DModelViewer],
 * providing automatic GPU capability detection and lightweight 2D fallback support.
 */
@Composable
fun Interactive3DCharacterViewer(
    character: AnimeCharacterSpec,
    evolutionStage: Int,
    reducedMotion: Boolean,
    allow3dViewer: Boolean,
    modifier: Modifier = Modifier
) {
    Nexus3DModelViewer(
        model = Nexus3DModelSource.Character(
            spec = character,
            evolutionStage = evolutionStage
        ),
        modifier = modifier,
        stageHeight = 340.dp,
        reducedMotion = reducedMotion,
        allow3dViewer = allow3dViewer
    )
}

/**
 * Volumetric articulated 3D Anime Hero Stage rendered inside the active Anime World Environment.
 * Supports full 360° touch-drag orbit, pitch tilt, zoom in/out, Front/Side/Back/ISO presets,
 * breathing combat-ready idle animation, Stage 1–5 evolution aura orbits, and hero medallion badge.
 */
@Composable
internal fun Interactive3DCharacterStage(
    character: AnimeCharacterSpec,
    evolutionStage: Int,
    stageHeight: Dp = 340.dp,
    showControls: Boolean = true,
    modifier: Modifier = Modifier
) {
    val worldTheme = NexusTheme.templateTheme
    val characterWorldTheme = remember(worldTheme, character.accentColor) {
        worldTheme.copy(
            accent = character.accentColor,
            tertiaryGlow = if (evolutionStage >= 4) NexusGold else worldTheme.tertiaryGlow
        )
    }

    var yawDeg by remember(character.key) { mutableFloatStateOf(24f) }
    var pitchDeg by remember(character.key) { mutableFloatStateOf(12f) }
    var zoom by remember(character.key) { mutableFloatStateOf(1.06f) }
    var playing by remember(character.key) { mutableStateOf(true) }
    var idlePhase by remember(character.key) { mutableFloatStateOf(0f) }
    var ambientClock by remember(character.key) { mutableFloatStateOf(0f) }
    val clampedStage = evolutionStage.coerceIn(1, 5)

    LaunchedEffect(character.key, playing) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.08f)
                    if (playing) {
                        idlePhase = (idlePhase + dt / 2.8f) % 1f
                        ambientClock = (ambientClock + dt * 0.75f) % 1000f
                    }
                }
                lastNanos = now
            }
        }
    }

    val heroPose = remember(idlePhase, clampedStage) {
        animeHeroCombatIdlePose(phase = idlePhase, evolutionStage = clampedStage)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .pointerInput(character.key) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        yawDeg = (yawDeg + dragAmount.x * 0.55f + 360f) % 360f
                        pitchDeg = (pitchDeg + dragAmount.y * 0.30f).coerceIn(-12f, 52f)
                    }
                }
                .testTag("character_3d_stage"),
            color = characterWorldTheme.stageDarkBg,
            border = BorderStroke(1.5.dp, character.accentColor.copy(alpha = 0.7f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Full 3D Anime World Backdrop + Volumetric Articulated 3D Hero + Evolution Aura Orbits
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (size.width <= 0f || size.height <= 0f) return@Canvas
                    drawAnime3DWorldBackdrop(
                        worldTheme = characterWorldTheme,
                        ambientClock = ambientClock,
                        yawDeg = yawDeg
                    )

                    val activeParts = when {
                        clampedStage >= 4 -> setOf("arms", "chest", "core", "legs", "glutes")
                        clampedStage >= 2 -> setOf("arms", "chest", "core")
                        else -> setOf("chest", "core")
                    }
                    draw3DExerciseScene(
                        pose = heroPose,
                        activeSegments = activeParts,
                        worldTheme = characterWorldTheme,
                        yawDeg = yawDeg,
                        pitchDeg = pitchDeg,
                        zoom = zoom,
                        phase = idlePhase,
                        ambientClock = ambientClock
                    )

                    // Stage 1..5 Ascending Evolution Energy Orbs swirling around the 3D hero
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.48f
                    val baseR = size.minDimension * 0.34f * zoom
                    val orbCount = clampedStage * 3
                    for (n in 0 until orbCount) {
                        val angle = ambientClock * 1.6f + (n.toFloat() / orbCount) * (2f * PI.toFloat())
                        val ox = cx + cos(angle) * baseR * 0.92f
                        val oy = cy + sin(angle * 2f) * baseR * 0.34f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    if (n % 2 == 0) character.accentColor else NexusGold,
                                    Color.Transparent
                                ),
                                center = Offset(ox, oy),
                                radius = (7f + clampedStage * 1.4f)
                            ),
                            radius = (7f + clampedStage * 1.4f),
                            center = Offset(ox, oy)
                        )
                    }
                }

                // Mode & Evolution Badge top-left
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = NexusInk.copy(alpha = 0.88f),
                    border = BorderStroke(1.2.dp, character.accentColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = null,
                            tint = character.accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "3D HERO • STAGE $clampedStage",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusOffWhite
                        )
                    }
                }

                // Sleek Hero Portrait Medallion top-right so companion artwork pairs with the 3D fighter
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(width = 62.dp, height = 78.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = NexusInk,
                    border = BorderStroke(
                        1.5.dp,
                        if (clampedStage >= 4) NexusGold else character.accentColor
                    )
                ) {
                    Image(
                        painter = painterResource(id = character.portraitRes),
                        contentDescription = "${character.name} anime companion portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Bottom readout pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = NexusInk.copy(alpha = 0.82f)
                ) {
                    NexusTypography.MonoLabel(
                        text = "${character.name.uppercase()} • YAW ${yawDeg.toInt()}° • ZOOM ${(zoom * 100).toInt()}%",
                        color = NexusOffWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                    // Camera Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            Triple("ISO", 24f, 12f),
                            Triple("FRONT", 0f, 8f),
                            Triple("SIDE", 90f, 10f),
                            Triple("BACK", 180f, 10f)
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
                                    .testTag("char_cam_${label.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            NexusButton(
                                text = if (playing) "Pause" else "Idle",
                                onClick = { playing = !playing },
                                variant = NexusButtonVariant.Primary,
                                size = NexusButtonSize.Compact,
                                leadingIcon = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                shape = RectangleShape,
                                testTag = "char_play_pause"
                            )
                            IconButton(
                                onClick = { zoom = (zoom - 0.14f).coerceAtLeast(0.75f) },
                                modifier = Modifier.testTag("char_zoom_out")
                            ) {
                                Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out character")
                            }
                            IconButton(
                                onClick = { zoom = (zoom + 0.14f).coerceAtMost(1.50f) },
                                modifier = Modifier.testTag("char_zoom_in")
                            ) {
                                Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in character")
                            }
                            IconButton(
                                onClick = {
                                    yawDeg = 24f
                                    pitchDeg = 12f
                                    zoom = 1.06f
                                },
                                modifier = Modifier.testTag("char_reset_view")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset character rotation")
                            }
                        }

                        NexusTypography.MonoLabel(
                            text = "STAGE $clampedStage/5",
                            color = character.accentColor
                        )
                    }
                }
            }
        }
    }
}

/**
 * Generates an athletic breathing combat-ready Anime Hero idle stance in 3D space.
 */
private fun animeHeroCombatIdlePose(phase: Float, evolutionStage: Int): Exercise3DPose {
    val breathe = sin(phase * 2f * PI.toFloat())
    val chestLift = breathe * 0.028f
    val guardSway = cos(phase * 2f * PI.toFloat()) * 0.022f
    val stancePower = (evolutionStage - 1) * 0.012f
    val pelvisY = 0.90f - stancePower + chestLift * 0.35f
    val chestY = pelvisY + 0.46f + chestLift
    return Exercise3DPose(
        head = Vec3(guardSway * 0.4f, chestY + 0.25f, 0.05f),
        neck = Vec3(guardSway * 0.3f, chestY + 0.10f, 0.03f),
        chest = Vec3(0f, chestY, 0.02f),
        pelvis = Vec3(0f, pelvisY, 0f),
        shoulderL = Vec3(-0.22f, chestY + 0.04f, 0.04f),
        shoulderR = Vec3(0.22f, chestY + 0.04f, -0.02f),
        elbowL = Vec3(-0.29f + guardSway, chestY - 0.18f + chestLift, 0.20f),
        elbowR = Vec3(0.29f - guardSway, chestY - 0.20f + chestLift, 0.10f),
        wristL = Vec3(-0.18f + guardSway, chestY - 0.02f + chestLift * 1.4f, 0.40f),
        wristR = Vec3(0.22f - guardSway, chestY - 0.06f + chestLift * 1.4f, 0.30f),
        hipL = Vec3(-0.14f, pelvisY, 0.02f),
        hipR = Vec3(0.14f, pelvisY, -0.02f),
        kneeL = Vec3(-0.20f, 0.48f, 0.14f),
        kneeR = Vec3(0.22f, 0.48f, -0.10f),
        ankleL = Vec3(-0.22f, 0.06f, 0.18f),
        ankleR = Vec3(0.24f, 0.06f, -0.18f)
    )
}
