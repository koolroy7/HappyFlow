package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CycleConfig
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.moonPhasePrefs: DataStore<Preferences> by preferencesDataStore(
    name = "moonphase_settings"
)

data class AppPreferences(
    val onboardingCompleted: Boolean = false,
    val cycleConfig: CycleConfig = CycleConfig(),
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val discreetHeader: Boolean = false,
    val screenshotProtection: Boolean = false,
    val autoLockOnBackground: Boolean = true,
    val pinHash: String = "",
    val pinSalt: String = ""
) {
    val isPinEnabled: Boolean get() = pinHash.isNotBlank() && pinSalt.isNotBlank()
}

class PreferencesStore(private val context: Context) {

    val preferences: Flow<AppPreferences> = context.moonPhasePrefs.data.map { prefs ->
        val themeStr = prefs[KEY_THEME_MODE] ?: AppThemeMode.SYSTEM.name
        val theme = AppThemeMode.entries.firstOrNull { it.name == themeStr } ?: AppThemeMode.SYSTEM
        AppPreferences(
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            cycleConfig = CycleConfig(
                defaultCycleLength = (prefs[KEY_DEFAULT_CYCLE] ?: 28).coerceIn(21, 45),
                defaultPeriodLength = (prefs[KEY_DEFAULT_PERIOD] ?: 5).coerceIn(2, 10),
                lutealPhaseLength = (prefs[KEY_LUTEAL_PHASE] ?: 14).coerceIn(10, 16)
            ),
            themeMode = theme,
            discreetHeader = prefs[KEY_DISCREET_HEADER] ?: false,
            screenshotProtection = prefs[KEY_SCREENSHOT_PROTECT] ?: false,
            autoLockOnBackground = prefs[KEY_AUTO_LOCK] ?: true,
            pinHash = prefs[KEY_PIN_HASH] ?: "",
            pinSalt = prefs[KEY_PIN_SALT] ?: ""
        )
    }

    suspend fun completeOnboarding(cycleConfig: CycleConfig) {
        context.moonPhasePrefs.edit {
            it[KEY_ONBOARDING_DONE] = true
            it[KEY_DEFAULT_CYCLE] = cycleConfig.defaultCycleLength.coerceIn(21, 45)
            it[KEY_DEFAULT_PERIOD] = cycleConfig.defaultPeriodLength.coerceIn(2, 10)
            it[KEY_LUTEAL_PHASE] = cycleConfig.lutealPhaseLength.coerceIn(10, 16)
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

    suspend fun clearAll() {
        context.moonPhasePrefs.edit { it.clear() }
    }

    companion object {
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_DEFAULT_CYCLE = intPreferencesKey("default_cycle_length")
        private val KEY_DEFAULT_PERIOD = intPreferencesKey("default_period_length")
        private val KEY_LUTEAL_PHASE = intPreferencesKey("luteal_phase_length")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_DISCREET_HEADER = booleanPreferencesKey("discreet_header")
        private val KEY_SCREENSHOT_PROTECT = booleanPreferencesKey("screenshot_protection")
        private val KEY_AUTO_LOCK = booleanPreferencesKey("auto_lock_bg")
        private val KEY_PIN_HASH = stringPreferencesKey("vault_pin_hash")
        private val KEY_PIN_SALT = stringPreferencesKey("vault_pin_salt")
    }
}
