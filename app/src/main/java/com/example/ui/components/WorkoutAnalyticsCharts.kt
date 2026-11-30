package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.CompletedSession
import com.example.data.StrengthGainPoint
import com.example.data.WeeklyVolumePoint
import com.example.data.WorkoutAnalyticsEngine
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlin.math.roundToInt

/**
 * Reusable MPAndroidChart analytics suite visualizing:
 * 1. Weekly Workout Volume (BarChart in minutes per week)
 * 2. Strength Gains Over Time (LineChart of progressive Strength & Conditioning Index)
 *
 * Strictly reflects live [CompletedSession] logs with zero synthetic placeholder data.
 */
@Composable
fun WorkoutAnalyticsSection(
    sessions: List<CompletedSession>,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    var weeksWindow by remember { mutableIntStateOf(6) }
    val analytics = remember(sessions, weeksWindow) {
        WorkoutAnalyticsEngine.compute(sessions = sessions, weeksCount = weeksWindow)
    }

    val onSurfaceArgb = MaterialTheme.colorScheme.onSurface.toArgb()
    val mutedTextArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val gridLineArgb = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f).toArgb()
    val surfaceArgb = MaterialTheme.colorScheme.surface.toArgb()
    val hotRedArgb = NexusHotRed.toArgb()
    val goldArgb = NexusGold.toArgb()
    val sageArgb = NexusSage.toArgb()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_analytics_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section header + 6W / 12W timeframe toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                NexusTypography.MonoLabel(
                    text = "MPANDROIDCHART // LIVE ANALYTICS",
                    color = NexusHotRed
                )
                Text(
                    text = "VOLUME & STRENGTH GAINS",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = weeksWindow == 6,
                    onClick = { weeksWindow = 6 },
                    label = { Text("6W") },
                    modifier = Modifier.testTag("analytics_window_6w")
                )
                FilterChip(
                    selected = weeksWindow == 12,
                    onClick = { weeksWindow = 12 },
                    label = { Text("12W") },
                    modifier = Modifier.testTag("analytics_window_12w")
                )
            }
        }

        // KPI Strip (zero-radius sharp editorial telemetry)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnalyticsKpiTile(
                label = "THIS WEEK",
                value = "${analytics.currentWeekMinutes} min",
                accentColor = NexusHotRed,
                modifier = Modifier.weight(1f)
            )
            AnalyticsKpiTile(
                label = "STRENGTH IDX",
                value = "${analytics.currentStrengthIndex.roundToInt()} pts",
                accentColor = NexusGold,
                modifier = Modifier.weight(1f)
            )
            AnalyticsKpiTile(
                label = "${weeksWindow}W GAIN",
                value = "+${analytics.windowStrengthGain.roundToInt()} pts",
                accentColor = NexusSage,
                modifier = Modifier.weight(1f)
            )
        }

        // Chart 1: Weekly Workout Volume (MPAndroidChart BarChart)
        NexusCard(
            variant = NexusCardVariant.Accent,
            accentColor = NexusHotRed,
            shape = RectangleShape,
            testTag = "weekly_volume_bar_chart_card"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Weekly Workout Volume Chart",
                        tint = NexusHotRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    NexusTypography.MonoLabel(
                        text = "WEEKLY WORKOUT VOLUME (MIN)",
                        color = NexusHotRed
                    )
                }
                NexusTypography.MonoLabel(
                    text = "PEAK ${analytics.peakWeekMinutes}M",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))

            if (!analytics.hasData) {
                EmptyChartCallout(
                    message = "Complete your first workout session to plot your live weekly training minutes."
                )
            }

            WeeklyVolumeBarChart(
                points = analytics.weeklyVolume,
                barColorArgb = hotRedArgb,
                strengthBarAccentArgb = goldArgb,
                axisTextArgb = mutedTextArgb,
                valueTextArgb = onSurfaceArgb,
                gridArgb = gridLineArgb,
                backgroundArgb = surfaceArgb,
                reducedMotion = reducedMotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("mp_weekly_volume_bar_chart")
            )
        }

        // Chart 2: Strength Gains Over Time (MPAndroidChart LineChart)
        NexusCard(
            variant = NexusCardVariant.Accent,
            accentColor = NexusGold,
            shape = RectangleShape,
            testTag = "strength_gains_line_chart_card"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = "Strength Gains Over Time Chart",
                        tint = NexusGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    NexusTypography.MonoLabel(
                        text = "STRENGTH GAINS OVER TIME",
                        color = NexusGold
                    )
                }
                NexusTypography.MonoLabel(
                    text = "+${analytics.strengthGainPercent}% (${analytics.activeWeeksCount}/${weeksWindow}W ACTIVE)",
                    color = NexusSage
                )
            }

            Spacer(Modifier.height(8.dp))

            if (!analytics.hasData) {
                EmptyChartCallout(
                    message = "Your progressive Strength & Conditioning Index rises automatically as you log sessions."
                )
            }

            StrengthGainsLineChart(
                points = analytics.strengthProgression,
                lineColorArgb = goldArgb,
                circleFillArgb = hotRedArgb,
                axisTextArgb = mutedTextArgb,
                valueTextArgb = onSurfaceArgb,
                gridArgb = gridLineArgb,
                backgroundArgb = surfaceArgb,
                fillTopArgb = NexusGold.copy(alpha = 0.34f).toArgb(),
                fillBottomArgb = AndroidColor.TRANSPARENT,
                reducedMotion = reducedMotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .testTag("mp_strength_gains_line_chart")
            )

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Strength Index tracks cumulative weighted output across strength, endurance, yoga, and recovery logs.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnalyticsKpiTile(
    label: String,
    value: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            NexusTypography.MonoLabel(text = label, color = accentColor)
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptyChartCallout(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun WeeklyVolumeBarChart(
    points: List<WeeklyVolumePoint>,
    barColorArgb: Int,
    strengthBarAccentArgb: Int,
    axisTextArgb: Int,
    valueTextArgb: Int,
    gridArgb: Int,
    backgroundArgb: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                setDrawBarShadow(false)
                setDrawValueAboveBar(true)
                setPinchZoom(false)
                setScaleEnabled(false)
                isDoubleTapToZoomEnabled = false
                setFitBars(true)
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
                    axisMinimum = 0f
                    setDrawAxisLine(false)
                    setDrawGridLines(true)
                    granularity = 10f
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
            chart.axisLeft.axisMaximum = ((points.maxOfOrNull { it.totalMinutes } ?: 0).coerceAtLeast(30) * 1.25f)

            val labels = points.map { it.weekLabel }
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.xAxis.labelCount = labels.size.coerceAtMost(6)

            val entries = points.mapIndexed { idx, pt ->
                BarEntry(idx.toFloat(), pt.totalMinutes.toFloat())
            }
            val barColors = points.map { pt ->
                if (pt.strengthMinutes >= pt.totalMinutes / 2 && pt.totalMinutes > 0) barColorArgb else strengthBarAccentArgb
            }

            val dataSet = BarDataSet(entries, "Weekly Minutes").apply {
                colors = barColors
                valueTextColor = valueTextArgb
                valueTextSize = 10f
                valueTypeface = Typeface.MONOSPACE
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        val v = value.roundToInt()
                        return if (v > 0) "${v}m" else ""
                    }
                }
            }

            chart.data = BarData(dataSet).apply {
                barWidth = 0.56f
            }
            if (!reducedMotion) {
                chart.animateY(420)
            } else {
                chart.invalidate()
            }
        }
    )
}

@Composable
private fun StrengthGainsLineChart(
    points: List<StrengthGainPoint>,
    lineColorArgb: Int,
    circleFillArgb: Int,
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
                    axisMinimum = 0f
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
            val maxStrength = points.maxOfOrNull { it.strengthIndex } ?: 0f
            chart.axisLeft.axisMaximum = (maxStrength.coerceAtLeast(40f) * 1.22f)

            val labels = points.map { it.weekLabel }
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            chart.xAxis.labelCount = labels.size.coerceAtMost(6)

            val entries = points.mapIndexed { idx, pt ->
                Entry(idx.toFloat(), pt.strengthIndex)
            }

            val dataSet = LineDataSet(entries, "Strength Index").apply {
                mode = LineDataSet.Mode.HORIZONTAL_BEZIER
                color = lineColorArgb
                lineWidth = 2.8f
                setDrawCircles(true)
                circleRadius = 4.2f
                setCircleColor(circleFillArgb)
                circleHoleColor = backgroundArgb
                circleHoleRadius = 2.0f
                setDrawFilled(true)
                fillDrawable = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(fillTopArgb, fillBottomArgb)
                )
                valueTextColor = valueTextArgb
                valueTextSize = 9.5f
                valueTypeface = Typeface.MONOSPACE
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        val v = value.roundToInt()
                        return if (v > 0) "$v" else ""
                    }
                }
            }

            chart.data = LineData(dataSet)
            if (!reducedMotion) {
                chart.animateX(480)
            } else {
                chart.invalidate()
            }
        }
    )
}
