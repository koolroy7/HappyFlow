package com.example.backup

import androidx.compose.runtime.Immutable

enum class BackupFrequency(val label: String, val description: String) {
    MANUAL("Manual", "Only when you tap Back Up Now"),
    ON_CHANGE("On change", "Auto-update after you edit logs"),
    DAILY("Daily", "Once every 24 hours"),
    WEEKLY("Weekly", "Once every 7 days");

    companion object {
        fun fromName(name: String?): BackupFrequency =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MANUAL
    }
}

@Immutable
data class RemoteBackupInfo(
    val fileId: String,
    val name: String,
    val modifiedAtMillis: Long,
    val sizeBytes: Long,
    val entryCount: Int? = null
)

@Immutable
data class RestorePromptState(
    val sourceLabel: String,
    val encryptedEnvelopeJson: String,
    val createdAtMillis: Long,
    val entryCount: Int,
    val remoteFileId: String? = null,
    val remoteModifiedAtMillis: Long = 0L,
    val needsPassphrase: Boolean = true,
    val isEncrypted: Boolean = true,
    val errorMessage: String? = null,
    val isRestoring: Boolean = false
)
