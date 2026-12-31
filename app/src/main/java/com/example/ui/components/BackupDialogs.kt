package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.backup.BackupCrypto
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
    title: String = "Optional Backup Passphrase",
    description: String = "Add a passphrase if you want extra lock protection on backups. Keep it safe — or cancel anytime to back up directly to your Google account without one.",
    confirmLabel: String = "Save Passphrase",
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
                    text = if (state.isEncrypted) {
                        "A private backup was found in ${state.sourceLabel}. Would you like to restore your logged data or keep what you have now?"
                    } else {
                        "A backup was found in ${state.sourceLabel}. Would you like to restore your logged data or keep what you have now?"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (state.createdAtMillis > 0L) {
                        Text(
                            text = "Last updated: ${formatBackupTimestamp(state.createdAtMillis)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "${state.entryCount} saved day${if (state.entryCount == 1) "" else "s"} • " +
                            if (state.isEncrypted) "Private backup" else "Local backup",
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
                        localError = "Enter your backup passphrase to unlock."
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
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.CloudOff, contentDescription = null) },
        title = { Text("Google Backup Isn't Ready Yet") },
        text = {
            Text(
                text = "We couldn't connect to Google right now. In the meantime, you can save a private backup on your phone and restore it anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got It")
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
                text = "Connect your Google account to back up your cycle logs and profile, and optionally use your Google profile picture. If a backup already exists, Happy Flow will ask before restoring.",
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
                    text = "Please enter your name to personalize your Happy Flow profile and greetings.",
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
