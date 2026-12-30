package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CycleDate
import com.example.domain.DailyLog
import com.example.domain.FlowLevel
import com.example.domain.MoodTag
import com.example.domain.SymptomTag
import com.example.ui.theme.LocalPhaseColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogEditorSheet(
    date: CycleDate,
    existingLog: DailyLog?,
    onSave: (DailyLog) -> Unit,
    onDelete: (CycleDate) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var flow by remember(date, existingLog) { mutableStateOf(existingLog?.flow ?: FlowLevel.NONE) }
    var moods by remember(date, existingLog) { mutableStateOf(existingLog?.moods ?: emptySet()) }
    var symptoms by remember(date, existingLog) { mutableStateOf(existingLog?.symptoms ?: emptySet()) }
    var water by remember(date, existingLog) { mutableIntStateOf(existingLog?.waterGlasses ?: 0) }
    var sleep by remember(date, existingLog) { mutableFloatStateOf(existingLog?.sleepHours ?: 0f) }
    var bbtText by remember(date, existingLog) {
        mutableStateOf(
            existingLog?.basalTempCelsius?.let { String.format(Locale.US, "%.2f", it) } ?: ""
        )
    }
    var bbtError by remember(date, existingLog) { mutableStateOf<String?>(null) }
    var notes by remember(date, existingLog) { mutableStateOf(existingLog?.notes ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = date.formatFull(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = phaseColors.verified,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Saved privately on this device",
                            style = MaterialTheme.typography.labelSmall,
                            color = phaseColors.verified
                        )
                    }
                }
                if (existingLog != null) {
                    IconButton(
                        onClick = { onDelete(date) },
                        modifier = Modifier.testTag("log_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(id = R.string.cd_delete_log),
                            tint = cs.error
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(id = R.string.cd_close)
                    )
                }
            }

            // Flow Selector
            SectionLabel("Period Flow")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowLevel.entries.forEach { level ->
                    val selected = flow == level
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) phaseColors.menstrualContainer else cs.surfaceContainerLow
                            )
                            .border(
                                1.dp,
                                if (selected) phaseColors.menstrual else cs.outlineVariant.copy(alpha = 0.45f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { flow = level }
                            .testTag("flow_chip_${level.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (level != FlowLevel.NONE) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = if (selected) phaseColors.menstrual else cs.onSurfaceVariant,
                                    modifier = Modifier.size((10 + level.intensity * 2).dp)
                                )
                            }
                            Text(
                                text = level.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) phaseColors.menstrual else cs.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Mood Selector
            SectionLabel("Mood")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MoodTag.entries.forEach { tag ->
                    val selected = tag in moods
                    SelectableTagChip(
                        label = tag.label,
                        selected = selected,
                        selectedBg = cs.secondaryContainer,
                        selectedContent = cs.onSecondaryContainer,
                        selectedBorder = cs.secondary,
                        onClick = {
                            moods = if (selected) moods - tag else moods + tag
                        }
                    )
                }
            }

            // Symptoms Selector
            SectionLabel("Symptoms")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SymptomTag.entries.forEach { tag ->
                    val selected = tag in symptoms
                    SelectableTagChip(
                        label = tag.label,
                        selected = selected,
                        selectedBg = cs.primaryContainer,
                        selectedContent = cs.onPrimaryContainer,
                        selectedBorder = cs.primary,
                        onClick = {
                            symptoms = if (selected) symptoms - tag else symptoms + tag
                        }
                    )
                }
            }

            // Wellness Steppers
            SectionLabel("Wellness Metrics")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStepperCard(
                    title = "Water",
                    value = "$water cups",
                    onMinus = { if (water > 0) water-- },
                    onPlus = { if (water < 16) water++ },
                    modifier = Modifier.weight(1f)
                )
                MiniStepperCard(
                    title = "Sleep",
                    value = formatHoursCompact(sleep),
                    onMinus = { if (sleep >= 0.5f) sleep -= 0.5f },
                    onPlus = { if (sleep < 14f) sleep += 0.5f },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = bbtText,
                onValueChange = { input ->
                    if (input.length <= 5 && input.all { it.isDigit() || it == '.' || it == ',' }) {
                        bbtText = input
                        bbtError = null
                    }
                },
                label = { Text("Basal body temp °C (optional)") },
                placeholder = { Text("e.g. 36.45") },
                supportingText = bbtError?.let { err -> { Text(err) } },
                isError = bbtError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Private Encrypted Notes
            SectionLabel("Private Journal Note")
            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 2000) notes = it },
                placeholder = { Text("How are you feeling today? Curled up, playful, or craving snacks...") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_notes_input")
            )

            Button(
                onClick = {
                    val trimmedTemp = bbtText.trim().replace(',', '.')
                    val parsedTemp: Float? = if (trimmedTemp.isEmpty()) {
                        null
                    } else {
                        val candidate = trimmedTemp.toFloatOrNull()
                        if (candidate == null || candidate !in 34.0f..42.0f) {
                            bbtError = "Enter a value between 34.0°C and 42.0°C, or leave blank."
                            return@Button
                        }
                        candidate
                    }
                    onSave(
                        DailyLog(
                            date = date,
                            flow = flow,
                            moods = moods,
                            symptoms = symptoms,
                            waterGlasses = water,
                            sleepHours = sleep,
                            basalTempCelsius = parsedTemp,
                            notes = notes.trim(),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("log_save_button")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Entry", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun SelectableTagChip(
    label: String,
    selected: Boolean,
    selectedBg: androidx.compose.ui.graphics.Color,
    selectedContent: androidx.compose.ui.graphics.Color,
    selectedBorder: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) selectedBg else cs.surfaceContainerLow)
            .border(
                1.dp,
                if (selected) selectedBorder else cs.outlineVariant.copy(alpha = 0.5f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) selectedContent else cs.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun MiniStepperCard(
    title: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surfaceContainerLow)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMinus) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $title", modifier = Modifier.size(18.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = cs.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onPlus) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $title", modifier = Modifier.size(18.dp))
            }
        }
    }
}
