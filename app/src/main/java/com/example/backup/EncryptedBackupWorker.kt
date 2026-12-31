package com.example.backup

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.CycleRepository
import com.example.data.PreferencesStore
import com.example.data.db.MoonPhaseDatabase
import com.example.security.CryptoManager
import kotlinx.coroutines.flow.first

/**
 * WorkManager worker that encrypts the latest local logs using the user's passphrase
 * (retrieved via Android Keystore) and updates the single rolling backup file in
 * Google Drive appDataFolder.
 */
class EncryptedBackupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefsStore = PreferencesStore(applicationContext)
        val prefs = prefsStore.preferences.first()
        if (!prefs.backupEnabled) {
            return Result.success()
        }

        val crypto = CryptoManager()
        val passphrase: String? = if (prefs.wrappedBackupPassphrase.isNotBlank()) {
            val decrypted = crypto.decrypt(prefs.wrappedBackupPassphrase)
            if (decrypted.isNullOrBlank()) {
                prefsStore.recordBackupStatus("Passphrase needed — open Privacy to update or remove it")
                return Result.failure()
            }
            decrypted
        } else {
            null
        }

        val driveClient = GoogleDriveBackupClient(applicationContext)
        return when (val auth = driveClient.authorize()) {
            is DriveAuthOutcome.Authorized -> {
                val db = MoonPhaseDatabase.getInstance(applicationContext)
                val repo = CycleRepository(db.dailyLogDao(), crypto, prefsStore)
                runCatching {
                    val (payloadJson, count) = if (passphrase != null) {
                        repo.exportEncryptedBackup(
                            config = prefs.cycleConfig,
                            displayName = prefs.displayName,
                            passphrase = passphrase,
                            profile = prefs.profile
                        )
                    } else {
                        repo.exportJsonWithCount(
                            config = prefs.cycleConfig,
                            displayName = prefs.displayName,
                            profile = prefs.profile
                        )
                    }
                    val remote = driveClient.uploadBackup(
                        accessToken = auth.accessToken,
                        encryptedEnvelopeJson = payloadJson,
                        existingFileId = prefs.driveBackupFileId.takeIf { it.isNotBlank() }
                    )
                    val userInfo = driveClient.fetchGoogleUserInfo(auth.accessToken)
                    val email = auth.accountEmail ?: userInfo?.email
                    if (!email.isNullOrBlank() && email != prefs.googleAccountEmail) {
                        prefsStore.setGoogleBackupConnected(email, enabled = true)
                    }
                    val photoUrl = userInfo?.photoUrl
                    if (!photoUrl.isNullOrBlank() && photoUrl != prefs.profile.googlePhotoUrl) {
                        val cachedAt = com.example.data.ProfilePhotoStore.downloadGooglePhoto(
                            applicationContext,
                            photoUrl
                        ) ?: 0L
                        prefsStore.setGooglePhotoInfo(photoUrl, cachedAt)
                    }
                    prefsStore.recordBackupSuccess(
                        fileId = remote.fileId,
                        timestampMillis = remote.modifiedAtMillis,
                        entryCount = count
                    )
                }.fold(
                    onSuccess = { Result.success() },
                    onFailure = {
                        prefsStore.recordBackupStatus("Backup paused — will try again soon")
                        if (runAttemptCount < 3) Result.retry() else Result.failure()
                    }
                )
            }

            is DriveAuthOutcome.NeedsConsent -> {
                prefsStore.recordBackupStatus("Google sign-in needed — open Privacy to reconnect")
                Result.failure()
            }

            is DriveAuthOutcome.NeedsConsoleSetup -> {
                prefsStore.recordBackupStatus("Google backup isn't available yet")
                Result.failure()
            }

            is DriveAuthOutcome.Cancelled -> {
                prefsStore.recordBackupStatus("Google sign-in needed — open Privacy to reconnect")
                Result.failure()
            }

            is DriveAuthOutcome.Error -> {
                prefsStore.recordBackupStatus(auth.message)
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        }
    }
}
