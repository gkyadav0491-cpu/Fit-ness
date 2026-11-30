package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AnimeCharacterSpec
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
import com.example.ui.theme.NexusSky

/**
 * Hardware capability tier used by [Nexus3DModelViewer] to decide whether to run
 * the full interactive 3D viewport or automatically fall back to the lightweight 2D renderer.
 */
enum class GpuTier {
    HIGH_3D_READY,
    LOW_END_2D_FALLBACK
}

data class DeviceGpuProfile(
    val tier: GpuTier,
    val glEsMajor: Int,
    val glEsMinor: Int,
    val isLowRamDevice: Boolean,
    val supportsHighEnd3D: Boolean,
    val summaryLabel: String
)

/**
 * Render mode selection for [Nexus3DModelViewer]:
 * - [AUTO]: uses [GpuCapabilityDetector] + reduced-motion + policy flag
 * - [FORCE_3D]: forces the full interactive 3D viewport
 * - [FORCE_2D_LITE]: forces the battery-saving static 2D fallback renderer
 */
enum class ViewerRenderMode {
    AUTO,
    FORCE_3D,
    FORCE_2D_LITE
}

/**
 * Unified model payload accepted by [Nexus3DModelViewer].
 */
sealed interface Nexus3DModelSource {
    data class Exercise(val spec: Exercise3DSpec) : Nexus3DModelSource
    data class Character(
        val spec: AnimeCharacterSpec,
        val evolutionStage: Int = 1
    ) : Nexus3DModelSource
}

/**
 * Inspects Android GPU OpenGL ES version and low-RAM hardware class to decide
 * whether a device can smoothly sustain real-time 3D rendering or should default
 * to the lightweight 2D fallback.
 */
object GpuCapabilityDetector {

    fun classify(glEsVersion: Int, isLowRamDevice: Boolean): DeviceGpuProfile {
        val major = (glEsVersion and 0xFFFF0000.toInt()) ushr 16
        val minor = glEsVersion and 0x0000FFFF
        val highEnd = major >= 3 && !isLowRamDevice
        val summary = when {
            isLowRamDevice -> "LOW-RAM DEVICE • 2D LITE AUTO"
            major < 3 -> "GL ES $major.$minor • 2D LITE AUTO"
            else -> "GL ES $major.$minor • 3D READY"
        }
        return DeviceGpuProfile(
            tier = if (highEnd) GpuTier.HIGH_3D_READY else GpuTier.LOW_END_2D_FALLBACK,
            glEsMajor = major,
            glEsMinor = minor,
            isLowRamDevice = isLowRamDevice,
            supportsHighEnd3D = highEnd,
            summaryLabel = summary
        )
    }

    fun detect(context: Context): DeviceGpuProfile {
        return runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val glVersion = am?.deviceConfigurationInfo?.reqGlEsVersion ?: 0x20000
            val lowRam = am?.isLowRamDevice ?: false
            classify(glEsVersion = glVersion, isLowRamDevice = lowRam)
        }.getOrElse {
            classify(glEsVersion = 0x20000, isLowRamDevice = true)
        }
    }
}

/**
 * Pure resolution rule for deciding whether the viewer renders in interactive 3D
 * or lightweight 2D fallback mode.
 */
fun resolveUse3D(
    mode: ViewerRenderMode,
    gpuProfile: DeviceGpuProfile,
    reducedMotion: Boolean,
    allow3dViewer: Boolean
): Boolean {
    if (!allow3dViewer) return false
    return when (mode) {
        ViewerRenderMode.FORCE_3D -> true
        ViewerRenderMode.FORCE_2D_LITE -> false
        ViewerRenderMode.AUTO -> gpuProfile.supportsHighEnd3D && !reducedMotion
    }
}

/**
 * Reusable unified 3D Model Viewer for Nexus Fitness AI.
 *
 * Displays both articulated exercise techniques ([Nexus3DModelSource.Exercise])
 * and anime RPG character models ([Nexus3DModelSource.Character]) through a single
 * composable API, with automatic Android GPU capability detection and a zero-overhead
 * lightweight 2D fallback renderer for devices without high-end GPU support.
 */
@Composable
fun Nexus3DModelViewer(
    model: Nexus3DModelSource,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 310.dp,
    initialRenderMode: ViewerRenderMode = ViewerRenderMode.AUTO,
    reducedMotion: Boolean = false,
    allow3dViewer: Boolean = true,
    showControls: Boolean = true
) {
    val context = LocalContext.current
    val gpuProfile = remember(context) { GpuCapabilityDetector.detect(context) }
    var renderMode by remember(initialRenderMode) { mutableStateOf(initialRenderMode) }

    val effectiveUse3D = resolveUse3D(
        mode = renderMode,
        gpuProfile = gpuProfile,
        reducedMotion = reducedMotion,
        allow3dViewer = allow3dViewer
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nexus_3d_model_viewer")
    ) {
        // Unified GPU Telemetry & Render-Mode Strip (AUTO / 3D / 2D LITE)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            color = NexusInk,
            border = BorderStroke(1.5.dp, NexusInk)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (effectiveUse3D) Icons.Default.ViewInAr else Icons.Default.Layers,
                        contentDescription = if (effectiveUse3D) "3D Engine Active" else "2D Lightweight Fallback Active",
                        tint = if (effectiveUse3D) NexusHotRed else NexusSky,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        NexusTypography.MonoLabel(
                            text = if (effectiveUse3D) "3D STAGE ENGINE" else "2D LITE FALLBACK",
                            color = NexusOffWhite
                        )
                        Text(
                            text = gpuProfile.summaryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (gpuProfile.supportsHighEnd3D) NexusSage else NexusGold
                        )
                    }
                }

                if (showControls) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        RenderModePill(
                            label = "AUTO",
                            selected = renderMode == ViewerRenderMode.AUTO,
                            enabled = true,
                            onClick = { renderMode = ViewerRenderMode.AUTO },
                            testTag = "nexus_viewer_mode_auto"
                        )
                        RenderModePill(
                            label = "3D",
                            selected = renderMode == ViewerRenderMode.FORCE_3D,
                            enabled = allow3dViewer,
                            onClick = { renderMode = ViewerRenderMode.FORCE_3D },
                            testTag = "nexus_viewer_mode_3d"
                        )
                        RenderModePill(
                            label = "2D LITE",
                            selected = renderMode == ViewerRenderMode.FORCE_2D_LITE,
                            enabled = true,
                            onClick = { renderMode = ViewerRenderMode.FORCE_2D_LITE },
                            testTag = "nexus_viewer_mode_2d"
                        )
                    }
                }
            }
        }

        // Render active 3D stage OR zero-loop lightweight 2D fallback
        when (model) {
            is Nexus3DModelSource.Exercise -> {
                if (effectiveUse3D) {
                    Interactive3DExerciseStage(
                        exercise = model.spec,
                        stageHeight = stageHeight,
                        reducedMotion = reducedMotion,
                        showControls = showControls
                    )
                } else {
                    Lightweight2DExerciseFallback(
                        exercise = model.spec,
                        stageHeight = stageHeight,
                        gpuReason = when {
                            !allow3dViewer -> "3D viewer disabled by settings"
                            !gpuProfile.supportsHighEnd3D -> "Auto 2D mode for GPU efficiency"
                            reducedMotion -> "Auto 2D mode (Reduced Motion)"
                            else -> "2D Lite mode enabled"
                        },
                        showControls = showControls
                    )
                }
            }

            is Nexus3DModelSource.Character -> {
                if (effectiveUse3D) {
                    Interactive3DCharacterStage(
                        character = model.spec,
                        evolutionStage = model.evolutionStage,
                        stageHeight = stageHeight,
                        showControls = showControls
                    )
                } else {
                    Lightweight2DCharacterFallback(
                        character = model.spec,
                        evolutionStage = model.evolutionStage,
                        stageHeight = stageHeight,
                        gpuReason = when {
                            !allow3dViewer -> "3D viewer disabled by settings"
                            !gpuProfile.supportsHighEnd3D -> "Auto 2D mode for GPU efficiency"
                            reducedMotion -> "Auto 2D mode (Reduced Motion)"
                            else -> "2D Lite mode enabled"
                        },
                        showControls = showControls
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderModePill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RectangleShape,
        color = if (selected) NexusHotRed else NexusDarkLoam,
        border = BorderStroke(1.dp, if (selected) NexusHotRed else NexusOffWhite.copy(alpha = 0.28f)),
        modifier = Modifier
            .height(34.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (!enabled) NexusOffWhite.copy(alpha = 0.35f) else NexusOffWhite
            )
        }
    }
}

/**
 * Zero-frame-loop lightweight 2D orthographic side-profile diagram for exercise techniques.
 * Uses flat 2D coordinate projection without 3D perspective matrices, ground shadow passes,
 * or 60fps continuous animation frames so low-end / low-RAM Android devices stay cool and responsive.
 */
@Composable
private fun Lightweight2DExerciseFallback(
    exercise: Exercise3DSpec,
    stageHeight: Dp,
    gpuReason: String,
    showControls: Boolean
) {
    val keyframes = remember {
        listOf(
            "START" to 0.0f,
            "MID" to 0.25f,
            "PEAK" to 0.50f
        )
    }
    var selectedKeyframeIndex by remember(exercise.id) { mutableIntStateOf(2) }
    val activePhase = keyframes[selectedKeyframeIndex].second
    val pose = remember(exercise.id, activePhase) { exercise.poseAt(activePhase) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_2d_fallback_${exercise.id}")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight),
            shape = RectangleShape,
            color = NexusCream,
            border = BorderStroke(1.5.dp, NexusInk)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLightweight2DExerciseDiagram(
                        pose = pose,
                        activeSegments = exercise.activeSegmentKeys
                    )
                }

                // Top-left 2D schematic badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusOffWhite,
                    border = BorderStroke(1.dp, NexusInk)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "Low GPU 2D Diagram",
                            tint = NexusHotRed,
                            modifier = Modifier.size(14.dp)
                        )
                        NexusTypography.MonoLabel(
                            text = "2D BLUEPRINT • ${keyframes[selectedKeyframeIndex].first} POSE",
                            color = NexusInk
                        )
                    }
                }

                // Top-right battery/GPU note
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusInk,
                    border = BorderStroke(1.dp, NexusInk)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = NexusGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "LOW GPU",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusOffWhite
                        )
                    }
                }

                // Bottom active muscles & breath bar
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusOffWhite.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, NexusInk)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        NexusTypography.MonoLabel(
                            text = "$gpuReason • FOCUS: ${exercise.targetMuscles.take(2).joinToString(" + ")}",
                            color = NexusHotRed
                        )
                        Text(
                            text = exercise.breathCue,
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusInk,
                            maxLines = 2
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexusTypography.MonoLabel(
                        text = "KEYFRAME",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    keyframes.forEachIndexed { idx, (label, _) ->
                        FilterChip(
                            selected = selectedKeyframeIndex == idx,
                            onClick = { selectedKeyframeIndex = idx },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fallback_2d_keyframe_${label.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawLightweight2DExerciseDiagram(
    pose: Exercise3DPose,
    activeSegments: Set<String>
) {
    // Subtle drafting grid
    val gridStep = 28.dp.toPx()
    val gridColor = NexusInk.copy(alpha = 0.08f)
    var x = 0f
    while (x <= size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += gridStep
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += gridStep
    }

    // Orthographic 2D side-front projection (blends X and Z cleanly so both pushups & squats read clearly)
    val groundY = size.height * 0.76f
    drawLine(
        color = NexusInk.copy(alpha = 0.65f),
        start = Offset(size.width * 0.1f, groundY),
        end = Offset(size.width * 0.9f, groundY),
        strokeWidth = 2.5f
    )

    val scale = minOf(size.width, size.height) * 0.33f
    val originX = size.width * 0.5f

    fun map2D(v: Vec3): Offset {
        val horiz = v.z * 0.72f + v.x * 0.55f
        return Offset(
            x = originX + horiz * scale,
            y = groundY - v.y * scale
        )
    }

    val segments = listOf(
        Triple(pose.pelvis, pose.chest, "torso"),
        Triple(pose.chest, pose.neck, "torso"),
        Triple(pose.shoulderL, pose.elbowL, "arms"),
        Triple(pose.elbowL, pose.wristL, "arms"),
        Triple(pose.shoulderR, pose.elbowR, "arms"),
        Triple(pose.elbowR, pose.wristR, "arms"),
        Triple(pose.hipL, pose.kneeL, "legs"),
        Triple(pose.kneeL, pose.ankleL, "legs"),
        Triple(pose.hipR, pose.kneeR, "legs"),
        Triple(pose.kneeR, pose.ankleR, "legs")
    )

    segments.forEach { (start, end, key) ->
        val isActive = key in activeSegments || (key == "torso" && "core" in activeSegments)
        drawLine(
            color = if (isActive) NexusHotRed else NexusInk,
            start = map2D(start),
            end = map2D(end),
            strokeWidth = if (key == "torso") 14f else 9f,
            cap = StrokeCap.Round
        )
    }

    // Head & joint markers
    val headPt = map2D(pose.head)
    drawCircle(color = NexusInk, radius = 15f, center = headPt)
    drawCircle(color = NexusOffWhite, radius = 11f, center = headPt, style = Stroke(width = 2f))

    listOf(
        pose.shoulderL, pose.shoulderR, pose.elbowL, pose.elbowR,
        pose.pelvis, pose.kneeL, pose.kneeR, pose.ankleL, pose.ankleR
    ).forEach { joint ->
        drawCircle(color = NexusOffWhite, radius = 4.5f, center = map2D(joint))
        drawCircle(color = NexusInk, radius = 4.5f, center = map2D(joint), style = Stroke(width = 1.6f))
    }
}

/**
 * Zero-animation lightweight 2D static editorial character card for devices without high-end GPU support.
 */
@Composable
private fun Lightweight2DCharacterFallback(
    character: AnimeCharacterSpec,
    evolutionStage: Int,
    stageHeight: Dp,
    gpuReason: String,
    showControls: Boolean
) {
    var zoom by remember(character.key) { mutableFloatStateOf(1f) }
    val clampedStage = evolutionStage.coerceIn(1, 5)
    val stageTitle = character.evolutionStages.getOrNull(clampedStage - 1)?.name ?: "Stage $clampedStage"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("character_2d_fallback_${character.key}")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight),
            shape = RectangleShape,
            color = NexusDarkLoam,
            border = BorderStroke(1.5.dp, character.accentColor)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = 186.dp, height = 248.dp)
                        .graphicsLayer {
                            scaleX = zoom
                            scaleY = zoom
                        }
                        .clip(RectangleShape)
                        .background(NexusInk)
                ) {
                    Image(
                        painter = painterResource(id = character.portraitRes),
                        contentDescription = "${character.name} 2D portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            color = if (clampedStage >= 4) NexusGold else character.accentColor,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }

                // Top-left 2D fallback badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusInk.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, character.accentColor)
                ) {
                    NexusTypography.MonoLabel(
                        text = "2D LITE • STAGE $clampedStage ($stageTitle)",
                        color = NexusOffWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Bottom info banner
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = NexusInk.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, NexusOffWhite.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "$gpuReason • ${character.name} (${character.archetype})",
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusCream,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexusTypography.MonoLabel(
                        text = "STATIC 2D INSPECT • ZOOM ${(zoom * 100).toInt()}%",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        IconButton(
                            onClick = { zoom = (zoom - 0.1f).coerceAtLeast(0.85f) },
                            modifier = Modifier.testTag("char_2d_zoom_out")
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out 2D character")
                        }
                        IconButton(
                            onClick = { zoom = (zoom + 0.1f).coerceAtMost(1.25f) },
                            modifier = Modifier.testTag("char_2d_zoom_in")
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in 2D character")
                        }
                    }
                }
            }
        }
    }
}
