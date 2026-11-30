package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.BodyMetricEntry
import com.example.data.BodyMetricPoint
import com.example.data.BodyMetricsEngine
import com.example.data.CompletedSession
import com.example.data.UserProfile
import com.example.data.WorkoutAnalyticsEngine
import com.example.ui.theme.NexusDeepRed
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import java.util.Locale
import kotlin.math.abs

/**
 * User Profile section for recording and visualizing Weight, BMI trends (MPAndroidChart),
 * and personal Fitness Goals with live weekly progress tracking.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyMetricsProfileSection(
    profile: UserProfile,
    bodyMetrics: List<BodyMetricEntry>,
    sessions: List<CompletedSession>,
    onLogBodyMetric: (weightKg: Double, heightCm: Double, note: String) -> Unit,
    onDeleteBodyMetric: (entryId: String) -> Unit,
    onSaveFitnessGoals: (
        fitnessGoal: String,
        goalSummary: String,
        weeklySessionsGoal: Int,
        heightCm: Double?,
        targetWeightKg: Double?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentWeekSessions = remember(sessions) {
        WorkoutAnalyticsEngine.compute(sessions = sessions, weeksCount = 1)
            .weeklyVolume.lastOrNull()?.sessionCount ?: 0
    }
    val summary = remember(bodyMetrics, profile.targetWeightKg, currentWeekSessions, profile.weeklySessionsGoal) {
        BodyMetricsEngine.buildSummary(
            entries = bodyMetrics,
            targetWeightKg = profile.targetWeightKg,
            currentWeekSessions = currentWeekSessions,
            weeklySessionsGoal = profile.weeklySessionsGoal
        )
    }

    // Chart mode & window toggles
    var chartTab by remember { mutableIntStateOf(0) } // 0 = Weight (kg), 1 = BMI Trend
    var showAllPoints by remember { mutableStateOf(false) }
    var showAllHistory by remember { mutableStateOf(false) }

    // Weight & BMI entry composer state
    var weightInput by remember { mutableStateOf("") }
    var heightInput by remember(profile.heightCm) {
        mutableStateOf(if (profile.heightCm >= 80.0) formatDecimal(profile.heightCm) else "")
    }
    var entryNote by remember { mutableStateOf("") }
    var entryError by remember { mutableStateOf<String?>(null) }

    // Fitness Goals editor state
    var selectedGoal by remember(profile.fitnessGoal) { mutableStateOf(profile.fitnessGoal) }
    var goalSummaryInput by remember(profile.goalSummary) { mutableStateOf(profile.goalSummary) }
    var weeklyGoalSlider by remember(profile.weeklySessionsGoal) {
        mutableFloatStateOf(profile.weeklySessionsGoal.coerceIn(1, 14).toFloat())
    }
    var targetWeightInput by remember(profile.targetWeightKg) {
        mutableStateOf(if (profile.targetWeightKg >= 25.0) formatDecimal(profile.targetWeightKg) else "")
    }

    val previewWeight = weightInput.trim().toDoubleOrNull()
    val previewHeight = heightInput.trim().toDoubleOrNull()
    val previewBmi = remember(previewWeight, previewHeight) {
        if (previewWeight != null && previewHeight != null) {
            BodyMetricsEngine.computeBmi(previewWeight, previewHeight)
        } else 0.0
    }

    val chartPoints = remember(summary.points, showAllPoints) {
        if (showAllPoints || summary.points.size <= 10) summary.points else summary.points.takeLast(10)
    }

    val onSurfaceArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedTextArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val gridLineArgb = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f).toArgb()
    val surfaceArgb = MaterialTheme.colorScheme.surface.toArgb()
    val hotRedArgb = NexusHotRed.toArgb()
    val goldArgb = NexusGold.toArgb()
    val sageArgb = NexusSage.toArgb()
    val skyArgb = NexusSky.toArgb()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("body_metrics_profile_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Title
        Column {
            NexusTypography.MonoLabel(
                text = "BODY TELEMETRY & GOALS // MPANDROIDCHART",
                color = NexusHotRed
            )
            Text(
                text = "WEIGHT, BMI TRENDS & GOALS",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // KPI Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricKpiBox(
                label = "WEIGHT",
                value = summary.latestWeightKg?.let { "${formatDecimal(it)} kg" } ?: "--",
                subtext = summary.weightDeltaKg?.let { delta ->
                    val sign = if (delta > 0) "+" else ""
                    "$sign${formatDecimal(delta)} kg"
                } ?: "Log below",
                accent = NexusHotRed,
                modifier = Modifier.weight(1f)
            )
            MetricKpiBox(
                label = "BMI",
                value = summary.latestBmi?.let { formatDecimal(it) } ?: "--",
                subtext = summary.bmiBand?.label ?: "Needs height",
                accent = summary.bmiBand?.accentColor ?: NexusSky,
                modifier = Modifier.weight(1f)
            )
            MetricKpiBox(
                label = "WEEKLY GOAL",
                value = "${summary.weeklySessionsCompleted}/${summary.weeklySessionsGoal}",
                subtext = BodyMetricsEngine.goalLabelFor(profile.fitnessGoal),
                accent = NexusSage,
                modifier = Modifier.weight(1f)
            )
        }

        // 1. MPAndroidChart Weight & BMI Trends Card
        NexusCard(
            variant = NexusCardVariant.Accent,
            accentColor = if (chartTab == 0) NexusHotRed else NexusSky,
            shape = RectangleShape,
            testTag = "body_metrics_charts_card"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (chartTab == 0) Icons.Default.MonitorWeight else Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = if (chartTab == 0) NexusHotRed else NexusSky,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    NexusTypography.MonoLabel(
                        text = if (chartTab == 0) "WEIGHT TREND (KG)" else "BMI TREND OVER TIME",
                        color = if (chartTab == 0) NexusHotRed else NexusSky
                    )
                }
                if (summary.points.size > 10) {
                    TextButton(onClick = { showAllPoints = !showAllPoints }) {
                        Text(if (showAllPoints) "Last 10" else "All (${summary.points.size})")
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = chartTab == 0,
                    onClick = { chartTab = 0 },
                    label = { Text("Weight (kg)") },
                    shape = RectangleShape,
                    modifier = Modifier.testTag("body_chart_tab_weight")
                )
                FilterChip(
                    selected = chartTab == 1,
                    onClick = { chartTab = 1 },
                    label = { Text("BMI Trend") },
                    shape = RectangleShape,
                    modifier = Modifier.testTag("body_chart_tab_bmi")
                )
            }

            Spacer(Modifier.height(8.dp))

            if (chartPoints.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RectangleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = "Log your first weight and height check-in below to plot your live Weight & BMI trend lines.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                BodyMetricTrendLineChart(
                    points = chartPoints,
                    showBmi = chartTab == 1,
                    targetWeightKg = profile.targetWeightKg.takeIf { it >= 25.0 },
                    lineColorArgb = if (chartTab == 0) hotRedArgb else skyArgb,
                    circleFillArgb = goldArgb,
                    targetLineArgb = sageArgb,
                    axisTextArgb = mutedTextArgb,
                    valueTextArgb = onSurfaceArgb,
                    gridArgb = gridLineArgb,
                    backgroundArgb = surfaceArgb,
                    fillTopArgb = (if (chartTab == 0) NexusHotRed else NexusSky).copy(alpha = 0.28f).toArgb(),
                    fillBottomArgb = AndroidColor.TRANSPARENT,
                    reducedMotion = profile.reducedMotion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .testTag(if (chartTab == 0) "mp_weight_trend_chart" else "mp_bmi_trend_chart")
                )

                Spacer(Modifier.height(6.dp))
                val footerText = if (chartTab == 0) {
                    val targetNote = summary.distanceToTargetKg?.let { diff ->
                        when {
                            abs(diff) < 0.15 -> "Right at your target weight (${formatDecimal(profile.targetWeightKg)} kg)!"
                            diff > 0 -> "${formatDecimal(diff)} kg above target (${formatDecimal(profile.targetWeightKg)} kg)."
                            else -> "${formatDecimal(abs(diff))} kg below target (${formatDecimal(profile.targetWeightKg)} kg)."
                        }
                    } ?: "Set an optional target weight below to overlay a goal line on this chart."
                    targetNote
                } else {
                    val bandNote = summary.bmiBand?.guidance
                        ?: "Dashed reference lines mark the general 18.5–24.9 wellness range (informational only, never medical advice)."
                    "Reference lines mark 18.5–24.9. $bandNote"
                }
                Text(
                    text = footerText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2. Record Weight & BMI Entry Card
        NexusCard(
            variant = NexusCardVariant.Accent,
            accentColor = NexusHotRed,
            shape = RectangleShape,
            testTag = "body_metrics_log_card"
        ) {
            NexusTypography.MonoLabel(
                text = "LOG WEIGHT & COMPUTE BMI",
                color = NexusHotRed
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6)
                        entryError = null
                    },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("weight_kg_input")
                )
                OutlinedTextField(
                    value = heightInput,
                    onValueChange = {
                        heightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6)
                        entryError = null
                    },
                    label = { Text("Height (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("height_cm_input")
                )
            }

            if (previewBmi >= 10.0) {
                val band = BodyMetricsEngine.classifyBmi(previewBmi)
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RectangleShape,
                    color = band.accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, band.accentColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE BMI PREVIEW: ${formatDecimal(previewBmi)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = band.accentColor
                        )
                        Text(
                            text = band.label.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = band.accentColor
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = entryNote,
                onValueChange = { entryNote = it.take(140) },
                label = { Text("Optional context note (e.g., morning check-in)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("body_metric_note_input")
            )

            if (entryError != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = entryError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusDeepRed
                )
            }

            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    val w = weightInput.trim().toDoubleOrNull()
                    val h = heightInput.trim().toDoubleOrNull()
                    when {
                        w == null || w !in 25.0..350.0 -> {
                            entryError = "Enter a valid weight between 25 and 350 kg."
                        }
                        h == null || h !in 80.0..250.0 -> {
                            entryError = "Enter a valid height between 80 and 250 cm."
                        }
                        else -> {
                            entryError = null
                            onLogBodyMetric(w, h, entryNote.trim())
                            weightInput = ""
                            entryNote = ""
                        }
                    }
                },
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NexusHotRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("log_body_metric_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Record Weight & BMI")
            }

            // Recent entries list
            if (bodyMetrics.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexusTypography.MonoLabel(
                        text = "RECENT CHECK-INS (${bodyMetrics.size})",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (bodyMetrics.size > 4) {
                        TextButton(onClick = { showAllHistory = !showAllHistory }) {
                            Text(if (showAllHistory) "Show Less" else "Show All")
                        }
                    }
                }
                val visibleEntries = if (showAllHistory) bodyMetrics else bodyMetrics.take(4)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    visibleEntries.forEach { entry ->
                        val band = BodyMetricsEngine.classifyBmi(entry.bmi)
                        Surface(
                            shape = RectangleShape,
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${BodyMetricsEngine.formatShortDateLabel(entry.dateKey, entry.recordedAt?.toDate()?.time)} • ${formatDecimal(entry.weightKg)} kg • BMI ${formatDecimal(entry.bmi)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = buildString {
                                            append(band.label)
                                            if (entry.note.isNotBlank()) append(" — ${entry.note}")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteBodyMetric(entry.id) },
                                    modifier = Modifier.testTag("delete_body_metric_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete weight entry"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Fitness Goals & Weekly Target Card
        NexusCard(
            variant = NexusCardVariant.Accent,
            accentColor = NexusGold,
            shape = RectangleShape,
            testTag = "fitness_goals_card"
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = NexusGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                NexusTypography.MonoLabel(
                    text = "FITNESS GOALS & WEEKLY TARGET",
                    color = NexusGold
                )
            }
            Spacer(Modifier.height(8.dp))

            // Weekly goal progress strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "This Week: ${summary.weeklySessionsCompleted} / ${weeklyGoalSlider.toInt()} sessions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(summary.weeklyGoalProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.weeklyGoalProgress >= 1f) NexusSage else NexusGold
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { summary.weeklyGoalProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = if (summary.weeklyGoalProgress >= 1f) NexusSage else NexusGold,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )

            Spacer(Modifier.height(12.dp))
            Text("Primary Focus", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BodyMetricsEngine.fitnessGoals.forEach { option ->
                    FilterChip(
                        selected = selectedGoal == option.key,
                        onClick = { selectedGoal = option.key },
                        label = { Text(option.label) },
                        shape = RectangleShape,
                        modifier = Modifier.testTag("goal_chip_${option.key}")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Weekly Sessions Target: ${weeklyGoalSlider.toInt()} / week",
                style = MaterialTheme.typography.titleSmall
            )
            Slider(
                value = weeklyGoalSlider,
                onValueChange = { weeklyGoalSlider = it },
                valueRange = 1f..14f,
                steps = 12
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = targetWeightInput,
                    onValueChange = { targetWeightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                    label = { Text("Target Weight kg (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("target_weight_input")
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = goalSummaryInput,
                onValueChange = { goalSummaryInput = it.take(160) },
                label = { Text("Personal milestone note (e.g., 20 push-ups & 5K jog)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_summary_input")
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    onSaveFitnessGoals(
                        selectedGoal,
                        goalSummaryInput,
                        weeklyGoalSlider.toInt(),
                        heightInput.trim().toDoubleOrNull(),
                        targetWeightInput.trim().toDoubleOrNull()
                    )
                },
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(containerColor = NexusSage),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_fitness_goals_btn")
            ) {
                Text("Save Fitness Goals")
            }
        }
    }
}

@Composable
private fun MetricKpiBox(
    label: String,
    value: String,
    subtext: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            NexusTypography.MonoLabel(text = label, color = accent)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BodyMetricTrendLineChart(
    points: List<BodyMetricPoint>,
    showBmi: Boolean,
    targetWeightKg: Double?,
    lineColorArgb: Int,
    circleFillArgb: Int,
    targetLineArgb: Int,
    axisTextArgb: Int,
    valueTextArgb: Int,
    gridArgb: Int,
    backgroundArgb: Int,
    fillTopArgb: Int,
    fillBottomArgb: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                setPinchZoom(false)
                setScaleEnabled(false)
                isDoubleTapToZoomEnabled = false
                extraBottomOffset = 6f
                extraTopOffset = 10f
                axisRight.isEnabled = false

                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    granularity = 1f
                    textSize = 10f
                    typeface = Typeface.MONOSPACE
                }
                axisLeft.apply {
                    setDrawAxisLine(false)
                    setDrawGridLines(true)
                    textSize = 10f
                    typeface = Typeface.MONOSPACE
                }
            }
        },
        update = { chart ->
            chart.setBackgroundColor(backgroundArgb)
            chart.xAxis.textColor = axisTextArgb
            chart.axisLeft.textColor = axisTextArgb
            chart.axisLeft.gridColor = gridArgb
            chart.axisLeft.removeAllLimitLines()

            val values = points.map { if (showBmi) it.bmi.toFloat() else it.weightKg.toFloat() }
            val rawMin = values.minOrNull() ?: if (showBmi) 18f else 50f
            val rawMax = values.maxOrNull() ?: if (showBmi) 26f else 80f

            if (showBmi) {
                val lowGuide = LimitLine(18.5f, "18.5").apply {
                    lineColor = targetLineArgb
                    lineWidth = 1.2f
                    enableDashedLine(10f, 8f, 0f)
                    textColor = targetLineArgb
                    textSize = 9f
                    labelPosition = LimitLine.LimitLabelPosition.RIGHT_BOTTOM
                }
                val highGuide = LimitLine(24.9f, "24.9").apply {
                    lineColor = targetLineArgb
                    lineWidth = 1.2f
                    enableDashedLine(10f, 8f, 0f)
                    textColor = targetLineArgb
                    textSize = 9f
                    labelPosition = LimitLine.LimitLabelPosition.RIGHT_TOP
                }
                chart.axisLeft.addLimitLine(lowGuide)
                chart.axisLeft.addLimitLine(highGuide)
                chart.axisLeft.axisMinimum = (minOf(rawMin, 17.5f) - 1.5f).coerceAtLeast(10f)
                chart.axisLeft.axisMaximum = maxOf(rawMax, 26.0f) + 1.5f
            } else {
                val minBound = if (targetWeightKg != null) minOf(rawMin, targetWeightKg.toFloat()) else rawMin
                val maxBound = if (targetWeightKg != null) maxOf(rawMax, targetWeightKg.toFloat()) else rawMax
                val pad = ((maxBound - minBound) * 0.25f).coerceAtLeast(2.5f)
                chart.axisLeft.axisMinimum = (minBound - pad).coerceAtLeast(20f)
                chart.axisLeft.axisMaximum = maxBound + pad
                if (targetWeightKg != null) {
                    val targetLine = LimitLine(
                        targetWeightKg.toFloat(),
                        "Goal ${formatDecimal(targetWeightKg)}kg"
                    ).apply {
                        lineColor = targetLineArgb
                        lineWidth = 1.5f
                        enableDashedLine(12f, 8f, 0f)
                        textColor = targetLineArgb
                        textSize = 9.5f
                        labelPosition = LimitLine.LimitLabelPosition.RIGHT_TOP
                    }
                    chart.axisLeft.addLimitLine(targetLine)
                }
            }

            val labels = points.map { it.shortLabel }
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.xAxis.labelCount = labels.size.coerceAtMost(5)

            val entries = values.mapIndexed { idx, v -> Entry(idx.toFloat(), v) }
            val dataSet = LineDataSet(entries, if (showBmi) "BMI" else "Weight (kg)").apply {
                mode = if (entries.size >= 3) LineDataSet.Mode.HORIZONTAL_BEZIER else LineDataSet.Mode.LINEAR
                color = lineColorArgb
                lineWidth = 2.8f
                setDrawCircles(true)
                circleRadius = 4.5f
                setCircleColor(circleFillArgb)
                circleHoleColor = backgroundArgb
                circleHoleRadius = 2.1f
                setDrawFilled(true)
                fillDrawable = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(fillTopArgb, fillBottomArgb)
                )
                valueTextColor = valueTextArgb
                valueTextSize = 9.5f
                valueTypeface = Typeface.MONOSPACE
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String =
                        String.format(Locale.US, "%.1f", value)
                }
            }

            chart.data = LineData(dataSet)
            if (!reducedMotion) {
                chart.animateX(420)
            } else {
                chart.invalidate()
            }
        }
    )
}

private fun formatDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)
