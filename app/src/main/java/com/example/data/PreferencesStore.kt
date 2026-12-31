package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.backup.BackupFrequency
import com.example.domain.BloodGroup
import com.example.domain.CycleConfig
import com.example.domain.IndiaRegion
import com.example.domain.SeasonPreference
import com.example.domain.UserProfile
import com.example.ui.theme.AppThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.moonPhasePrefs: DataStore<Preferences> by preferencesDataStore(
    name = "moonphase_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val displayName: String = "",
    val profile: UserProfile = UserProfile(),
    val cycleConfig: CycleConfig = CycleConfig(),
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val seasonPreference: SeasonPreference = SeasonPreference.AUTO,
    val indiaRegion: IndiaRegion = IndiaRegion.ALL_INDIA,
    val locationPromptShown: Boolean = false,
    val discreetHeader: Boolean = false,
    val screenshotProtection: Boolean = false,
    val autoLockOnBackground: Boolean = true,
    val pinHash: String = "",
    val pinSalt: String = "",
    val googleAccountEmail: String = "",
    val backupEnabled: Boolean = false,
    val backupFrequency: BackupFrequency = BackupFrequency.DAILY,
    val backupWifiOnly: Boolean = true,
    val wrappedBackupPassphrase: String = "",
    val driveBackupFileId: String = "",
    val lastBackupAtMillis: Long = 0L,
    val lastBackupEntryCount: Int = 0,
    val lastBackupStatus: String = "",
    val dismissedRemoteBackupMillis: Long = 0L
) {
    val isPinEnabled: Boolean get() = pinHash.isNotBlank() && pinSalt.isNotBlank()
    val hasBackupPassphrase: Boolean get() = wrappedBackupPassphrase.isNotBlank()
    val isGoogleBackupReady: Boolean get() = backupEnabled
}

class PreferencesStore(private val context: Context) {

    val preferences: Flow<AppPreferences> = context.moonPhasePrefs.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
        val themeStr = prefs[KEY_THEME_MODE] ?: AppThemeMode.SYSTEM.name
        val theme = AppThemeMode.entries.firstOrNull { it.name == themeStr } ?: AppThemeMode.SYSTEM
        val name = (prefs[KEY_DISPLAY_NAME] ?: "").trim()
        val age = prefs[KEY_PROFILE_AGE]?.takeIf { it in 10..120 }
        val heightCm = prefs[KEY_PROFILE_HEIGHT_CM]?.takeIf { it in 80f..250f }
        val weightKg = prefs[KEY_PROFILE_WEIGHT_KG]?.takeIf { it in 20f..300f }
        val profile = UserProfile(
            name = name,
            ageYears = age,
            dateOfBirthIso = prefs[KEY_PROFILE_DOB] ?: "",
            heightCm = heightCm,
            weightKg = weightKg,
            bloodGroup = BloodGroup.fromName(prefs[KEY_PROFILE_BLOOD_GROUP]),
            dailyWaterGoal = (prefs[KEY_PROFILE_WATER_GOAL] ?: 8).coerceIn(4, 16),
            medicalNotes = prefs[KEY_PROFILE_MEDICAL_NOTES] ?: "",
            useGooglePhoto = prefs[KEY_PROFILE_USE_GOOGLE_PHOTO] ?: false,
            googlePhotoUrl = prefs[KEY_PROFILE_GOOGLE_PHOTO_URL] ?: "",
            customPhotoUpdatedAt = prefs[KEY_PROFILE_CUSTOM_PHOTO_AT] ?: 0L,
            googlePhotoUpdatedAt = prefs[KEY_PROFILE_GOOGLE_PHOTO_AT] ?: 0L
        )
        AppPreferences(
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            displayName = name,
            profile = profile,
            cycleConfig = CycleConfig(
                defaultCycleLength = (prefs[KEY_DEFAULT_CYCLE] ?: 28).coerceIn(21, 45),
                defaultPeriodLength = (prefs[KEY_DEFAULT_PERIOD] ?: 5).coerceIn(2, 10),
                lutealPhaseLength = (prefs[KEY_LUTEAL_PHASE] ?: 14).coerceIn(10, 16)
            ),
            themeMode = theme,
            seasonPreference = SeasonPreference.fromName(prefs[KEY_SEASON_PREF]),
            indiaRegion = IndiaRegion.fromName(prefs[KEY_INDIA_REGION]),
            locationPromptShown = prefs[KEY_LOCATION_PROMPT_SHOWN] ?: false,
            discreetHeader = prefs[KEY_DISCREET_HEADER] ?: false,
            screenshotProtection = prefs[KEY_SCREENSHOT_PROTECT] ?: false,
            autoLockOnBackground = prefs[KEY_AUTO_LOCK] ?: true,
            pinHash = prefs[KEY_PIN_HASH] ?: "",
            pinSalt = prefs[KEY_PIN_SALT] ?: "",
            googleAccountEmail = prefs[KEY_GOOGLE_ACCOUNT_EMAIL] ?: "",
            backupEnabled = prefs[KEY_BACKUP_ENABLED] ?: false,
            backupFrequency = BackupFrequency.fromName(prefs[KEY_BACKUP_FREQUENCY]),
            backupWifiOnly = prefs[KEY_BACKUP_WIFI_ONLY] ?: true,
            wrappedBackupPassphrase = prefs[KEY_BACKUP_PASSPHRASE_CIPHER] ?: "",
            driveBackupFileId = prefs[KEY_DRIVE_FILE_ID] ?: "",
            lastBackupAtMillis = prefs[KEY_LAST_BACKUP_AT] ?: 0L,
            lastBackupEntryCount = prefs[KEY_LAST_BACKUP_COUNT] ?: 0,
            lastBackupStatus = prefs[KEY_LAST_BACKUP_STATUS] ?: "",
            dismissedRemoteBackupMillis = prefs[KEY_DISMISSED_REMOTE_BACKUP_AT] ?: 0L
        )
    }

    suspend fun completeOnboarding(cycleConfig: CycleConfig, displayName: String) {
        context.moonPhasePrefs.edit {
            it[KEY_ONBOARDING_DONE] = true
            it[KEY_DISPLAY_NAME] = displayName.trim().take(48)
            it[KEY_DEFAULT_CYCLE] = cycleConfig.defaultCycleLength.coerceIn(21, 45)
            it[KEY_DEFAULT_PERIOD] = cycleConfig.defaultPeriodLength.coerceIn(2, 10)
            it[KEY_LUTEAL_PHASE] = cycleConfig.lutealPhaseLength.coerceIn(10, 16)
        }
    }

    suspend fun setDisplayName(name: String) {
        val cleaned = name.trim().take(48)
        if (cleaned.isNotBlank()) {
            context.moonPhasePrefs.edit { it[KEY_DISPLAY_NAME] = cleaned }
        }
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.moonPhasePrefs.edit {
            val cleanedName = profile.name.trim().take(48)
            if (cleanedName.isNotBlank()) {
                it[KEY_DISPLAY_NAME] = cleanedName
            }
            if (profile.ageYears != null && profile.ageYears in 10..120) {
                it[KEY_PROFILE_AGE] = profile.ageYears
            } else {
                it.remove(KEY_PROFILE_AGE)
            }
            if (profile.dateOfBirthIso.isNotBlank()) {
                it[KEY_PROFILE_DOB] = profile.dateOfBirthIso.trim()
            } else {
                it.remove(KEY_PROFILE_DOB)
            }
            if (profile.heightCm != null && profile.heightCm in 80f..250f) {
                it[KEY_PROFILE_HEIGHT_CM] = profile.heightCm
            } else {
                it.remove(KEY_PROFILE_HEIGHT_CM)
            }
            if (profile.weightKg != null && profile.weightKg in 20f..300f) {
                it[KEY_PROFILE_WEIGHT_KG] = profile.weightKg
            } else {
                it.remove(KEY_PROFILE_WEIGHT_KG)
            }
            it[KEY_PROFILE_BLOOD_GROUP] = profile.bloodGroup.name
            it[KEY_PROFILE_WATER_GOAL] = profile.dailyWaterGoal.coerceIn(4, 16)
            it[KEY_PROFILE_MEDICAL_NOTES] = profile.medicalNotes.trim().take(500)
            it[KEY_PROFILE_USE_GOOGLE_PHOTO] = profile.useGooglePhoto
        }
    }

    suspend fun setUseGooglePhoto(enabled: Boolean) {
        context.moonPhasePrefs.edit { it[KEY_PROFILE_USE_GOOGLE_PHOTO] = enabled }
    }

    suspend fun setCustomPhotoUpdatedAt(timestampMillis: Long) {
        context.moonPhasePrefs.edit {
            it[KEY_PROFILE_CUSTOM_PHOTO_AT] = timestampMillis
            if (timestampMillis > 0L) {
                it[KEY_PROFILE_USE_GOOGLE_PHOTO] = false
            }
        }
    }

    suspend fun setGooglePhotoInfo(url: String, cachedAtMillis: Long) {
        context.moonPhasePrefs.edit {
            if (url.isNotBlank()) it[KEY_PROFILE_GOOGLE_PHOTO_URL] = url
            if (cachedAtMillis > 0L) it[KEY_PROFILE_GOOGLE_PHOTO_AT] = cachedAtMillis
        }
    }

    suspend fun updateCycleConfig(config: CycleConfig) {
        context.moonPhasePrefs.edit {
            it[KEY_DEFAULT_CYCLE] = config.defaultCycleLength.coerceIn(21, 45)
            it[KEY_DEFAULT_PERIOD] = config.defaultPeriodLength.coerceIn(2, 10)
            it[KEY_LUTEAL_PHASE] = config.lutealPhaseLength.coerceIn(10, 16)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.moonPhasePrefs.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun setSeasonPreference(preference: SeasonPreference) {
        context.moonPhasePrefs.edit { it[KEY_SEASON_PREF] = preference.name }
    }

    suspend fun setIndiaRegion(region: IndiaRegion) {
        context.moonPhasePrefs.edit { it[KEY_INDIA_REGION] = region.name }
    }

    suspend fun setLocationPromptShown(shown: Boolean) {
        context.moonPhasePrefs.edit { it[KEY_LOCATION_PROMPT_SHOWN] = shown }
    }

    suspend fun setDiscreetHeader(enabled: Boolean) {
        context.moonPhasePrefs.edit { it[KEY_DISCREET_HEADER] = enabled }
    }

    suspend fun setScreenshotProtection(enabled: Boolean) {
        context.moonPhasePrefs.edit { it[KEY_SCREENSHOT_PROTECT] = enabled }
    }

    suspend fun setAutoLock(enabled: Boolean) {
        context.moonPhasePrefs.edit { it[KEY_AUTO_LOCK] = enabled }
    }

    suspend fun savePinCredentials(hashBase64: String, saltBase64: String) {
        context.moonPhasePrefs.edit {
            it[KEY_PIN_HASH] = hashBase64
            it[KEY_PIN_SALT] = saltBase64
        }
    }

    suspend fun clearPinCredentials() {
        context.moonPhasePrefs.edit {
            it.remove(KEY_PIN_HASH)
            it.remove(KEY_PIN_SALT)
        }
    }

    suspend fun setGoogleBackupConnected(email: String, enabled: Boolean = true) {
        context.moonPhasePrefs.edit {
            it[KEY_GOOGLE_ACCOUNT_EMAIL] = email.trim()
            it[KEY_BACKUP_ENABLED] = enabled
        }
    }

    suspend fun disconnectGoogleBackup() {
        context.moonPhasePrefs.edit {
            it[KEY_BACKUP_ENABLED] = false
            it.remove(KEY_GOOGLE_ACCOUNT_EMAIL)
            it.remove(KEY_DRIVE_FILE_ID)
            it.remove(KEY_BACKUP_PASSPHRASE_CIPHER)
            it.remove(KEY_PROFILE_GOOGLE_PHOTO_URL)
            it.remove(KEY_PROFILE_GOOGLE_PHOTO_AT)
            it[KEY_PROFILE_USE_GOOGLE_PHOTO] = false
            it[KEY_LAST_BACKUP_STATUS] = "Disconnected"
        }
    }

    suspend fun setBackupFrequency(frequency: BackupFrequency) {
        context.moonPhasePrefs.edit { it[KEY_BACKUP_FREQUENCY] = frequency.name }
    }

    suspend fun setBackupWifiOnly(wifiOnly: Boolean) {
        context.moonPhasePrefs.edit { it[KEY_BACKUP_WIFI_ONLY] = wifiOnly }
    }

    suspend fun saveWrappedBackupPassphrase(cipherBase64: String) {
        context.moonPhasePrefs.edit { it[KEY_BACKUP_PASSPHRASE_CIPHER] = cipherBase64 }
    }

    suspend fun clearBackupPassphrase() {
        context.moonPhasePrefs.edit { it.remove(KEY_BACKUP_PASSPHRASE_CIPHER) }
    }

    suspend fun recordBackupSuccess(fileId: String, timestampMillis: Long, entryCount: Int) {
        context.moonPhasePrefs.edit {
            it[KEY_DRIVE_FILE_ID] = fileId
            it[KEY_LAST_BACKUP_AT] = timestampMillis
            it[KEY_LAST_BACKUP_COUNT] = entryCount
            it[KEY_LAST_BACKUP_STATUS] = "Backed up securely"
        }
    }

    suspend fun recordBackupStatus(status: String) {
        context.moonPhasePrefs.edit { it[KEY_LAST_BACKUP_STATUS] = status }
    }

    suspend fun setDismissedRemoteBackupMillis(timestampMillis: Long) {
        context.moonPhasePrefs.edit { it[KEY_DISMISSED_REMOTE_BACKUP_AT] = timestampMillis }
    }

    suspend fun clearAll() {
        context.moonPhasePrefs.edit { it.clear() }
    }

    companion object {
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_PROFILE_AGE = intPreferencesKey("profile_age_years")
        private val KEY_PROFILE_DOB = stringPreferencesKey("profile_dob_iso")
        private val KEY_PROFILE_HEIGHT_CM = floatPreferencesKey("profile_height_cm")
        private val KEY_PROFILE_WEIGHT_KG = floatPreferencesKey("profile_weight_kg")
        private val KEY_PROFILE_BLOOD_GROUP = stringPreferencesKey("profile_blood_group")
        private val KEY_PROFILE_WATER_GOAL = intPreferencesKey("profile_water_goal")
        private val KEY_PROFILE_MEDICAL_NOTES = stringPreferencesKey("profile_medical_notes")
        private val KEY_PROFILE_USE_GOOGLE_PHOTO = booleanPreferencesKey("profile_use_google_photo")
        private val KEY_PROFILE_GOOGLE_PHOTO_URL = stringPreferencesKey("profile_google_photo_url")
        private val KEY_PROFILE_CUSTOM_PHOTO_AT = longPreferencesKey("profile_custom_photo_at")
        private val KEY_PROFILE_GOOGLE_PHOTO_AT = longPreferencesKey("profile_google_photo_at")
        private val KEY_DEFAULT_CYCLE = intPreferencesKey("default_cycle_length")
        private val KEY_DEFAULT_PERIOD = intPreferencesKey("default_period_length")
        private val KEY_LUTEAL_PHASE = intPreferencesKey("luteal_phase_length")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_SEASON_PREF = stringPreferencesKey("india_season_pref")
        private val KEY_INDIA_REGION = stringPreferencesKey("india_region")
        private val KEY_LOCATION_PROMPT_SHOWN = booleanPreferencesKey("location_prompt_shown")
        private val KEY_DISCREET_HEADER = booleanPreferencesKey("discreet_header")
        private val KEY_SCREENSHOT_PROTECT = booleanPreferencesKey("screenshot_protection")
        private val KEY_AUTO_LOCK = booleanPreferencesKey("auto_lock_bg")
        private val KEY_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        private val KEY_PIN_SALT = stringPreferencesKey("vault_pin_salt")
        private val KEY_GOOGLE_ACCOUNT_EMAIL = stringPreferencesKey("google_account_email")
        private val KEY_BACKUP_ENABLED = booleanPreferencesKey("google_backup_enabled")
        private val KEY_BACKUP_FREQUENCY = stringPreferencesKey("google_backup_frequency")
        private val KEY_BACKUP_WIFI_ONLY = booleanPreferencesKey("google_backup_wifi_only")
        private val KEY_BACKUP_PASSPHRASE_CIPHER = stringPreferencesKey("google_backup_passphrase_cipher")
        private val KEY_DRIVE_FILE_ID = stringPreferencesKey("google_drive_file_id")
        private val KEY_LAST_BACKUP_AT = longPreferencesKey("google_last_backup_at")
        private val KEY_LAST_BACKUP_COUNT = intPreferencesKey("google_last_backup_count")
        private val KEY_LAST_BACKUP_STATUS = stringPreferencesKey("google_last_backup_status")
        private val KEY_DISMISSED_REMOTE_BACKUP_AT = longPreferencesKey("dismissed_remote_backup_at")
    }
}
