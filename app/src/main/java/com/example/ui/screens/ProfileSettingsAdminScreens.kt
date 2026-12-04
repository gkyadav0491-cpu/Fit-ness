package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.CharacterCatalog
import com.example.data.DisplayLayoutMode
import com.example.data.PlayerAvatarCatalog
import com.example.data.RankSystem
import com.example.data.TrainingCatalog
import com.example.data.WorkoutAnalyticsEngine
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.notifications.DailyWorkoutReminderManager
import com.example.i18n.LocalStrings
import com.example.ui.components.AnimeCharacterJourneyCard
import com.example.ui.components.BodyMetricsProfileSection
import com.example.ui.components.DailyStreakBannerCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LevelUpDialog
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.components.UserStatsCard
import com.example.ui.components.WorkoutAnalyticsSection
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.viewmodel.LevelUpEvent
import com.example.viewmodel.NexusViewModel
import com.example.viewmodel.UserStatsUiState
import com.example.viewmodel.UserStatsViewModel

@Composable
fun MoreHubScreen(
    onNavigate: (String) -> Unit,
    onBackToDashboard: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val items = listOf(
        Triple("exercise_3d/pushups", "3D Exercise Model Studio (${com.example.data.Exercise3DCatalog.exercises.size} Live Models)", Icons.Default.ViewInAr),
        Triple("community/0", "Global Player Leaderboard", Icons.Default.EmojiEvents),
        Triple("community/1", "Player Community Chat Rooms", Icons.Default.Forum),
        Triple("templates_diet/0", "${com.example.data.AnimeTemplateCatalog.templates.size} Unique Anime Training Protocols", Icons.Default.Style),
        Triple("templates_diet/1", "Balanced Diet & Daily Fuel Plans", Icons.Default.Restaurant),
        Triple("plan/0", "Weekly Planner & Custom Routines", Icons.Default.CalendarMonth),
        Triple("heroes", "3D Anime RPG Companions", Icons.Default.Groups),
        Triple("daily_tasks", strings.dailyTasks, Icons.Default.TaskAlt),
        Triple("ranks", "${strings.rankAndXp} & ${strings.achievements}", Icons.Default.EmojiEvents),
        Triple("progress", strings.progressHistory, Icons.Default.Assessment),
        Triple("profile", strings.profile, Icons.Default.Person),
        Triple("settings", strings.settings, Icons.Default.Settings),
        Triple("privacy_help", strings.privacyAndHelp, Icons.AutoMirrored.Filled.HelpOutline),
        Triple("home", "Awakening Story & Overview", Icons.Default.Explore),
        Triple("admin", strings.adminDashboard, Icons.Default.AdminPanelSettings)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("more_hub_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedButton(
                onClick = onBackToDashboard,
                modifier = Modifier.testTag("more_back_to_dashboard_btn")
            ) {
                Icon(Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Back to Dashboard")
            }
            Spacer(Modifier.height(10.dp))
            EditorialSectionHeader(eyebrow = "FIT NESS DIRECTORY", title = strings.navMore)
        }
        items(items) { (route, label, icon) ->
            HubNavCard(
                label = label,
                icon = icon,
                onClick = { onNavigate(route) },
                modifier = Modifier.testTag("hub_item_$route")
            )
        }
    }
}

@Composable
private fun HubNavCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: NexusViewModel,
    userStatsViewModel: UserStatsViewModel? = null,
    onNavigate: (String) -> Unit = {},
    onEditQuestionnaire: () -> Unit = {},
    onBackToDashboard: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val routines by viewModel.routines.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val bodyMetrics by viewModel.bodyMetrics.collectAsState()
    val characters by viewModel.characters.collectAsState()
    val fallbackUserStats by viewModel.userStats.collectAsState()
    val statsUiState = userStatsViewModel?.uiState?.collectAsState()?.value
    val activeUserStats = (statsUiState as? UserStatsUiState.Ready)?.stats ?: fallbackUserStats
    val statsLeveledUpTo = (statsUiState as? UserStatsUiState.Ready)?.leveledUpTo

    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var bioText by remember(profile.goalSummary) { mutableStateOf(profile.goalSummary) }
    var experience by remember(profile.experienceLevel) { mutableStateOf(profile.experienceLevel) }
    var duration by remember(profile.preferredDurationMin) { mutableFloatStateOf(profile.preferredDurationMin.toFloat().coerceIn(5f, 60f)) }
    var avoid by remember(profile.avoidMovements) { mutableStateOf(profile.avoidMovements) }
    val preferredModes = remember(profile.preferredModes) { mutableStateListOf(*profile.preferredModes.toTypedArray()) }
    val activeAvatar = remember(profile.avatarKey) { PlayerAvatarCatalog.byKey(profile.avatarKey) }
    val rank = remember(profile.totalXp) { RankSystem.rankForXp(profile.totalXp) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBackToDashboard,
                    modifier = Modifier.testTag("profile_back_to_dashboard_btn")
                ) {
                    Icon(Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Back to Dashboard")
                }
                OutlinedButton(
                    onClick = { onNavigate("settings") },
                    modifier = Modifier.testTag("profile_open_settings_btn")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.settings)
                }
            }
            Spacer(Modifier.height(10.dp))
            EditorialSectionHeader(eyebrow = "PLAYER PROFILE & IDENTITY", title = strings.profile)
        }

        // Player Profile Hero Card with Muscular Anime Avatar + Glowing Aura Ring + Rank Badge
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, activeAvatar.auraPrimary.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(
                                            activeAvatar.auraPrimary,
                                            activeAvatar.auraSecondary,
                                            activeAvatar.auraPrimary
                                        )
                                    )
                                )
                                .padding(3.dp)
                        ) {
                            Image(
                                painter = painterResource(id = activeAvatar.portraitRes),
                                contentDescription = "${activeAvatar.title} muscular anime avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = profile.displayName.ifBlank { "Athlete" },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeAvatar.title} • ${activeAvatar.classTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = activeAvatar.auraPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NexusGold.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = "${rank.name.uppercase()} RANK",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "${profile.totalXp} XP • ${routines.size} Routines",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (profile.goalSummary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = profile.goalSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Quick Hub Links so every Fit Ness module is 1 tap away from Profile
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = onEditQuestionnaire,
                            leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Launch Setup") },
                            modifier = Modifier.testTag("profile_quick_setup")
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("plan/0") },
                            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Planner") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("exercise_3d/pushups") },
                            leadingIcon = { Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("3D Studio") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("community/0") },
                            leadingIcon = { Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Community") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("ranks") },
                            leadingIcon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Ranks") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onNavigate("more") },
                            leadingIcon = { Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("All Features") }
                        )
                    }
                }
            }
        }

        // Player RPG Attributes (XP, Level, Strength, Stamina, Agility)
        item {
            UserStatsCard(
                stats = activeUserStats,
                leveledUpTo = statsLeveledUpTo,
                onDismissLevelUp = { userStatsViewModel?.dismissLevelUpNotice() }
            )
        }

        // Muscular Anime Avatar Selector (6 curated anime fighter avatars)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose Muscular Anime Avatar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Your selected avatar and aura ring appear across your Profile, Dashboard header, and Rank badge.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("profile_avatar_selector_row")
                    ) {
                        items(PlayerAvatarCatalog.avatars, key = { it.key }) { avatar ->
                            val selected = activeAvatar.key == avatar.key
                            val primaryAura = avatar.auraPrimary
                            val secondaryAura = avatar.auraSecondary
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) primaryAura.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) primaryAura else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .width(126.dp)
                                    .clickable {
                                        viewModel.updateSettings(mapOf("avatarKey" to avatar.key))
                                    }
                                    .testTag("profile_avatar_${avatar.key}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .clip(CircleShape)
                                            .background(Brush.sweepGradient(listOf(primaryAura, secondaryAura, primaryAura)))
                                            .padding(3.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = avatar.portraitRes),
                                            contentDescription = avatar.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                    Text(
                                        text = avatar.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (selected) "EQUIPPED" else avatar.auraLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) primaryAura else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Visual Anime Character Evolution Progress
        item {
            AnimeCharacterJourneyCard(
                profile = profile,
                sessions = sessions,
                characters = characters,
                onEvolveCharacter = { charKey, nextStage ->
                    viewModel.evolveCharacter(charKey, nextStage)
                }
            )
        }

        // Daily Streak Flame Summary
        item {
            val streak = remember(sessions, profile.checkInDates, profile.lastCheckInDateKey) {
                WorkoutAnalyticsEngine.computeDailyStreak(
                    sessions = sessions,
                    checkInDateKeys = profile.checkInDates,
                    lastCheckInDateKey = profile.lastCheckInDateKey
                )
            }
            DailyStreakBannerCard(
                streak = streak,
                onReplayCelebration = { viewModel.replayTodayCelebration() }
            )
        }

        // Weight, BMI Trends (MPAndroidChart) & Fitness Goals
        item {
            BodyMetricsProfileSection(
                profile = profile,
                bodyMetrics = bodyMetrics,
                sessions = sessions,
                onLogBodyMetric = { weightKg, heightCm, note ->
                    viewModel.logBodyMetric(weightKg, heightCm, note)
                },
                onDeleteBodyMetric = { entryId ->
                    viewModel.deleteBodyMetric(entryId)
                },
                onSaveFitnessGoals = { goal, summaryNote, weeklyGoal, heightCm, targetWeightKg ->
                    viewModel.saveFitnessGoals(goal, summaryNote, weeklyGoal, heightCm, targetWeightKg)
                }
            )
        }

        // MPAndroidChart Weekly Workout Volume & Strength Gains Dashboard
        item {
            WorkoutAnalyticsSection(
                sessions = sessions,
                reducedMotion = profile.reducedMotion
            )
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Edit Player Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(50) },
                        label = { Text("Player Name / Alias") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = bioText,
                        onValueChange = { bioText = it.take(180) },
                        label = { Text("Bio & Training Mission") },
                        placeholder = { Text("e.g. Leveling strength & speed 5 days a week") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Experience Preference", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("beginner", "steady", "experienced").forEach { lvl ->
                            FilterChip(
                                selected = experience == lvl,
                                onClick = { experience = lvl },
                                label = { Text(lvl.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Preferred Modes", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("yoga", "fitness", "endurance", "recovery").forEach { mode ->
                            val active = mode in preferredModes
                            FilterChip(
                                selected = active,
                                onClick = {
                                    if (active && preferredModes.size > 1) preferredModes.remove(mode)
                                    else if (!active) preferredModes.add(mode)
                                },
                                label = { Text(mode.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Preferred Duration: ${duration.toInt()} min", style = MaterialTheme.typography.titleSmall)
                    Slider(value = duration, onValueChange = { duration = it }, valueRange = 5f..60f)
                    OutlinedTextField(
                        value = avoid,
                        onValueChange = { avoid = it.take(200) },
                        label = { Text("Movements or limitations to avoid") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            viewModel.updateSettings(
                                mapOf(
                                    "displayName" to displayName.trim().ifBlank { "Athlete" },
                                    "goalSummary" to bioText.trim(),
                                    "experienceLevel" to experience,
                                    "preferredModes" to preferredModes.toList(),
                                    "preferredDurationMin" to duration.toInt(),
                                    "avoidMovements" to avoid.trim()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_btn")
                    ) {
                        Text("Save Profile Changes")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: NexusViewModel,
    layoutMode: DisplayLayoutMode = DisplayLayoutMode.AUTO,
    onChangeLayoutMode: (DisplayLayoutMode) -> Unit = {},
    onSignOut: () -> Unit,
    onOpenPrivacyHelp: () -> Unit,
    onOpenAdmin: () -> Unit,
    onEditQuestionnaire: () -> Unit = {},
    onBackToDashboard: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    var showExportDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showLevelUpPreview by remember { mutableStateOf(false) }
    var soundEffectsEnabled by remember { mutableStateOf(RpgFeedbackManager.isSoundEffectsEnabled(context)) }
    var hapticsEnabled by remember { mutableStateOf(RpgFeedbackManager.isHapticsEnabled(context)) }
    var reminderConfig by remember { mutableStateOf(DailyWorkoutReminderManager.loadConfig(context)) }
    var reminderStatusNote by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            reminderConfig = DailyWorkoutReminderManager.scheduleDailyReminder(
                context = context,
                hourOfDay = reminderConfig.hourOfDay,
                minute = reminderConfig.minute
            )
            viewModel.updateSettings(mapOf("remindersEnabled" to true))
            reminderStatusNote = "Daily reminders active at ${reminderConfig.formattedTime()}."
        } else {
            reminderConfig = DailyWorkoutReminderManager.cancelDailyReminder(context)
            viewModel.updateSettings(mapOf("remindersEnabled" to false))
            reminderStatusNote = "Notification permission denied — FIT NESS continues normally without alerts."
        }
    }

    if (showExportDialog) {
        val jsonDump = remember { viewModel.buildExportJson() }
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exported Fit Ness Data (JSON)") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(jsonDump, style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                Button(onClick = { showExportDialog = false }) { Text("Close") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete All Cloud Data?") },
            text = { Text("This permanently deletes your Fit Ness profile, sessions, routines, planner, tasks, and XP records from your account and signs you out.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteAccountData(onComplete = onSignOut)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed)
                ) { Text("Delete Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showLevelUpPreview) {
        val currentLevel = (profile.totalXp / 250) + 1
        val previewTemplate = remember(profile.activeTemplateId) {
            com.example.data.AnimeTemplateCatalog.byId(profile.activeTemplateId)
        }
        LevelUpDialog(
            newRankName = RankSystem.rankForXp(profile.totalXp).name,
            event = LevelUpEvent(
                previousLevel = currentLevel,
                newLevel = currentLevel + 1,
                xpEarned = 120,
                totalXp = profile.totalXp,
                newRankName = RankSystem.rankForXp(profile.totalXp).name,
                achievementTitle = "Previewing Rising-Arrow Level-Up Animation & Sound FX"
            ),
            heroPosterRes = previewTemplate.posterRes,
            reducedMotion = profile.reducedMotion,
            onDismiss = { showLevelUpPreview = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedButton(
                onClick = onBackToDashboard,
                modifier = Modifier.testTag("settings_back_to_dashboard_btn")
            ) {
                Icon(Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Back to Dashboard")
            }
            Spacer(Modifier.height(10.dp))
            EditorialSectionHeader(eyebrow = "PREFERENCES & PRIVACY", title = strings.settings)
        }

        // Launch Customization Questionnaire Re-Entry Card
        item {
            val activeTemplate = remember(profile.activeTemplateId) {
                com.example.data.AnimeTemplateCatalog.byId(profile.activeTemplateId)
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Training Setup & Questionnaire", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${if (profile.trainingEnvironment == "gym") "Gym Equipment" else "Home Bodyweight"} • ${profile.preferredDurationMin}m/day • ${profile.defaultRestSeconds}s rest • ${profile.preferredWorkoutDays.size} days/wk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Active Protocol: ${activeTemplate.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Button(
                        onClick = onEditQuestionnaire,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_edit_questionnaire_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Launch Customization Questionnaire")
                    }
                }
            }
        }

        // Language Switcher
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = profile.language == "en",
                            onClick = { viewModel.updateSettings(mapOf("language" to "en")) },
                            label = { Text("English") },
                            modifier = Modifier.testTag("settings_lang_en")
                        )
                        FilterChip(
                            selected = profile.language == "hi",
                            onClick = { viewModel.updateSettings(mapOf("language" to "hi")) },
                            label = { Text("हिन्दी (Hindi)") },
                            modifier = Modifier.testTag("settings_lang_hi")
                        )
                    }
                }
            }
        }

        // Desktop Mode & Workspace Layout Selector
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Display & Desktop Mode", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Switch between Mobile bottom bar, persistent Desktop sidebar workspace, or automatic large-screen detection.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DisplayLayoutMode.entries.forEach { mode ->
                            FilterChip(
                                selected = layoutMode == mode,
                                onClick = { onChangeLayoutMode(mode) },
                                label = { Text(mode.label.substringBefore(" ")) },
                                modifier = Modifier.testTag("settings_layout_${mode.key}")
                            )
                        }
                    }
                }
            }
        }

        // Appearance, Motion & Optional Reminders
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingToggleRow(
                        title = strings.darkThemeLabel,
                        subtitle = "Switch between futuristic dark RPG and warm cream editorial light theme.",
                        checked = profile.darkMode,
                        onCheckedChange = { viewModel.updateSettings(mapOf("darkMode" to it)) },
                        testTag = "settings_dark_mode_switch"
                    )
                    SettingToggleRow(
                        title = strings.reducedMotionLabel,
                        subtitle = "Reduces landing scroll effects and switches character viewer to calm 2D mode.",
                        checked = profile.reducedMotion,
                        onCheckedChange = { viewModel.updateSettings(mapOf("reducedMotion" to it)) },
                        testTag = "settings_reduced_motion_switch"
                    )
                    SettingToggleRow(
                        title = strings.remindersLabel,
                        subtitle = "Optional, guilt-free reminders for workouts, yoga, daily challenges, and streaks.",
                        checked = reminderConfig.enabled || profile.remindersEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !DailyWorkoutReminderManager.canPostNotifications(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    reminderConfig = DailyWorkoutReminderManager.scheduleDailyReminder(
                                        context = context,
                                        hourOfDay = reminderConfig.hourOfDay,
                                        minute = reminderConfig.minute
                                    )
                                    viewModel.updateSettings(mapOf("remindersEnabled" to true))
                                    reminderStatusNote = "Scheduled daily at ${reminderConfig.formattedTime()}."
                                }
                            } else {
                                reminderConfig = DailyWorkoutReminderManager.cancelDailyReminder(context)
                                viewModel.updateSettings(mapOf("remindersEnabled" to false))
                                reminderStatusNote = "Daily reminders paused."
                            }
                        },
                        testTag = "settings_reminders_switch"
                    )
                }
            }
        }

        // Sound Effects & Subtle Tactile Haptic Feedback
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("settings_sensory_feedback_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Sound Effects and Haptics",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RPG Sound Effects & Tactile Haptics",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Synthesized musical cues and subtle vibration feedback for workouts, quests, check-ins, and level-ups.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SettingToggleRow(
                        title = "Premium RPG Sound Effects",
                        subtitle = "Chimes, workout victory chords, world aura activation, and ascending level-up arpeggios.",
                        checked = soundEffectsEnabled,
                        onCheckedChange = { enabled ->
                            soundEffectsEnabled = enabled
                            RpgFeedbackManager.setSoundEffectsEnabled(context, enabled)
                            if (enabled) {
                                RpgFeedbackManager.preview(context, RpgFeedbackEvent.QUEST_COMPLETE)
                            }
                        },
                        testTag = "settings_sound_effects_switch"
                    )
                    SettingToggleRow(
                        title = "Subtle Tactile Haptic Feedback",
                        subtitle = "Refined micro-ticks on buttons and escalating pulses when completing workouts or leveling up.",
                        checked = hapticsEnabled,
                        onCheckedChange = { enabled ->
                            hapticsEnabled = enabled
                            RpgFeedbackManager.setHapticsEnabled(context, enabled)
                            if (enabled) {
                                RpgFeedbackManager.triggerHapticOnly(context, RpgFeedbackEvent.DAILY_CHECK_IN)
                            }
                        },
                        testTag = "settings_haptics_switch"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                RpgFeedbackManager.preview(context, RpgFeedbackEvent.WORKOUT_COMPLETE)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_test_workout_fx_btn")
                        ) {
                            Icon(Icons.Default.Vibration, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Test Workout FX", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { showLevelUpPreview = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_preview_level_up_btn")
                        ) {
                            Icon(Icons.Default.KeyboardDoubleArrowUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Preview Level-Up", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Smart Daily Reminder Schedule & Categories
        item {
            val remindersActive = reminderConfig.enabled || profile.remindersEnabled
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (remindersActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier.testTag("settings_smart_reminders_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Smart Daily Reminders",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Smart Daily Reminders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (remindersActive) {
                                    "Scheduled daily at ${reminderConfig.formattedTime()} • ${reminderConfig.activeCategoriesSummary()}"
                                } else {
                                    "Enable reminders above to schedule gentle daily alerts."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Preferred Reminder Time",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DailyWorkoutReminderManager.presetTimes.forEach { (h, m) ->
                            val selected = reminderConfig.hourOfDay == h && reminderConfig.minute == m
                            val label = com.example.notifications.DailyReminderConfig(
                                hourOfDay = h,
                                minute = m
                            ).formattedTime()
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    reminderConfig = if (remindersActive) {
                                        DailyWorkoutReminderManager.scheduleDailyReminder(context, h, m)
                                    } else {
                                        reminderConfig.copy(hourOfDay = h, minute = m)
                                    }
                                    reminderStatusNote = if (remindersActive) {
                                        "Reminder updated to ${reminderConfig.formattedTime()}."
                                    } else {
                                        "Preferred time set to ${reminderConfig.formattedTime()}."
                                    }
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("settings_reminder_time_${h}_${m}")
                            )
                        }
                    }

                    SettingToggleRow(
                        title = "Daily Workout Reminder",
                        subtitle = "Remind me to start my Home or Gym protocol workout.",
                        checked = reminderConfig.workoutReminder,
                        onCheckedChange = { checked ->
                            reminderConfig = DailyWorkoutReminderManager.updateCategoryPreferences(
                                context = context,
                                workoutReminder = checked
                            )
                        },
                        testTag = "settings_reminder_cat_workout"
                    )
                    SettingToggleRow(
                        title = "Yoga & Mobility Reminder",
                        subtitle = "Gentle stretch and breathwork session nudge.",
                        checked = reminderConfig.yogaReminder,
                        onCheckedChange = { checked ->
                            reminderConfig = DailyWorkoutReminderManager.updateCategoryPreferences(
                                context = context,
                                yogaReminder = checked
                            )
                        },
                        testTag = "settings_reminder_cat_yoga"
                    )
                    SettingToggleRow(
                        title = "Daily Challenge Reminder",
                        subtitle = "Alert when today's +XP daily quests are waiting.",
                        checked = reminderConfig.challengeReminder,
                        onCheckedChange = { checked ->
                            reminderConfig = DailyWorkoutReminderManager.updateCategoryPreferences(
                                context = context,
                                challengeReminder = checked
                            )
                        },
                        testTag = "settings_reminder_cat_challenge"
                    )
                    SettingToggleRow(
                        title = "Optional Streak Reminder",
                        subtitle = "Zero-guilt reminder to keep your daily streak flame lit.",
                        checked = reminderConfig.streakReminder,
                        onCheckedChange = { checked ->
                            reminderConfig = DailyWorkoutReminderManager.updateCategoryPreferences(
                                context = context,
                                streakReminder = checked
                            )
                        },
                        testTag = "settings_reminder_cat_streak"
                    )

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !DailyWorkoutReminderManager.canPostNotifications(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = DailyWorkoutReminderManager.showWorkoutReminderNotification(
                                    context = context,
                                    isTest = true
                                )
                                reminderStatusNote = if (sent) {
                                    "Test reminder sent! Check your notification tray."
                                } else {
                                    "Notifications are disabled in Android system settings for FIT NESS."
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_test_reminder_btn")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send Test Notification")
                    }

                    reminderStatusNote?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Data Export, Privacy & Account Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showExportDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_export_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.exportDataLabel)
                }
                OutlinedButton(
                    onClick = onOpenPrivacyHelp,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Security, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.privacyAndHelp)
                }
                OutlinedButton(
                    onClick = onOpenAdmin,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.adminDashboard)
                }
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOutLabel)
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    border = BorderStroke(1.dp, NexusHotRed),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_delete_account_btn")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = NexusHotRed)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.deleteAccountLabel, color = NexusHotRed)
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun PrivacyAndHelpScreen(viewModel: NexusViewModel?) {
    val strings = LocalStrings.current
    val tickets = viewModel?.userSupportRequests?.collectAsState()?.value ?: emptyList()
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("support") }
    var showFullBlueprint by remember { mutableStateOf(false) }

    if (showFullBlueprint) {
        Dialog(
            onDismissRequest = { showFullBlueprint = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RectangleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, NexusHotRed)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("FIT NESS SYSTEM ARCHITECTURE BLUEPRINT", style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { showFullBlueprint = false }) { Text("Close") }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_nexus_app_blueprint_1795967714974),
                        contentDescription = "Fit Ness full system architecture blueprint diagram",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("privacy_help_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(eyebrow = "RESPONSIBLE WELLNESS", title = strings.privacyAndHelp)
            Spacer(Modifier.height(10.dp))
            SafetyCharterNotice()
        }

        item {
            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showFullBlueprint = true }
                    .testTag("app_blueprint_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SYSTEM ARCHITECTURE BLUEPRINT", style = MaterialTheme.typography.titleMedium)
                        Text("TAP TO ZOOM", style = MaterialTheme.typography.labelSmall, color = NexusHotRed)
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_nexus_app_blueprint_1795967714974),
                        contentDescription = "Fit Ness 4-layer architecture blueprint showing Jetpack Compose UI, MVVM engines, Offline DataStore, and Firebase Cloud Backend",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Text(
                        text = "Overview of how Fit Ness connects its training screens, daily timetable, offline sync, and smart AI coaching.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SAFETY & PRIVACY COMMITMENTS", style = MaterialTheme.typography.titleMedium)
                    Text("• Beginner-friendly defaults with rest and recovery honored as normal progress.", style = MaterialTheme.typography.bodySmall)
                    Text("• Zero calorie restriction, weight-loss pressure, body-shaming, or appearance leaderboards.", style = MaterialTheme.typography.bodySmall)
                    Text("• Strictly non-medical: for injury, persistent pain, or illness, consult a healthcare professional or trusted adult.", style = MaterialTheme.typography.bodySmall)
                    Text("• Account-isolated privacy controls ensure other users can never read your private profile or workout logs.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (viewModel != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("CONTACT SUPPORT OR REPORT CONTENT", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("support", "report", "feedback").forEach { c ->
                                FilterChip(
                                    selected = category == c,
                                    onClick = { category = c },
                                    label = { Text(c.replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it.take(120) },
                            label = { Text("Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it.take(1000) },
                            label = { Text("How can we help?") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                if (subject.isNotBlank() && message.isNotBlank()) {
                                    viewModel.submitSupportRequest(subject, message, category)
                                    subject = ""
                                    message = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("submit_support_btn")
                        ) {
                            Text("Submit to Support")
                        }
                    }
                }
            }

            if (tickets.isNotEmpty()) {
                item { Text("YOUR SUBMITTED TICKETS (${tickets.size})", style = MaterialTheme.typography.titleSmall) }
                items(tickets, key = { it.id }) { t ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${t.subject} • ${t.status.uppercase()}", style = MaterialTheme.typography.titleSmall)
                            Text(t.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(viewModel: NexusViewModel) {
    val strings = LocalStrings.current
    val isAdmin by viewModel.isAdmin.collectAsState()
    val config by viewModel.globalConfig.collectAsState()
    val supportQueue by viewModel.adminSupportRequests.collectAsState()

    var aiEnabled by remember(config.aiCoachEnabled) { mutableStateOf(config.aiCoachEnabled) }
    var viewer3d by remember(config.characterViewer3dEnabled) { mutableStateOf(config.characterViewer3dEnabled) }
    var bannerNote by remember(config.featuredBannerNote) { mutableStateOf(config.featuredBannerNote) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(eyebrow = "ROLE-BASED ACCESS CONTROL", title = strings.adminDashboard)
        }

        if (!isAdmin) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, NexusHotRed)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Security, contentDescription = "Protected area", tint = NexusHotRed, modifier = Modifier.size(32.dp))
                        Text("Administrator Access Required", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "This administrative area is restricted to verified administrator accounts.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            return@LazyColumn
        }

        // Verified Admin Controls
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SYSTEM OVERVIEW", style = MaterialTheme.typography.labelLarge, color = NexusSage)
                    Text("Training Library Entries: ${TrainingCatalog.sessions.size} beginner-safe sessions", style = MaterialTheme.typography.bodyMedium)
                    Text("Original Anime Characters: ${CharacterCatalog.characters.size} heroes (5 evolution stages each)", style = MaterialTheme.typography.bodyMedium)
                    Text("Open Support / Report Items: ${supportQueue.count { it.status == "open" }}", style = MaterialTheme.typography.bodyMedium)
                    Text("Privacy Guard: Private user AI chats are never exposed to administrators.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("FEATURE CONFIGURATION", style = MaterialTheme.typography.labelLarge, color = NexusGold)
                    SettingToggleRow(
                        title = "Enable Gemini AI Coach",
                        subtitle = "Controls live Gemini AI Coach access globally.",
                        checked = aiEnabled,
                        onCheckedChange = { aiEnabled = it },
                        testTag = "admin_toggle_ai"
                    )
                    SettingToggleRow(
                        title = "Enable 3D Character Stage",
                        subtitle = "Allows interactive 3D touch-rotated character stage (fallback to 2D if disabled).",
                        checked = viewer3d,
                        onCheckedChange = { viewer3d = it },
                        testTag = "admin_toggle_3d"
                    )
                    OutlinedTextField(
                        value = bannerNote,
                        onValueChange = { bannerNote = it.take(200) },
                        label = { Text("Global Season Banner Message") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.updateGlobalConfig(aiEnabled, viewer3d, bannerNote) },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_config_btn")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Publish Feature Configuration")
                    }
                }
            }
        }

        item {
            Text("SUPPORT & CONTENT REPORTS (${supportQueue.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (supportQueue.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("No open reports or support requests.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(supportQueue, key = { it.id }) { req ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${req.category.uppercase()} • ${req.status.uppercase()}", style = MaterialTheme.typography.labelSmall, color = NexusGold)
                        Text(req.subject, style = MaterialTheme.typography.titleSmall)
                        Text(req.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (req.status != "resolved") {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { viewModel.resolveSupportRequest(req.id) }) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Mark Resolved")
                            }
                        }
                    }
                }
            }
        }
    }
}
