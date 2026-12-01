package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimeProtocolEnrichment
import com.example.data.AnimeTemplateCatalog
import com.example.data.CharacterCatalog
import com.example.data.PlayerAvatarCatalog
import com.example.data.UserProfile
import com.example.i18n.LocalStrings
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusTheme
import com.example.ui.theme.templateVisualThemeFor

/**
 * 4-Step Animated Fit Ness Launch Customization Questionnaire.
 * Tailors Home vs. Gym mode, daily time available, default rest timer, fitness goal,
 * experience level, weekly workout days, auto-recommended Anime Protocol, and companion.
 * Also re-openable anytime from Settings with cancel support.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfile,
    isEditingFromSettings: Boolean = false,
    onCancel: () -> Unit = {},
    onComplete: (
        displayName: String,
        language: String,
        experienceLevel: String,
        fitnessGoal: String,
        trainingEnvironment: String,
        preferredModes: List<String>,
        preferredDurationMin: Int,
        defaultRestSeconds: Int,
        preferredWorkoutDays: List<String>,
        avoidMovements: String,
        activeTemplateId: String,
        starterCharacterKey: String,
        avatarKey: String
    ) -> Unit
) {
    val strings = LocalStrings.current
    val totalSteps = 4
    var step by remember { mutableIntStateOf(0) }

    var displayName by remember { mutableStateOf(initialProfile.displayName.ifBlank { "Athlete" }) }
    var selectedAvatarKey by remember {
        mutableStateOf(PlayerAvatarCatalog.byKey(initialProfile.avatarKey).key)
    }
    var language by remember { mutableStateOf(initialProfile.language.ifBlank { "en" }) }
    var experience by remember { mutableStateOf(initialProfile.experienceLevel.ifBlank { "beginner" }) }
    var fitnessGoal by remember {
        mutableStateOf(initialProfile.fitnessGoal.ifBlank { "build_strength" })
    }
    var trainingEnvironment by remember {
        mutableStateOf(initialProfile.trainingEnvironment.ifBlank { "home" })
    }
    val selectedModes = remember {
        mutableStateListOf<String>().apply {
            val existing = initialProfile.preferredModes.ifEmpty { listOf("fitness", "yoga") }
            addAll(existing)
        }
    }
    var preferredDurationMin by remember {
        mutableIntStateOf(initialProfile.preferredDurationMin.coerceIn(15, 60))
    }
    var defaultRestSeconds by remember {
        mutableIntStateOf(initialProfile.defaultRestSeconds.coerceIn(30, 90))
    }
    val selectedDays = remember {
        mutableStateListOf<String>().apply {
            val existing = initialProfile.preferredWorkoutDays.ifEmpty {
                listOf("MON", "TUE", "WED", "FRI", "SAT")
            }
            addAll(existing)
        }
    }
    var avoidMovements by remember { mutableStateOf(initialProfile.avoidMovements) }
    var userManuallyPickedTemplate by remember { mutableStateOf(isEditingFromSettings) }
    var selectedTemplateId by remember {
        mutableStateOf(
            if (isEditingFromSettings && initialProfile.activeTemplateId.isNotBlank()) {
                initialProfile.activeTemplateId
            } else {
                AnimeProtocolEnrichment.recommendTemplateForGoal(fitnessGoal, trainingEnvironment)
            }
        )
    }
    var starterCharacter by remember {
        mutableStateOf(initialProfile.selectedCharacterId.ifBlank { "kuro" })
    }

    // Auto-recommend the best matching Anime Protocol whenever goal or Home/Gym changes
    LaunchedEffect(fitnessGoal, trainingEnvironment) {
        if (!userManuallyPickedTemplate) {
            selectedTemplateId = AnimeProtocolEnrichment.recommendTemplateForGoal(fitnessGoal, trainingEnvironment)
        }
    }

    val previewTheme = remember(selectedTemplateId) { templateVisualThemeFor(selectedTemplateId) }
    val featuredProtocolIds = remember {
        listOf(
            "jinwoo_protocol",
            "toji_protocol",
            "baki_protocol",
            "goku_protocol",
            "saitama_protocol",
            "gojo_protocol",
            "mikasa_protocol",
            "zoro_protocol"
        )
    }
    val featuredTemplates = remember {
        featuredProtocolIds.map { id -> AnimeTemplateCatalog.byId(id) }.distinctBy { it.id }
    }
    val starters = remember { CharacterCatalog.characters.filter { it.unlockXp == 0 } }
    val allWeekDays = remember { listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN") }

    if (isEditingFromSettings) {
        BackHandler {
            if (step > 0) step-- else onCancel()
        }
    } else if (step > 0) {
        BackHandler { step-- }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top Brand & Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_fit_ness_brand_logo),
                        contentDescription = "Fit Ness logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text(
                            text = if (isEditingFromSettings) "EDIT FIT NESS SETUP" else "FIT NESS LAUNCH SETUP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = previewTheme.accent
                        )
                        Text(
                            text = "STEP ${step + 1} OF $totalSteps",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isEditingFromSettings) {
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier.testTag("onboarding_cancel_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close setup questionnaire"
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (step + 1) / totalSteps.toFloat() },
                color = previewTheme.accent,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (fadeIn() + slideInHorizontally { it / 5 * dir })
                        .togetherWith(fadeOut() + slideOutHorizontally { -it / 5 * dir })
                },
                label = "onboarding_step_content"
            ) { currentStep ->
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (currentStep) {
                        // STEP 1: Profile, Fitness Goal & Experience Level
                        0 -> {
                            Text(
                                text = "Personalize Your Fit Ness Profile",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Tell us your goal and experience so Fit Ness automatically scales your sets, reps, and recommended Anime Protocol.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = displayName,
                                onValueChange = { displayName = it.take(50) },
                                label = { Text("Player Name / Alias") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_alias_input")
                            )

                            Text(
                                text = "Choose Your Muscular Anime Avatar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PlayerAvatarCatalog.avatars.forEach { avatar ->
                                    val isChosen = selectedAvatarKey == avatar.key
                                    Surface(
                                        modifier = Modifier
                                            .clickable { selectedAvatarKey = avatar.key }
                                            .testTag("onboarding_avatar_${avatar.key}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isChosen) avatar.auraPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (isChosen) 2.dp else 1.dp,
                                            color = if (isChosen) avatar.auraPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                border = BorderStroke(2.dp, avatar.auraPrimary),
                                                modifier = Modifier.size(40.dp)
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
                                            Column {
                                                Text(
                                                    text = avatar.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isChosen) avatar.auraPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = avatar.classTitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text("Primary Fitness Goal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "build_strength" to "Strength & Muscle",
                                    "lean_tone" to "Fat Loss & Tone",
                                    "improve_endurance" to "Endurance",
                                    "flexibility_mobility" to "Mobility & Yoga",
                                    "daily_consistency" to "Daily Consistency"
                                ).forEach { (key, label) ->
                                    val selected = fitnessGoal == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { fitnessGoal = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = previewTheme.accent,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("onboarding_goal_$key")
                                    )
                                }
                            }

                            Text("Experience Level", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "beginner" to "Beginner",
                                    "steady" to "Intermediate",
                                    "experienced" to "Advanced"
                                ).forEach { (key, label) ->
                                    val selected = experience == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { experience = key },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = previewTheme.secondaryAccent,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("onboarding_exp_$key")
                                    )
                                }
                            }

                            Text("Preferred Language", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = language == "en",
                                    onClick = { language = "en" },
                                    label = { Text("English") },
                                    modifier = Modifier.testTag("onboarding_lang_en")
                                )
                                FilterChip(
                                    selected = language == "hi",
                                    onClick = { language = "hi" },
                                    label = { Text("हिन्दी (Hindi)") },
                                    modifier = Modifier.testTag("onboarding_lang_hi")
                                )
                            }
                        }

                        // STEP 2: Training Environment (Home vs Gym), Daily Time & Rest Timer
                        1 -> {
                            Text(
                                text = "Home or Gym & Daily Time",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Fit Ness automatically swaps every exercise variation (bodyweight vs. barbell/machines) and tunes rest timers to your setup.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                EnvironmentOptionCard(
                                    title = "Home",
                                    subtitle = "Bodyweight & minimal gear (push-ups, pike-ups, squats, planks)",
                                    icon = Icons.Default.Home,
                                    selected = trainingEnvironment == "home",
                                    accent = previewTheme.accent,
                                    onClick = { trainingEnvironment = "home" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_env_home")
                                )
                                EnvironmentOptionCard(
                                    title = "Gym",
                                    subtitle = "Full equipment (barbells, dumbbells, cables, pull-up bars)",
                                    icon = Icons.Default.FitnessCenter,
                                    selected = trainingEnvironment == "gym",
                                    accent = previewTheme.accent,
                                    onClick = { trainingEnvironment = "gym" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_env_gym")
                                )
                            }

                            Text("Daily Time Available", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m+").forEach { (mins, label) ->
                                    val selected = preferredDurationMin == mins
                                    FilterChip(
                                        selected = selected,
                                        onClick = { preferredDurationMin = mins },
                                        label = { Text(label, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = previewTheme.accent,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("onboarding_dur_$mins")
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = previewTheme.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "Default Rest Timer Between Sets",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(30, 45, 60, 90).forEach { sec ->
                                    val selected = defaultRestSeconds == sec
                                    FilterChip(
                                        selected = selected,
                                        onClick = { defaultRestSeconds = sec },
                                        label = { Text("${sec}s") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = previewTheme.secondaryAccent,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("onboarding_rest_$sec")
                                    )
                                }
                            }

                            Text("Training Styles You Enjoy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("fitness" to "Strength", "yoga" to "Yoga", "endurance" to "Cardio", "recovery" to "Recovery").forEach { (key, label) ->
                                    val active = key in selectedModes
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            if (active && selectedModes.size > 1) selectedModes.remove(key)
                                            else if (!active) selectedModes.add(key)
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = avoidMovements,
                                onValueChange = { avoidMovements = it.take(200) },
                                label = { Text("Movements to avoid (optional)") },
                                placeholder = { Text("e.g., jumping, deep kneeling") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // STEP 3: Weekly Schedule
                        2 -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = previewTheme.accent
                                )
                                Text(
                                    text = "Your Weekly Workout Schedule",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "Select the days you plan to train. Unselected days automatically become recovery days with zero streak penalty.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                allWeekDays.forEach { day ->
                                    val active = day in selectedDays
                                    FilterChip(
                                        selected = active,
                                        onClick = {
                                            if (active && selectedDays.size > 1) selectedDays.remove(day)
                                            else if (!active) selectedDays.add(day)
                                        },
                                        label = {
                                            Text(
                                                text = day,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = previewTheme.accent,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("onboarding_day_$day")
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = previewTheme.containerTint,
                                border = BorderStroke(1.dp, previewTheme.accent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${selectedDays.size} Training Days / Week • ${7 - selectedDays.size} Recovery Days",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = previewTheme.accent
                                    )
                                    Text(
                                        text = "Plan Summary: ${if (trainingEnvironment == "gym") "Gym Equipment" else "Home Bodyweight"} • ${preferredDurationMin} min/day • ${defaultRestSeconds}s rest timer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            SafetyCharterNotice()
                        }

                        // STEP 4: Auto-Recommended Anime Protocol & Starter Companion
                        else -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = previewTheme.accent
                                )
                                Text(
                                    text = "Your Anime Protocol & Aura Theme",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "We auto-matched your protocol based on your goal & ${if (trainingEnvironment == "gym") "Gym" else "Home"} setup. Picking a protocol customizes your 10+ exercise blueprint, UI accents, and Level-Up animation.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val recommendedId = remember(fitnessGoal, trainingEnvironment) {
                                AnimeProtocolEnrichment.recommendTemplateForGoal(fitnessGoal, trainingEnvironment)
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                featuredTemplates.forEach { tpl ->
                                    val chosen = selectedTemplateId == tpl.id
                                    val tplVisual = remember(tpl.id) { templateVisualThemeFor(tpl.id) }
                                    val isRecommended = tpl.id == recommendedId
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                userManuallyPickedTemplate = true
                                                selectedTemplateId = tpl.id
                                            }
                                            .testTag("onboarding_protocol_${tpl.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (chosen) tplVisual.containerTint else MaterialTheme.colorScheme.surface
                                        ),
                                        border = BorderStroke(
                                            width = if (chosen) 2.dp else 1.dp,
                                            color = if (chosen) tplVisual.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(tplVisual.accent.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (chosen) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = tplVisual.accent
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = tpl.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (isRecommended) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = NexusSage.copy(alpha = 0.18f)
                                                        ) {
                                                            Text(
                                                                text = "MATCHED",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = NexusSage,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "${tpl.inspiration} • ${tplVisual.auraName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = tplVisual.accent,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Choose Your Starter Companion",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            starters.forEach { spec ->
                                val chosen = starterCharacter == spec.key
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { starterCharacter = spec.key }
                                        .testTag("onboarding_char_${spec.key}"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (chosen) previewTheme.containerTint else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        if (chosen) 2.dp else 1.dp,
                                        if (chosen) previewTheme.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = spec.portraitRes),
                                            contentDescription = spec.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(spec.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(spec.archetype, style = MaterialTheme.typography.labelSmall, color = previewTheme.accent)
                                            Text(spec.personality, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("onboarding_back_button")
                    ) {
                        Text(strings.backLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = {
                        if (step < totalSteps - 1) {
                            step++
                        } else {
                            onComplete(
                                displayName,
                                language,
                                experience,
                                fitnessGoal,
                                trainingEnvironment,
                                selectedModes.toList(),
                                preferredDurationMin,
                                defaultRestSeconds,
                                selectedDays.toList(),
                                avoidMovements,
                                selectedTemplateId,
                                starterCharacter,
                                selectedAvatarKey
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = previewTheme.accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = when {
                            step < totalSteps - 1 -> strings.continueLabel
                            isEditingFromSettings -> "Save Setup"
                            else -> "Launch Fit Ness"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EnvironmentOptionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
