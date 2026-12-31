package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.backup.BackupFrequency
import com.example.data.AppPreferences
import com.example.domain.IndianSeason
import com.example.domain.SeasonPreference
import com.example.ui.components.IndiaSeasonSelectorSection
import com.example.ui.components.formatBackupTimestamp
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalPhaseColors
import com.example.ui.theme.MoonlitRosePrimary
import com.example.ui.theme.VaultDeepBg
import com.example.ui.theme.WarmMoonlight

@Composable
fun PrivacyScreen(
    preferences: AppPreferences,
    activeSeason: IndianSeason = IndianSeason.WINTER,
    hasLocationPermission: Boolean = false,
    totalSavedDays: Int,
    isBackupBusy: Boolean,
    onSetDisplayName: (String) -> Unit,
    onConnectGoogleBackup: () -> Unit,
    onDisconnectGoogleBackup: () -> Unit,
    onBackUpNow: () -> Unit,
    onCheckRestoreNow: () -> Unit,
    onSetBackupPassphraseClick: () -> Unit,
    onRemoveBackupPassphrase: () -> Unit = {},
    onSetBackupFrequency: (BackupFrequency) -> Unit,
    onSetBackupWifiOnly: (Boolean) -> Unit,
    onSetPin: (String) -> Unit,
    onRemovePin: () -> Unit,
    onLockNow: () -> Unit,
    onSetAutoLock: (Boolean) -> Unit,
    onSetDiscreetHeader: (Boolean) -> Unit,
    onSetScreenshotProtection: (Boolean) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetSeasonPreference: (SeasonPreference) -> Unit = {},
    onRequestLocation: () -> Unit = {},
    onUpdateCycleConfig: (Int, Int, Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onWipeAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val verified = LocalPhaseColors.current.verified
    var showSetPinDialog by remember { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }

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
                        text = "Privacy",
                        style = MaterialTheme.typography.headlineLarge,
                        color = cs.onBackground
                    )
                    Text(
                        text = "Keep Happy Flow cozy, quiet & just for you",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                }
            }

            // Cozy Winter Snow Globe Sanctuary Hero
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF102033)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_happyflow_privacy),
                            contentDescription = stringResource(id = R.string.cd_vault_illustration),
                            contentScale = ContentScale.Crop,
                            alpha = 0.78f,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(MaterialTheme.shapes.extraLarge)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xE6102033), Color(0x44102033))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = when {
                                        preferences.backupEnabled && preferences.lastBackupAtMillis > 0L -> "Backed Up & Private"
                                        preferences.backupEnabled -> "Connected · Not Backed Up"
                                        else -> "On This Device"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoonlitRosePrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = "Safe & Private",
                                style = MaterialTheme.typography.displaySmall,
                                color = WarmMoonlight
                            )
                            Text(
                                text = "Your $totalSavedDays saved day${if (totalSavedDays == 1) "" else "s"} stay locked privately on your phone. Google backup is optional and saved privately in your Google account.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmMoonlight.copy(alpha = 0.84f)
                            )
                        }
                    }
                }
            }

            // Encrypted Google Account Backup Card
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = if (preferences.backupEnabled) verified else cs.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "Google Account Backup",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cs.onSurface
                                )
                            }
                            if (isBackupBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = cs.primary
                                )
                            }
                        }

                        Text(
                            text = if (preferences.backupEnabled) {
                                "Connected: ${preferences.googleAccountEmail.ifBlank { "Google Account" }}\n" +
                                    "Last backup: ${formatBackupTimestamp(preferences.lastBackupAtMillis)}" +
                                    if (preferences.lastBackupEntryCount > 0) " (${preferences.lastBackupEntryCount} days)" else ""
                            } else {
                                "Save a private copy of your logs to your Google account. Back up anytime — no passphrase needed."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )

                        if (preferences.backupEnabled && preferences.lastBackupAtMillis == 0L) {
                            Text(
                                text = "Tap Back Up to save your $totalSavedDays day${if (totalSavedDays == 1) "" else "s"} to this account — no passphrase needed.",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.primary
                            )
                        }

                        if (preferences.lastBackupStatus.isNotBlank() && preferences.backupEnabled) {
                            Text(
                                text = preferences.lastBackupStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (preferences.lastBackupStatus.contains("fail", true) ||
                                    preferences.lastBackupStatus.contains("need", true)
                                ) cs.error else verified
                            )
                        }

                        if (!preferences.backupEnabled) {
                            Button(
                                onClick = onConnectGoogleBackup,
                                enabled = !isBackupBusy,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("privacy_connect_google_button")
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Connect Google Account")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onBackUpNow,
                                    enabled = !isBackupBusy,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("privacy_backup_now_button")
                                ) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Back Up", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onCheckRestoreNow,
                                    enabled = !isBackupBusy,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("privacy_restore_google_button")
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Restore", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            OutlinedButton(
                                onClick = onSetBackupPassphraseClick,
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (preferences.hasBackupPassphrase) "Change Backup Passphrase" else "Add Optional Passphrase",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (preferences.hasBackupPassphrase) {
                                TextButton(onClick = onRemoveBackupPassphrase) {
                                    Text("Remove Passphrase (Back Up Directly)", color = cs.onSurfaceVariant)
                                }
                            }

                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))

                            Text("Backup frequency", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(BackupFrequency.MANUAL, BackupFrequency.ON_CHANGE).forEach { freq ->
                                        FrequencyChip(
                                            label = freq.label,
                                            selected = preferences.backupFrequency == freq,
                                            onClick = { onSetBackupFrequency(freq) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(BackupFrequency.DAILY, BackupFrequency.WEEKLY).forEach { freq ->
                                        FrequencyChip(
                                            label = freq.label,
                                            selected = preferences.backupFrequency == freq,
                                            onClick = { onSetBackupFrequency(freq) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = preferences.backupFrequency.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )

                            SwitchRow(
                                title = "Back up on Wi-Fi only",
                                subtitle = "Wait for an unmetered connection for automatic updates",
                                checked = preferences.backupWifiOnly,
                                onCheckedChange = onSetBackupWifiOnly
                            )

                            TextButton(onClick = onDisconnectGoogleBackup) {
                                Text("Disconnect Google Account", color = cs.error)
                            }
                        }
                    }
                }
            }

            // App Lock (PIN)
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
                            Icon(
                                imageVector = if (preferences.isPinEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("App Lock", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        }
                        Text(
                            text = "Lock Happy Flow with a 4-digit PIN so only you can open it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { showSetPinDialog = true },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = cs.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("privacy_set_pin_button")
                            ) {
                                Text(if (preferences.isPinEnabled) "Change PIN" else "Set 4-Digit PIN")
                            }
                            if (preferences.isPinEnabled) {
                                OutlinedButton(
                                    onClick = onLockNow,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("privacy_lock_now_button")
                                ) {
                                    Text("Lock")
                                }
                            }
                        }
                        if (preferences.isPinEnabled) {
                            SwitchRow(
                                title = "Auto-lock when you leave",
                                subtitle = "Ask for your PIN when returning",
                                checked = preferences.autoLockOnBackground,
                                onCheckedChange = onSetAutoLock
                            )
                            TextButton(onClick = onRemovePin) {
                                Text("Remove PIN Lock", color = cs.error)
                            }
                        }
                    }
                }
            }

            // Comfort & Appearance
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
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = cs.secondary, modifier = Modifier.size(18.dp))
                            Text("Comfort & Look", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showNameDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                                Column {
                                    Text("Greeting name", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                    Text(
                                        text = preferences.displayName.ifBlank { "Tap to personalize your greeting" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text("Edit", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                        }
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        SwitchRow(
                            title = "Hide screen previews",
                            subtitle = "Prevent screenshots and hide app switcher preview",
                            checked = preferences.screenshotProtection,
                            onCheckedChange = onSetScreenshotProtection
                        )
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        SwitchRow(
                            title = "Short header title",
                            subtitle = "Show “HF” instead of “Happy Flow”",
                            checked = preferences.discreetHeader,
                            onCheckedChange = onSetDiscreetHeader
                        )
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))

                        Text("Theme", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                val selected = preferences.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) cs.primaryContainer else cs.surfaceContainerLow)
                                        .border(
                                            1.dp,
                                            if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.5f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSetThemeMode(mode) }
                                        .testTag("theme_mode_${mode.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))

                        IndiaSeasonSelectorSection(
                            activeSeason = activeSeason,
                            region = preferences.indiaRegion,
                            selectedPreference = preferences.seasonPreference,
                            hasLocationPermission = hasLocationPermission,
                            onSelectPreference = onSetSeasonPreference,
                            onRequestLocation = onRequestLocation
                        )
                    }
                }
            }

            // Cycle Defaults
            item {
                val cfg = preferences.cycleConfig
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
                        Text("Cycle Defaults", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        CalibrationStepperRow(
                            title = "Typical cycle length",
                            subtitle = "Used until you log more cycles",
                            valueText = "${cfg.defaultCycleLength}d",
                            minusEnabled = cfg.defaultCycleLength > 21,
                            plusEnabled = cfg.defaultCycleLength < 45,
                            onMinus = { onUpdateCycleConfig(cfg.defaultCycleLength - 1, cfg.defaultPeriodLength, cfg.lutealPhaseLength) },
                            onPlus = { onUpdateCycleConfig(cfg.defaultCycleLength + 1, cfg.defaultPeriodLength, cfg.lutealPhaseLength) }
                        )
                        CalibrationStepperRow(
                            title = "Typical period length",
                            subtitle = "Average days of flow",
                            valueText = "${cfg.defaultPeriodLength}d",
                            minusEnabled = cfg.defaultPeriodLength > 2,
                            plusEnabled = cfg.defaultPeriodLength < 10,
                            onMinus = { onUpdateCycleConfig(cfg.defaultCycleLength, cfg.defaultPeriodLength - 1, cfg.lutealPhaseLength) },
                            onPlus = { onUpdateCycleConfig(cfg.defaultCycleLength, cfg.defaultPeriodLength + 1, cfg.lutealPhaseLength) }
                        )
                        CalibrationStepperRow(
                            title = "Days after ovulation",
                            subtitle = "Typical gap until next period",
                            valueText = "${cfg.lutealPhaseLength}d",
                            minusEnabled = cfg.lutealPhaseLength > 10,
                            plusEnabled = cfg.lutealPhaseLength < 16,
                            onMinus = { onUpdateCycleConfig(cfg.defaultCycleLength, cfg.defaultPeriodLength, cfg.lutealPhaseLength - 1) },
                            onPlus = { onUpdateCycleConfig(cfg.defaultCycleLength, cfg.defaultPeriodLength, cfg.lutealPhaseLength + 1) }
                        )
                    }
                }
            }

            // Local Backup & Reset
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
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = verified, modifier = Modifier.size(18.dp))
                            Text("Your Data", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        }
                        Text(
                            text = "Save a backup copy to your phone, or pick one from Files or Downloads to restore it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExportBackup,
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("privacy_export_button")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Backup", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onImportBackup,
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("privacy_import_button")
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { showWipeConfirm = true },
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, cs.error.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = cs.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("privacy_wipe_button")
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Erase All Data")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showSetPinDialog) {
        SetPinDialog(
            onDismiss = { showSetPinDialog = false },
            onConfirm = { newPin ->
                onSetPin(newPin)
                showSetPinDialog = false
            }
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Erase All Data?") },
            text = {
                Text("This removes all saved logs and resets Happy Flow back to a fresh start. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeConfirm = false
                        onWipeAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = cs.error)
                ) {
                    Text("Erase Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(preferences.displayName) }
        var nameError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Full Name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        if (it.length <= 48) {
                            nameInput = it
                            nameError = null
                        }
                    },
                    label = { Text("Full Name *") },
                    supportingText = nameError?.let { err -> { Text(err) } },
                    isError = nameError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = nameInput.trim()
                        if (trimmed.isEmpty()) {
                            nameError = "Name is mandatory."
                        } else {
                            onSetDisplayName(trimmed)
                            showNameDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FrequencyChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) cs.primaryContainer else cs.surfaceContainerLow)
            .border(
                1.dp,
                if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.5f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SetPinDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set 4-Digit PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Choose a 4-digit PIN you'll remember. It keeps your Happy Flow logs private whenever you open the app.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            pin = it
                            error = null
                        }
                    },
                    label = { Text("Enter 4-digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        if (it.length <= 4 && it.all(Char::isDigit)) {
                            confirm = it
                            error = null
                        }
                    },
                    label = { Text("Confirm PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        pin.length != 4 -> error = "PIN must be 4 digits."
                        pin != confirm -> error = "PINs do not match."
                        else -> onConfirm(pin)
                    }
                }
            ) {
                Text("Save PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
