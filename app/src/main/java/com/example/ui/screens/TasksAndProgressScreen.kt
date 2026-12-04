package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CompletedSession
import com.example.data.DailyQuestParser
import com.example.data.RankSystem
import com.example.data.computeAchievements
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.i18n.LocalStrings
import com.example.ui.components.AnimeCharacterJourneyCard
import com.example.ui.components.CategoryPill
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.RankProgressStrip
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.components.WorkoutAnalyticsSection
import com.example.ui.components.categoryAccentColor
import com.example.ui.theme.NexusDeepRed
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.viewmodel.AiUiState
import com.example.viewmodel.NexusViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTasksScreen(
    viewModel: NexusViewModel,
    onOpen3DExercise: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val tasks by viewModel.dailyTasks.collectAsState()
    val aiLoading by viewModel.aiTasksLoading.collectAsState()
    val aiQuestsError by viewModel.aiQuestsError.collectAsState()
    val rerollingQuestId by viewModel.rerollingQuestId.collectAsState()
    val profile by viewModel.profile.collectAsState()

    var selectedFocus by remember { mutableStateOf("Mixed") }
    var customTitle by remember { mutableStateOf("") }
    var customDesc by remember { mutableStateOf("") }
    var customXp by remember { mutableIntStateOf(50) }

    val focusThemes = listOf("Mixed", "Strength", "Mobility", "Cardio", "Mind & Focus")
    val todayKey = remember { viewModel.todayDateKey() }
    val todayQuests = remember(tasks, todayKey) {
        DailyQuestParser.filterTodayQuests(tasks, todayKey)
    }
    val boardSummary = remember(todayQuests) {
        DailyQuestParser.summarizeBoard(todayQuests)
    }
    val orderedTasks = remember(tasks, todayKey) {
        tasks.sortedWith(
            compareBy<com.example.data.DailyTask>(
                { if (it.dateKey == todayKey || it.dateKey.isBlank()) 0 else 1 },
                { when (it.status) { "pending" -> 0; "completed" -> 1; else -> 2 } },
                { -it.xpReward }
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("daily_tasks_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Editorial Header & Today's Quest Progress Board
        item {
            EditorialSectionHeader(
                eyebrow = "AI DAILY QUESTS // ZERO GUILT",
                title = "DAILY QUEST BOARD"
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Unique Gemini-powered mini-challenges tailored to your energy (${profile.dailyCheckIn.ifBlank { "balanced" }}). Complete to earn XP & trigger streak celebrations, or skip anytime with zero penalty.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, if (boardSummary.allCleared) NexusSage else NexusGold)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TODAY'S PROGRESS ($todayKey)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${boardSummary.completedCount} / ${boardSummary.totalCount} Quests Cleared",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RectangleShape,
                            color = (if (boardSummary.allCleared) NexusSage else NexusGold).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (boardSummary.allCleared) NexusSage else NexusGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = if (boardSummary.allCleared) NexusSage else NexusGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "+${boardSummary.earnedXpToday} / ${boardSummary.potentialXpToday} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (boardSummary.allCleared) NexusSage else NexusGold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val progress = if (boardSummary.totalCount > 0) {
                        boardSummary.completedCount.toFloat() / boardSummary.totalCount.toFloat()
                    } else 0f
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = if (boardSummary.allCleared) NexusSage else NexusHotRed,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                    if (boardSummary.allCleared) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "ALL DAILY QUESTS CLEARED! Generate a fresh wave below anytime you want extra XP.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusSage,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Gemini AI Daily Quest Generator Panel
        item {
            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, NexusHotRed)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "DAILY QUEST FORGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusHotRed,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pick a focus theme to forge 3 unique mini-challenges (Bronze, Silver & Gold tiers):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        focusThemes.forEach { theme ->
                            FilterChip(
                                selected = selectedFocus == theme,
                                onClick = { selectedFocus = theme },
                                label = { Text(theme) },
                                shape = RectangleShape,
                                modifier = Modifier.testTag("quest_focus_$theme")
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                            viewModel.generateAiDailyQuests(selectedFocus)
                        },
                        enabled = !aiLoading && rerollingQuestId == null,
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_generate_quests_btn")
                    ) {
                        if (aiLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Forging 3 Unique Quests...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate 3 Unique $selectedFocus Quests")
                        }
                    }
                    if (aiQuestsError != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RectangleShape,
                            color = NexusDeepRed.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NexusDeepRed),
                            modifier = Modifier.fillMaxWidth().testTag("ai_quests_error_banner")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = aiQuestsError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusDeepRed
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { viewModel.generateAiDailyQuests(selectedFocus) }) {
                                        Text("Retry")
                                    }
                                    TextButton(onClick = { viewModel.clearAiQuestsError() }) {
                                        Text("Dismiss")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Active & Completed Quest List
        if (orderedTasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "NO ACTIVE QUESTS YET",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap \"Generate 3 Unique Quests\" above to let Gemini craft custom mini-challenges (like 20 squats for +50 XP), or create your own below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(orderedTasks, key = { it.id }) { task ->
                val done = task.status == "completed"
                val skipped = task.status == "skipped"
                val meta = remember(task.id, task.title, task.description, task.xpReward) {
                    DailyQuestParser.parseQuestMeta(task)
                }
                val isRerolling = rerollingQuestId == task.id
                val tierColor = when (meta.tier) {
                    "GOLD" -> NexusGold
                    "SILVER" -> NexusSky
                    else -> NexusHotRed
                }
                val borderColor = when {
                    done -> NexusSage
                    skipped -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    meta.isAiQuest -> tierColor
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                }

                Card(
                    shape = RectangleShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (done || meta.isAiQuest) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier.testTag("quest_card_${task.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (meta.isAiQuest) {
                                    Surface(
                                        shape = RectangleShape,
                                        color = tierColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, tierColor)
                                    ) {
                                        Text(
                                            text = "${meta.tier} QUEST",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = tierColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                CategoryPill(task.category)
                            }
                            Text(
                                text = "${task.estimatedMin} min • +${task.xpReward} XP • ${if (done) "CLEARED" else task.status.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (done) NexusSage else NexusGold
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (meta.objectiveLine.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = meta.objectiveLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (meta.tip.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Tip: ${meta.tip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!done) {
                                Button(
                                    onClick = {
                                        RpgFeedbackManager.trigger(context, RpgFeedbackEvent.QUEST_COMPLETE)
                                        viewModel.completeTask(task)
                                    },
                                    enabled = !isRerolling,
                                    shape = RectangleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = NexusSage),
                                    modifier = Modifier.testTag("complete_task_${task.id}")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Claim +${task.xpReward} XP")
                                }
                            } else {
                                Surface(
                                    shape = RectangleShape,
                                    color = NexusSage.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, NexusSage)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NexusSage, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "CLAIMED +${task.xpReward} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NexusSage
                                        )
                                    }
                                }
                            }

                            if (meta.mapped3dExerciseId != null) {
                                OutlinedButton(
                                    onClick = { onOpen3DExercise(meta.mapped3dExerciseId) },
                                    shape = RectangleShape,
                                    modifier = Modifier.testTag("quest_3d_${task.id}")
                                ) {
                                    Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("3D Form")
                                }
                            }

                            if (!done && !skipped && meta.isAiQuest) {
                                OutlinedButton(
                                    onClick = { viewModel.rerollDailyQuest(task, selectedFocus) },
                                    enabled = !aiLoading && rerollingQuestId == null,
                                    shape = RectangleShape,
                                    modifier = Modifier.testTag("reroll_quest_${task.id}")
                                ) {
                                    if (isRerolling) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Rerolling...")
                                    } else {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reroll")
                                    }
                                }
                            }

                            if (!done && !skipped) {
                                OutlinedButton(
                                    onClick = { viewModel.skipTask(task) },
                                    enabled = !isRerolling,
                                    shape = RectangleShape
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.skipNoPenalty)
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deleteTask(task.id) },
                                enabled = !isRerolling
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete quest")
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Add Custom Mini-Challenge
        item {
            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "CREATE CUSTOM MINI-CHALLENGE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it.take(120) },
                        label = { Text("e.g., Do 20 bodyweight squats") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_task_input")
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customDesc,
                        onValueChange = { customDesc = it.take(250) },
                        label = { Text("Goal or form note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(25, 50, 75).forEach { xpOption ->
                                FilterChip(
                                    selected = customXp == xpOption,
                                    onClick = { customXp = xpOption },
                                    label = { Text("+$xpOption XP") },
                                    shape = RectangleShape
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (customTitle.isNotBlank()) {
                                    val tier = when {
                                        customXp >= 75 -> "GOLD"
                                        customXp >= 50 -> "SILVER"
                                        else -> "BRONZE"
                                    }
                                    val formatted = DailyQuestParser.formatQuestDescription(
                                        tier = tier,
                                        objectiveLine = customDesc.trim().ifBlank { customTitle.trim() },
                                        tip = "Move at your own comfortable pace"
                                    )
                                    viewModel.addDailyTask(customTitle.trim(), formatted, "fitness", 5, customXp)
                                    customTitle = ""
                                    customDesc = ""
                                }
                            },
                            shape = RectangleShape,
                            modifier = Modifier.testTag("add_custom_task_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add custom quest")
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankAndAchievementsScreen(viewModel: NexusViewModel) {
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val routines by viewModel.routines.collectAsState()
    val tasks by viewModel.dailyTasks.collectAsState()
    val characters by viewModel.characters.collectAsState()
    val xpHistory by viewModel.progressRecords.collectAsState()

    val achievements = computeAchievements(profile, sessions, routines, tasks, characters)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("rank_achievements_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(eyebrow = "FICTIONAL RPG PROGRESSION", title = strings.rankAndXp)
            Spacer(Modifier.height(8.dp))
            AnimeCharacterJourneyCard(
                profile = profile,
                sessions = sessions,
                characters = characters,
                onEvolveCharacter = { charKey, nextStage ->
                    viewModel.evolveCharacter(charKey, nextStage)
                }
            )
            Spacer(Modifier.height(10.dp))
            RankProgressStrip(totalXp = profile.totalXp, language = profile.language)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "XP & ranks are purely playful fictional RPG milestones — never a measure of body or real-world worth.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 8-Tier Rank Ladder
        item {
            Text("EIGHT FICTIONAL RANK TIERS", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            RankSystem.tiers.forEach { tier ->
                val reached = profile.totalXp >= tier.minXp
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (reached) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(if (profile.language == "hi") tier.nameHi else tier.name, style = MaterialTheme.typography.titleSmall)
                            Text(tier.badgeTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = if (reached) "UNLOCKED • ${tier.minXp} XP" else "${tier.minXp} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reached) NexusGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Achievements
        item {
            EditorialSectionHeader(eyebrow = "COSMETIC BADGES", title = strings.achievements)
        }
        items(achievements) { badge ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (badge.unlocked) NexusGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (badge.unlocked) NexusGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(badge.title, style = MaterialTheme.typography.titleSmall)
                        Text(badge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(if (badge.unlocked) "EARNED" else "LOCKED", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // XP Ledger
        item {
            EditorialSectionHeader(eyebrow = "LEDGER", title = "RECENT XP HISTORY")
        }
        items(xpHistory.take(15), key = { it.id }) { rec ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.label, style = MaterialTheme.typography.bodyMedium)
                        Text("Rank: ${rec.rankSnapshot}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("+${rec.xpDelta} XP", style = MaterialTheme.typography.labelLarge, color = NexusGold)
                }
            }
        }
    }
}

@Composable
fun ProgressHistoryScreen(viewModel: NexusViewModel) {
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val routines by viewModel.routines.collectAsState()
    val insightsState by viewModel.insightsState.collectAsState()

    var editingSession by remember { mutableStateOf<CompletedSession?>(null) }
    var editedNote by remember { mutableStateOf("") }

    val counts = remember(sessions) {
        mapOf(
            "yoga" to sessions.count { it.category == "yoga" },
            "fitness" to sessions.count { it.category == "fitness" },
            "endurance" to sessions.count { it.category == "endurance" },
            "recovery" to sessions.count { it.category == "recovery" }
        )
    }
    val totalMinutes = remember(sessions) { sessions.sumOf { it.durationMin } }

    val sessionToEdit = editingSession
    if (sessionToEdit != null) {
        AlertDialog(
            onDismissRequest = { editingSession = null },
            title = { Text("Edit Session Note") },
            text = {
                OutlinedTextField(
                    value = editedNote,
                    onValueChange = { editedNote = it.take(300) },
                    label = { Text("Reflection Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateSessionNotes(sessionToEdit.id, editedNote)
                    editingSession = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingSession = null }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("progress_history_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(eyebrow = "ACTIVITY LOG", title = strings.progressHistory)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryStatCard("Sessions", "${sessions.size}", Modifier.weight(1f))
                SummaryStatCard("Minutes", "$totalMinutes", Modifier.weight(1f))
                SummaryStatCard("Routines", "${routines.size}", Modifier.weight(1f))
            }
        }

        // MPAndroidChart Weekly Volume & Strength Gains
        item {
            WorkoutAnalyticsSection(
                sessions = sessions,
                reducedMotion = profile.reducedMotion
            )
        }

        // Category Distribution Canvas Chart
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("CATEGORY DISTRIBUTION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    val maxVal = (counts.values.maxOrNull() ?: 1).coerceAtLeast(1)
                    counts.forEach { (cat, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cat.uppercase(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(80.dp))
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                            ) {
                                drawRoundRect(
                                    color = categoryAccentColor(cat).copy(alpha = 0.16f),
                                    cornerRadius = CornerRadius(7.dp.toPx())
                                )
                                val fillW = (count.toFloat() / maxVal.toFloat()) * size.width
                                if (fillW > 0f) {
                                    drawRoundRect(
                                        color = categoryAccentColor(cat),
                                        topLeft = Offset.Zero,
                                        size = Size(fillW, size.height),
                                        cornerRadius = CornerRadius(7.dp.toPx())
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("$count", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // MODULE F — AI PROGRESS INSIGHTS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("GEMINI PROGRESS INSIGHTS", style = MaterialTheme.typography.labelLarge, color = NexusGold)
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = { viewModel.requestProgressInsights() },
                        enabled = insightsState !is AiUiState.Loading,
                        modifier = Modifier.fillMaxWidth().testTag("ai_progress_insights_btn")
                    ) {
                        if (insightsState is AiUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Summarizing your history...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Summarize My Consistency (Non-Medical)")
                        }
                    }
                    when (val st = insightsState) {
                        is AiUiState.Success -> {
                            Spacer(Modifier.height(10.dp))
                            Text(st.data, style = MaterialTheme.typography.bodyMedium)
                        }
                        is AiUiState.Error -> {
                            Spacer(Modifier.height(8.dp))
                            Text(st.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Completed Session History (Editable & Deletable by User)
        item {
            Text("COMPLETED SESSIONS (${sessions.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (sessions.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.noDataYet, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            items(sessions, key = { it.id }) { sess ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CategoryPill(sess.category)
                                Text("${sess.durationMin} min • +${sess.xpAwarded} XP", style = MaterialTheme.typography.labelSmall, color = NexusGold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(sess.title, style = MaterialTheme.typography.titleSmall)
                            if (sess.notes.isNotBlank()) {
                                Text(sess.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { editingSession = sess; editedNote = sess.notes }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit session note")
                        }
                        IconButton(onClick = { viewModel.deleteSession(sess.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete session")
                        }
                    }
                }
            }
        }

        item { SafetyCharterNotice() }
    }
}

@Composable
private fun SummaryStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
