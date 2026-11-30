package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RankSystem
import com.example.i18n.LocalStrings
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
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
        shape = RectangleShape,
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
    modifier: Modifier = Modifier
) {
    val rank = RankSystem.rankForXp(totalXp)
    val nextRank = RankSystem.nextRankForXp(totalXp)
    val progress = RankSystem.progressToNext(totalXp)

    NexusCard(
        modifier = modifier,
        variant = NexusCardVariant.Default,
        shape = RectangleShape,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RectangleShape,
                    color = NexusHotRed.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NexusHotRed)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = "Current fictional rank",
                            tint = NexusHotRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    NexusTypography.Title(
                        text = if (language == "hi") rank.nameHi else rank.name.uppercase(),
                        fontWeight = FontWeight.Bold
                    )
                    NexusTypography.MonoLabel(
                        text = rank.badgeTitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        uppercase = false
                    )
                }
            }
            NexusTypography.MonoBadge(
                text = "$totalXp XP",
                accentColor = NexusGold
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(NexusTheme.colors.xpTrack),
            color = NexusHotRed,
            trackColor = NexusTheme.colors.xpTrack
        )
        Spacer(Modifier.height(8.dp))
        NexusTypography.MonoLabel(
            text = if (nextRank != null) {
                "Next tier: ${nextRank.name} (${nextRank.minXp - totalXp} XP to go)"
            } else {
                "Maximum fictional rank achieved — Monarch Tier"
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
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RectangleShape,
        icon = {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Rank level up",
                tint = NexusGold,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            NexusTypography.Headline(
                text = "RANK ASCENDED: ${newRankName.uppercase()}",
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            NexusTypography.Body(
                text = "Your steady, pressure-free consistency unlocked the fictional $newRankName tier! Check the Character Collection for new companions and cosmetic evolution stages."
            )
        },
        confirmButton = {
            NexusButton(
                text = "Continue",
                onClick = onDismiss,
                size = NexusButtonSize.Compact,
                shape = RectangleShape,
                testTag = "dismiss_level_up_button"
            )
        }
    )
}
