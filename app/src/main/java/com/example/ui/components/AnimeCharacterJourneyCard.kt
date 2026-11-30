package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimeJourneyEngine
import com.example.data.AnimeJourneySnapshot
import com.example.data.AnimeStatPillar
import com.example.data.CharacterProgress
import com.example.data.CompletedSession
import com.example.data.UserProfile
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reusable visual progress component representing the user's cumulative fitness journey
 * as an original cel-shaded anime hero who gains XP and visibly evolves appearance
 * across 5 distinct stages (Awakening → Training → Advanced → Elite → Legendary).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimeCharacterJourneyCard(
    profile: UserProfile,
    sessions: List<CompletedSession>,
    characters: List<CharacterProgress> = emptyList(),
    modifier: Modifier = Modifier,
    onOpenCharacters: (() -> Unit)? = null,
    onEvolveCharacter: ((String, Int) -> Unit)? = null
) {
    val snapshot = remember(profile, sessions, characters) {
        AnimeJourneyEngine.evaluate(profile, sessions, characters)
    }

    // Allows user to preview any of the 5 visual evolution forms while defaulting to their LIVE unlocked stage
    var previewStage by remember(snapshot.currentStage) { mutableIntStateOf(snapshot.currentStage) }
    val isPreviewingOther = previewStage != snapshot.currentStage
    val displayedTier = remember(previewStage) { AnimeJourneyEngine.tierForStage(previewStage) }
    val isDisplayedUnlocked = previewStage <= snapshot.currentStage

    val stageAccent by animateColorAsState(
        targetValue = displayedTier.auraColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "stage_accent"
    )
    val animatedStageProgress by animateFloatAsState(
        targetValue = snapshot.stageProgress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "stage_progress"
    )
    val animatedLevelProgress by animateFloatAsState(
        targetValue = snapshot.levelProgress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "level_progress"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("anime_character_journey_card"),
        shape = RectangleShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, stageAccent)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Editorial Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NexusInk)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ANIME HERO JOURNEY // STAGE ${displayedTier.romanNumeral} OF V",
                        style = MaterialTheme.typography.labelSmall,
                        color = stageAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "${snapshot.characterSpec.name} • ${displayedTier.name} (${displayedTier.rankTitle})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFFFDF8),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RectangleShape,
                    color = stageAccent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, stageAccent)
                ) {
                    Text(
                        text = "LV.${snapshot.rpgLevel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFFFDF8),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 2. Live Animated Evolving Anime Hero Stage Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp)
                    .background(Color(0xFF0E0D12))
                    .semantics {
                        contentDescription =
                            "Evolving anime character ${snapshot.characterSpec.name} at Stage $previewStage ${displayedTier.name}, level ${snapshot.rpgLevel}, ${snapshot.totalXp} XP, ${snapshot.totalWorkoutMinutes} workout minutes"
                    }
                    .testTag("anime_hero_evolution_canvas")
            ) {
                AnimeHeroEvolutionCanvas(
                    characterKey = snapshot.characterSpec.key,
                    evolutionStage = previewStage,
                    primaryAccent = snapshot.characterSpec.accentColor,
                    stageAuraColor = stageAccent,
                    dominantElementColor = snapshot.dominantAuraColor,
                    unlocked = isDisplayedUnlocked,
                    reducedMotion = profile.reducedMotion,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left: Active Companion Medallion + Aura Affinity Pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = snapshot.characterSpec.portraitRes),
                        contentDescription = "${snapshot.characterSpec.name} emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, stageAccent, CircleShape)
                    )
                    Surface(
                        shape = RectangleShape,
                        color = Color(0xCC121118),
                        border = BorderStroke(1.dp, snapshot.dominantAuraColor.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = snapshot.dominantAuraName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF3EFE6),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Top-right: LIVE vs PREVIEW Status Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RectangleShape,
                    color = if (!isPreviewingOther) NexusSage.copy(alpha = 0.25f) else Color(0xCC1B1924),
                    border = BorderStroke(
                        1.dp,
                        if (!isPreviewingOther) NexusSage else if (isDisplayedUnlocked) NexusGold else NexusHotRed
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!isDisplayedUnlocked) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked preview",
                                tint = NexusHotRed,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = when {
                                !isPreviewingOther -> "LIVE FORM"
                                isDisplayedUnlocked -> "PREVIEW • UNLOCKED"
                                else -> "PREVIEW • LOCKED"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFFDF8)
                        )
                    }
                }

                // Bottom overlay: Cosmetic Appearance Changes strip
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    shape = RectangleShape,
                    color = Color(0xD6121118),
                    border = BorderStroke(1.dp, stageAccent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "APPEARANCE // STAGE ${displayedTier.romanNumeral}",
                                style = MaterialTheme.typography.labelSmall,
                                color = stageAccent,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = displayedTier.visualChanges,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF3EFE6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isPreviewingOther) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RectangleShape,
                                color = stageAccent,
                                modifier = Modifier
                                    .clickable { previewStage = snapshot.currentStage }
                                    .testTag("anime_journey_reset_live_btn")
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexusInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Interactive 5-Stage Evolution Scrubber
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimeJourneyEngine.evolutionTiers.forEach { tier ->
                        val unlocked = tier.stage <= snapshot.currentStage
                        val selected = tier.stage == previewStage
                        val isLive = tier.stage == snapshot.currentStage
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { previewStage = tier.stage }
                                .testTag("anime_stage_chip_${tier.stage}"),
                            shape = RectangleShape,
                            color = when {
                                selected -> tier.auraColor.copy(alpha = 0.22f)
                                unlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                            },
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = when {
                                    selected -> tier.auraColor
                                    unlocked -> tier.auraColor.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isLive) "★ ${tier.romanNumeral}" else tier.romanNumeral,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (unlocked || selected) tier.auraColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = tier.name.take(6).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Locked Preview Requirement Banner (when previewing a higher stage)
                if (!isDisplayedUnlocked) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RectangleShape,
                        color = NexusHotRed.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, NexusHotRed.copy(alpha = 0.5f))
                    ) {
                        val xpNeed = (displayedTier.requiredXp - snapshot.totalXp).coerceAtLeast(0)
                        val minNeed = (displayedTier.requiredMinutes - snapshot.totalWorkoutMinutes).coerceAtLeast(0)
                        Text(
                            text = "Stage ${displayedTier.romanNumeral} (${displayedTier.name}) unlocks at ${displayedTier.requiredXp} XP or ${displayedTier.requiredMinutes} cumulative workout min — $xpNeed XP or $minNeed min to go!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // 4. XP & Next Evolution Progress Bars
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = NexusGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${snapshot.totalXp} XP • Level ${snapshot.rpgLevel}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (snapshot.nextTier != null) {
                                "Next Form: ${snapshot.xpToNextStage} XP or ${snapshot.minutesToNextStage}m"
                            } else {
                                "MAX EVOLUTION REACHED"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (snapshot.nextTier == null) NexusGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Primary Evolution Stage Bar
                    SegmentedEditorialProgressBar(
                        progress = animatedStageProgress,
                        fillColor = snapshot.currentTier.auraColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        heightDp = 10
                    )

                    // Fine-grained Level XP Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Level ${snapshot.rpgLevel} XP: ${snapshot.xpInCurrentLevel} / ${snapshot.xpPerLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(animatedStageProgress * 100).toInt()}% to ${snapshot.nextTier?.name ?: "Apex"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = snapshot.currentTier.auraColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    SegmentedEditorialProgressBar(
                        progress = animatedLevelProgress,
                        fillColor = NexusGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        heightDp = 5
                    )
                }

                // 5. Cumulative Workout Activity Telemetry Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JourneyMetricTile(
                        icon = Icons.Default.FitnessCenter,
                        label = "WORKOUTS",
                        value = "${snapshot.totalSessions}",
                        accent = NexusHotRed,
                        modifier = Modifier.weight(1f)
                    )
                    JourneyMetricTile(
                        icon = Icons.Default.Timer,
                        label = "TOTAL MIN",
                        value = "${snapshot.totalWorkoutMinutes}m",
                        accent = NexusSky,
                        modifier = Modifier.weight(1f)
                    )
                    JourneyMetricTile(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "STREAK",
                        value = "${snapshot.currentStreakDays}d",
                        accent = NexusGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 6. 4-Pillar RPG Attribute Bars Driven by Cumulative Category Workouts
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ACTIVITY ATTRIBUTES (CUMULATIVE TRAINING)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    snapshot.statPillars.chunked(2).forEach { rowPillars ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPillars.forEach { pillar ->
                                StatPillarTile(
                                    pillar = pillar,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 7. Action Row (Ascend Companion or Open 3D Hero Roster)
                if (onOpenCharacters != null || (snapshot.canManualEvolve && onEvolveCharacter != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (snapshot.canManualEvolve && snapshot.nextManualStage != null && onEvolveCharacter != null) {
                            Button(
                                onClick = {
                                    onEvolveCharacter(snapshot.characterSpec.key, snapshot.nextManualStage)
                                },
                                shape = RectangleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("anime_journey_ascend_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ascend Stage ${snapshot.nextManualStage}")
                            }
                        }
                        if (onOpenCharacters != null) {
                            OutlinedButton(
                                onClick = onOpenCharacters,
                                shape = RectangleShape,
                                border = BorderStroke(1.5.dp, stageAccent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("anime_journey_open_roster_btn")
                            ) {
                                Text("3D Hero & Roster", maxLines = 1)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedEditorialProgressBar(
    progress: Float,
    fillColor: Color,
    trackColor: Color,
    heightDp: Int
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
    ) {
        drawRect(color = trackColor, size = size)
        val fillW = (size.width * progress.coerceIn(0f, 1f))
        if (fillW > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(fillColor.copy(alpha = 0.85f), fillColor, Color(0xFFFFFDF8).copy(alpha = 0.85f))
                ),
                size = Size(fillW, size.height)
            )
        }
        // Subtle editorial tick dividers at 25%, 50%, 75%
        listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
            val x = size.width * frac
            drawLine(
                color = Color(0x55171717),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.5f
            )
        }
    }
}

@Composable
private fun JourneyMetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatPillarTile(
    pillar: AnimeStatPillar,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${pillar.code} • ${pillar.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = pillar.accentColor
                )
                Text(
                    text = "Lv.${pillar.level} (${pillar.minutes}m)",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
            ) {
                drawRect(color = Color(0x33808080), size = size)
                val w = size.width * pillar.progress.coerceIn(0.04f, 1f)
                drawRect(color = pillar.accentColor, size = Size(w, size.height))
            }
        }
    }
}

/**
 * Custom cel-shaded anime character canvas that visibly transforms outfit, aura,
 * armor, scarf, cape, wings, rune halo, and particle effects across stages 1 to 5.
 */
@Composable
private fun AnimeHeroEvolutionCanvas(
    characterKey: String,
    evolutionStage: Int,
    primaryAccent: Color,
    stageAuraColor: Color,
    dominantElementColor: Color,
    unlocked: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = if (reducedMotion) null else rememberInfiniteTransition(label = "anime_hero_loop")
    val breathState = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val orbitState = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )
    val waveState = transition?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "energy_wave"
    )

    // Character-specific hair & tunic palette
    val hairColor = when (characterKey) {
        "hana" -> Color(0xFF2D4B3E)
        "sora" -> Color(0xFFE6F0FA)
        "raijin" -> Color(0xFFF0C44B)
        "renji" -> Color(0xFF3A2A54)
        "aria" -> Color(0xFF9E2626)
        else -> Color(0xFF1A1B24) // Kurogane obsidian spikes
    }
    val tunicPrimary = when (characterKey) {
        "hana" -> Color(0xFF233830)
        "sora" -> Color(0xFF1C2D42)
        "raijin" -> Color(0xFF2C2618)
        "renji" -> Color(0xFF251E35)
        "aria" -> Color(0xFF331B1C)
        else -> Color(0xFF1D1D25)
    }
    val skinTone = Color(0xFFF3D7C4)
    val alphaFactor = if (unlocked) 1f else 0.52f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val activeBreath = breathState?.value ?: 0.5f
        val activeOrbit = orbitState?.value ?: 32f
        val activeWave = waveState?.value ?: 0.35f
        val cx = w * 0.5f
        val groundY = h * 0.80f
        val bobY = (activeBreath - 0.5f) * 6.dp.toPx()

        // 1. Atmospheric Anime Backdrop Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0B0A10),
                    stageAuraColor.copy(alpha = (0.10f + evolutionStage * 0.045f) * alphaFactor),
                    Color(0xFF141118)
                )
            ),
            size = size
        )

        // Subtle dojo perspective floor grid
        drawDojoFloor(cx, groundY, w, stageAuraColor.copy(alpha = 0.25f * alphaFactor), evolutionStage)

        // 2. Stage 3+: Dynamic Manga Speedlines & Sacred Geometry Rune Circle
        if (evolutionStage >= 3) {
            drawMangaSpeedlines(cx, h * 0.44f, w, h, stageAuraColor.copy(alpha = (0.10f + (evolutionStage - 2) * 0.05f) * alphaFactor))
            drawSacredRuneCircle(
                center = Offset(cx, h * 0.44f + bobY * 0.4f),
                radius = h * (0.28f + evolutionStage * 0.025f),
                rotationDeg = activeOrbit * if (evolutionStage == 5) 1f else 0.55f,
                color = stageAuraColor.copy(alpha = 0.42f * alphaFactor),
                isEclipse = evolutionStage == 5
            )
        }

        // 3. Stage 4 & 5: Twin Prismatic Energy / Starlight Wings behind hero
        if (evolutionStage >= 4) {
            drawAnimeWings(
                cx = cx,
                shoulderY = h * 0.42f + bobY,
                span = w * if (evolutionStage == 5) 0.40f else 0.30f,
                wingHeight = h * if (evolutionStage == 5) 0.30f else 0.22f,
                flapOffset = (activeBreath - 0.5f) * 9.dp.toPx(),
                primary = stageAuraColor.copy(alpha = 0.55f * alphaFactor),
                secondary = dominantElementColor.copy(alpha = 0.35f * alphaFactor),
                legendaryFeathers = evolutionStage == 5
            )
        }

        // 4. Radial Spirit Aura Glow & Stage 4+ Rising Spirit Flames
        val auraRadius = (h * (0.34f + evolutionStage * 0.05f)).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    stageAuraColor.copy(alpha = (0.24f + evolutionStage * 0.07f) * alphaFactor),
                    dominantElementColor.copy(alpha = 0.12f * alphaFactor),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.48f + bobY),
                radius = auraRadius
            ),
            center = Offset(cx, h * 0.48f + bobY),
            radius = auraRadius
        )

        if (evolutionStage >= 4) {
            drawRisingAuraFlames(
                cx = cx,
                groundY = groundY,
                bodyWidth = h * 0.24f,
                flameHeight = h * (0.34f + (evolutionStage - 4) * 0.12f),
                phase = activeWave,
                color = stageAuraColor.copy(alpha = 0.38f * alphaFactor)
            )
        }

        // 5. Ground Aura Shockwave Ring (grows with each stage)
        val ringRx = h * (0.22f + evolutionStage * 0.032f)
        val ringRy = h * 0.045f
        drawOval(
            color = stageAuraColor.copy(alpha = 0.55f * alphaFactor),
            topLeft = Offset(cx - ringRx, groundY - ringRy),
            size = Size(ringRx * 2f, ringRy * 2f),
            style = Stroke(width = (1.6f + evolutionStage * 0.4f).dp.toPx())
        )
        if (evolutionStage >= 2) {
            val pulseScale = 1f + activeWave * 0.32f
            drawOval(
                color = dominantElementColor.copy(alpha = (1f - activeWave) * 0.55f * alphaFactor),
                topLeft = Offset(cx - ringRx * pulseScale, groundY - ringRy * pulseScale),
                size = Size(ringRx * 2f * pulseScale, ringRy * 2f * pulseScale),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // 6. Stage 3+: Billowing Battle Cape behind character
        if (evolutionStage >= 3) {
            drawBattleCape(
                cx = cx,
                shoulderY = h * 0.39f + bobY,
                groundY = groundY - 4.dp.toPx(),
                sway = sin(activeOrbit * PI / 180.0).toFloat() * 10.dp.toPx(),
                capeColor = if (evolutionStage == 5) Color(0xFF28182E) else tunicPrimary,
                trimColor = stageAuraColor.copy(alpha = 0.85f * alphaFactor)
            )
        }

        // 7. Cel-Shaded Full-Body Anime Hero Figure
        drawAnimeHeroFigure(
            cx = cx,
            groundY = groundY,
            scale = h / 260.dp.toPx(),
            bobY = bobY,
            sway = sin(activeOrbit * PI / 180.0).toFloat(),
            evolutionStage = evolutionStage,
            characterKey = characterKey,
            hairColor = hairColor.copy(alpha = alphaFactor),
            tunicColor = tunicPrimary.copy(alpha = alphaFactor),
            skinColor = skinTone.copy(alpha = alphaFactor),
            accentColor = primaryAccent.copy(alpha = alphaFactor),
            stageAuraColor = stageAuraColor.copy(alpha = alphaFactor)
        )

        // 8. Stage 2+: Orbiting Energy Sigils / Stage 5 Constellation Orbs & Lightning Arcs
        if (evolutionStage >= 2) {
            val orbCount = when (evolutionStage) {
                2 -> 2
                3 -> 3
                4 -> 4
                else -> 6
            }
            for (i in 0 until orbCount) {
                val angleRad = Math.toRadians((activeOrbit + i * (360.0 / orbCount)))
                val ox = cx + cos(angleRad).toFloat() * h * (0.28f + evolutionStage * 0.025f)
                val oy = h * 0.48f + bobY + sin(angleRad).toFloat() * h * 0.11f
                val orbColor = if (i % 2 == 0) stageAuraColor else dominantElementColor
                drawCircle(
                    color = orbColor.copy(alpha = 0.35f * alphaFactor),
                    radius = (5f + evolutionStage * 1.1f).dp.toPx(),
                    center = Offset(ox, oy)
                )
                drawCircle(
                    color = Color(0xFFFFFDF8).copy(alpha = 0.9f * alphaFactor),
                    radius = (2.4f + evolutionStage * 0.45f).dp.toPx(),
                    center = Offset(ox, oy)
                )
            }
        }

        // Stage 5: Crackling Kinetic Lightning Arcs
        if (evolutionStage == 5) {
            drawLightningArc(
                start = Offset(cx - h * 0.25f, h * 0.30f + bobY),
                end = Offset(cx - h * 0.10f, h * 0.56f + bobY),
                jitter = (activeWave - 0.5f) * 14.dp.toPx(),
                color = NexusGold.copy(alpha = 0.85f * alphaFactor)
            )
            drawLightningArc(
                start = Offset(cx + h * 0.26f, h * 0.28f + bobY),
                end = Offset(cx + h * 0.11f, h * 0.54f + bobY),
                jitter = -(activeWave - 0.5f) * 14.dp.toPx(),
                color = Color(0xFFFFFDF8).copy(alpha = 0.8f * alphaFactor)
            )
        }

        // Rising ambient spirit sparks (more sparks at higher stages)
        val sparkCount = 4 + evolutionStage * 3
        for (i in 0 until sparkCount) {
            val seed = (i * 0.173f + activeWave) % 1f
            val sx = cx + sin((i * 2.1 + activeOrbit * 0.02)).toFloat() * w * 0.36f
            val sy = groundY - seed * h * 0.72f
            val sparkAlpha = (1f - seed) * 0.75f * alphaFactor
            drawCircle(
                color = if (i % 3 == 0) Color(0xFFFFFDF8).copy(alpha = sparkAlpha) else stageAuraColor.copy(alpha = sparkAlpha),
                radius = (1.5f + (i % 3)).dp.toPx(),
                center = Offset(sx, sy)
            )
        }
    }
}

private fun DrawScope.drawDojoFloor(
    cx: Float,
    groundY: Float,
    w: Float,
    lineColor: Color,
    stage: Int
) {
    drawLine(
        color = lineColor.copy(alpha = 0.5f),
        start = Offset(0f, groundY),
        end = Offset(w, groundY),
        strokeWidth = 1.dp.toPx()
    )
    for (i in -3..3) {
        val topX = cx + i * w * 0.08f
        val botX = cx + i * w * 0.22f
        drawLine(
            color = lineColor.copy(alpha = 0.22f + stage * 0.04f),
            start = Offset(topX, groundY),
            end = Offset(botX, size.height),
            strokeWidth = 1.dp.toPx()
        )
    }
}

private fun DrawScope.drawMangaSpeedlines(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    color: Color
) {
    val lines = 24
    val innerR = h * 0.26f
    val outerR = maxOf(w, h) * 0.75f
    for (i in 0 until lines) {
        val angle = (i * (360f / lines)) * (PI / 180.0)
        val sx = cx + cos(angle).toFloat() * innerR
        val sy = cy + sin(angle).toFloat() * innerR
        val ex = cx + cos(angle).toFloat() * outerR
        val ey = cy + sin(angle).toFloat() * outerR
        drawLine(
            color = color,
            start = Offset(sx, sy),
            end = Offset(ex, ey),
            strokeWidth = if (i % 2 == 0) 2.dp.toPx() else 1.dp.toPx()
        )
    }
}

private fun DrawScope.drawSacredRuneCircle(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
    isEclipse: Boolean
) {
    rotate(degrees = rotationDeg, pivot = center) {
        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = Stroke(width = 1.6.dp.toPx())
        )
        drawCircle(
            color = color.copy(alpha = color.alpha * 0.6f),
            radius = radius * 0.84f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        // Inscribed sacred hexagon
        val hexPath = Path()
        for (i in 0 until 6) {
            val a = Math.toRadians(i * 60.0)
            val px = center.x + cos(a).toFloat() * radius * 0.84f
            val py = center.y + sin(a).toFloat() * radius * 0.84f
            if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
        }
        hexPath.close()
        drawPath(hexPath, color = color.copy(alpha = color.alpha * 0.55f), style = Stroke(width = 1.1.dp.toPx()))

        if (isEclipse) {
            drawCircle(
                color = Color(0xFF0A090F),
                radius = radius * 0.56f,
                center = center
            )
            drawCircle(
                color = NexusGold.copy(alpha = 0.85f),
                radius = radius * 0.58f,
                center = center,
                style = Stroke(width = 2.4.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawAnimeWings(
    cx: Float,
    shoulderY: Float,
    span: Float,
    wingHeight: Float,
    flapOffset: Float,
    primary: Color,
    secondary: Color,
    legendaryFeathers: Boolean
) {
    listOf(-1f, 1f).forEach { dir ->
        val wingPath = Path().apply {
            moveTo(cx + dir * 10.dp.toPx(), shoulderY + 6.dp.toPx())
            cubicTo(
                cx + dir * span * 0.45f, shoulderY - wingHeight * 0.55f + flapOffset,
                cx + dir * span * 0.85f, shoulderY - wingHeight * 0.35f + flapOffset,
                cx + dir * span, shoulderY - wingHeight * 0.10f + flapOffset
            )
            lineTo(cx + dir * span * 0.72f, shoulderY + wingHeight * 0.18f + flapOffset * 0.5f)
            lineTo(cx + dir * span * 0.82f, shoulderY + wingHeight * 0.36f)
            lineTo(cx + dir * span * 0.48f, shoulderY + wingHeight * 0.42f)
            lineTo(cx + dir * 12.dp.toPx(), shoulderY + wingHeight * 0.24f)
            close()
        }
        drawPath(
            path = wingPath,
            brush = Brush.linearGradient(
                colors = listOf(primary, secondary),
                start = Offset(cx, shoulderY),
                end = Offset(cx + dir * span, shoulderY - wingHeight * 0.2f)
            )
        )
        drawPath(
            path = wingPath,
            color = Color(0xCCFFFDF8),
            style = Stroke(width = 1.2.dp.toPx())
        )
        if (legendaryFeathers) {
            // Secondary upper celestial pinion wing
            val upper = Path().apply {
                moveTo(cx + dir * 12.dp.toPx(), shoulderY - 2.dp.toPx())
                lineTo(cx + dir * span * 0.92f, shoulderY - wingHeight * 0.65f + flapOffset)
                lineTo(cx + dir * span * 0.62f, shoulderY - wingHeight * 0.28f + flapOffset)
                close()
            }
            drawPath(upper, color = NexusGold.copy(alpha = 0.52f))
        }
    }
}

private fun DrawScope.drawRisingAuraFlames(
    cx: Float,
    groundY: Float,
    bodyWidth: Float,
    flameHeight: Float,
    phase: Float,
    color: Color
) {
    val count = 5
    for (i in 0 until count) {
        val offsetX = (i - 2) * (bodyWidth * 0.32f)
        val localH = flameHeight * (0.65f + 0.35f * sin((phase * 2 * PI + i).toDouble()).toFloat())
        val flame = Path().apply {
            moveTo(cx + offsetX - 10.dp.toPx(), groundY)
            quadraticTo(
                cx + offsetX - 4.dp.toPx(), groundY - localH * 0.55f,
                cx + offsetX, groundY - localH
            )
            quadraticTo(
                cx + offsetX + 6.dp.toPx(), groundY - localH * 0.5f,
                cx + offsetX + 10.dp.toPx(), groundY
            )
            close()
        }
        drawPath(flame, color = color)
    }
}

private fun DrawScope.drawBattleCape(
    cx: Float,
    shoulderY: Float,
    groundY: Float,
    sway: Float,
    capeColor: Color,
    trimColor: Color
) {
    val cape = Path().apply {
        moveTo(cx - 20.dp.toPx(), shoulderY)
        lineTo(cx + 20.dp.toPx(), shoulderY)
        quadraticTo(
            cx + 34.dp.toPx() + sway * 0.6f, (shoulderY + groundY) * 0.55f,
            cx + 42.dp.toPx() + sway, groundY
        )
        lineTo(cx - 32.dp.toPx() + sway * 0.8f, groundY - 4.dp.toPx())
        quadraticTo(
            cx - 28.dp.toPx() + sway * 0.4f, (shoulderY + groundY) * 0.55f,
            cx - 20.dp.toPx(), shoulderY
        )
        close()
    }
    drawPath(cape, color = capeColor)
    drawPath(cape, color = trimColor, style = Stroke(width = 1.6.dp.toPx()))
}

private fun DrawScope.drawAnimeHeroFigure(
    cx: Float,
    groundY: Float,
    scale: Float,
    bobY: Float,
    sway: Float,
    evolutionStage: Int,
    characterKey: String,
    hairColor: Color,
    tunicColor: Color,
    skinColor: Color,
    accentColor: Color,
    stageAuraColor: Color
) {
    val u = 1.dp.toPx() * scale
    val headCy = groundY - 122f * u + bobY
    val neckY = headCy + 16f * u
    val shoulderY = neckY + 6f * u
    val waistY = shoulderY + 40f * u
    val hipY = waistY + 10f * u
    val kneeY = hipY + 26f * u
    val ankleY = groundY - 4f * u

    // Legs in athletic martial stance
    val leftLeg = Path().apply {
        moveTo(cx - 13f * u, hipY)
        lineTo(cx - 22f * u, kneeY)
        lineTo(cx - 26f * u, ankleY)
        lineTo(cx - 13f * u, ankleY)
        lineTo(cx - 9f * u, kneeY)
        lineTo(cx - 2f * u, hipY)
        close()
    }
    val rightLeg = Path().apply {
        moveTo(cx + 2f * u, hipY)
        lineTo(cx + 9f * u, kneeY)
        lineTo(cx + 13f * u, ankleY)
        lineTo(cx + 26f * u, ankleY)
        lineTo(cx + 22f * u, kneeY)
        lineTo(cx + 13f * u, hipY)
        close()
    }
    drawPath(leftLeg, color = Color(0xFF14131B))
    drawPath(rightLeg, color = Color(0xFF14131B))
    // Boots with stage-scaled glowing greaves
    val greaveColor = if (evolutionStage >= 3) stageAuraColor else accentColor
    drawRect(color = greaveColor.copy(alpha = 0.85f), topLeft = Offset(cx - 27f * u, ankleY - 12f * u), size = Size(15f * u, 12f * u))
    drawRect(color = greaveColor.copy(alpha = 0.85f), topLeft = Offset(cx + 12f * u, ankleY - 12f * u), size = Size(15f * u, 12f * u))

    // Torso (V-tapered martial artist tunic)
    val torso = Path().apply {
        moveTo(cx - 21f * u, shoulderY)
        lineTo(cx + 21f * u, shoulderY)
        lineTo(cx + 13f * u, waistY)
        lineTo(cx + 18f * u, hipY + 8f * u)
        lineTo(cx - 18f * u, hipY + 8f * u)
        lineTo(cx - 13f * u, waistY)
        close()
    }
    drawPath(torso, color = tunicColor)
    // Diagonal anime martial lapel & glowing chest crest
    drawLine(
        color = if (evolutionStage >= 4) NexusGold else accentColor,
        start = Offset(cx - 12f * u, shoulderY + 2f * u),
        end = Offset(cx + 9f * u, waistY - 2f * u),
        strokeWidth = 2.4f * u
    )
    drawLine(
        color = if (evolutionStage >= 4) NexusGold else accentColor,
        start = Offset(cx + 12f * u, shoulderY + 2f * u),
        end = Offset(cx - 4f * u, shoulderY + 20f * u),
        strokeWidth = 2f * u
    )

    // Waist Obi Sash
    drawRect(
        color = stageAuraColor,
        topLeft = Offset(cx - 14f * u, waistY - 3f * u),
        size = Size(28f * u, 7f * u)
    )

    // Arms (heroic athletic guard stance)
    val leftArm = Path().apply {
        moveTo(cx - 20f * u, shoulderY + 2f * u)
        lineTo(cx - 33f * u, shoulderY + 24f * u)
        lineTo(cx - 26f * u, shoulderY + 42f * u)
        lineTo(cx - 18f * u, shoulderY + 39f * u)
        lineTo(cx - 23f * u, shoulderY + 23f * u)
        lineTo(cx - 13f * u, shoulderY + 12f * u)
        close()
    }
    val rightArm = Path().apply {
        moveTo(cx + 20f * u, shoulderY + 2f * u)
        lineTo(cx + 33f * u, shoulderY + 24f * u)
        lineTo(cx + 26f * u, shoulderY + 42f * u)
        lineTo(cx + 18f * u, shoulderY + 39f * u)
        lineTo(cx + 23f * u, shoulderY + 23f * u)
        lineTo(cx + 13f * u, shoulderY + 12f * u)
        close()
    }
    drawPath(leftArm, color = skinColor)
    drawPath(rightArm, color = skinColor)

    // Hand wraps / Stage 2+ glowing bracers / Stage 3+ charged energy gauntlets
    val gauntletColor = if (evolutionStage >= 3) stageAuraColor else Color(0xFFE7E2D8)
    drawCircle(color = gauntletColor, radius = (5.5f + evolutionStage * 0.4f) * u, center = Offset(cx - 22f * u, shoulderY + 41f * u))
    drawCircle(color = gauntletColor, radius = (5.5f + evolutionStage * 0.4f) * u, center = Offset(cx + 22f * u, shoulderY + 41f * u))
    if (evolutionStage >= 3) {
        // Charged aura around fists
        drawCircle(color = stageAuraColor.copy(alpha = 0.36f), radius = 11f * u, center = Offset(cx - 22f * u, shoulderY + 41f * u))
        drawCircle(color = stageAuraColor.copy(alpha = 0.36f), radius = 11f * u, center = Offset(cx + 22f * u, shoulderY + 41f * u))
    }

    // Stage 3+: Sculpted Armored Shoulder Pauldrons
    if (evolutionStage >= 3) {
        val armorColor = if (evolutionStage == 5) NexusGold else Color(0xFF2B2A35)
        val leftPauldron = Path().apply {
            moveTo(cx - 14f * u, shoulderY - 3f * u)
            lineTo(cx - 31f * u, shoulderY + 2f * u)
            lineTo(cx - 28f * u, shoulderY + 14f * u)
            lineTo(cx - 15f * u, shoulderY + 9f * u)
            close()
        }
        val rightPauldron = Path().apply {
            moveTo(cx + 14f * u, shoulderY - 3f * u)
            lineTo(cx + 31f * u, shoulderY + 2f * u)
            lineTo(cx + 28f * u, shoulderY + 14f * u)
            lineTo(cx + 15f * u, shoulderY + 9f * u)
            close()
        }
        drawPath(leftPauldron, color = armorColor)
        drawPath(leftPauldron, color = stageAuraColor, style = Stroke(width = 1.5f * u))
        drawPath(rightPauldron, color = armorColor)
        drawPath(rightPauldron, color = stageAuraColor, style = Stroke(width = 1.5f * u))
    }

    // Stage 2+: Wind-Swept Anime Scarf
    if (evolutionStage >= 2) {
        val scarfTail = Path().apply {
            moveTo(cx + 8f * u, neckY + 2f * u)
            cubicTo(
                cx + 26f * u, neckY - 2f * u + sway * 5f * u,
                cx + 42f * u, neckY + 14f * u - sway * 6f * u,
                cx + 56f * u, neckY + 6f * u + sway * 7f * u
            )
            lineTo(cx + 52f * u, neckY + 15f * u + sway * 7f * u)
            cubicTo(
                cx + 36f * u, neckY + 22f * u - sway * 5f * u,
                cx + 22f * u, neckY + 10f * u,
                cx + 6f * u, neckY + 9f * u
            )
            close()
        }
        drawPath(scarfTail, color = accentColor)
        drawRect(
            color = accentColor,
            topLeft = Offset(cx - 11f * u, neckY),
            size = Size(22f * u, 7f * u)
        )
    }

    // Neck & Cel-Shaded Anime Head (sharp anime chin jawline)
    drawRect(color = skinColor, topLeft = Offset(cx - 4.5f * u, neckY - 4f * u), size = Size(9f * u, 9f * u))
    val facePath = Path().apply {
        moveTo(cx - 12f * u, headCy - 6f * u)
        lineTo(cx + 12f * u, headCy - 6f * u)
        lineTo(cx + 11f * u, headCy + 6f * u)
        lineTo(cx, headCy + 15f * u)
        lineTo(cx - 11f * u, headCy + 6f * u)
        close()
    }
    drawPath(facePath, color = skinColor)

    // Expressive Anime Eyes (glow brightly from Stage 2 onward!)
    val eyeGlow = if (evolutionStage >= 2) stageAuraColor else Color(0xFF171717)
    drawRect(color = eyeGlow, topLeft = Offset(cx - 7.5f * u, headCy + 1f * u), size = Size(4.6f * u, 2.4f * u))
    drawRect(color = eyeGlow, topLeft = Offset(cx + 2.9f * u, headCy + 1f * u), size = Size(4.6f * u, 2.4f * u))
    if (evolutionStage >= 4) {
        // Intense eye flare trails
        drawLine(
            color = stageAuraColor.copy(alpha = 0.7f),
            start = Offset(cx - 7.5f * u, headCy + 2.2f * u),
            end = Offset(cx - 15f * u, headCy - 1f * u),
            strokeWidth = 1.4f * u
        )
        drawLine(
            color = stageAuraColor.copy(alpha = 0.7f),
            start = Offset(cx + 7.5f * u, headCy + 2.2f * u),
            end = Offset(cx + 15f * u, headCy - 1f * u),
            strokeWidth = 1.4f * u
        )
    }

    // Stylized Spiky / Flowing Anime Hair Silhouette
    val hair = Path().apply {
        moveTo(cx - 14f * u, headCy + 2f * u)
        lineTo(cx - 18f * u, headCy - 9f * u)
        lineTo(cx - 11f * u, headCy - 16f * u)
        lineTo(cx - 13f * u, headCy - 23f * u)
        lineTo(cx - 3f * u, headCy - 18f * u)
        lineTo(cx + 2f * u, headCy - 26f * u) // Center anime spike
        lineTo(cx + 8f * u, headCy - 17f * u)
        lineTo(cx + 16f * u, headCy - 21f * u)
        lineTo(cx + 14f * u, headCy - 10f * u)
        lineTo(cx + 18f * u, headCy - 3f * u)
        lineTo(cx + 12f * u, headCy + 2f * u)
        // Forehead bangs
        lineTo(cx + 8f * u, headCy - 5f * u)
        lineTo(cx + 2f * u, headCy - 1f * u)
        lineTo(cx - 3f * u, headCy - 6f * u)
        lineTo(cx - 9f * u, headCy - 2f * u)
        close()
    }
    drawPath(hair, color = hairColor)
    if (characterKey == "hana" || characterKey == "sora" || characterKey == "aria") {
        // Subtle twin side hair locks framing face
        drawLine(color = hairColor, start = Offset(cx - 12f * u, headCy), end = Offset(cx - 15f * u, neckY + 12f * u), strokeWidth = 3f * u)
        drawLine(color = hairColor, start = Offset(cx + 12f * u, headCy), end = Offset(cx + 15f * u, neckY + 12f * u), strokeWidth = 3f * u)
    }

    // Stage 4 & 5: Sovereign Crown / Celestial Crest above forehead
    if (evolutionStage >= 4) {
        val crown = Path().apply {
            moveTo(cx - 11f * u, headCy - 15f * u)
            lineTo(cx - 15f * u, headCy - 29f * u)
            lineTo(cx - 5f * u, headCy - 20f * u)
            lineTo(cx, headCy - 34f * u)
            lineTo(cx + 5f * u, headCy - 20f * u)
            lineTo(cx + 15f * u, headCy - 29f * u)
            lineTo(cx + 11f * u, headCy - 15f * u)
            close()
        }
        drawPath(crown, color = NexusGold)
        drawPath(crown, color = Color(0xFFFFFDF8), style = Stroke(width = 1f * u))
    }

    // Stage 3+: Floating Luminous Halo behind head
    if (evolutionStage >= 3) {
        drawCircle(
            color = stageAuraColor.copy(alpha = 0.78f),
            radius = (24f + (evolutionStage - 3) * 4f) * u,
            center = Offset(cx, headCy - 6f * u),
            style = Stroke(width = (1.8f + (evolutionStage - 3) * 0.6f) * u)
        )
    }
}

private fun DrawScope.drawLightningArc(
    start: Offset,
    end: Offset,
    jitter: Float,
    color: Color
) {
    val mid1 = Offset(
        start.x + (end.x - start.x) * 0.33f + jitter,
        start.y + (end.y - start.y) * 0.33f
    )
    val mid2 = Offset(
        start.x + (end.x - start.x) * 0.66f - jitter * 0.8f,
        start.y + (end.y - start.y) * 0.66f
    )
    val bolt = Path().apply {
        moveTo(start.x, start.y)
        lineTo(mid1.x, mid1.y)
        lineTo(mid2.x, mid2.y)
        lineTo(end.x, end.y)
    }
    drawPath(
        path = bolt,
        color = color,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Miter)
    )
}
