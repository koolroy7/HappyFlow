package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CycleDate
import com.example.domain.CyclePredictionResult
import com.example.domain.DayCycleInfo
import com.example.domain.FlowLevel
import com.example.domain.LunarCalculator
import com.example.ui.components.MoonPhaseGlyph
import com.example.ui.components.SmallLegendDot
import com.example.ui.components.formatHoursCompact
import com.example.ui.theme.LocalPhaseColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    visibleMonth: CycleDate,
    selectedDate: CycleDate,
    prediction: CyclePredictionResult,
    defaultPeriodLength: Int,
    onSelectDate: (CycleDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToday: () -> Unit,
    onTogglePeriod: (CycleDate) -> Unit,
    onOpenLogEditor: (CycleDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current
    val firstDay = visibleMonth.firstOfMonth()
    val leadingBlanks = firstDay.dayOfWeek() - 1 // Monday-first
    val totalDays = firstDay.lengthOfMonth()
    val totalCells = ((leadingBlanks + totalDays + 6) / 7) * 7
    val selectedInfo = remember(selectedDate, prediction) { prediction.infoFor(selectedDate) }
    val selectedLog = prediction.logsByDate[selectedDate]
    val selectedMoon = remember(selectedDate) { LunarCalculator.phaseFor(selectedDate) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground
                    )
                    TextButton(
                        onClick = onJumpToday,
                        modifier = Modifier.testTag("calendar_today_button")
                    ) {
                        Text(
                            text = "Jump to Today",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.primary
                        )
                    }
                }
            }

            // Month Grid Card
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.extraLarge)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPreviousMonth,
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = stringResource(id = R.string.cd_prev_month)
                                )
                            }
                            Text(
                                text = visibleMonth.formatMonthYear(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = cs.onSurface
                            )
                            IconButton(
                                onClick = onNextMonth,
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = stringResource(id = R.string.cd_next_month)
                                )
                            }
                        }

                        // Weekday labels (Mon .. Sun)
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Calendar rows
                        for (rowIdx in 0 until (totalCells / 7)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (colIdx in 0..6) {
                                    val cellIndex = rowIdx * 7 + colIdx
                                    val dayNumber = cellIndex - leadingBlanks + 1
                                    if (dayNumber in 1..totalDays) {
                                        val date = CycleDate(visibleMonth.year, visibleMonth.month, dayNumber)
                                        val info = prediction.infoFor(date)
                                        CalendarDayCell(
                                            dayNumber = dayNumber,
                                            info = info,
                                            isSelected = date == selectedDate,
                                            onClick = { onSelectDate(date) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Legend
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SmallLegendDot(phaseColors.menstrual, "Period")
                            SmallLegendDot(phaseColors.menstrual, "Predicted", outlined = true)
                            SmallLegendDot(phaseColors.fertile, "Fertile")
                            SmallLegendDot(phaseColors.ovulation, "Ovulation")
                            SmallLegendDot(cs.primary, "Note/Log")
                        }
                    }
                }
            }

            // Selected Day Details Card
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedDate.formatFull(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = cs.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MoonPhaseGlyph(moonInfo = selectedMoon, size = 14.dp)
                                    val todayPrefix = if (selectedInfo.isToday) "Today • " else ""
                                    val cycleDayText = selectedInfo.cycleDay?.let { "Cycle Day $it • " } ?: ""
                                    Text(
                                        text = "$todayPrefix$cycleDayText${selectedInfo.phase.shortTitle} • ${selectedMoon.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                            val statusLabel = when {
                                selectedInfo.isLoggedPeriod -> "Logged Period"
                                selectedInfo.isPredictedPeriod -> "Predicted Period"
                                selectedInfo.isOvulationDay -> "Peak Ovulation"
                                selectedInfo.isFertileWindow -> "Fertile Window"
                                selectedInfo.isAdaptiveFertileOnly -> "Extended Fertile"
                                else -> null
                            }
                            if (statusLabel != null) {
                                val (bg, fg) = when {
                                    selectedInfo.isLoggedPeriod || selectedInfo.isPredictedPeriod ->
                                        phaseColors.menstrualContainer to phaseColors.menstrual
                                    selectedInfo.isOvulationDay ->
                                        phaseColors.ovulationContainer to phaseColors.ovulation
                                    else -> phaseColors.fertileContainer to phaseColors.fertile
                                }
                                TagBadge(statusLabel, bg, fg)
                            }
                        }

                        if (selectedInfo.isAdaptiveFertileOnly) {
                            Text(
                                text = "Part of your wider fertile window based on your past cycles.",
                                style = MaterialTheme.typography.bodySmall,
                                color = phaseColors.fertile
                            )
                        }

                        if (selectedLog != null && selectedLog.hasContent) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (selectedLog.flow != FlowLevel.NONE) {
                                    TagBadge("Flow: ${selectedLog.flow.label}", phaseColors.menstrualContainer, phaseColors.menstrual)
                                }
                                selectedLog.moods.forEach {
                                    TagBadge(it.label, cs.secondaryContainer, cs.onSecondaryContainer)
                                }
                                selectedLog.symptoms.forEach {
                                    TagBadge(it.label, cs.primaryContainer, cs.onPrimaryContainer)
                                }
                                if (selectedLog.waterGlasses > 0) {
                                    TagBadge(
                                        "${selectedLog.waterGlasses} cup${if (selectedLog.waterGlasses == 1) "" else "s"} water",
                                        cs.surfaceContainer,
                                        cs.onSurfaceVariant
                                    )
                                }
                                if (selectedLog.sleepHours > 0f) {
                                    TagBadge(
                                        "${formatHoursCompact(selectedLog.sleepHours)} sleep",
                                        cs.surfaceContainer,
                                        cs.onSurfaceVariant
                                    )
                                }
                                selectedLog.basalTempCelsius?.let { bbt ->
                                    TagBadge(
                                        "${String.format(java.util.Locale.US, "%.2f", bbt)}°C",
                                        phaseColors.ovulationContainer,
                                        phaseColors.ovulation
                                    )
                                }
                            }
                            if (selectedLog.notes.isNotBlank()) {
                                Text(
                                    text = "“${selectedLog.notes}”",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = "Nothing logged for this day yet. Tap below to add how you're feeling.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenLogEditor(selectedDate) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("calendar_edit_log_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log Day")
                            }
                            OutlinedButton(
                                onClick = { onTogglePeriod(selectedDate) },
                                shape = RoundedCornerShape(50),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    phaseColors.menstrual.copy(alpha = 0.55f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = phaseColors.menstrual),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("calendar_toggle_period_button")
                            ) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (selectedInfo.isLoggedPeriod) "Unmark Day" else "Period (${defaultPeriodLength}d)",
                                    maxLines = 1
                                )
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
private fun CalendarDayCell(
    dayNumber: Int,
    info: DayCycleInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current

    val fillColor = when {
        info.isLoggedPeriod -> phaseColors.menstrual
        info.isPredictedPeriod -> phaseColors.menstrualContainer.copy(alpha = 0.8f)
        info.isOvulationDay -> phaseColors.ovulationContainer
        info.isFertileWindow -> phaseColors.fertileContainer.copy(alpha = 0.85f)
        info.isAdaptiveFertileOnly -> phaseColors.fertileContainer.copy(alpha = 0.35f)
        else -> Color.Transparent
    }

    val textColor = when {
        info.isLoggedPeriod -> Color.White
        info.isPredictedPeriod -> phaseColors.menstrual
        info.isOvulationDay -> phaseColors.ovulation
        info.isFertileWindow -> phaseColors.fertile
        else -> cs.onSurface
    }

    val borderColor = when {
        isSelected -> cs.onSurface
        info.isPredictedPeriod -> phaseColors.menstrual.copy(alpha = 0.65f)
        info.isOvulationDay -> phaseColors.ovulation
        info.isToday -> cs.primary
        else -> Color.Transparent
    }
    val borderWidth = if (isSelected) 2.dp else if (borderColor != Color.Transparent) 1.2.dp else 0.dp

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(fillColor)
            .then(
                if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick)
            .testTag("calendar_day_$dayNumber"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                fontWeight = if (info.isToday || info.isLoggedPeriod || info.isOvulationDay || isSelected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                }
            )
            // Indicator dot strip
            if (info.hasSymptomLog || info.isOvulationDay || info.isSpotting) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (info.isOvulationDay) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(phaseColors.ovulation)
                        )
                    }
                    if (info.hasSymptomLog || info.isSpotting) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (info.isLoggedPeriod) Color.White else cs.primary)
                        )
                    }
                }
            }
        }
    }
}
