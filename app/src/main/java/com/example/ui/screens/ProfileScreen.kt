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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.BloodGroup
import com.example.domain.BmiCalculator
import com.example.domain.BmiCategory
import com.example.domain.CycleDate
import com.example.domain.CyclePredictionResult
import com.example.domain.UserProfile
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.LocalPhaseColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    googleAccountEmail: String,
    isGoogleConnected: Boolean,
    prediction: CyclePredictionResult,
    onSaveProfile: (UserProfile) -> Unit,
    onPickCustomPhoto: () -> Unit,
    onSetUseGooglePhoto: (Boolean) -> Unit,
    onRemovePhoto: () -> Unit,
    onConnectGoogleAccount: () -> Unit,
    onQuickAddWater: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val phaseColors = LocalPhaseColors.current
    var showEditDialog by remember { mutableStateOf(false) }

    val todayWater = prediction.logsByDate[prediction.today]?.waterGlasses ?: 0
    val bmi = profile.bmi
    val age = profile.effectiveAgeYears
    val hasAnyPhoto = profile.customPhotoUpdatedAt > 0L || profile.googlePhotoUpdatedAt > 0L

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.headlineLarge,
                            color = cs.onBackground
                        )
                        Text(
                            text = "Your personal & health snapshot",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("profile_edit_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit")
                    }
                }
            }

            // Avatar & Identity Hero Card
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            ProfileAvatar(
                                profile = profile,
                                size = 104.dp,
                                borderColor = cs.primary.copy(alpha = 0.55f),
                                borderWidth = 2.5.dp,
                                modifier = Modifier.clickable(onClick = onPickCustomPhoto)
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary)
                                    .border(2.dp, cs.surface, CircleShape)
                                    .clickable(onClick = onPickCustomPhoto),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = "Choose profile photo",
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = profile.name.ifBlank { "Add your name" },
                                style = MaterialTheme.typography.headlineSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitleParts = buildList {
                                age?.let { add("$it yrs") }
                                if (profile.bloodGroup != BloodGroup.UNKNOWN) add(profile.bloodGroup.label)
                                add(if (isGoogleConnected) googleAccountEmail.ifBlank { "Google Connected" } else "Local Profile")
                            }
                            Text(
                                text = subtitleParts.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Photo action controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onPickCustomPhoto,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload Photo", maxLines = 1)
                            }
                            if (hasAnyPhoto) {
                                IconButton(onClick = onRemovePhoto) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove photo",
                                        tint = cs.error
                                    )
                                }
                            }
                        }

                        // Option to use Google profile picture
                        if (isGoogleConnected) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(cs.surfaceContainerLow)
                                    .clickable { onSetUseGooglePhoto(!profile.useGooglePhoto) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountCircle,
                                        contentDescription = null,
                                        tint = phaseColors.verified,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Use Google profile picture",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = cs.onSurface
                                        )
                                        Text(
                                            text = if (profile.googlePhotoUpdatedAt > 0L) {
                                                "Synced from your Google account"
                                            } else {
                                                "Will download when available"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = profile.useGooglePhoto,
                                    onCheckedChange = onSetUseGooglePhoto
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = onConnectGoogleAccount,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Connect Google for Backup & Photo")
                            }
                        }
                    }
                }
            }

            // BMI Calculator Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                        .clickable { showEditDialog = true }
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
                            Text(
                                text = "Body Mass Index (BMI)",
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.onSurface
                            )
                            if (bmi != null) {
                                val (bg, fg) = when (bmi.category) {
                                    BmiCategory.NORMAL -> phaseColors.follicularContainer to phaseColors.follicular
                                    BmiCategory.UNDERWEIGHT -> phaseColors.fertileContainer to phaseColors.fertile
                                    BmiCategory.OVERWEIGHT -> phaseColors.ovulationContainer to phaseColors.ovulation
                                    BmiCategory.OBESE -> cs.errorContainer to cs.error
                                }
                                TagBadge(bmi.category.label, bg, fg)
                            }
                        }

                        if (bmi == null) {
                            Text(
                                text = "Tap Edit to add your height and weight so Happy Flow can calculate your BMI automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", bmi.value),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = cs.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "kg/m²",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            val bmiProgress = ((bmi.value - 15f) / 25f).coerceIn(0.05f, 1f)
                            LinearProgressIndicator(
                                progress = { bmiProgress },
                                color = when (bmi.category) {
                                    BmiCategory.NORMAL -> phaseColors.follicular
                                    BmiCategory.UNDERWEIGHT -> phaseColors.fertile
                                    BmiCategory.OVERWEIGHT -> phaseColors.ovulation
                                    BmiCategory.OBESE -> cs.error
                                },
                                trackColor = cs.surfaceContainerHighest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "${bmi.category.guidance}\nHealthy range for your height: ${String.format(Locale.US, "%.1f", bmi.healthyMinKg)}–${String.format(Locale.US, "%.1f", bmi.healthyMaxKg)} kg.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Body & Personal Details Grid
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
                            text = "Body & Personal Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileMetricCard(
                                icon = Icons.Rounded.Height,
                                label = "Height",
                                value = profile.heightCm?.let { "${it.toInt()} cm" } ?: "—",
                                subtitle = profile.heightCm?.let { BmiCalculator.formatFeetInches(it) } ?: "Tap Edit",
                                accent = cs.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileMetricCard(
                                icon = Icons.Rounded.MonitorWeight,
                                label = "Weight",
                                value = profile.weightKg?.let { String.format(Locale.US, "%.1f kg", it) } ?: "—",
                                subtitle = if (profile.weightKg != null) "Current" else "Tap Edit",
                                accent = phaseColors.menstrual,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileMetricCard(
                                icon = Icons.Rounded.AccountCircle,
                                label = "Age",
                                value = age?.let { "$it" } ?: "—",
                                subtitle = profile.dateOfBirthIso.ifBlank { "Years" },
                                accent = cs.primary,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileMetricCard(
                                icon = Icons.Rounded.Bloodtype,
                                label = "Blood Group",
                                value = if (profile.bloodGroup != BloodGroup.UNKNOWN) profile.bloodGroup.label else "—",
                                subtitle = "Optional",
                                accent = phaseColors.ovulation,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Water Consumption & Wellness Snapshot
            item {
                val goal = profile.dailyWaterGoal.coerceIn(4, 16)
                val progress = (todayWater.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = phaseColors.fertile, modifier = Modifier.size(18.dp))
                                Text("Water Consumption", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(phaseColors.fertileContainer.copy(alpha = 0.8f))
                                    .clickable(onClick = onQuickAddWater)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = phaseColors.fertile, modifier = Modifier.size(14.dp))
                                Text("+1 cup", style = MaterialTheme.typography.labelSmall, color = phaseColors.fertile, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "$todayWater / $goal cups today",
                                style = MaterialTheme.typography.titleLarge,
                                color = phaseColors.fertile,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = phaseColors.fertile,
                            trackColor = cs.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileMetricCard(
                                icon = Icons.Rounded.LocalDrink,
                                label = "Daily Avg",
                                value = prediction.wellness.avgWaterGlasses?.let {
                                    String.format(Locale.US, "%.1f", it)
                                } ?: "—",
                                subtitle = "cups / day",
                                accent = phaseColors.fertile,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileMetricCard(
                                icon = Icons.Rounded.Bedtime,
                                label = "Avg Sleep",
                                value = prediction.wellness.avgSleepHours?.let {
                                    String.format(Locale.US, "%.1fh", it)
                                } ?: "—",
                                subtitle = "per night",
                                accent = cs.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileMetricCard(
                                icon = Icons.Rounded.Thermostat,
                                label = "Last BBT",
                                value = prediction.wellness.latestBasalTempCelsius?.let {
                                    String.format(Locale.US, "%.2f°", it)
                                } ?: "—",
                                subtitle = "°C",
                                accent = phaseColors.ovulation,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Basic Medical Notes
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = cs.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cs.outlineVariant.copy(alpha = 0.65f), MaterialTheme.shapes.large)
                        .clickable { showEditDialog = true }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.MedicalInformation, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                            Text("Medical Notes & Allergies", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        }
                        Text(
                            text = profile.medicalNotes.ifBlank {
                                "Tap Edit to keep quick notes like allergies, medications, or conditions (saved privately in your backup)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            initial = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                onSaveProfile(updated)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileMetricCard(
    icon: ImageVector,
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
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    initial: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var ageText by remember { mutableStateOf(initial.ageYears?.toString() ?: "") }
    var dobText by remember { mutableStateOf(initial.dateOfBirthIso) }
    var heightText by remember { mutableStateOf(initial.heightCm?.let { it.toInt().toString() } ?: "") }
    var weightText by remember { mutableStateOf(initial.weightKg?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var bloodGroup by remember { mutableStateOf(initial.bloodGroup) }
    var waterGoal by remember { mutableIntStateOf(initial.dailyWaterGoal.coerceIn(4, 16)) }
    var medicalNotes by remember { mutableStateOf(initial.medicalNotes) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 48) {
                            name = it
                            error = null
                        }
                    },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    isError = error != null && name.isBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) { ageText = it; error = null } },
                        label = { Text("Age") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dobText,
                        onValueChange = { if (it.length <= 10) { dobText = it; error = null } },
                        label = { Text("DOB (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.6f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { if (it.length <= 5 && it.all { c -> c.isDigit() || c == '.' || c == ',' }) { heightText = it; error = null } },
                        label = { Text("Height (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { if (it.length <= 5 && it.all { c -> c.isDigit() || c == '.' || c == ',' }) { weightText = it; error = null } },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Blood Group", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BloodGroup.entries.forEach { bg ->
                        val selected = bloodGroup == bg
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerLow
                                )
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(50)
                                )
                                .clickable { bloodGroup = bg }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = bg.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Water Goal", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (waterGoal > 4) waterGoal-- }, enabled = waterGoal > 4) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease water goal")
                        }
                        Text("$waterGoal cups", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { if (waterGoal < 16) waterGoal++ }, enabled = waterGoal < 16) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase water goal")
                        }
                    }
                }

                OutlinedTextField(
                    value = medicalNotes,
                    onValueChange = { if (it.length <= 500) medicalNotes = it },
                    label = { Text("Medical notes / allergies") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        error = "Name is mandatory."
                        return@Button
                    }
                    val parsedAge = ageText.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
                    if (ageText.isNotBlank() && (parsedAge == null || parsedAge !in 10..120)) {
                        error = "Age must be between 10 and 120."
                        return@Button
                    }
                    val trimmedDob = dobText.trim()
                    if (trimmedDob.isNotEmpty() && CycleDate.parseIso(trimmedDob) == null) {
                        error = "Use YYYY-MM-DD format for date of birth."
                        return@Button
                    }
                    val parsedHeight = heightText.trim().replace(',', '.').takeIf { it.isNotEmpty() }?.toFloatOrNull()
                    if (heightText.isNotBlank() && (parsedHeight == null || parsedHeight !in 80f..250f)) {
                        error = "Height must be between 80 and 250 cm."
                        return@Button
                    }
                    val parsedWeight = weightText.trim().replace(',', '.').takeIf { it.isNotEmpty() }?.toFloatOrNull()
                    if (weightText.isNotBlank() && (parsedWeight == null || parsedWeight !in 20f..300f)) {
                        error = "Weight must be between 20 and 300 kg."
                        return@Button
                    }
                    onSave(
                        initial.copy(
                            name = trimmedName,
                            ageYears = parsedAge,
                            dateOfBirthIso = trimmedDob,
                            heightCm = parsedHeight,
                            weightKg = parsedWeight,
                            bloodGroup = bloodGroup,
                            dailyWaterGoal = waterGoal,
                            medicalNotes = medicalNotes.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
