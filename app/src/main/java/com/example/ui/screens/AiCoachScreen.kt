package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.AiLifeUpgradePlan
import com.example.data.LocalIsOnline
import com.example.i18n.LocalStrings
import com.example.ui.components.CategoryPill
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.NexusButton
import com.example.ui.components.NexusButtonSize
import com.example.ui.components.NexusButtonVariant
import com.example.ui.components.NexusCard
import com.example.ui.components.NexusCardVariant
import com.example.ui.components.NexusTypography
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.viewmodel.AiUiState
import com.example.viewmodel.NexusViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCoachScreen(
    viewModel: NexusViewModel
) {
    val strings = LocalStrings.current
    val isOnline = LocalIsOnline.current
    val profile by viewModel.profile.collectAsState()
    val config by viewModel.globalConfig.collectAsState()
    val history by viewModel.chatHistory.collectAsState()
    val streamingText by viewModel.chatStreamingText.collectAsState()
    val chatLoading by viewModel.chatLoading.collectAsState()
    val chatError by viewModel.chatError.collectAsState()
    val lastFailedPrompt by viewModel.lastFailedPrompt.collectAsState()
    val smartRecState by viewModel.smartRecState.collectAsState()
    val lifeUpgradeState by viewModel.lifeUpgradeState.collectAsState()
    val savedLifePlan by viewModel.savedLifePlan.collectAsState()

    // 0 = Streaming AI Chat, 1 = Real AI Life Upgrade Blueprint, 2 = Smart Workout Recommender
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeChatMode by remember { mutableStateOf("coach") } // coach, life, yoga, help
    var promptInput by remember { mutableStateOf("") }
    var recMode by remember { mutableStateOf("yoga") }
    var recMinutes by remember { mutableFloatStateOf(profile.preferredDurationMin.toFloat().coerceIn(5f, 45f)) }

    var lifePillar by remember { mutableStateOf("Focus & Study") }
    var lifeGoalInput by remember { mutableStateOf("") }
    var lifeDailyMinutes by remember { mutableFloatStateOf(25f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_coach_screen")
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            EditorialSectionHeader(
                eyebrow = "AI COACH • ${profile.language.uppercase()}",
                title = "FIT NESS AI COACH",
                action = {
                    if (selectedTab == 0 && history.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearChatHistory() }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Clear conversation")
                        }
                    }
                }
            )
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("AI CHAT") },
                modifier = Modifier.testTag("tab_ai_chat")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("LIFE AI") },
                modifier = Modifier.testTag("tab_life_ai")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("SMART REC") },
                modifier = Modifier.testTag("tab_smart_rec")
            )
        }

        if (!config.aiCoachEnabled) {
            BoxNotice("AI Coach is currently paused by the administrator.")
            return
        }

        if (!isOnline) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RectangleShape,
                color = NexusHotRed.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, NexusHotRed)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CloudOff, contentDescription = null, tint = NexusHotRed, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Offline Mode active: Live AI Coach needs internet. Your saved AI Life Blueprint and all 69 Workout & Anime Templates remain available offline.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        when (selectedTab) {
            1 -> {
                // REAL GEMINI 3.8 FLASH LIFE IMPROVEMENT BLUEPRINT GENERATOR
                val pillars = listOf(
                    "Focus & Study",
                    "Morning Discipline",
                    "Confidence & Calm",
                    "Sleep & Recovery",
                    "Energy & Fitness",
                    "Digital Detox"
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("life_ai_tab_content"),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        NexusCard(
                            variant = NexusCardVariant.Default,
                            accentColor = NexusHotRed,
                            shape = RectangleShape
                        ) {
                            NexusTypography.MonoLabel(text = "PERSONAL GROWTH COACH", color = NexusHotRed)
                            Spacer(Modifier.height(4.dp))
                            NexusTypography.Headline(text = "UPGRADE YOUR DAILY LIFE")
                            Spacer(Modifier.height(6.dp))
                            NexusTypography.Body(
                                text = "Tell fit ness AI what area of your real life you want to improve and get a custom 24-hour blueprint (morning anchor, focus rule, movement reset, sleep ritual) saved for anytime access.",
                                small = true
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pillars.forEach { p ->
                                    FilterChip(
                                        selected = lifePillar == p,
                                        onClick = { lifePillar = p },
                                        label = { Text(p) },
                                        modifier = Modifier.testTag("life_pillar_${p.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = lifeGoalInput,
                                onValueChange = { lifeGoalInput = it.take(300) },
                                label = { Text("What do you want to improve in life right now?") },
                                placeholder = { Text("e.g., Wake up at 6 AM, stop scrolling, focus 2 hours on studies") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("life_goal_input"),
                                minLines = 2,
                                maxLines = 4
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Daily Intentional Time: ${lifeDailyMinutes.toInt()} minutes",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Slider(
                                value = lifeDailyMinutes,
                                onValueChange = { lifeDailyMinutes = it },
                                valueRange = 10f..60f,
                                steps = 9
                            )
                            Spacer(Modifier.height(8.dp))
                            NexusButton(
                                text = if (lifeUpgradeState is AiUiState.Loading) "Building Life Blueprint..." else "Generate Real AI Life Plan",
                                onClick = {
                                    viewModel.requestLifeUpgradePlan(
                                        pillar = lifePillar,
                                        userGoal = lifeGoalInput,
                                        dailyMinutes = lifeDailyMinutes.toInt()
                                    )
                                },
                                enabled = lifeUpgradeState !is AiUiState.Loading,
                                variant = NexusButtonVariant.Primary,
                                fullWidth = true,
                                leadingIcon = Icons.Default.AutoAwesome,
                                shape = RectangleShape,
                                testTag = "generate_life_plan_btn"
                            )
                        }
                    }

                    when (val state = lifeUpgradeState) {
                        is AiUiState.Loading -> item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Crafting your personalized Life Upgrade Blueprint...")
                            }
                        }

                        is AiUiState.Error -> item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RectangleShape,
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(state.message, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.requestLifeUpgradePlan(
                                                pillar = lifePillar,
                                                userGoal = lifeGoalInput,
                                                dailyMinutes = lifeDailyMinutes.toInt()
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.retry)
                                    }
                                }
                            }
                        }

                        is AiUiState.Success -> item {
                            LifeUpgradeBlueprintCard(
                                plan = state.data,
                                isOfflineCache = false,
                                onAddHabits = { viewModel.adoptLifeUpgradeHabits(state.data) }
                            )
                        }

                        AiUiState.Idle -> {
                            val cached = savedLifePlan
                            if (cached != null) {
                                item {
                                    LifeUpgradeBlueprintCard(
                                        plan = cached,
                                        isOfflineCache = true,
                                        onAddHabits = { viewModel.adoptLifeUpgradeHabits(cached) }
                                    )
                                }
                            }
                        }
                    }

                    // If user got an offline error but still has a previously saved AI plan, display it below
                    if (lifeUpgradeState is AiUiState.Error && savedLifePlan != null) {
                        val cached = savedLifePlan!!
                        item {
                            LifeUpgradeBlueprintCard(
                                plan = cached,
                                isOfflineCache = true,
                                onAddHabits = { viewModel.adoptLifeUpgradeHabits(cached) }
                            )
                        }
                    }

                    item { SafetyCharterNotice() }
                }
            }

            0 -> {
                // STREAMING AI CHAT (FITNESS COACH + LIFE MENTOR + YOGA + HELP)
                val chatListState = rememberLazyListState()
                val chatModes = listOf(
                    "coach" to "Fitness",
                    "life" to "Life Mentor",
                    "yoga" to "Yoga",
                    "help" to "App Help"
                )
                val quickChips = when (activeChatMode) {
                    "life" -> listOf(
                        "Help me stop procrastinating and build a 2-hour study focus habit",
                        "Create a calm 6 AM morning routine to upgrade my discipline",
                        "How can I sleep better and spend less time scrolling at night?",
                        "Give me 3 real-life confidence habits I can start today"
                    )
                    "yoga" -> listOf(
                        "Gentle 10-min beginner yoga for stiff shoulders",
                        "Easy balance pose alternatives using a wall",
                        "Simple breathing technique to unwind before sleep"
                    )
                    "help" -> listOf(
                        "How does Offline Mode sync my workouts and tasks?",
                        "How do the 69 Workout & Anime Templates and Diet plans work?",
                        "How do XP, ranks, and character evolution work?"
                    )
                    else -> listOf(
                        "Give me a 10-minute beginner warm-up with no jumping",
                        "Build a quick home full-body workout for today",
                        "Is it okay to take two rest days this week?",
                        "Explain gentle recovery stretches in simple Hindi"
                    )
                }

                LaunchedEffect(history.size, streamingText?.length, chatError) {
                    val lastIdx = chatListState.layoutInfo.totalItemsCount - 1
                    if (lastIdx >= 0) {
                        chatListState.animateScrollToItem(lastIdx)
                    }
                }

                val submitPrompt: () -> Unit = {
                    val msg = promptInput.trim()
                    if (msg.isNotBlank() && !chatLoading) {
                        promptInput = ""
                        viewModel.sendCoachMessage(activeChatMode, msg)
                    }
                }

                LazyColumn(
                    state = chatListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chatModes.forEach { (modeKey, label) ->
                                FilterChip(
                                    selected = activeChatMode == modeKey,
                                    onClick = { activeChatMode = modeKey },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("chat_mode_$modeKey")
                                )
                            }
                        }
                    }

                    item { SafetyCharterNotice() }

                    if (history.none { !it.isUser } && streamingText == null) {
                        item {
                            NexusTypography.MonoLabel(
                                text = "QUICK STARTERS // ${activeChatMode.uppercase()}",
                                color = NexusHotRed
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickChips.forEach { chip ->
                                    FilterChip(
                                        selected = false,
                                        enabled = !chatLoading,
                                        onClick = {
                                            viewModel.sendCoachMessage(activeChatMode, chip)
                                        },
                                        label = { Text(chip, maxLines = 2) }
                                    )
                                }
                            }
                        }
                    }

                    items(history) { turn ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RectangleShape,
                            color = if (turn.isUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.5.dp,
                                if (turn.isUser) NexusHotRed
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (turn.isUser) profile.displayName.uppercase() else "FIT NESS AI (${turn.mode.uppercase()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (turn.isUser) NexusHotRed else NexusGold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(turn.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    if (streamingText != null) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RectangleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, NexusGold)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("FIT NESS AI • REPLYING", style = MaterialTheme.typography.labelSmall, color = NexusGold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(streamingText!!.ifBlank { strings.loadingAi }, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    if (chatError != null) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RectangleShape,
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(chatError!!, style = MaterialTheme.typography.bodySmall)
                                    if (!lastFailedPrompt.isNullOrBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { viewModel.retryLastCoachMessage(activeChatMode) },
                                                enabled = !chatLoading
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null)
                                                Spacer(Modifier.width(6.dp))
                                                Text(strings.retry)
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.clearChatHistory() },
                                                enabled = !chatLoading
                                            ) {
                                                Text("Clear")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Input Row with IME padding so Android keyboard never hides the composer
                Surface(
                    modifier = Modifier.imePadding(),
                    tonalElevation = 0.dp,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            placeholder = {
                                Text(
                                    if (activeChatMode == "life") "Ask about habits, focus, sleep, confidence..."
                                    else strings.aiCoachPlaceholder,
                                    maxLines = 1
                                )
                            },
                            enabled = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submitPrompt() }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_coach_input"),
                            maxLines = 3
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = submitPrompt,
                            enabled = !chatLoading && promptInput.isNotBlank(),
                            shape = RectangleShape,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("ai_coach_send_btn")
                        ) {
                            if (chatLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = strings.send)
                            }
                        }
                    }
                }
            }

            else -> {
                // MODULE B — SMART WORKOUT RECOMMENDER (STRUCTURED JSON)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        NexusCard(variant = NexusCardVariant.Default, shape = RectangleShape) {
                            Text("SMART WORKOUT RECOMMENDER", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Adapts to your today check-in (${profile.dailyCheckIn.ifBlank { "steady" }}), experience (${profile.experienceLevel}), and limitations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("yoga", "fitness", "endurance", "recovery").forEach { m ->
                                    FilterChip(
                                        selected = recMode == m,
                                        onClick = { recMode = m },
                                        label = { Text(m.replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("Available Time: ${recMinutes.toInt()} minutes", style = MaterialTheme.typography.titleSmall)
                            Slider(
                                value = recMinutes,
                                onValueChange = { recMinutes = it },
                                valueRange = 5f..45f,
                                steps = 7
                            )
                            Spacer(Modifier.height(8.dp))
                            NexusButton(
                                text = "Generate Adaptable Session",
                                onClick = { viewModel.requestSmartWorkout(recMode, recMinutes.toInt()) },
                                enabled = smartRecState !is AiUiState.Loading,
                                fullWidth = true,
                                leadingIcon = Icons.Default.AutoAwesome,
                                shape = RectangleShape,
                                testTag = "generate_smart_rec_btn"
                            )
                        }
                    }

                    when (val st = smartRecState) {
                        is AiUiState.Loading -> item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(strings.loadingAi)
                            }
                        }

                        is AiUiState.Error -> item {
                            Card(
                                shape = RectangleShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(st.message, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = { viewModel.requestSmartWorkout(recMode, recMinutes.toInt()) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.retry)
                                    }
                                }
                            }
                        }

                        is AiUiState.Success -> {
                            val rec = st.data
                            item {
                                NexusCard(
                                    variant = NexusCardVariant.Accent,
                                    accentColor = NexusHotRed,
                                    shape = RectangleShape
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        CategoryPill(rec.category)
                                        Text("${rec.durationMin} min • ${rec.difficulty}", style = MaterialTheme.typography.labelSmall, color = NexusGold)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(rec.title, style = MaterialTheme.typography.headlineMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text(rec.purpose, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Equipment: ${rec.equipment}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(10.dp))
                                    Text("Steps:", style = MaterialTheme.typography.titleSmall)
                                    rec.steps.forEachIndexed { idx, step ->
                                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("Easier Alternatives:", style = MaterialTheme.typography.titleSmall)
                                    rec.easierAlternatives.forEach { alt ->
                                        Text("• $alt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("Rest Guidance: ${rec.restGuidance}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                viewModel.completeSession(
                                                    title = rec.title,
                                                    category = rec.category,
                                                    durationMin = rec.durationMin,
                                                    xpAwarded = 50,
                                                    notes = "Completed from Smart Workout Recommender"
                                                )
                                            },
                                            shape = RectangleShape,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Complete (+50 XP)")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                viewModel.addWeeklyPlanItem(
                                                    dayOfWeek = "MON",
                                                    title = rec.title,
                                                    category = rec.category,
                                                    durationMin = rec.durationMin,
                                                    restDay = rec.category == "recovery"
                                                )
                                            },
                                            shape = RectangleShape
                                        ) {
                                            Text("Plan")
                                        }
                                    }
                                }
                            }
                        }

                        AiUiState.Idle -> item { SafetyCharterNotice() }
                    }
                }
            }
        }
    }
}

@Composable
private fun LifeUpgradeBlueprintCard(
    plan: AiLifeUpgradePlan,
    isOfflineCache: Boolean,
    onAddHabits: () -> Unit
) {
    NexusCard(
        variant = NexusCardVariant.Accent,
        accentColor = NexusHotRed,
        shape = RectangleShape,
        testTag = "ai_life_upgrade_result_card"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusTypography.MonoLabel(
                text = if (isOfflineCache) "SAVED OFFLINE BLUEPRINT // ${plan.pillar}" else "LIVE GEMINI BLUEPRINT // ${plan.pillar}",
                color = if (isOfflineCache) NexusSage else NexusHotRed
            )
            NexusTypography.MonoBadge(text = "24H PLAN", accentColor = NexusGold)
        }
        Spacer(Modifier.height(6.dp))
        NexusTypography.Headline(text = plan.headline.uppercase())
        Spacer(Modifier.height(6.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RectangleShape,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, NexusGold)
        ) {
            Text(
                text = "\"${plan.mentorMantra}\"",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(Modifier.height(12.dp))

        LifeBlueprintRow("01 // MORNING ANCHOR", plan.morningAnchor, NexusHotRed)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        LifeBlueprintRow("02 // DEEP FOCUS RULE", plan.deepFocusRule, NexusGold)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        LifeBlueprintRow("03 // MOVEMENT RESET", plan.movementReset, NexusSage)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        LifeBlueprintRow("04 // EVENING WIND-DOWN", plan.eveningWindDown, NexusSky)
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        LifeBlueprintRow("05 // EVENING REFLECTION", plan.reflectionPrompt, NexusHotRed)

        if (plan.actionableHabits.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            NexusTypography.MonoLabel(text = "ACTIONABLE DAILY HABITS (+XP)", color = NexusHotRed)
            Spacer(Modifier.height(6.dp))
            plan.actionableHabits.forEach { h ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(h.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(h.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    NexusTypography.MonoLabel(text = "+${h.xpReward} XP", color = NexusGold)
                }
            }
            Spacer(Modifier.height(12.dp))
            NexusButton(
                text = "Add All ${plan.actionableHabits.size} Life Habits to Daily Tasks",
                onClick = onAddHabits,
                variant = NexusButtonVariant.Primary,
                size = NexusButtonSize.Compact,
                fullWidth = true,
                leadingIcon = Icons.Default.TaskAlt,
                shape = RectangleShape,
                testTag = "adopt_ai_life_habits_btn"
            )
        }
    }
}

@Composable
private fun LifeBlueprintRow(label: String, body: String, accent: androidx.compose.ui.graphics.Color) {
    Column {
        NexusTypography.MonoLabel(text = label, color = accent)
        Spacer(Modifier.height(3.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun BoxNotice(message: String) {
    Card(
        shape = RectangleShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(18.dp))
    }
}
