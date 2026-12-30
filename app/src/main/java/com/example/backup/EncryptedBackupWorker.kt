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
        if (!prefs.backupEnabled || prefs.wrappedBackupPassphrase.isBlank()) {
            return Result.success()
        }

        val crypto = CryptoManager()
        val passphrase = crypto.decrypt(prefs.wrappedBackupPassphrase)
        if (passphrase.isNullOrBlank()) {
            prefsStore.recordBackupStatus("Passphrase needed — open Privacy to re-enable backup")
            return Result.failure()
        }

        val driveClient = GoogleDriveBackupClient(applicationContext)
        return when (val auth = driveClient.authorize()) {
            is DriveAuthOutcome.Authorized -> {
                val db = MoonPhaseDatabase.getInstance(applicationContext)
                val repo = CycleRepository(db.dailyLogDao(), crypto, prefsStore)
                runCatching {
                    val (encryptedJson, count) = repo.exportEncryptedBackup(
                        config = prefs.cycleConfig,
                        displayName = prefs.displayName,
                        passphrase = passphrase,
                        profile = prefs.profile
                    )
                    val remote = driveClient.uploadBackup(
                        accessToken = auth.accessToken,
                        encryptedEnvelopeJson = encryptedJson,
                        existingFileId = prefs.driveBackupFileId.takeIf { it.isNotBlank() }
                    )
                    val userInfo = driveClient.fetchGoogleUserInfo(auth.accessToken)
                    val email = auth.accountEmail ?: userInfo?.email
                    if (!email.isNullOrBlank() && email != prefs.googleAccountEmail) {
                        prefsStore.setGoogleBackupConnected(email, enabled = true)
                    }
                    if (!userInfo?.photoUrl.isNullOrBlank() && userInfo?.photoUrl != prefs.profile.googlePhotoUrl) {
                        val cachedAt = com.example.data.ProfilePhotoStore.downloadGooglePhoto(
                            applicationContext,
                            userInfo!!.photoUrl!!
                        ) ?: 0L
                        prefsStore.setGooglePhotoInfo(userInfo.photoUrl!!, cachedAt)
                    }
                    prefsStore.recordBackupSuccess(
                        fileId = remote.fileId,
                        timestampMillis = remote.modifiedAtMillis,
                        entryCount = count
                    )
                }.fold(
                    onSuccess = { Result.success() },
                    onFailure = { err ->
                        prefsStore.recordBackupStatus(err.localizedMessage ?: "Backup failed — will retry")
                        if (runAttemptCount < 3) Result.retry() else Result.failure()
                    }
                )
            }

            is DriveAuthOutcome.NeedsConsent -> {
                prefsStore.recordBackupStatus("Google sign-in needed — open Privacy to reconnect")
                Result.failure()
            }

            is DriveAuthOutcome.NeedsConsoleSetup -> {
                prefsStore.recordBackupStatus("Google Cloud OAuth setup required — tap Connect in Privacy")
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
