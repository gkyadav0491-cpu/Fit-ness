package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnimeTemplateCatalog
import com.example.data.CharacterCatalog
import com.example.data.DailyQuestParser
import com.example.data.Exercise3DCatalog
import com.example.data.WorkoutAnalyticsEngine
import com.example.data.computeAchievements
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.i18n.LocalStrings
import com.example.ui.components.AnimeCharacterJourneyCard
import com.example.ui.components.CategoryPill
import com.example.ui.components.DailyCheckInFlameCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.RankProgressStrip
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.components.TemplateCoverArtwork
import com.example.ui.components.UserStatsCard
import com.example.ui.components.WorkoutAnalyticsSection
import com.example.ui.theme.NexusDeepRed
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.NexusViewModel
import com.example.viewmodel.UserStatsUiState
import com.example.viewmodel.UserStatsViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: NexusViewModel,
    userStatsViewModel: UserStatsViewModel? = null,
    onOpenSession: (String) -> Unit,
    onOpenAiCoach: () -> Unit,
    onOpenMode: (String) -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenRanks: () -> Unit,
    onOpenLanding: () -> Unit,
    onOpenTemplatesHub: () -> Unit = {},
    onOpenDietHub: () -> Unit = {},
    onOpenTemplateDetail: (String) -> Unit = {},
    onOpenCommunity: (Int) -> Unit = {},
    onOpen3DExercise: (String) -> Unit = {},
    isDesktopMode: Boolean = false,
    onToggleDesktopMode: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val routines by viewModel.routines.collectAsState()
    val weeklyPlan by viewModel.weeklyPlan.collectAsState()
    val tasks by viewModel.dailyTasks.collectAsState()
    val aiQuestsLoading by viewModel.aiTasksLoading.collectAsState()
    val aiQuestsError by viewModel.aiQuestsError.collectAsState()
    val characters by viewModel.characters.collectAsState()
    val globalConfig by viewModel.globalConfig.collectAsState()
    val fallbackUserStats by viewModel.userStats.collectAsState()
    val statsUiState = userStatsViewModel?.uiState?.collectAsState()?.value
    val activeUserStats = (statsUiState as? UserStatsUiState.Ready)?.stats ?: fallbackUserStats
    val statsLeveledUpTo = (statsUiState as? UserStatsUiState.Ready)?.leveledUpTo

    val companion = remember(profile.selectedCharacterId) { CharacterCatalog.byKey(profile.selectedCharacterId) }
    val companionStage = remember(characters, companion.key) {
        characters.firstOrNull { it.characterKey == companion.key }?.evolutionStage ?: 1
    }
    val suggested = remember(profile.dailyCheckIn) {
        viewModel.suggestedSessionForCheckIn(profile.dailyCheckIn)
    }
    val achievements = remember(profile, sessions, routines, tasks, characters) {
        computeAchievements(profile, sessions, routines, tasks, characters)
    }
    val unlockedAchievements = remember(achievements) { achievements.filter { it.unlocked } }
    val todayKey = remember { viewModel.todayDateKey() }
    val todayQuests = remember(tasks, todayKey) { DailyQuestParser.filterTodayQuests(tasks, todayKey) }
    val questBoardSummary = remember(todayQuests) { DailyQuestParser.summarizeBoard(todayQuests) }
    val orderedTemplates = remember(profile.activeTemplateId) {
        AnimeTemplateCatalog.templates.sortedByDescending {
            if (it.id.equals(profile.activeTemplateId, ignoreCase = true)) 1 else 0
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome & Companion Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = companion.portraitRes),
                        contentDescription = "${companion.name} avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .clickable { onOpenCharacters() }
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.welcomeBack}, ${profile.displayName}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${companion.name} • Stage $companionStage • ${sessions.size} sessions logged",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (globalConfig.featuredBannerNote.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = globalConfig.featuredBannerNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusGold
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleDesktopMode,
                        modifier = Modifier.testTag("dashboard_toggle_desktop_mode")
                    ) {
                        Icon(
                            imageVector = if (isDesktopMode) Icons.Default.Smartphone else Icons.Default.DesktopWindows,
                            contentDescription = if (isDesktopMode) "Switch to Mobile Mode" else "Switch to Desktop Mode",
                            tint = NexusHotRed
                        )
                    }
                    TextButton(onClick = onOpenLanding) {
                        Text("Story")
                    }
                }
            }
        }

        // 1.5 Player XP, RPG Level & Fitness Attributes (Strength, Stamina, Agility)
        item {
            UserStatsCard(
                stats = activeUserStats,
                leveledUpTo = statsLeveledUpTo,
                onDismissLevelUp = { userStatsViewModel?.dismissLevelUpNotice() },
                onQuickLogWorkout = { title, category, durationMin, intensity ->
                    userStatsViewModel?.recordCompletedWorkout(
                        title = title,
                        category = category,
                        durationMin = durationMin,
                        intensity = intensity
                    )
                    viewModel.logWorkoutWithIntensity(
                        title = title,
                        category = category,
                        durationMin = durationMin,
                        intensity = intensity
                    )
                }
            )
        }

        // 1A. Active Fit Ness Anime World Protocol, Home/Gym Toggle & One-Command AI Quick Strip
        item {
            val activeProtocol = remember(profile.activeTemplateId) {
                AnimeTemplateCatalog.byId(profile.activeTemplateId)
            }
            val activeTheme = NexusTheme.templateTheme
            val isGym = profile.trainingEnvironment == "gym"
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, activeTheme.accent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_active_protocol_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Franchise World Stage Banner (e.g., Solo Leveling Shadow Monarch Dungeon)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(activeTheme.stageDarkBg)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activeTheme.franchiseName.uppercase()} • ${activeTheme.missionLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = activeTheme.tertiaryGlow
                            )
                            Text(
                                text = "${activeTheme.worldTitle} — ${activeTheme.heroName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = activeTheme.accent.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, activeTheme.accent)
                        ) {
                            Text(
                                text = activeTheme.rankTitlePrefix.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ACTIVE PROTOCOL • ${activeTheme.auraName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = activeTheme.accent
                                )
                                Text(
                                    text = activeProtocol.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${if (isGym) "Gym Equipment" else "Home Bodyweight"} • ${profile.preferredDurationMin}m • ${profile.defaultRestSeconds}s rest • 11 exercises",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilterChip(
                                selected = isGym,
                                onClick = {
                                    val nextEnv = if (isGym) "home" else "gym"
                                    viewModel.updateSettings(mapOf("trainingEnvironment" to nextEnv))
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isGym) Icons.Default.FitnessCenter else Icons.Default.Home,
                                        contentDescription = "Toggle Home or Gym mode",
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(if (isGym) "Gym" else "Home") },
                                modifier = Modifier.testTag("dashboard_env_toggle_chip")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenTemplateDetail(activeProtocol.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = activeTheme.accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("dashboard_open_active_protocol_btn")
                            ) {
                                Text("Start 11-Move Blueprint", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onOpenAiCoach,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("dashboard_quick_one_command_btn")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("AI Cmd")
                            }
                        }
                    }
                }
            }
        }

        // 1B. Visual Anime Character Journey & Evolution Progress
        item {
            AnimeCharacterJourneyCard(
                profile = profile,
                sessions = sessions,
                characters = characters,
                onOpenCharacters = onOpenCharacters,
                onEvolveCharacter = { charKey, nextStage ->
                    viewModel.evolveCharacter(charKey, nextStage)
                }
            )
        }

        // 2. Rank & XP Progress (with 3D Core Badge & Per-Protocol Gradient Bar)
        item {
            RankProgressStrip(
                totalXp = profile.totalXp,
                language = profile.language,
                reducedMotion = profile.reducedMotion,
                modifier = Modifier
                    .clickable { onOpenRanks() }
                    .testTag("dashboard_rank_card")
            )
        }

        // 2B. Live Daily Check-In & Animated Flame Streak Tracker
        item {
            val dailyStreak = remember(sessions, profile.checkInDates, profile.lastCheckInDateKey) {
                WorkoutAnalyticsEngine.computeDailyStreak(
                    sessions = sessions,
                    checkInDateKeys = profile.checkInDates,
                    lastCheckInDateKey = profile.lastCheckInDateKey
                )
            }
            DailyCheckInFlameCard(
                profile = profile,
                streak = dailyStreak,
                suggestedSession = suggested,
                onCheckIn = { energy -> viewModel.updateDailyCheckIn(energy) },
                onSkipCheckIn = { viewModel.updateDailyCheckIn("") },
                onReplayCelebration = { viewModel.replayTodayCelebration() }
            )
        }

        // 2C. Today's AI Daily Quests Spotlight
        item {
            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, if (questBoardSummary.allCleared) NexusSage else NexusHotRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_daily_quests_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GEMINI AI MINI-CHALLENGES // +XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusHotRed,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Today's Daily Quests",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = onOpenTasks,
                            modifier = Modifier.testTag("dashboard_open_quest_board_btn")
                        ) {
                            Text("Quest Board")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }

                    if (todayQuests.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = NexusGold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${questBoardSummary.completedCount}/${questBoardSummary.totalCount} cleared • +${questBoardSummary.earnedXpToday} XP earned today",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (questBoardSummary.allCleared) NexusSage else NexusGold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (todayQuests.isEmpty()) {
                        Text(
                            text = "Forge 3 unique, beginner-safe mini-challenges (like 20 squats for +50 XP) tailored to your check-in energy and streak.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                                viewModel.generateAiDailyQuests("Mixed")
                            },
                            enabled = !aiQuestsLoading,
                            shape = RectangleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dashboard_generate_quests_btn")
                        ) {
                            if (aiQuestsLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Generating AI Daily Quests...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Generate 3 AI Daily Quests")
                            }
                        }
                    } else {
                        val spotlight = todayQuests
                            .sortedBy { if (it.status == "pending") 0 else 1 }
                            .take(3)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            spotlight.forEach { quest ->
                                val meta = remember(quest.id, quest.title, quest.description, quest.xpReward) {
                                    DailyQuestParser.parseQuestMeta(quest)
                                }
                                val done = quest.status == "completed"
                                val tierColor = when (meta.tier) {
                                    "GOLD" -> NexusGold
                                    "SILVER" -> NexusSky
                                    else -> NexusHotRed
                                }
                                Surface(
                                    shape = RectangleShape,
                                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, if (done) NexusSage else tierColor.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = meta.tier,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = tierColor
                                                )
                                                Text(
                                                    text = "• +${quest.xpReward} XP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NexusGold
                                                )
                                            }
                                            Text(
                                                text = quest.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (meta.objectiveLine.isNotBlank()) {
                                                Text(
                                                    text = meta.objectiveLine,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (meta.mapped3dExerciseId != null) {
                                                IconButton(onClick = { onOpen3DExercise(meta.mapped3dExerciseId) }) {
                                                    Icon(
                                                        imageVector = Icons.Default.ViewInAr,
                                                        contentDescription = "Preview 3D exercise form",
                                                        tint = NexusHotRed
                                                    )
                                                }
                                            }
                                            if (done) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Quest completed",
                                                    tint = NexusSage
                                                )
                                            } else {
                                                Button(
                                                    onClick = {
                                                        RpgFeedbackManager.trigger(context, RpgFeedbackEvent.QUEST_COMPLETE)
                                                        viewModel.completeTask(quest)
                                                    },
                                                    shape = RectangleShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = NexusSage),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    modifier = Modifier.testTag("dashboard_complete_quest_${quest.id}")
                                                ) {
                                                    Text("Done", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (aiQuestsError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = aiQuestsError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexusDeepRed
                        )
                    }
                }
            }
        }

        // 4. Today's Suggested Activity Card
        item {
            EditorialSectionHeader(
                eyebrow = "TODAY'S FOCUS",
                title = if (profile.dailyCheckIn == "rest") "OPTIONAL RECOVERY" else "SUGGESTED SESSION"
            )
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSession(suggested.id) }
                    .testTag("dashboard_suggested_session"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, NexusHotRed.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryPill(suggested.category.key)
                        Text(
                            text = "${suggested.durationMin} min • +${suggested.xpReward} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = NexusGold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (profile.language == "hi") suggested.titleHi else suggested.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (profile.language == "hi") suggested.descriptionHi else suggested.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onOpenSession(suggested.id) }) {
                            Text("Open Session")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        OutlinedButton(onClick = onOpenAiCoach) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ask AI Coach")
                        }
                    }
                }
            }
        }

        // 4A. Real AI Life Improvement Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAiCoach() }
                    .testTag("dashboard_life_ai_card"),
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, NexusGold)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI LIFE MENTOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusHotRed
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "AI Life Upgrade Blueprint",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Generate your custom daily focus, discipline, sleep & habit plan — saved offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onOpenAiCoach,
                        shape = RectangleShape
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open")
                    }
                }
            }
        }

        // 4A2. 3D Exercise Studio, Global Leaderboard & Player Community Chat Quick Hub
        item {
            EditorialSectionHeader(
                eyebrow = "3D FORM • MULTIPLAYER • RANKS",
                title = "ARENA & 3D EXERCISE STUDIO"
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .clickable { onOpen3DExercise("pushups") }
                        .testTag("dashboard_open_3d_studio"),
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, NexusHotRed)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.ViewInAr,
                            contentDescription = "3D Exercise Model",
                            tint = NexusHotRed,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "3D Studio",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${Exercise3DCatalog.exercises.size} Live 3D Models",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .clickable { onOpenCommunity(0) }
                        .testTag("dashboard_open_leaderboard"),
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, NexusGold)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Leaderboard",
                            tint = NexusGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Leaderboard",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Live Player Ranks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .clickable { onOpenCommunity(1) }
                        .testTag("dashboard_open_player_chat"),
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, NexusSage)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = "Player Chat",
                            tint = NexusSage,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Player Chat",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "4 Live Rooms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4B. Featured 20 Anime Franchise Worlds + Diet Plans
        item {
            EditorialSectionHeader(
                eyebrow = "${AnimeTemplateCatalog.templates.size} ANIME WORLDS • FIT NESS POSTERS • DIET",
                title = "${AnimeTemplateCatalog.templates.size} ANIME TRAINING WORLDS",
                action = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = onOpenDietHub, modifier = Modifier.testTag("dashboard_open_diet_btn")) {
                            Text("Diet Plans")
                        }
                        TextButton(onClick = onOpenTemplatesHub, modifier = Modifier.testTag("dashboard_open_templates_btn")) {
                            Text("All ${AnimeTemplateCatalog.templates.size}")
                        }
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(orderedTemplates, key = { it.id }) { tpl ->
                    val isWorldActive = tpl.id.equals(profile.activeTemplateId, ignoreCase = true)
                    val cardShape = RoundedCornerShape(18.dp)
                    Card(
                        modifier = Modifier
                            .width(164.dp)
                            .clip(cardShape)
                            .clickable { onOpenTemplateDetail(tpl.id) }
                            .testTag("dashboard_tpl_${tpl.id}"),
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            width = if (isWorldActive) 2.dp else 1.25.dp,
                            color = if (isWorldActive) tpl.accentColor else tpl.accentColor.copy(alpha = 0.42f)
                        )
                    ) {
                        Column {
                            TemplateCoverArtwork(
                                template = tpl,
                                compact = false,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2f / 3f)
                            )
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isWorldActive) "ACTIVE • ${tpl.franchiseName}" else tpl.franchiseName.ifBlank { tpl.inspiration },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = tpl.accentColor,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tpl.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Quick Access to Training Modes
        item {
            EditorialSectionHeader(eyebrow = "TRAINING MODES", title = "EXPLORE AT YOUR PACE")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickModeTile(
                    title = strings.yoga,
                    icon = Icons.Default.SelfImprovement,
                    accent = NexusSage,
                    onClick = { onOpenMode("yoga") },
                    modifier = Modifier.weight(1f).testTag("quick_mode_yoga")
                )
                QuickModeTile(
                    title = strings.fitness,
                    icon = Icons.Default.FitnessCenter,
                    accent = NexusHotRed,
                    onClick = { onOpenMode("fitness") },
                    modifier = Modifier.weight(1f).testTag("quick_mode_fitness")
                )
                QuickModeTile(
                    title = strings.recovery,
                    icon = Icons.Default.Spa,
                    accent = NexusSky,
                    onClick = { onOpenMode("recovery") },
                    modifier = Modifier.weight(1f).testTag("quick_mode_recovery")
                )
            }
        }

        // 6. Weekly Planner & Daily Tasks Snapshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenPlanner() }
                        .testTag("dashboard_planner_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = NexusHotRed)
                        Spacer(Modifier.height(8.dp))
                        Text("Daily Timeline & Plan", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${weeklyPlan.size} planned • Live schedule",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenTasks() }
                        .testTag("dashboard_tasks_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NexusSage)
                        Spacer(Modifier.height(8.dp))
                        Text(strings.dailyTasks, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${tasks.count { it.status == "completed" }}/${tasks.size} optional done",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 6B. Weekly Workout Volume & Strength Gains (MPAndroidChart)
        item {
            WorkoutAnalyticsSection(
                sessions = sessions,
                reducedMotion = profile.reducedMotion
            )
        }

        // 7. Recent Achievements
        item {
            EditorialSectionHeader(
                eyebrow = "MILESTONES",
                title = "${strings.achievements} (${unlockedAchievements.size}/${achievements.size})",
                action = {
                    TextButton(onClick = onOpenRanks) { Text("View All") }
                }
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                achievements.take(4).forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (badge.unlocked) NexusGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (badge.unlocked) NexusGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = if (badge.unlocked) "★ ${badge.title}" else "○ ${badge.title}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            SafetyCharterNotice()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickModeTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}
