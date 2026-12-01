package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RankSystem
import com.example.i18n.LocalStrings
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusTheme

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

@Composable
fun LevelUpDialog(
    newRankName: String,
    reducedMotion: Boolean = false,
    onDismiss: () -> Unit
) {
    val templateTheme = NexusTheme.templateTheme
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .testTag("level_up_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, templateTheme.accent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Character-themed GPU Level-Up Aura Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .background(NexusDarkLoam),
                    contentAlignment = Alignment.Center
                ) {
                    CharacterLevelUpAuraCanvas(
                        auraStyle = templateTheme.auraStyle,
                        primaryAccent = templateTheme.accent,
                        secondaryAccent = templateTheme.secondaryAccent,
                        reducedMotion = reducedMotion,
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("level_up_aura_canvas")
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Interactive3DRankCoreBadge(
                            templateTheme = templateTheme,
                            reducedMotion = reducedMotion,
                            size = 86.dp
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = templateTheme.accent.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, templateTheme.secondaryAccent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Rank level up",
                                    tint = templateTheme.secondaryAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${templateTheme.auraName.uppercase()} ACTIVATED",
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
                        text = "${templateTheme.rankTitlePrefix.uppercase()} ASCENSION",
                        color = templateTheme.accent
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "RANK ASCENDED: ${newRankName.uppercase()}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    NexusTypography.Body(
                        text = "Your consistency unlocked the $newRankName tier in Fit Ness! Check the Character Collection for new companions and evolution stages.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    NexusButton(
                        text = "Continue Journey",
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
