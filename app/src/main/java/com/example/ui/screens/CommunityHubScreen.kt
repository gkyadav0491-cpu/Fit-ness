package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CharacterCatalog
import com.example.data.CommunityMessage
import com.example.data.LeaderboardEntry
import com.example.data.LocalIsOnline
import com.example.data.RankSystem
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.NexusButton
import com.example.ui.components.NexusButtonSize
import com.example.ui.components.NexusButtonVariant
import com.example.ui.components.NexusCard
import com.example.ui.components.NexusCardVariant
import com.example.ui.components.NexusTypography
import com.example.ui.theme.NexusDarkLoam
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusInk
import com.example.ui.theme.NexusOffWhite
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.viewmodel.NexusViewModel
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Multi-player Community Hub combining:
 * 1. Real-Time Global Leaderboard (Top 3 Podium + Ranked List + +1 Peer Kudos)
 * 2. Live Player-to-Player Chat Rooms (#General, #Workouts, #Habits, #Partners)
 */
@Composable
fun CommunityHubScreen(
    viewModel: NexusViewModel,
    initialTab: Int = 0
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_hub_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("LEADERBOARD") },
                icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_community_leaderboard")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("PLAYER CHAT") },
                icon = { Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_community_chat")
            )
        }

        if (selectedTab == 0) {
            LeaderboardTab(viewModel = viewModel)
        } else {
            PlayerChatTab(viewModel = viewModel)
        }
    }
}

@Composable
private fun LeaderboardTab(viewModel: NexusViewModel) {
    val entries by viewModel.leaderboard.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val myUid = viewModel.currentUserId
    val isOnline = LocalIsOnline.current

    val myRankIndex = entries.indexOfFirst { it.userId == myUid }
    val myRankLabel = if (myRankIndex >= 0) "#${myRankIndex + 1}" else "Syncing..."

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("leaderboard_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = if (isOnline) "LIVE MULTI-PLAYER STANDINGS // ${entries.size} PLAYERS" else "CACHED STANDINGS • OFFLINE MODE",
                title = "GLOBAL LEADERBOARD",
                action = {
                    NexusButton(
                        text = "Sync",
                        onClick = { viewModel.syncMyLeaderboardNow() },
                        variant = NexusButtonVariant.Ghost,
                        size = NexusButtonSize.Compact,
                        leadingIcon = Icons.Default.Refresh,
                        testTag = "leaderboard_sync_btn"
                    )
                }
            )
        }

        // Current Player Standing Banner
        item {
            val myRank = RankSystem.rankForXp(profile.totalXp)
            val myAvatar = CharacterCatalog.byKey(profile.avatarKey)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("my_leaderboard_card"),
                shape = RectangleShape,
                color = NexusDarkLoam,
                border = BorderStroke(1.5.dp, NexusHotRed)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RectangleShape,
                            border = BorderStroke(1.5.dp, NexusGold)
                        ) {
                            Image(
                                painter = painterResource(id = myAvatar.portraitRes),
                                contentDescription = profile.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            NexusTypography.MonoLabel(text = "YOUR LIVE POSITION", color = NexusHotRed)
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NexusOffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${myRank.name} • ${profile.completedSessionsCount} sessions",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusOffWhite.copy(alpha = 0.72f)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = myRankLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = NexusGold
                        )
                        NexusTypography.MonoLabel(text = "${profile.totalXp} XP", color = NexusOffWhite)
                    }
                }
            }
        }

        // Top 3 Editorial Podium
        if (entries.isNotEmpty()) {
            item {
                val top3 = entries.take(3)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_podium"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    top3.forEachIndexed { idx, player ->
                        val medalColor = when (idx) {
                            0 -> NexusGold
                            1 -> Color(0xFFC8CDD4)
                            else -> Color(0xFFCD8B52)
                        }
                        val charSpec = CharacterCatalog.byKey(player.avatarKey)
                        NexusCard(
                            modifier = Modifier.weight(1f),
                            variant = if (idx == 0) NexusCardVariant.Accent else NexusCardVariant.Default,
                            accentColor = medalColor,
                            shape = RectangleShape,
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                NexusTypography.MonoBadge(
                                    text = "#${idx + 1}",
                                    accentColor = medalColor
                                )
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    modifier = Modifier.size(52.dp),
                                    shape = RectangleShape,
                                    border = BorderStroke(1.5.dp, medalColor)
                                ) {
                                    Image(
                                        painter = painterResource(id = charSpec.portraitRes),
                                        contentDescription = player.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = player.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                NexusTypography.MonoLabel(
                                    text = "${player.totalXp} XP",
                                    color = NexusHotRed
                                )
                                Text(
                                    text = player.rankName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                NexusCard(variant = NexusCardVariant.Tonal, shape = RectangleShape) {
                    NexusTypography.Body(
                        text = "No public player entries loaded yet. Tap Sync above or complete a workout session to appear on the live leaderboard!"
                    )
                }
            }
        }

        // Full Ranked List
        itemsIndexed(entries, key = { _, item -> item.userId.ifBlank { item.id } }) { index, entry ->
            LeaderboardRowCard(
                position = index + 1,
                entry = entry,
                isCurrentUser = entry.userId == myUid,
                onSendKudos = { viewModel.sendPlayerKudos(entry.userId, entry.displayName) }
            )
        }

        item {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    position: Int,
    entry: LeaderboardEntry,
    isCurrentUser: Boolean,
    onSendKudos: () -> Unit
) {
    val charSpec = CharacterCatalog.byKey(entry.avatarKey)
    NexusCard(
        variant = if (isCurrentUser) NexusCardVariant.Accent else NexusCardVariant.Default,
        accentColor = if (isCurrentUser) NexusHotRed else MaterialTheme.colorScheme.outline,
        shape = RectangleShape,
        contentPadding = PaddingValues(12.dp),
        testTag = "leaderboard_row_${entry.userId}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$position",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = if (position <= 3) NexusGold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                modifier = Modifier.size(42.dp),
                shape = RectangleShape,
                border = BorderStroke(1.dp, NexusInk)
            ) {
                Image(
                    painter = painterResource(id = charSpec.portraitRes),
                    contentDescription = entry.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isCurrentUser) "${entry.displayName} (You)" else entry.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NexusTypography.MonoLabel(text = entry.rankName, color = NexusSage)
                    Text(
                        text = "• ${entry.completedSessionsCount} workouts • ${entry.kudosCount} kudos",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                NexusTypography.MonoBadge(text = "${entry.totalXp} XP", accentColor = NexusHotRed)
                if (!isCurrentUser) {
                    Spacer(Modifier.height(4.dp))
                    NexusButton(
                        text = "+1 Kudos",
                        onClick = onSendKudos,
                        variant = NexusButtonVariant.Outlined,
                        size = NexusButtonSize.Compact,
                        leadingIcon = Icons.Default.ThumbUp,
                        shape = RectangleShape,
                        testTag = "kudos_btn_${entry.userId}"
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerChatTab(viewModel: NexusViewModel) {
    val selectedChannel by viewModel.communityChannel.collectAsState()
    val messages by viewModel.communityMessages.collectAsState()
    val myUid = viewModel.currentUserId
    val isOnline = LocalIsOnline.current
    var draftText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val channels = listOf(
        "general" to "#GENERAL",
        "workouts" to "#WORKOUTS",
        "habits" to "#HABITS",
        "partners" to "#PARTNERS"
    )

    LaunchedEffect(messages.size, selectedChannel) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("community_chat_tab")
    ) {
        // Channel selector bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexusTypography.MonoLabel(
                        text = if (isOnline) "LIVE PLAYER ROOMS // REAL-TIME SYNC" else "OFFLINE • MESSAGES QUEUED LOCALLY",
                        color = if (isOnline) NexusSage else NexusHotRed
                    )
                    NexusTypography.MonoLabel(
                        text = "${messages.size} MSGS",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(channels, key = { it.first }) { (key, label) ->
                        FilterChip(
                            selected = selectedChannel == key,
                            onClick = { viewModel.setCommunityChannel(key) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("chat_channel_$key")
                        )
                    }
                }
            }
        }

        // Message Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    NexusCard(variant = NexusCardVariant.Tonal, shape = RectangleShape) {
                        NexusTypography.MonoLabel(text = "WELCOME TO #${selectedChannel.uppercase()}", color = NexusHotRed)
                        Spacer(Modifier.height(4.dp))
                        NexusTypography.Body(
                            text = "Start the conversation! Share today's completed workout, ask about a 3D exercise cue, or find an accountability partner."
                        )
                    }
                }
            } else {
                items(messages, key = { it.id.ifBlank { "${it.userId}_${it.text.hashCode()}" } }) { msg ->
                    ChatMessageCard(
                        message = msg,
                        isMine = msg.userId == myUid,
                        onCheer = { viewModel.cheerCommunityMessage(msg.id) },
                        onDelete = { viewModel.deleteCommunityMessage(msg.id) }
                    )
                }
            }
        }

        // Fixed Bottom Composer
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { if (it.length <= 500) draftText = it },
                    placeholder = { Text("Message #$selectedChannel players...") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RectangleShape,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("community_chat_input")
                )
                NexusButton(
                    text = "Send",
                    onClick = {
                        if (draftText.isNotBlank()) {
                            viewModel.sendCommunityMessage(draftText)
                            draftText = ""
                        }
                    },
                    enabled = draftText.isNotBlank(),
                    variant = NexusButtonVariant.Primary,
                    size = NexusButtonSize.Compact,
                    leadingIcon = Icons.AutoMirrored.Filled.Send,
                    shape = RectangleShape,
                    testTag = "community_chat_send_btn"
                )
            }
        }
    }
}

@Composable
private fun ChatMessageCard(
    message: CommunityMessage,
    isMine: Boolean,
    onCheer: () -> Unit,
    onDelete: () -> Unit
) {
    val avatar = CharacterCatalog.byKey(message.avatarKey)
    val timeLabel = remember(message.createdAt) {
        val date = message.createdAt?.toDate()
        if (date != null) SimpleDateFormat("HH:mm", Locale.getDefault()).format(date) else "Now"
    }

    NexusCard(
        variant = if (isMine) NexusCardVariant.Accent else NexusCardVariant.Default,
        accentColor = if (isMine) NexusHotRed else NexusSky,
        shape = RectangleShape,
        contentPadding = PaddingValues(12.dp),
        testTag = "chat_message_${message.id}"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = RectangleShape,
                    border = BorderStroke(1.dp, NexusInk)
                ) {
                    Image(
                        painter = painterResource(id = avatar.portraitRes),
                        contentDescription = message.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isMine) "${message.displayName} (You)" else message.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        NexusTypography.MonoBadge(text = message.rankName, accentColor = NexusGold)
                    }
                    NexusTypography.MonoLabel(
                        text = timeLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isMine && message.id.isNotBlank()) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_chat_msg_${message.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete your message",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusButton(
                text = "Cheer (${message.cheersCount})",
                onClick = onCheer,
                variant = NexusButtonVariant.Ghost,
                size = NexusButtonSize.Compact,
                leadingIcon = Icons.Default.Favorite,
                shape = RectangleShape,
                testTag = "cheer_chat_msg_${message.id}"
            )
        }
    }
}
