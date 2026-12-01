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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CustomRoutine
import com.example.data.RoutineStep
import com.example.i18n.LocalStrings
import com.example.ui.components.CategoryPill
import com.example.ui.components.DailyTimetableView
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.viewmodel.AiUiState
import com.example.viewmodel.NexusViewModel

private val WEEK_DAYS = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

@Composable
fun PlannerAndRoutinesHubScreen(
    viewModel: NexusViewModel,
    initialTab: Int = 0
) {
    val strings = LocalStrings.current
    var tab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            Tab(
                selected = tab == 0,
                onClick = { tab = 0 },
                text = { Text("Timeline", maxLines = 1) },
                modifier = Modifier.testTag("plan_tab_timeline")
            )
            Tab(
                selected = tab == 1,
                onClick = { tab = 1 },
                text = { Text(strings.weeklyPlanner, maxLines = 1) },
                modifier = Modifier.testTag("plan_tab_weekly")
            )
            Tab(
                selected = tab == 2,
                onClick = { tab = 2 },
                text = { Text(strings.customRoutines, maxLines = 1) },
                modifier = Modifier.testTag("plan_tab_routines")
            )
        }

        when (tab) {
            0 -> DailyTimetableView(viewModel)
            1 -> WeeklyPlannerContent(viewModel)
            else -> CustomRoutineBuilderContent(viewModel)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WeeklyPlannerContent(viewModel: NexusViewModel) {
    val strings = LocalStrings.current
    val items by viewModel.weeklyPlan.collectAsState()
    var selectedDay by remember { mutableStateOf("MON") }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("yoga") }
    var newMinutes by remember { mutableStateOf("15") }

    val dayItems = remember(items, selectedDay) { items.filter { it.dayOfWeek == selectedDay } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("weekly_planner_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                eyebrow = "MONDAY TO SUNDAY",
                title = strings.weeklyPlanner
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Plan sessions at your own rhythm. Rest days are first-class citizens — daily workouts are never forced.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WEEK_DAYS.forEach { day ->
                    val count = items.count { it.dayOfWeek == day }
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(if (count > 0) "$day ($count)" else day) },
                        modifier = Modifier.testTag("planner_day_$day")
                    )
                }
            }
        }

        // Add Session or Rest Day Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ADD TO $selectedDay", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it.take(100) },
                        label = { Text("Activity Title (e.g., Morning Yoga)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("planner_title_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("yoga", "fitness", "endurance", "recovery").forEach { cat ->
                            FilterChip(
                                selected = newCategory == cat,
                                onClick = { newCategory = cat },
                                label = { Text(cat.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newMinutes,
                            onValueChange = { newMinutes = it.filter(Char::isDigit).take(3) },
                            label = { Text("Min") },
                            singleLine = true,
                            modifier = Modifier.width(86.dp)
                        )
                        Button(
                            onClick = {
                                val mins = newMinutes.toIntOrNull()?.coerceIn(1, 180) ?: 15
                                viewModel.addWeeklyPlanItem(
                                    dayOfWeek = selectedDay,
                                    title = newTitle.ifBlank { "Gentle ${newCategory.replaceFirstChar { it.uppercase() }}" },
                                    category = newCategory,
                                    durationMin = mins,
                                    restDay = false
                                )
                                newTitle = ""
                            },
                            modifier = Modifier.weight(1f).testTag("planner_add_session_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.addWeeklyPlanItem(
                                    dayOfWeek = selectedDay,
                                    title = "Rest & Recharge Day",
                                    category = "rest",
                                    durationMin = 0,
                                    restDay = true
                                )
                            },
                            modifier = Modifier.testTag("planner_add_rest_btn")
                        ) {
                            Icon(Icons.Default.Nightlight, contentDescription = strings.addRestDay, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Rest")
                        }
                    }
                }
            }
        }

        if (dayItems.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No activities scheduled for $selectedDay — open space for spontaneous movement or peaceful rest.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(dayItems, key = { it.id }) { plan ->
                val nextDay = WEEK_DAYS[(WEEK_DAYS.indexOf(plan.dayOfWeek) + 1) % WEEK_DAYS.size]
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (plan.restDay) NexusSky.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.updateWeeklyPlanItem(plan.id, plan.dayOfWeek, !plan.completed) },
                            modifier = Modifier.testTag("planner_toggle_${plan.id}")
                        ) {
                            Icon(
                                imageVector = if (plan.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Toggle completed",
                                tint = if (plan.completed) NexusSage else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CategoryPill(plan.category)
                                if (!plan.restDay) {
                                    Text("${plan.durationMin} min", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        TextButton(onClick = { viewModel.updateWeeklyPlanItem(plan.id, nextDay, plan.completed) }) {
                            Text("→ $nextDay")
                        }
                        IconButton(onClick = { viewModel.deleteWeeklyPlanItem(plan.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove planned item")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomRoutineBuilderContent(viewModel: NexusViewModel) {
    val strings = LocalStrings.current
    val routines by viewModel.routines.collectAsState()
    val aiDraftState by viewModel.routineDraftState.collectAsState()

    var editingRoutineId by remember { mutableStateOf<String?>(null) }
    var routineTitle by remember { mutableStateOf("") }
    var routineDesc by remember { mutableStateOf("") }
    val selectedDays = remember { mutableStateListOf("MON", "WED", "FRI") }
    val draftSteps = remember {
        mutableStateListOf(
            RoutineStep("Mobility Flow", "yoga", 12, false),
            RoutineStep("Rest & Recharge Day", "recovery", 0, true)
        )
    }
    var aiPrompt by remember { mutableStateOf("") }
    var stepTitle by remember { mutableStateOf("") }
    var stepCat by remember { mutableStateOf("yoga") }
    var stepMin by remember { mutableStateOf("15") }
    var pendingDelete by remember { mutableStateOf<CustomRoutine?>(null) }
    var isDraftFromAi by remember { mutableStateOf(false) }

    // Populate editor when Routine Builder AI returns a draft for user review (never auto-saved!)
    LaunchedEffect(aiDraftState) {
        if (aiDraftState is AiUiState.Success) {
            val draft = (aiDraftState as AiUiState.Success).data
            editingRoutineId = null
            routineTitle = draft.title
            routineDesc = draft.description
            selectedDays.clear()
            selectedDays.addAll(draft.preferredDays.ifEmpty { listOf("MON", "WED", "FRI") })
            draftSteps.clear()
            draftSteps.addAll(draft.steps)
            isDraftFromAi = true
        }
    }

    val deleteTarget = pendingDelete
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Routine?") },
            text = { Text("Are you sure you want to delete \"${deleteTarget.title}\"?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteRoutine(deleteTarget.id)
                    pendingDelete = null
                }) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("routine_builder_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // MODULE D — ROUTINE BUILDER AI
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, NexusGold.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("AI ROUTINE ARCHITECT (REVIEW BEFORE SAVING)", style = MaterialTheme.typography.labelLarge, color = NexusGold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it },
                        placeholder = { Text("e.g., Beginner weekly yoga & fitness with 2 recovery days") },
                        modifier = Modifier.fillMaxWidth().testTag("ai_routine_prompt_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.requestAiRoutineDraft(aiPrompt.ifBlank { "Beginner-friendly weekly yoga and fitness routine with recovery days" }) },
                        enabled = aiDraftState !is AiUiState.Loading,
                        modifier = Modifier.fillMaxWidth().testTag("ai_routine_draft_btn")
                    ) {
                        if (aiDraftState is AiUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Drafting with Gemini...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.generateWithAi)
                        }
                    }
                    if (aiDraftState is AiUiState.Error) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = (aiDraftState as AiUiState.Error).message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // ROUTINE EDITOR
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (editingRoutineId != null) "EDIT ROUTINE" else if (isDraftFromAi) "REVIEW AI DRAFT" else "BUILD CUSTOM ROUTINE",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = routineTitle,
                        onValueChange = { routineTitle = it.take(100) },
                        label = { Text("Routine Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("routine_title_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = routineDesc,
                        onValueChange = { routineDesc = it.take(400) },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Preferred Days", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WEEK_DAYS.forEach { d ->
                            val active = d in selectedDays
                            FilterChip(
                                selected = active,
                                onClick = { if (active) selectedDays.remove(d) else selectedDays.add(d) },
                                label = { Text(d) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Steps (${draftSteps.size})", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    draftSteps.forEachIndexed { idx, step ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (step.restDay) "Rest / Recovery Day" else "${step.category} • ${step.durationMin} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (idx > 0) {
                                            val item = draftSteps.removeAt(idx)
                                            draftSteps.add(idx - 1, item)
                                        }
                                    },
                                    enabled = idx > 0
                                ) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move step up", modifier = Modifier.size(18.dp)) }
                                IconButton(
                                    onClick = {
                                        if (idx < draftSteps.lastIndex) {
                                            val item = draftSteps.removeAt(idx)
                                            draftSteps.add(idx + 1, item)
                                        }
                                    },
                                    enabled = idx < draftSteps.lastIndex
                                ) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move step down", modifier = Modifier.size(18.dp)) }
                                IconButton(onClick = { draftSteps.removeAt(idx) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove step", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = stepTitle,
                            onValueChange = { stepTitle = it.take(80) },
                            label = { Text("Add Step") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stepMin,
                            onValueChange = { stepMin = it.filter(Char::isDigit).take(3) },
                            label = { Text("Min") },
                            singleLine = true,
                            modifier = Modifier.width(72.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (stepTitle.isNotBlank()) {
                                    draftSteps.add(RoutineStep(stepTitle.trim(), stepCat, stepMin.toIntOrNull() ?: 15, false))
                                    stepTitle = ""
                                }
                            }
                        ) { Text("+ Activity") }
                        OutlinedButton(
                            onClick = {
                                draftSteps.add(RoutineStep("Recovery & Rest Day", "recovery", 0, true))
                            }
                        ) { Text("+ Rest Day") }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val currentEditId = editingRoutineId
                            if (currentEditId != null) {
                                viewModel.updateRoutine(
                                    routineId = currentEditId,
                                    title = routineTitle.ifBlank { "Updated Routine" },
                                    description = routineDesc,
                                    steps = draftSteps.toList(),
                                    preferredDays = selectedDays.toList()
                                )
                            } else {
                                viewModel.saveRoutine(
                                    title = routineTitle.ifBlank { "My Fit Ness Routine" },
                                    description = routineDesc,
                                    steps = draftSteps.toList(),
                                    preferredDays = selectedDays.toList(),
                                    aiGenerated = isDraftFromAi
                                )
                            }
                            editingRoutineId = null
                            isDraftFromAi = false
                            routineTitle = ""
                            routineDesc = ""
                            viewModel.clearRoutineDraft()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_routine_button")
                    ) {
                        Text(if (editingRoutineId != null) "Update Saved Routine" else strings.saveRoutine)
                    }
                }
            }
        }

        // SAVED ROUTINES LIST
        item {
            EditorialSectionHeader(eyebrow = "CLOUD SAVED", title = "MY ROUTINES (${routines.size})")
        }
        if (routines.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.noDataYet, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(routines, key = { it.id }) { r ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(r.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            if (r.aiGenerated) {
                                Text("AI", style = MaterialTheme.typography.labelSmall, color = NexusGold)
                            }
                        }
                        if (r.description.isNotBlank()) {
                            Text(r.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${r.sessionItems.size} steps • Days: ${r.preferredDays.joinToString()}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    editingRoutineId = r.id
                                    routineTitle = r.title
                                    routineDesc = r.description
                                    selectedDays.clear(); selectedDays.addAll(r.preferredDays)
                                    draftSteps.clear(); draftSteps.addAll(r.sessionItems)
                                    isDraftFromAi = r.aiGenerated
                                }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.edit)
                            }
                            OutlinedButton(onClick = { viewModel.duplicateRoutine(r) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.duplicate)
                            }
                            IconButton(onClick = { pendingDelete = r }) {
                                Icon(Icons.Default.Delete, contentDescription = strings.delete)
                            }
                        }
                    }
                }
            }
        }
    }
}
