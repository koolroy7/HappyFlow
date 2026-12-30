package com.example.backup

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Coordinates WorkManager schedules for automatic encrypted Google Drive backups
 * according to the user's chosen [BackupFrequency] and Wi-Fi preference.
 */
object BackupScheduler {

    private const val PERIODIC_WORK_NAME = "moonphase_periodic_encrypted_backup"
    private const val ONE_TIME_WORK_NAME = "moonphase_on_change_encrypted_backup"

    fun syncSchedule(
        context: Context,
        enabled: Boolean,
        hasPassphrase: Boolean,
        frequency: BackupFrequency,
        wifiOnly: Boolean
    ) {
        val wm = WorkManager.getInstance(context)
        if (!enabled || !hasPassphrase) {
            wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            wm.cancelUniqueWork(ONE_TIME_WORK_NAME)
            return
        }

        val networkType = if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(networkType)
            .build()

        when (frequency) {
            BackupFrequency.MANUAL, BackupFrequency.ON_CHANGE -> {
                wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            }

            BackupFrequency.DAILY -> {
                val request = PeriodicWorkRequestBuilder<EncryptedBackupWorker>(24, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                    .build()
                wm.enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            }

            BackupFrequency.WEEKLY -> {
                val request = PeriodicWorkRequestBuilder<EncryptedBackupWorker>(7, TimeUnit.DAYS)
                    .setConstraints(constraints)
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                    .build()
                wm.enqueueUniquePeriodicWork(
                    PERIODIC_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            }
        }
    }

    fun enqueueDebouncedSync(
        context: Context,
        enabled: Boolean,
        hasPassphrase: Boolean,
        frequency: BackupFrequency,
        wifiOnly: Boolean
    ) {
        if (!enabled || !hasPassphrase || frequency != BackupFrequency.ON_CHANGE) return
        val networkType = if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(networkType)
            .build()
        val request = OneTimeWorkRequestBuilder<EncryptedBackupWorker>()
            .setConstraints(constraints)
            .setInitialDelay(20, TimeUnit.SECONDS)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            ONE_TIME_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun enqueueImmediateSync(context: Context, wifiOnly: Boolean) {
        val networkType = if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(networkType)
            .build()
        val request = OneTimeWorkRequestBuilder<EncryptedBackupWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            ONE_TIME_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
