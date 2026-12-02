package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RankSystem
import com.example.i18n.LocalStrings
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.LevelUpEvent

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
 * Slides smoothly upward from the bottom of the screen with spring physics, themed to the user's
 * active Anime Franchise World, displaying previous -> new level, earned XP, hero emblem, and rank unlock.
 */
@Composable
fun LevelUpDialog(
    newRankName: String = "",
    event: LevelUpEvent? = null,
    heroPosterRes: Int = 0,
    reducedMotion: Boolean = false,
    onDismiss: () -> Unit
) {
    val templateTheme = NexusTheme.templateTheme
    val riseProgress = remember { Animatable(if (reducedMotion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (!reducedMotion) {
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
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val t = riseProgress.value
                        translationY = t * 420f
                        alpha = (1f - t * 0.7f).coerceIn(0f, 1f)
                        scaleX = 0.94f + (1f - t) * 0.06f
                        scaleY = 0.94f + (1f - t) * 0.06f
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
                    // Anime World Stage Header with Particle/Energy Aura & Hero Artwork
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Leveled up to",
                                    tint = templateTheme.accent
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = templateTheme.accent
                                ) {
                                    Text(
                                        text = "LVL ${event.newLevel}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Black,
                                        color = NexusOffWhite,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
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
