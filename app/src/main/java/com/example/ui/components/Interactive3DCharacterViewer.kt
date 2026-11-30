package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AnimeCharacterSpec
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import kotlin.math.PI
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
        stageHeight = 330.dp,
        reducedMotion = reducedMotion,
        allow3dViewer = allow3dViewer
    )
}

/**
 * Interactive 3D-projected Anime RPG Character Stage used by [Nexus3DModelViewer]
 * when high-end 3D rendering is active.
 */
@Composable
internal fun Interactive3DCharacterStage(
    character: AnimeCharacterSpec,
    evolutionStage: Int,
    stageHeight: Dp = 330.dp,
    showControls: Boolean = true,
    modifier: Modifier = Modifier
) {
    var rotationY by remember(character.key) { mutableFloatStateOf(0f) }
    var rotationX by remember(character.key) { mutableFloatStateOf(0f) }
    var zoom by remember(character.key) { mutableFloatStateOf(1f) }
    val clampedStage = evolutionStage.coerceIn(1, 5)

    val infiniteTransition = rememberInfiniteTransition(label = "character_idle")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )
    val idleFloat by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_float"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight)
                .clip(RectangleShape)
                .pointerInput(character.key) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        rotationY = (rotationY + dragAmount.x * 0.35f).coerceIn(-48f, 48f)
                        rotationX = (rotationX - dragAmount.y * 0.25f).coerceIn(-25f, 25f)
                    }
                }
                .testTag("character_3d_stage"),
            color = NexusInk,
            border = BorderStroke(1.5.dp, character.accentColor.copy(alpha = 0.6f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 3D Perspective Pedestal + Evolution Orbital Rings + Aura Particles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (size.width <= 0f || size.height <= 0f) return@Canvas
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val baseR = size.minDimension * 0.36f * zoom
                    val glowRadius = (baseR * 1.65f).coerceAtLeast(1f)

                    // Ambient stage radial glow matching character color & evolution stage
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                character.accentColor.copy(alpha = (0.14f + clampedStage * 0.06f).coerceAtMost(0.45f)),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = Offset(cx, cy)
                    )

                    // 3D Projected Pedestal Rings at base
                    val yawRad = rotationY * (PI / 180.0)
                    val pitchRad = (rotationX + 18f) * (PI / 180.0)
                    for (rIdx in 0 until clampedStage) {
                        val ringRadius = baseR * (0.72f + rIdx * 0.14f)
                        val ringYOffset = size.height * 0.33f - rIdx * 10f
                        val segments = 36
                        val tilt = if (rIdx % 2 == 0) 0.28f else -0.22f
                        var prevPoint: Offset? = null
                        for (s in 0..segments) {
                            val theta = (s.toDouble() / segments) * 2.0 * PI + orbitAngle * (if (rIdx % 2 == 0) 1f else -1f)
                            val x3d = ringRadius * cos(theta)
                            val z3d = ringRadius * sin(theta)
                            val y3d = ringRadius * tilt * sin(theta + yawRad)

                            val rx = x3d * cos(yawRad) - z3d * sin(yawRad)
                            val rz = x3d * sin(yawRad) + z3d * cos(yawRad)
                            val ry = y3d * cos(pitchRad) - rz * sin(pitchRad) * 0.35

                            val perspective = 520.0 / (520.0 - rz * 0.45)
                            val px = (cx + rx * perspective).toFloat()
                            val py = (if (rIdx == 0) cy + ringYOffset else cy) + (ry * perspective).toFloat()
                            val pt = Offset(px, py)
                            prevPoint?.let { p0 ->
                                drawLine(
                                    color = if (rIdx >= 3) NexusGold.copy(alpha = 0.55f) else character.accentColor.copy(alpha = 0.45f),
                                    start = p0,
                                    end = pt,
                                    strokeWidth = if (rIdx == 0) 2.5f else 1.8f
                                )
                            }
                            prevPoint = pt
                        }
                    }

                    // Evolution Aura Energy Nodes (Stage 2..5)
                    if (clampedStage >= 2) {
                        val nodeCount = clampedStage * 3
                        for (n in 0 until nodeCount) {
                            val angle = orbitAngle * 1.4f + (n.toFloat() / nodeCount) * (2f * PI.toFloat())
                            val orbitX = cx + cos(angle) * baseR * 1.08f
                            val orbitY = cy + sin(angle * 2f) * baseR * 0.42f
                            drawCircle(
                                color = if (n % 2 == 0) character.accentColor else NexusGold,
                                radius = (3f + clampedStage * 0.8f),
                                center = Offset(orbitX, orbitY),
                                alpha = 0.78f
                            )
                        }
                    }
                }

                // 3D-Transformed Anime Companion Portrait Card
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = 185.dp, height = 248.dp)
                        .graphicsLayer {
                            this.rotationY = rotationY
                            this.rotationX = rotationX
                            this.cameraDistance = 12f * density
                            this.translationY = idleFloat
                            this.scaleX = zoom
                            this.scaleY = zoom
                        }
                        .clip(RectangleShape)
                        .background(NexusInk)
                ) {
                    Image(
                        painter = painterResource(id = character.portraitRes),
                        contentDescription = "${character.name} anime companion portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Stage Evolution Frame Border (zero-radius sharp editorial border)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            color = if (clampedStage >= 4) NexusGold else character.accentColor,
                            style = Stroke(width = (2f + clampedStage * 0.8f).dp.toPx())
                        )
                    }
                }

                // Mode Badge top-left
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RectangleShape,
                    color = NexusInk.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, character.accentColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                            text = "3D INTERACTIVE • STAGE $clampedStage",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusOffWhite
                        )
                    }
                }

                Text(
                    text = "Drag to rotate • Yaw ${rotationY.toInt()}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusOffWhite.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                )
            }
        }

        if (showControls) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoom = (zoom - 0.12f).coerceAtLeast(0.8f) },
                            modifier = Modifier.testTag("char_zoom_out")
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out character")
                        }
                        IconButton(
                            onClick = { zoom = (zoom + 0.12f).coerceAtMost(1.35f) },
                            modifier = Modifier.testTag("char_zoom_in")
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in character")
                        }
                        IconButton(
                            onClick = {
                                rotationX = 0f
                                rotationY = 0f
                                zoom = 1f
                            },
                            modifier = Modifier.testTag("char_reset_view")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset character rotation")
                        }
                    }

                    NexusTypography.MonoLabel(
                        text = "ZOOM ${(zoom * 100).toInt()}%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
