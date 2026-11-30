package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DailyTimetableEngine
import com.example.data.TimetableEntry
import com.example.data.TimetableSlotStatus
import com.example.data.TimetableSourceType
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.NexusViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Modern Vertical Line Daily Timetable with:
 * - Continuous left-side vertical connecting line and circular time nodes
 * - Live active slot highlight with accent border, subtle glow, and pulsing "IN PROGRESS" indicator
 * - Start/End time, task title, category tag, and accessible 48dp completion checkbox
 * - Smooth auto-focus scrolling onto the currently active / next upcoming time block on load
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyTimetableView(
    viewModel: NexusViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profile.collectAsState()
    val weeklyPlan by viewModel.weeklyPlan.collectAsState()
    val dailyTasks by viewModel.dailyTasks.collectAsState()

    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Live system clock minute ticker (updates every 30s so active slot shifts automatically)
    var currentMinute by remember { mutableIntStateOf(DailyTimetableEngine.currentMinuteOfDay()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentMinute = DailyTimetableEngine.currentMinuteOfDay()
            delay(30_000L)
        }
    }

    val todayKey = remember { viewModel.todayDateKey() }
    val todayCode = remember { DailyTimetableEngine.todayDayOfWeekCode() }
    val readableDate = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.US).format(Date())
    }

    val entries = remember(weeklyPlan, dailyTasks, profile, todayCode, todayKey, currentMinute) {
        DailyTimetableEngine.buildTodayTimeline(
            weeklyPlan = weeklyPlan,
            dailyTasks = dailyTasks,
            profile = profile,
            todayDayOfWeek = todayCode,
            todayDateKey = todayKey,
            currentMinuteOfDay = currentMinute
        )
    }

    val completedCount = remember(entries) { entries.count { it.completed } }
    val activeSlotIndex = remember(entries, currentMinute) {
        DailyTimetableEngine.findAutoFocusIndex(entries, currentMinute)
    }

    // Inline add-block composer state
    var showAddComposer by remember { mutableStateOf(false) }
    var draftTitle by remember { mutableStateOf("") }
    var draftCategory by remember { mutableStateOf("fitness") }
    var draftStartMinute by remember {
        val rounded = (((currentMinute + 14) / 15) * 15).coerceIn(6 * 60, 22 * 60)
        mutableIntStateOf(rounded)
    }
    var draftDurationMin by remember { mutableIntStateOf(30) }

    // Smooth auto-focus on the currently active or upcoming time slot when screen loads
    var hasAutoFocused by remember { mutableStateOf(false) }
    LaunchedEffect(entries.size, activeSlotIndex) {
        if (!hasAutoFocused && entries.isNotEmpty()) {
            hasAutoFocused = true
            delay(120L)
            // Item 0 is the timetable summary header; timeline items start at index 1
            val targetLazyIndex = (activeSlotIndex + 1).coerceIn(0, entries.size)
            listState.animateScrollToItem(index = targetLazyIndex, scrollOffset = -24)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "timeline_pulse")
    val livePulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050),
            repeatMode = RepeatMode.Reverse
        ),
        label = "in_progress_pulse"
    )
    val effectivePulse = if (profile.reducedMotion) 1f else livePulse

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("daily_timetable_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Header + Quick Controls + Inline Timed Block Composer
        item(key = "timetable_header") {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                EditorialSectionHeader(
                    eyebrow = "$todayCode • LIVE DAILY TIMETABLE",
                    title = readableDate.uppercase(),
                    action = {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val target = (activeSlotIndex + 1).coerceIn(0, entries.size)
                                    listState.animateScrollToItem(target, scrollOffset = -24)
                                }
                            },
                            shape = RectangleShape,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("timetable_focus_now_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "Focus current time slot",
                                modifier = Modifier.size(16.dp),
                                tint = NexusHotRed
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Now", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NexusTheme.colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = NexusHotRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Current Time: ${DailyTimetableEngine.formatMinuteOfDay(currentMinute)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$completedCount of ${entries.size} schedule blocks completed today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { showAddComposer = !showAddComposer },
                            shape = RectangleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("timetable_toggle_add_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (showAddComposer) "Close" else "Add Slot")
                        }
                    }
                }

                AnimatedVisibility(visible = showAddComposer) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .testTag("timetable_add_composer"),
                        shape = RectangleShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, NexusHotRed.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "SCHEDULE TIMED BLOCK",
                                style = MaterialTheme.typography.labelLarge,
                                color = NexusHotRed,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = draftTitle,
                                onValueChange = { draftTitle = it.take(100) },
                                label = { Text("Event or Workout Title") },
                                placeholder = { Text("e.g., Sunset Run or Core Circuit") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("timetable_event_title_input")
                            )

                            Text("Start Time", style = MaterialTheme.typography.labelMedium)
                            val quickStartTimes = listOf(
                                6 * 60 + 30,
                                8 * 60,
                                10 * 60,
                                12 * 60 + 30,
                                15 * 60,
                                17 * 60 + 30,
                                19 * 60,
                                21 * 60
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickStartTimes.forEach { slotMin ->
                                    FilterChip(
                                        selected = draftStartMinute == slotMin,
                                        onClick = { draftStartMinute = slotMin },
                                        label = { Text(DailyTimetableEngine.formatMinuteOfDay(slotMin)) }
                                    )
                                }
                            }

                            Text("Duration & Category", style = MaterialTheme.typography.labelMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(15, 30, 45, 60).forEach { dur ->
                                    FilterChip(
                                        selected = draftDurationMin == dur,
                                        onClick = { draftDurationMin = dur },
                                        label = { Text("$dur min") }
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("fitness", "yoga", "endurance", "recovery", "wellness").forEach { cat ->
                                    FilterChip(
                                        selected = draftCategory == cat,
                                        onClick = { draftCategory = cat },
                                        label = { Text(cat.replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val cleanTitle = draftTitle.trim()
                                        .ifBlank { "${draftCategory.replaceFirstChar { it.uppercase() }} Session" }
                                    val endMin = (draftStartMinute + draftDurationMin).coerceAtMost(23 * 60 + 55)
                                    val encodedDesc = DailyTimetableEngine.encodeTimeTag(
                                        startMinute = draftStartMinute,
                                        endMinute = endMin,
                                        note = "Scheduled on Daily Timetable"
                                    )
                                    viewModel.addDailyTask(
                                        title = cleanTitle,
                                        description = encodedDesc,
                                        category = draftCategory,
                                        estimatedMin = draftDurationMin,
                                        xpReward = 30
                                    )
                                    draftTitle = ""
                                    showAddComposer = false
                                },
                                shape = RectangleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("timetable_save_event_btn")
                            ) {
                                Text("Add to Today's Timeline")
                            }
                        }
                    }
                }
            }
        }

        // Continuous Vertical Line Timeline Items
        itemsIndexed(entries, key = { _, item -> item.id }) { index, entry ->
            TimelineSlotRow(
                entry = entry,
                isFirst = index == 0,
                isLast = index == entries.lastIndex,
                livePulse = effectivePulse,
                onToggleComplete = {
                    when (entry.sourceType) {
                        TimetableSourceType.DAILY_CHECK_IN -> {
                            if (!entry.completed) {
                                viewModel.updateDailyCheckIn("steady")
                            }
                        }
                        TimetableSourceType.WEEKLY_PLAN -> {
                            entry.sourcePlan?.let { plan ->
                                viewModel.updateWeeklyPlanItem(plan.id, plan.dayOfWeek, !plan.completed)
                            }
                        }
                        TimetableSourceType.DAILY_TASK -> {
                            entry.sourceTask?.let { task ->
                                if (task.status != "completed") {
                                    viewModel.completeTask(task)
                                }
                            }
                        }
                        TimetableSourceType.SUGGESTED_ANCHOR -> {
                            // Persist as a completed daily timed task in Firestore
                            val encodedDesc = DailyTimetableEngine.encodeTimeTag(
                                startMinute = entry.startMinuteOfDay,
                                endMinute = entry.endMinuteOfDay,
                                note = entry.subtitle
                            )
                            viewModel.addDailyTask(
                                title = entry.title,
                                description = encodedDesc,
                                category = entry.category,
                                estimatedMin = (entry.endMinuteOfDay - entry.startMinuteOfDay).coerceIn(5, 90),
                                xpReward = entry.xpReward
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun TimelineSlotRow(
    entry: TimetableEntry,
    isFirst: Boolean,
    isLast: Boolean,
    livePulse: Float,
    onToggleComplete: () -> Unit
) {
    val isInProgress = entry.status == TimetableSlotStatus.IN_PROGRESS
    val isCompleted = entry.completed
    val lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)
    val completedLineColor = NexusSage.copy(alpha = 0.85f)
    val nodeAccent = when (entry.status) {
        TimetableSlotStatus.COMPLETED -> NexusSage
        TimetableSlotStatus.IN_PROGRESS -> NexusHotRed
        TimetableSlotStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant
        TimetableSlotStatus.UPCOMING -> NexusSky
    }
    val cardBorderColor = when {
        isInProgress -> NexusHotRed
        isCompleted -> NexusSage.copy(alpha = 0.65f)
        else -> NexusTheme.colors.cardBorder
    }
    val cardBackground = when {
        isInProgress -> NexusHotRed.copy(alpha = 0.08f)
        isCompleted -> NexusSage.copy(alpha = 0.05f)
        else -> MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .testTag("timeline_item_${entry.id}")
    ) {
        // Left Continuous Vertical Connecting Line + Circular Time Node
        Box(
            modifier = Modifier
                .width(42.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val nodeCenterY = 28.dp.toPx()
                val nodeRadius = if (isInProgress) 9.dp.toPx() else 7.dp.toPx()
                val strokeWidth = 2.5.dp.toPx()

                // Upper connecting line segment
                if (!isFirst) {
                    drawLine(
                        color = if (isCompleted || isInProgress) completedLineColor else lineColor,
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, (nodeCenterY - nodeRadius - 2.dp.toPx()).coerceAtLeast(0f)),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Butt
                    )
                }

                // Lower connecting line segment (extends through bottom spacer to seamlessly join next node)
                if (!isLast) {
                    drawLine(
                        color = if (isCompleted) completedLineColor else lineColor,
                        start = Offset(centerX, nodeCenterY + nodeRadius + 2.dp.toPx()),
                        end = Offset(centerX, size.height),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Butt
                    )
                }

                // Glowing halo for active IN_PROGRESS node
                if (isInProgress) {
                    drawCircle(
                        color = NexusHotRed.copy(alpha = 0.24f * livePulse),
                        radius = 15.dp.toPx(),
                        center = Offset(centerX, nodeCenterY)
                    )
                }

                // Circular time node
                when {
                    isCompleted -> {
                        drawCircle(
                            color = NexusSage,
                            radius = nodeRadius,
                            center = Offset(centerX, nodeCenterY)
                        )
                    }
                    isInProgress -> {
                        drawCircle(
                            color = NexusHotRed,
                            radius = nodeRadius,
                            center = Offset(centerX, nodeCenterY)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = 3.2.dp.toPx(),
                            center = Offset(centerX, nodeCenterY)
                        )
                    }
                    else -> {
                        drawCircle(
                            color = nodeAccent.copy(alpha = 0.16f),
                            radius = nodeRadius,
                            center = Offset(centerX, nodeCenterY)
                        )
                        drawCircle(
                            color = nodeAccent,
                            radius = nodeRadius,
                            center = Offset(centerX, nodeCenterY),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }

            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(top = 22.dp)
                        .size(12.dp)
                )
            }
        }

        // Right Timeline Event Card (with bottom gap for visual rhythm)
        Surface(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp),
            shape = RectangleShape,
            color = cardBackground,
            border = BorderStroke(
                width = if (isInProgress) 2.dp else 1.dp,
                color = cardBorderColor
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Time Range + Active "IN PROGRESS" Indicator Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = entry.timeRangeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isInProgress) NexusHotRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isInProgress) {
                            Surface(
                                shape = RectangleShape,
                                color = NexusHotRed.copy(alpha = 0.16f + 0.10f * livePulse),
                                border = BorderStroke(1.dp, NexusHotRed),
                                modifier = Modifier.testTag("timeline_in_progress_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(NexusHotRed.copy(alpha = livePulse))
                                    )
                                    Text(
                                        text = "IN PROGRESS",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NexusHotRed
                                    )
                                }
                            }
                        }
                    }

                    // Task / Event Title
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (entry.subtitle.isNotBlank()) {
                        Text(
                            text = entry.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Category Tag + XP Reward
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryPill(entry.category)
                        Text(
                            text = "+${entry.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) NexusSage else NexusGold
                        )
                    }
                }

                // Accessible 48dp Completion Checkbox
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { onToggleComplete() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = NexusSage,
                            uncheckedColor = if (isInProgress) NexusHotRed else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("timeline_checkbox_${entry.id}")
                    )
                }
            }
        }
    }
}
