package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.CyclePredictionResult
import com.example.domain.CycleRecord
import com.example.domain.FrequencyStat
import com.example.ui.components.ConfidenceArcGauge
import com.example.ui.theme.LocalPhaseColors
import java.util.Locale

@Composable
fun InsightsScreen(
    prediction: CyclePredictionResult,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current
    val stats = prediction.stats

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Cycle Trends",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground
                    )
                    Text(
                        text = "Your rhythm, upcoming dates & cozy patterns",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // Confidence & Regularity Hero Card
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.extraLarge)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ConfidenceArcGauge(
                            percent = stats.confidencePercent,
                            accentColor = cs.primary
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stats.regularity.label,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = cs.onSurface
                                )
                                TagBadge(
                                    text = "${stats.validCyclesUsed} cycle${if (stats.validCyclesUsed == 1) "" else "s"}",
                                    bg = cs.primaryContainer,
                                    contentColor = cs.onPrimaryContainer
                                )
                            }
                            Text(
                                text = stats.regularity.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Statistical Algorithm Breakdown Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Your Cycle Summary",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                        }

                        Text(
                            text = "Happy Flow learns gently from your recent cycles to keep upcoming dates helpful and accurate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )

                        MetricRow(
                            "Typical cycle",
                            "${stats.predictedCycleLength} days"
                        )
                        if (stats.minCycleLength != null && stats.maxCycleLength != null) {
                            MetricRow(
                                "Cycle range",
                                "${stats.minCycleLength}–${stats.maxCycleLength} days"
                            )
                        }
                        MetricRow(
                            "Typical period",
                            "${stats.predictedPeriodLength} days"
                        )
                        if (stats.outliersExcluded > 0) {
                            MetricRow(
                                "Unusual cycles skipped",
                                "${stats.outliersExcluded} cycle${if (stats.outliersExcluded == 1) "" else "s"}"
                            )
                        }
                        if (stats.oginoEarliestDay != null && stats.oginoLatestDay != null) {
                            MetricRow(
                                "Wider fertile window",
                                "Day ${stats.oginoEarliestDay} – Day ${stats.oginoLatestDay}"
                            )
                        }
                    }
                }
            }

            // Cycle Length History Bar Chart
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Cycle Length History",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        if (prediction.cycleRecords.isEmpty()) {
                            EmptyInsightHint(
                                icon = Icons.Rounded.Insights,
                                text = "Log at least two period start dates to visualize your cycle length chart and variability trendline."
                            )
                        } else {
                            CycleLengthBarChart(
                                records = prediction.cycleRecords.reversed().takeLast(8),
                                averageDays = stats.weightedCycleLength ?: stats.predictedCycleLength.toDouble()
                            )
                        }
                    }
                }
            }

            // Upcoming 6-Cycle Forecast
            if (prediction.upcomingCycles.isNotEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = phaseColors.fertile, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Upcoming Forecast",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface
                                )
                            }
                            prediction.upcomingCycles.forEachIndexed { idx, cycle ->
                                if (idx > 0) {
                                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Period: ${cycle.startDate.formatMonthDay()} – ${cycle.endDate.formatMonthDay()}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = phaseColors.menstrual
                                        )
                                        Text(
                                            text = "Window ${cycle.earliestStart.formatMonthDay()}–${cycle.latestStart.formatMonthDay()} (±${stats.uncertaintyDays}d)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Fertile ${cycle.fertileStart.formatMonthDay()}–${cycle.fertileEnd.formatMonthDay()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = phaseColors.fertile,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Ovulation ${cycle.ovulationDate.formatMonthDay()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = phaseColors.ovulation
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Wellness Averages Card (water, sleep, BBT)
            if (prediction.wellness.hasAnyMetric) {
                item {
                    val wellness = prediction.wellness
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Wellness Averages",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                wellness.avgWaterGlasses?.let { avgWater ->
                                    WellnessMetricTile(
                                        icon = Icons.Rounded.LocalDrink,
                                        label = "Water",
                                        value = String.format(Locale.US, "%.1f", avgWater),
                                        subtitle = "cups / day",
                                        accent = phaseColors.fertile,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                wellness.avgSleepHours?.let { avgSleep ->
                                    WellnessMetricTile(
                                        icon = Icons.Rounded.Bedtime,
                                        label = "Sleep",
                                        value = String.format(Locale.US, "%.1fh", avgSleep),
                                        subtitle = "avg night",
                                        accent = cs.secondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                wellness.avgBasalTempCelsius?.let { avgBbt ->
                                    WellnessMetricTile(
                                        icon = Icons.Rounded.Thermostat,
                                        label = "Temp",
                                        value = String.format(Locale.US, "%.2f°", avgBbt),
                                        subtitle = wellness.latestBasalTempCelsius?.let {
                                            "Last ${String.format(Locale.US, "%.2f°", it)}"
                                        } ?: "${wellness.bbtDaysLogged}d avg",
                                        accent = phaseColors.ovulation,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Most Logged Symptoms & Moods
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Symptom & Mood Patterns",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        if (prediction.topSymptoms.isEmpty() && prediction.topMoods.isEmpty()) {
                            EmptyInsightHint(
                                icon = Icons.Rounded.AutoGraph,
                                text = "As you log daily symptoms and moods, your most frequent patterns appear here."
                            )
                        } else {
                            if (prediction.topSymptoms.isNotEmpty()) {
                                Text("Top Symptoms", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                                prediction.topSymptoms.forEach { stat ->
                                    HorizontalBarRow(stat, cs.primary)
                                }
                            }
                            if (prediction.topMoods.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Top Moods", style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                                prediction.topMoods.forEach { stat ->
                                    HorizontalBarRow(stat, phaseColors.fertile)
                                }
                            }
                        }
                    }
                }
            }

            // Past Cycle Records
            if (prediction.cycleRecords.isNotEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = cs.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Recorded Cycle History",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            prediction.cycleRecords.forEachIndexed { idx, rec ->
                                if (idx > 0) HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${rec.startDate.formatShort()} → ${rec.endDate.formatMonthDay()}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cs.onSurface
                                        )
                                        Text(
                                            text = if (rec.isOutlier) {
                                                "Skipped as unusual cycle"
                                            } else {
                                                "Period lasted ${rec.periodDurationDays} day${if (rec.periodDurationDays == 1) "" else "s"}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (rec.isOutlier) cs.error else cs.onSurfaceVariant
                                        )
                                    }
                                    TagBadge(
                                        text = "${rec.cycleLengthDays} days",
                                        bg = if (rec.isOutlier) cs.errorContainer else phaseColors.menstrualContainer,
                                        contentColor = if (rec.isOutlier) cs.error else phaseColors.menstrual
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = cs.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CycleLengthBarChart(
    records: List<CycleRecord>,
    averageDays: Double
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current
    val maxVal = maxOf(records.maxOf { it.cycleLengthDays }, averageDays.toInt() + 4, 35)
    val minVal = (minOf(records.minOf { it.cycleLengthDays }, 20) - 4).coerceAtLeast(0)
    val span = (maxVal - minVal).coerceAtLeast(10)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val chartHeight = size.height - 8.dp.toPx()
            val slotWidth = size.width / records.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.56f).coerceAtMost(32.dp.toPx())

            // Average dashed line
            val avgNorm = ((averageDays - minVal) / span).toFloat().coerceIn(0f, 1f)
            val avgY = chartHeight - avgNorm * chartHeight
            drawLine(
                color = cs.primary.copy(alpha = 0.65f),
                start = Offset(0f, avgY),
                end = Offset(size.width, avgY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )

            records.forEachIndexed { idx, rec ->
                val norm = ((rec.cycleLengthDays - minVal).toFloat() / span.toFloat()).coerceIn(0.08f, 1f)
                val barH = norm * chartHeight
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = chartHeight - barH
                val barColor = if (rec.isOutlier) cs.outline.copy(alpha = 0.55f) else phaseColors.menstrual
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
            }
        }
        val spansMultipleYears = records.map { it.startDate.year }.distinct().size > 1
        Row(modifier = Modifier.fillMaxWidth()) {
            records.forEach { rec ->
                val monthAbbr = rec.startDate.formatMonthDay().split(" ").first()
                val label = if (spansMultipleYears) "$monthAbbr '${rec.startDate.year % 100}" else monthAbbr
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "${rec.cycleLengthDays}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (rec.isOutlier) cs.error else cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WellnessMetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surfaceContainerLow)
            .padding(vertical = 12.dp, horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun HorizontalBarRow(stat: FrequencyStat, barColor: Color) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stat.label, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            Text(text = "${stat.count}×", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(cs.surfaceContainerHighest.copy(alpha = 0.65f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(stat.fractionOfMax.coerceIn(0.08f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun EmptyInsightHint(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
