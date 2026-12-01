package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.BatteryLevelTier
import com.example.data.DeviceBatteryState
import com.example.data.PlayerAvatarCatalog
import com.example.data.rememberDeviceBatteryState
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusTheme

/**
 * Compact top status & app info header that respects Android's top status bar insets
 * via [statusBarsPadding], displays real-time device battery percentage & charging bolt,
 * and offers an expandable App Info & System Sync status drawer.
 */
@Composable
fun TopStatusAppInfoBar(
    isOnline: Boolean,
    onOpenTimetable: () -> Unit,
    avatarKey: String = "martial_artist",
    onOpenProfile: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val battery by rememberDeviceBatteryState()
    var expanded by remember { mutableStateOf(false) }
    val appName = stringResource(id = R.string.app_name)
    val versionLabel = "v${BuildConfig.VERSION_NAME}"
    val syncColor = if (isOnline) NexusSage else NexusHotRed
    val brandAccent = NexusTheme.templateTheme.accent
    val avatar = remember(avatarKey) { PlayerAvatarCatalog.byKey(avatarKey) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_status_app_info_bar"),
        color = MaterialTheme.colorScheme.surface,
        shape = RectangleShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Fit Ness Brand Logo & App Info Badge
                Surface(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(min = 42.dp)
                        .clickable { expanded = !expanded }
                        .testTag("app_info_badge_btn"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (expanded) brandAccent else NexusTheme.colors.cardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_fit_ness_brand_logo),
                            contentDescription = "Fit Ness brand icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(syncColor)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Collapse app info" else "Expand app info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Right: Quick Timetable button + Player Muscular Anime Avatar + Battery Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onOpenTimetable,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_bar_open_timetable_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Open Daily Timetable",
                            tint = brandAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    if (onOpenProfile != null) {
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clickable(onClick = onOpenProfile)
                                .testTag("top_bar_profile_avatar_btn"),
                            shape = CircleShape,
                            border = BorderStroke(2.dp, avatar.auraPrimary),
                            color = avatar.auraPrimary.copy(alpha = 0.14f)
                        ) {
                            Image(
                                painter = painterResource(id = avatar.portraitRes),
                                contentDescription = "Open ${avatar.title} profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .padding(2.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    DeviceBatteryPill(battery = battery)
                }
            }

            // Expandable App Info & Live System Sync Status Card
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                        .testTag("app_info_expanded_card"),
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, NexusTheme.colors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = NexusHotRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$appName • $versionLabel",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = {
                                    expanded = false
                                    onOpenTimetable()
                                },
                                modifier = Modifier.testTag("app_info_jump_timetable_btn")
                            ) {
                                Text("Daily Schedule")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = syncColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isOnline) {
                                        "Cloud Sync Active"
                                    } else {
                                        "Offline Mode • Auto-Sync Ready"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = syncColor
                                )
                            }

                            Text(
                                text = "${battery.statusText} • ${battery.percent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = batteryAccentColor(battery.tier)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = NexusTheme.colors.cardBorder)
        }
    }
}

fun batteryAccentColor(tier: BatteryLevelTier): Color = when (tier) {
    BatteryLevelTier.HEALTHY -> NexusSage
    BatteryLevelTier.CAUTION -> NexusGold
    BatteryLevelTier.LOW -> NexusHotRed
}

@Composable
fun DeviceBatteryPill(
    battery: DeviceBatteryState,
    modifier: Modifier = Modifier
) {
    val accent = batteryAccentColor(battery.tier)
    val a11yText = buildString {
        append("Device battery ${battery.percent} percent")
        if (battery.isCharging) append(", charging")
    }

    Surface(
        modifier = modifier
            .heightIn(min = 36.dp)
            .semantics { contentDescription = a11yText }
            .testTag("device_battery_pill"),
        shape = RectangleShape,
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            DynamicBatteryGlyph(
                percent = battery.percent,
                accentColor = accent,
                modifier = Modifier.size(width = 24.dp, height = 13.dp)
            )
            if (battery.isCharging) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Charging",
                    tint = accent,
                    modifier = Modifier
                        .size(14.dp)
                        .testTag("battery_charging_bolt")
                )
            }
            Text(
                text = "${battery.percent}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.testTag("battery_percent_text")
            )
        }
    }
}

@Composable
private fun DynamicBatteryGlyph(
    percent: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val capWidth = size.width * 0.12f
        val capHeight = size.height * 0.44f
        val bodyWidth = size.width - capWidth - 2f
        val strokePx = 1.6.dp.toPx()

        // Outer battery shell
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(0f, 0f),
            size = Size(bodyWidth, size.height),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = Stroke(width = strokePx)
        )

        // Positive battery terminal cap on right
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(bodyWidth + 1.5f, (size.height - capHeight) / 2f),
            size = Size(capWidth, capHeight),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
        )

        // Dynamic proportional fill level
        val inset = strokePx + 1.4.dp.toPx()
        val maxFillW = (bodyWidth - inset * 2f).coerceAtLeast(0f)
        val fillFraction = (percent.coerceIn(0, 100) / 100f)
        val fillW = maxFillW * fillFraction
        if (fillW > 0.5f) {
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(inset, inset),
                size = Size(fillW, (size.height - inset * 2f).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
        }
    }
}
