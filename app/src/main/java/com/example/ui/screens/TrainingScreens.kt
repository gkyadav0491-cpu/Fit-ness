package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Exercise3DCatalog
import com.example.data.TrainingCatalog
import com.example.data.TrainingCategory
import com.example.data.TrainingSessionTemplate
import com.example.feedback.RpgFeedbackEvent
import com.example.feedback.RpgFeedbackManager
import com.example.i18n.LocalStrings
import com.example.ui.components.CategoryPill
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.Interactive3DExerciseViewer
import com.example.ui.components.SafetyCharterNotice
import com.example.ui.components.categoryAccentColor
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.viewmodel.NexusViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainingLibraryScreen(
    viewModel: NexusViewModel,
    initialCategory: String = "all",
    onOpenSession: (String) -> Unit
) {
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(selectedCategory, searchQuery) {
        TrainingCatalog.sessions.filter { s ->
            val catMatch = selectedCategory == "all" || s.category.key == selectedCategory
            val q = searchQuery.trim()
            val queryMatch = q.isBlank() ||
                s.title.contains(q, ignoreCase = true) ||
                s.titleHi.contains(q, ignoreCase = true) ||
                s.description.contains(q, ignoreCase = true) ||
                s.category.key.contains(q, ignoreCase = true)
            catMatch && queryMatch
        }
    }

    val modeBanner = when (selectedCategory) {
        "yoga" -> "YOGA MODE • Beginner yoga, gentle mobility, balance, breath awareness & comfortable flexibility."
        "fitness" -> "FITNESS MODE • Equipment-free bodyweight basics, coordination, core stability & easy alternatives."
        "endurance" -> "ENDURANCE MODE • Low-impact walking cadence & gradual movement — never pushing through pain."
        "recovery" -> "RECOVERY MODE • Rest-day stretches, breathing resets & reflection — recovery is essential, never failure."
        else -> "ALL MODES • Explore illustrated step-by-step beginner sessions with adaptable alternatives."
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("training_library_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "MOVEMENT & RECOVERY",
                title = strings.trainingLibrary
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search training library") },
                placeholder = { Text("Search sessions (e.g., Mobility, Core, Breath)...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input")
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf(
                    "all" to strings.allCategories,
                    "yoga" to strings.yoga,
                    "fitness" to strings.fitness,
                    "endurance" to strings.endurance,
                    "recovery" to strings.recovery
                )
                tabs.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key },
                        label = { Text(label) },
                        modifier = Modifier.testTag("library_filter_$key")
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = categoryAccentColor(selectedCategory).copy(alpha = 0.14f),
                border = BorderStroke(1.dp, categoryAccentColor(selectedCategory).copy(alpha = 0.45f))
            ) {
                Text(
                    text = modeBanner,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No sessions match \"$searchQuery\". Try clearing your search or switching categories.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { session ->
                TrainingSessionCard(
                    session = session,
                    isHindi = profile.language == "hi",
                    onOpen = { onOpenSession(session.id) },
                    onQuickPlan = {
                        viewModel.addWeeklyPlanItem(
                            dayOfWeek = "MON",
                            title = session.title,
                            category = session.category.key,
                            durationMin = session.durationMin,
                            restDay = session.category == TrainingCategory.RECOVERY
                        )
                    },
                    onQuickComplete = {
                        viewModel.completeSession(
                            title = session.title,
                            category = session.category.key,
                            durationMin = session.durationMin,
                            xpAwarded = session.xpReward
                        )
                    }
                )
            }
        }

        item { SafetyCharterNotice() }
    }
}

@Composable
private fun TrainingSessionCard(
    session: TrainingSessionTemplate,
    isHindi: Boolean,
    onOpen: () -> Unit,
    onQuickPlan: () -> Unit,
    onQuickComplete: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("session_card_${session.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryPill(session.category.key)
                Text(
                    text = "${session.durationMin} min • ${session.difficulty} • +${session.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusGold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isHindi) session.titleHi else session.title,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isHindi) session.descriptionHi else session.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Equipment: ${session.equipment}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpen, modifier = Modifier.weight(1f)) {
                    Text("Guide")
                }
                OutlinedButton(onClick = onQuickPlan) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = strings.saveToPlanner, modifier = Modifier.size(16.dp))
                }
                OutlinedButton(
                    onClick = {
                        RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                        onQuickComplete()
                    },
                    modifier = Modifier.testTag("quick_complete_${session.id}")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = strings.completeSession, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun SessionDetailScreen(
    sessionId: String,
    viewModel: NexusViewModel,
    onBack: () -> Unit,
    onOpen3DExercise: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val profile by viewModel.profile.collectAsState()
    val session = TrainingCatalog.byId(sessionId) ?: TrainingCatalog.sessions.first()
    val demo3d = remember(session.id) {
        Exercise3DCatalog.recommendedForSession(session.id, session.category.key)
    }
    val isHindi = profile.language == "hi"

    var timerRunning by remember(sessionId) { mutableStateOf(false) }
    var elapsedSeconds by remember(sessionId) { mutableIntStateOf(0) }
    var notes by remember(sessionId) { mutableStateOf("") }
    var selectedPlanDay by remember { mutableStateOf("MON") }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val timerFormatted = "%02d:%02d".format(mins, secs)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("session_detail_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("session_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    CategoryPill(session.category.key)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isHindi) session.titleHi else session.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }
        }

        // Interactive Guided Timer Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("GUIDED PACE TIMER", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(timerFormatted, style = MaterialTheme.typography.displayMedium)
                            Text(
                                text = "Target ~${session.durationMin} min • Stop or pause anytime",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            Button(
                                onClick = {
                                    RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                                    timerRunning = !timerRunning
                                },
                                modifier = Modifier.testTag("session_timer_toggle")
                            ) {
                                Icon(
                                    imageVector = if (timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (timerRunning) "Pause timer" else "Start timer"
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (timerRunning) "Pause" else strings.startSession)
                            }
                            IconButton(
                                onClick = {
                                    RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                                    timerRunning = false
                                    elapsedSeconds = 0
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset timer")
                            }
                        }
                    }
                }
            }
        }

        // Purpose & Equipment
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PURPOSE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(session.purpose, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Equipment: ${session.equipment} • Difficulty: ${session.difficulty}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Live Interactive 3D Exercise Form Model
        item {
            Card(
                shape = RectangleShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, NexusHotRed.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "3D EXERCISE FORM MODEL // ${demo3d.category.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusHotRed
                            )
                            Text(
                                text = demo3d.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpen3DExercise(demo3d.id) },
                            shape = RectangleShape,
                            modifier = Modifier.testTag("session_open_3d_studio_btn")
                        ) {
                            Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("3D Studio")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Interactive3DExerciseViewer(
                        exercise = demo3d,
                        stageHeight = 230.dp,
                        reducedMotion = profile.reducedMotion,
                        showControls = true
                    )
                }
            }
        }

        // Illustrated Text Step-by-Step Instructions (honest — no invented video URLs)
        item {
            Text(strings.stepsHeading, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            session.steps.forEachIndexed { idx, stepText ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Text(
                            text = "0${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(stepText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Easier Alternatives & Rest Guidance
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.easierAlternatives, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    session.easierAlternatives.forEach { alt ->
                        Text("• $alt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(strings.restGuidance, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(session.restGuidance, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Complete or Save to Weekly Planner
        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(300) },
                label = { Text("Optional reflection note (how did it feel?)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        RpgFeedbackManager.trigger(context, RpgFeedbackEvent.SUBTLE_TAP)
                        viewModel.completeSession(
                            title = session.title,
                            category = session.category.key,
                            durationMin = session.durationMin,
                            xpAwarded = session.xpReward,
                            notes = notes
                        )
                        onBack()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("complete_session_button")
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("${strings.completeSession} (+${session.xpReward} XP)")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("MON", "WED", "FRI", "SUN").forEach { d ->
                        FilterChip(
                            selected = selectedPlanDay == d,
                            onClick = { selectedPlanDay = d },
                            label = { Text(d) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        viewModel.addWeeklyPlanItem(
                            dayOfWeek = selectedPlanDay,
                            title = session.title,
                            category = session.category.key,
                            durationMin = session.durationMin,
                            restDay = session.category == TrainingCategory.RECOVERY
                        )
                    },
                    modifier = Modifier.testTag("save_session_to_planner_btn")
                ) {
                    Text(strings.saveToPlanner)
                }
            }
        }

        item { SafetyCharterNotice() }
    }
}
