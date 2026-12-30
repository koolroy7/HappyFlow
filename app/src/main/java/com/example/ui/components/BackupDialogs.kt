package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import android.content.ClipData
import android.content.ClipboardManager
import com.example.backup.AppSignatureHelper
import com.example.backup.BackupCrypto
import com.example.backup.GoogleDriveBackupClient
import com.example.backup.RestorePromptState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatBackupTimestamp(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return "Not backed up yet"
    return SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(timestampMillis))
}

@Composable
fun BackupPassphraseDialog(
    title: String = "Set Backup Passphrase",
    description: String = "Your Google backup is encrypted with AES-256-GCM before it ever leaves your phone. Remember this passphrase — you'll need it to restore on a new device.",
    confirmLabel: String = "Save & Encrypt",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var passphrase by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(description, style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = passphrase,
                    onValueChange = {
                        passphrase = it
                        error = null
                    },
                    label = { Text("Passphrase (min ${BackupCrypto.MIN_PASSPHRASE_LENGTH} chars)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        confirm = it
                        error = null
                    },
                    label = { Text("Confirm passphrase") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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
                    when {
                        passphrase.length < BackupCrypto.MIN_PASSPHRASE_LENGTH ->
                            error = "Use at least ${BackupCrypto.MIN_PASSPHRASE_LENGTH} characters."
                        passphrase != confirm ->
                            error = "Passphrases do not match."
                        else -> onConfirm(passphrase)
                    }
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RestoreBackupPromptDialog(
    state: RestorePromptState,
    onRestore: (passphrase: String?) -> Unit,
    onSkip: () -> Unit
) {
    var passphrase by remember(state.encryptedEnvelopeJson) { mutableStateOf("") }
    var localError by remember(state.encryptedEnvelopeJson) { mutableStateOf<String?>(null) }
    val displayError = localError ?: state.errorMessage

    AlertDialog(
        onDismissRequest = { if (!state.isRestoring) onSkip() },
        icon = { Icon(Icons.Rounded.Restore, contentDescription = null) },
        title = { Text("Restore Your Backup?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "An encrypted backup was found on ${state.sourceLabel}. Would you like to restore your logged data or keep what you have now?",
                    style = MaterialTheme.typography.bodyMedium
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Last updated: ${formatBackupTimestamp(state.createdAtMillis)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${state.entryCount} encrypted day${if (state.entryCount == 1) "" else "s"} • AES-256-GCM",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.needsPassphrase) {
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = {
                            passphrase = it
                            localError = null
                        },
                        enabled = !state.isRestoring,
                        label = { Text("Backup passphrase") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (displayError != null) {
                    Text(
                        text = displayError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !state.isRestoring,
                onClick = {
                    if (state.needsPassphrase && passphrase.isEmpty()) {
                        localError = "Enter your backup passphrase to decrypt."
                    } else {
                        onRestore(passphrase.takeIf { it.isNotEmpty() })
                    }
                }
            ) {
                if (state.isRestoring) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restoring...")
                    }
                } else {
                    Text("Restore Data")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !state.isRestoring, onClick = onSkip) {
                Text("Not Now")
            }
        }
    )
}

@Composable
fun GoogleBackupSetupDialog(
    onUseLocalEncryptedBackup: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val packageName = context.packageName
    val sha1 = remember(context) { AppSignatureHelper.getSha1Fingerprint(context) }
    var copiedLabel by remember { mutableStateOf<String?>(null) }

    fun copyText(label: String, value: String) {
        val cm = context.getSystemService(ClipboardManager::class.java)
        cm?.setPrimaryClip(ClipData.newPlainText(label, value))
        copiedLabel = "$label copied"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.CloudOff, contentDescription = null) },
        title = { Text("Finish Google Backup Setup") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "This app build isn't registered in Google Cloud Console yet, so Google blocked Drive sign-in (UNREGISTERED_ON_API_CONSOLE).",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "One-time setup (takes ~2 minutes):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "1. Open console.cloud.google.com and enable Google Drive API.\n" +
                        "2. Configure OAuth consent screen & add your Gmail under Test users.\n" +
                        "3. Create an Android OAuth 2.0 Client ID using the exact values below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                CopyableValueRow(
                    label = "Package name",
                    value = packageName,
                    onCopy = { copyText("Package name", packageName) }
                )
                CopyableValueRow(
                    label = "SHA-1 fingerprint",
                    value = sha1,
                    onCopy = { copyText("SHA-1 fingerprint", sha1) }
                )
                CopyableValueRow(
                    label = "OAuth scope",
                    value = GoogleDriveBackupClient.DRIVE_APPDATA_SCOPE,
                    onCopy = { copyText("OAuth scope", GoogleDriveBackupClient.DRIVE_APPDATA_SCOPE) }
                )

                if (copiedLabel != null) {
                    Text(
                        text = copiedLabel!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onUseLocalEncryptedBackup) {
                Text("Use Local Backup")
            }
        }
    )
}

@Composable
fun StartupGoogleLoginPromptDialog(
    onConnectGoogle: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Restore, contentDescription = null) },
        title = { Text("Sign in with Google?") },
        text = {
            Text(
                text = "Connect your Google account to automatically keep an encrypted backup of your cycle logs, profile, and optionally sync your Google profile picture. If a backup already exists, MoonPhase will ask before restoring.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = onConnectGoogle) {
                Text("Sign in with Google")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not Now")
            }
        }
    )
}

@Composable
fun MandatoryNameDialog(
    onSaveName: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { /* Mandatory — cannot dismiss without entering a name */ },
        title = { Text("What's your name?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Please enter your name to personalize your MoonPhase profile and greetings.",
                    style = MaterialTheme.typography.bodySmall
                )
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
                    isError = error != null,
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
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        error = "Name is mandatory to continue."
                    } else {
                        onSaveName(trimmed)
                    }
                }
            ) {
                Text("Continue")
            }
        }
    )
}

@Composable
private fun CopyableValueRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceContainerLow)
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = cs.onSurface
            )
        }
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy $label",
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
