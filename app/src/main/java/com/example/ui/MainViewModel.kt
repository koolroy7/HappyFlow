package com.example.ui

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.backup.BackupCrypto
import com.example.backup.BackupFrequency
import com.example.backup.BackupScheduler
import com.example.backup.DriveAuthOutcome
import com.example.backup.GoogleDriveBackupClient
import com.example.backup.RestorePromptState
import com.example.data.AppPreferences
import com.example.data.CycleRepository
import com.example.data.PreferencesStore
import com.example.data.ProfilePhotoStore
import com.example.data.db.MoonPhaseDatabase
import com.example.domain.CycleConfig
import com.example.domain.CycleDate
import com.example.domain.CyclePredictionEngine
import com.example.domain.CyclePredictionResult
import com.example.domain.DailyLog
import com.example.domain.FlowLevel
import com.example.domain.IndianSeason
import com.example.domain.IndianSeasonEngine
import com.example.domain.SeasonPreference
import com.example.domain.UserProfile
import com.example.location.RegionLocationHelper
import com.example.security.CryptoManager
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

enum class MoonPhaseTab { TODAY, CALENDAR, INSIGHTS, PROFILE, PRIVACY }

enum class PendingDriveAction { CONNECT_AND_CHECK, BACKUP_NOW, CHECK_RESTORE }

@Immutable
data class MainUiState(
    val isReady: Boolean = false,
    val isLocked: Boolean = false,
    val pinError: String? = null,
    val showSetupScreen: Boolean = false,
    val preferences: AppPreferences = AppPreferences(),
    val prediction: CyclePredictionResult = CyclePredictionEngine.analyze(emptyList()),
    val totalSavedDays: Int = 0,
    val selectedTab: MoonPhaseTab = MoonPhaseTab.TODAY,
    val selectedDate: CycleDate = CycleDate.today(),
    val visibleMonth: CycleDate = CycleDate.today().firstOfMonth(),
    val editorDate: CycleDate? = null,
    val statusMessage: String? = null,
    val isBackupBusy: Boolean = false,
    val restorePrompt: RestorePromptState? = null,
    val pendingConsentIntent: PendingIntent? = null,
    val showPassphraseDialog: Boolean = false,
    val showGoogleSetupDialog: Boolean = false,
    val showStartupGooglePrompt: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val crypto = CryptoManager()
    private val prefsStore = PreferencesStore(application)
    private val database = MoonPhaseDatabase.getInstance(application)
    private val repository = CycleRepository(database.dailyLogDao(), crypto, prefsStore)
    private val driveClient = GoogleDriveBackupClient(application)

    private val _today = MutableStateFlow(CycleDate.today())
    private val _selectedTab = MutableStateFlow(MoonPhaseTab.TODAY)
    private val _selectedDate = MutableStateFlow(CycleDate.today())
    private val _visibleMonth = MutableStateFlow(CycleDate.today().firstOfMonth())
    private val _editorDate = MutableStateFlow<CycleDate?>(null)
    private val _showSetupScreen = MutableStateFlow(false)
    private val _isLocked = MutableStateFlow<Boolean?>(null)
    private val _pinError = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _isBackupBusy = MutableStateFlow(false)
    private val _restorePrompt = MutableStateFlow<RestorePromptState?>(null)
    private val _pendingConsentIntent = MutableStateFlow<PendingIntent?>(null)
    private val _showPassphraseDialog = MutableStateFlow(false)
    private val _showGoogleSetupDialog = MutableStateFlow(false)
    private val _showStartupGooglePrompt = MutableStateFlow(false)

    private var pendingDriveAction: PendingDriveAction = PendingDriveAction.CONNECT_AND_CHECK
    private var autoCheckCompletedThisSession = false
    private var startupPromptShownThisSession = false
    private var suppressAutoLockForAuth = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val prefs = withTimeoutOrNull(2_500L) {
                    prefsStore.preferences.first()
                } ?: return@runCatching
                BackupScheduler.syncSchedule(
                    context = getApplication(),
                    enabled = prefs.backupEnabled,
                    hasPassphrase = prefs.hasBackupPassphrase,
                    frequency = prefs.backupFrequency,
                    wifiOnly = prefs.backupWifiOnly
                )
            }
        }
    }

    private val safePrefsFlow: Flow<AppPreferences> = flow {
        val initial = runCatching {
            withTimeoutOrNull(2_500L) { prefsStore.preferences.first() }
        }.getOrNull() ?: AppPreferences()
        emit(initial)
        emitAll(prefsStore.preferences.catch { emit(initial) })
    }.distinctUntilChanged()

    private val fastLogsFlow: Flow<List<DailyLog>> = repository.logsFlow
        .onStart { emit(emptyList()) }
        .catch { emit(emptyList()) }

    val uiState: StateFlow<MainUiState> = combine(
        safePrefsFlow,
        fastLogsFlow,
        _today,
        combine(
            _selectedTab,
            _selectedDate,
            _visibleMonth,
            _editorDate,
            _showSetupScreen
        ) { tab, selDate, visMonth, editDate, showSetup ->
            NavSlice(tab, selDate, visMonth, editDate, showSetup)
        },
        combine(
            _isLocked,
            _pinError,
            _statusMessage,
            _showStartupGooglePrompt,
            combine(
                _isBackupBusy,
                _restorePrompt,
                _pendingConsentIntent,
                _showPassphraseDialog,
                _showGoogleSetupDialog
            ) { busy, prompt, intent, showPass, showGoogleSetup ->
                BackupSlice(busy, prompt, intent, showPass, showGoogleSetup)
            }
        ) { locked, err, msg, showStartupPrompt, backup ->
            SecurityAndBackupSlice(locked, err, msg, showStartupPrompt, backup)
        }
    ) { prefs, logs, today, nav, sec ->
        val effectiveLocked = if (!prefs.isPinEnabled) {
            false
        } else {
            sec.locked ?: true
        }

        val prediction = runCatching {
            CyclePredictionEngine.analyze(
                logs = logs,
                config = prefs.cycleConfig,
                today = today
            )
        }.getOrElse {
            CyclePredictionEngine.analyze(emptyList(), prefs.cycleConfig, today)
        }
        MainUiState(
            isReady = true,
            isLocked = effectiveLocked,
            pinError = sec.pinError,
            showSetupScreen = nav.showSetupScreen,
            preferences = prefs,
            prediction = prediction,
            totalSavedDays = logs.size,
            selectedTab = nav.tab,
            selectedDate = nav.selectedDate,
            visibleMonth = nav.visibleMonth,
            editorDate = nav.editorDate,
            statusMessage = sec.statusMessage,
            isBackupBusy = sec.backup.isBusy,
            restorePrompt = sec.backup.restorePrompt,
            pendingConsentIntent = sec.backup.consentIntent,
            showPassphraseDialog = sec.backup.showPassphraseDialog,
            showGoogleSetupDialog = sec.backup.showGoogleSetupDialog,
            showStartupGooglePrompt = sec.showStartupGooglePrompt
        )
    }
        .catch { emit(MainUiState(isReady = true)) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MainUiState()
        )

    fun openOnboardingSetup() {
        _showSetupScreen.value = true
    }

    fun backToWelcome() {
        _showSetupScreen.value = false
    }

    fun refreshToday() {
        val now = CycleDate.today()
        val previous = _today.value
        if (now != previous) {
            _today.value = now
            if (_selectedDate.value == previous) {
                _selectedDate.value = now
                _visibleMonth.value = now.firstOfMonth()
            }
        }
    }

    fun checkForRemoteBackupOnStartup() {
        if (autoCheckCompletedThisSession) return
        val prefs = uiState.value.preferences
        if (!prefs.backupEnabled) return
        autoCheckCompletedThisSession = true
        viewModelScope.launch {
            when (val auth = driveClient.authorize()) {
                is DriveAuthOutcome.Authorized -> {
                    checkDriveForBackup(
                        accessToken = auth.accessToken,
                        accountEmail = auth.accountEmail,
                        alwaysPrompt = false
                    )
                }
                else -> Unit // Avoid popping consent unexpectedly on cold launch
            }
        }
    }

    fun selectTab(tab: MoonPhaseTab) {
        _selectedTab.value = tab
    }

    fun selectDate(date: CycleDate) {
        _selectedDate.value = date
        if (date.year != _visibleMonth.value.year || date.month != _visibleMonth.value.month) {
            _visibleMonth.value = date.firstOfMonth()
        }
    }

    fun previousMonth() {
        _visibleMonth.update { it.plusMonths(-1) }
    }

    fun nextMonth() {
        _visibleMonth.update { it.plusMonths(1) }
    }

    fun jumpToToday() {
        val today = CycleDate.today()
        _today.value = today
        _selectedDate.value = today
        _visibleMonth.value = today.firstOfMonth()
    }

    fun openLogEditor(date: CycleDate) {
        _editorDate.value = date
    }

    fun closeLogEditor() {
        _editorDate.value = null
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearPendingConsentIntent() {
        _pendingConsentIntent.value = null
    }

    fun openPassphraseDialog() {
        _showPassphraseDialog.value = true
    }

    fun closePassphraseDialog() {
        _showPassphraseDialog.value = false
    }

    fun closeGoogleSetupDialog() {
        _showGoogleSetupDialog.value = false
    }

    fun useLocalEncryptedBackupFromSetup() {
        _showGoogleSetupDialog.value = false
        _showPassphraseDialog.value = true
    }

    fun markLaunchingGoogleConsent() {
        suppressAutoLockForAuth = true
    }

    fun markLaunchingExternalPicker() {
        suppressAutoLockForAuth = true
    }

    fun clearExternalPickerSuppression() {
        suppressAutoLockForAuth = false
    }

    fun onGoogleConsentCancelled() {
        suppressAutoLockForAuth = false
        _isBackupBusy.value = false
        _statusMessage.value = "Google sign-in cancelled"
    }

    fun maybePromptGoogleLoginOnLaunch() {
        if (startupPromptShownThisSession) return
        val prefs = uiState.value.preferences
        if (prefs.backupEnabled) return
        startupPromptShownThisSession = true
        _showStartupGooglePrompt.value = true
    }

    fun dismissStartupGooglePrompt() {
        _showStartupGooglePrompt.value = false
    }

    fun acceptStartupGooglePrompt() {
        _showStartupGooglePrompt.value = false
        connectGoogleBackup()
    }

    fun saveProfile(profile: UserProfile) {
        if (profile.name.trim().isEmpty()) {
            _statusMessage.value = "Name is mandatory"
            return
        }
        viewModelScope.launch {
            prefsStore.updateProfile(profile)
            _statusMessage.value = "Profile saved"
            triggerOnChangeBackup()
        }
    }

    fun saveCustomPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val updatedAt = ProfilePhotoStore.saveCustomPhotoFromUri(getApplication(), uri)
                prefsStore.setCustomPhotoUpdatedAt(updatedAt)
            }.onSuccess {
                _statusMessage.value = "Profile photo updated"
            }.onFailure {
                _statusMessage.value = "Could not load selected photo"
            }
        }
    }

    fun setUseGooglePhoto(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setUseGooglePhoto(enabled)
            if (enabled) {
                val prefs = prefsStore.preferences.first()
                if (prefs.profile.googlePhotoUrl.isNotBlank()) {
                    val cached = ProfilePhotoStore.downloadGooglePhoto(getApplication(), prefs.profile.googlePhotoUrl) ?: 0L
                    prefsStore.setGooglePhotoInfo(prefs.profile.googlePhotoUrl, cached)
                }
                _statusMessage.value = "Using Google profile picture"
            } else {
                _statusMessage.value = "Switched off Google profile picture"
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            ProfilePhotoStore.deleteCustomPhoto(getApplication())
            prefsStore.setCustomPhotoUpdatedAt(0L)
            prefsStore.setUseGooglePhoto(false)
            _statusMessage.value = "Profile photo removed"
        }
    }

    fun completeOnboarding(
        displayName: String,
        lastPeriodStart: CycleDate?,
        cycleLength: Int,
        periodLength: Int,
        lutealLength: Int
    ) {
        val cleanedName = displayName.trim()
        if (cleanedName.isEmpty()) {
            _statusMessage.value = "Please enter your name to continue"
            return
        }
        viewModelScope.launch {
            val config = CycleConfig(
                defaultCycleLength = cycleLength.coerceIn(21, 45),
                defaultPeriodLength = periodLength.coerceIn(2, 10),
                lutealPhaseLength = lutealLength.coerceIn(10, 16)
            )
            prefsStore.completeOnboarding(config, cleanedName)
            if (lastPeriodStart != null) {
                repository.savePeriodStart(lastPeriodStart, config.defaultPeriodLength)
                triggerOnChangeBackup()
            }
            _showSetupScreen.value = false
            _statusMessage.value = "Welcome to Happy Flow, $cleanedName"
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            prefsStore.setDisplayName(name)
            _statusMessage.value = "Greeting updated"
            triggerOnChangeBackup()
        }
    }

    fun saveLog(log: DailyLog) {
        viewModelScope.launch {
            repository.saveLog(log)
            _editorDate.value = null
            _statusMessage.value = if (log.hasContent) "Saved privately" else "Entry cleared"
            triggerOnChangeBackup()
        }
    }

    fun deleteLog(date: CycleDate) {
        viewModelScope.launch {
            repository.deleteLog(date)
            _editorDate.value = null
            _statusMessage.value = "Entry removed"
            triggerOnChangeBackup()
        }
    }

    fun incrementWater(date: CycleDate = _today.value) {
        viewModelScope.launch {
            val current = uiState.value.prediction.logsByDate[date]?.waterGlasses ?: 0
            if (current >= 20) {
                _statusMessage.value = "Daily hydration cap reached"
                return@launch
            }
            repository.incrementWater(date, delta = 1)
            val next = current + 1
            _statusMessage.value = "$next cup${if (next == 1) "" else "s"} of water logged"
            triggerOnChangeBackup()
        }
    }

    fun togglePeriodForDate(date: CycleDate) {
        viewModelScope.launch {
            val wasPeriod = uiState.value.prediction.logsByDate[date]?.flow?.isPeriodBleeding == true
            if (wasPeriod) {
                repository.togglePeriodDay(date, FlowLevel.MEDIUM)
                _statusMessage.value = "Period day removed for ${date.formatMonthDay()}"
            } else {
                val periodLen = uiState.value.preferences.cycleConfig.defaultPeriodLength
                repository.savePeriodStart(date, periodLen)
                _statusMessage.value = "Marked $periodLen period days from ${date.formatMonthDay()}"
            }
            triggerOnChangeBackup()
        }
    }

    fun logQuickPeriodStart(date: CycleDate = _today.value) {
        viewModelScope.launch {
            val periodLen = uiState.value.preferences.cycleConfig.defaultPeriodLength
            repository.savePeriodStart(date, periodLen)
            _statusMessage.value = "Marked $periodLen period days from ${date.formatMonthDay()}"
            triggerOnChangeBackup()
        }
    }

    fun updateCycleConfig(cycleLength: Int, periodLength: Int, lutealLength: Int) {
        val next = CycleConfig(
            defaultCycleLength = cycleLength.coerceIn(21, 45),
            defaultPeriodLength = periodLength.coerceIn(2, 10),
            lutealPhaseLength = lutealLength.coerceIn(10, 16)
        )
        if (next == uiState.value.preferences.cycleConfig) return
        viewModelScope.launch {
            prefsStore.updateCycleConfig(next)
            _statusMessage.value = "Cycle defaults updated"
            triggerOnChangeBackup()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun setSeasonPreference(preference: SeasonPreference) {
        viewModelScope.launch {
            prefsStore.setSeasonPreference(preference)
            val label = if (preference == SeasonPreference.AUTO) {
                val region = prefsStore.preferences.first().indiaRegion
                val season = IndianSeasonEngine.detectSeason(CycleDate.today().month, region)
                "Season theme: Auto (${season.label} • ${region.label})"
            } else {
                "Season theme: ${preference.label}"
            }
            _statusMessage.value = label
        }
    }

    fun refreshIndiaRegionFromLocation(showFeedback: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val detected = RegionLocationHelper.detectRegion(getApplication())
            if (detected != null) {
                prefsStore.setIndiaRegion(detected)
                if (showFeedback) {
                    val season = IndianSeasonEngine.detectSeason(CycleDate.today().month, detected)
                    _statusMessage.value = "Region set to ${detected.label} • ${season.label}"
                }
            } else if (showFeedback) {
                _statusMessage.value = "Using India's seasonal calendar"
            }
        }
    }

    fun markLocationPromptShown() {
        viewModelScope.launch { prefsStore.setLocationPromptShown(true) }
    }

    fun setDiscreetHeader(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDiscreetHeader(enabled) }
    }

    fun setScreenshotProtection(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setScreenshotProtection(enabled) }
    }

    fun setAutoLock(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setAutoLock(enabled) }
    }

    fun setPin(newPin: String) {
        viewModelScope.launch(Dispatchers.Default) {
            val salt = crypto.generateSaltBase64()
            val hash = crypto.hashPin(newPin, salt)
            prefsStore.savePinCredentials(hash, salt)
            _isLocked.value = false
            _pinError.value = null
            _statusMessage.value = "Privacy PIN enabled"
        }
    }

    fun removePin() {
        viewModelScope.launch {
            prefsStore.clearPinCredentials()
            _isLocked.value = false
            _pinError.value = null
            _statusMessage.value = "Privacy PIN removed"
        }
    }

    fun lockNow() {
        if (uiState.value.preferences.isPinEnabled) {
            _isLocked.value = true
            _pinError.value = null
        }
    }

    fun onAppBackgrounded() {
        if (suppressAutoLockForAuth) return
        val prefs = uiState.value.preferences
        if (prefs.isPinEnabled && prefs.autoLockOnBackground) {
            _isLocked.value = true
            _pinError.value = null
        }
    }

    fun unlockWithPin(enteredPin: String) {
        val prefs = uiState.value.preferences
        viewModelScope.launch(Dispatchers.Default) {
            val valid = crypto.verifyPin(enteredPin, prefs.pinHash, prefs.pinSalt)
            if (valid) {
                _isLocked.value = false
                _pinError.value = null
            } else {
                _pinError.value = "Incorrect PIN. Try again."
            }
        }
    }

    fun clearPinError() {
        _pinError.value = null
    }

    // --- Encrypted Google Account Backup & Restore ---

    fun connectGoogleBackup() {
        startDriveAuthorization(PendingDriveAction.CONNECT_AND_CHECK)
    }

    fun checkGoogleRestoreNow() {
        startDriveAuthorization(PendingDriveAction.CHECK_RESTORE)
    }

    fun backUpToGoogleNow() {
        startDriveAuthorization(PendingDriveAction.BACKUP_NOW)
    }

    fun disconnectGoogleBackup() {
        viewModelScope.launch {
            prefsStore.disconnectGoogleBackup()
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = false,
                hasPassphrase = false,
                frequency = BackupFrequency.MANUAL,
                wifiOnly = true
            )
            _statusMessage.value = "Google backup disconnected"
        }
    }

    fun setBackupFrequency(frequency: BackupFrequency) {
        viewModelScope.launch {
            prefsStore.setBackupFrequency(frequency)
            val prefs = prefsStore.preferences.first()
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = prefs.backupEnabled,
                hasPassphrase = prefs.hasBackupPassphrase,
                frequency = frequency,
                wifiOnly = prefs.backupWifiOnly
            )
            _statusMessage.value = "Backup schedule: ${frequency.label}"
        }
    }

    fun setBackupWifiOnly(wifiOnly: Boolean) {
        viewModelScope.launch {
            prefsStore.setBackupWifiOnly(wifiOnly)
            val prefs = prefsStore.preferences.first()
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = prefs.backupEnabled,
                hasPassphrase = prefs.hasBackupPassphrase,
                frequency = prefs.backupFrequency,
                wifiOnly = wifiOnly
            )
        }
    }

    fun saveBackupPassphrase(passphrase: String) {
        _showPassphraseDialog.value = false
        viewModelScope.launch(Dispatchers.Default) {
            val wrapped = runCatching { crypto.encrypt(passphrase) }.getOrNull()
            if (wrapped.isNullOrBlank()) {
                _statusMessage.value = "Couldn't save your passphrase right now. Please try again."
                return@launch
            }
            prefsStore.saveWrappedBackupPassphrase(wrapped)
            val prefs = prefsStore.preferences.first()
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = prefs.backupEnabled,
                hasPassphrase = true,
                frequency = prefs.backupFrequency,
                wifiOnly = prefs.backupWifiOnly
            )
            if (prefs.backupEnabled) {
                _statusMessage.value = "Passphrase saved — backing up now..."
                startDriveAuthorization(PendingDriveAction.BACKUP_NOW)
            } else {
                _statusMessage.value = "Backup passphrase saved securely"
            }
        }
    }

    fun removeBackupPassphrase() {
        viewModelScope.launch {
            prefsStore.clearBackupPassphrase()
            val prefs = prefsStore.preferences.first()
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = prefs.backupEnabled,
                hasPassphrase = false,
                frequency = prefs.backupFrequency,
                wifiOnly = prefs.backupWifiOnly
            )
            _statusMessage.value = "Passphrase removed — backups will save directly to Google"
        }
    }

    private fun startDriveAuthorization(action: PendingDriveAction) {
        pendingDriveAction = action
        _isBackupBusy.value = true
        viewModelScope.launch {
            when (val outcome = driveClient.authorize()) {
                is DriveAuthOutcome.Authorized -> {
                    executeDriveAction(action, outcome.accessToken, outcome.accountEmail)
                }
                is DriveAuthOutcome.NeedsConsent -> {
                    _isBackupBusy.value = false
                    suppressAutoLockForAuth = true
                    _pendingConsentIntent.value = outcome.pendingIntent
                }
                is DriveAuthOutcome.NeedsConsoleSetup -> {
                    _isBackupBusy.value = false
                    prefsStore.recordBackupStatus("Google backup isn't available yet")
                    _showGoogleSetupDialog.value = true
                }
                is DriveAuthOutcome.Cancelled -> {
                    _isBackupBusy.value = false
                    _statusMessage.value = "Google sign-in cancelled"
                }
                is DriveAuthOutcome.Error -> {
                    _isBackupBusy.value = false
                    prefsStore.recordBackupStatus(outcome.message)
                    _statusMessage.value = outcome.message
                }
            }
        }
    }

    fun handleGoogleConsentResult(data: Intent?) {
        suppressAutoLockForAuth = false
        _isBackupBusy.value = true
        viewModelScope.launch {
            when (val outcome = driveClient.handleAuthorizationIntent(data)) {
                is DriveAuthOutcome.Authorized -> {
                    executeDriveAction(pendingDriveAction, outcome.accessToken, outcome.accountEmail)
                }
                is DriveAuthOutcome.NeedsConsent -> {
                    _isBackupBusy.value = false
                    suppressAutoLockForAuth = true
                    _pendingConsentIntent.value = outcome.pendingIntent
                }
                is DriveAuthOutcome.NeedsConsoleSetup -> {
                    _isBackupBusy.value = false
                    prefsStore.recordBackupStatus("Google backup isn't available yet")
                    _showGoogleSetupDialog.value = true
                }
                is DriveAuthOutcome.Cancelled -> {
                    _isBackupBusy.value = false
                    _statusMessage.value = "Google sign-in cancelled"
                }
                is DriveAuthOutcome.Error -> {
                    _isBackupBusy.value = false
                    _statusMessage.value = outcome.message
                }
            }
        }
    }

    private suspend fun executeDriveAction(
        action: PendingDriveAction,
        accessToken: String,
        accountEmail: String?
    ) {
        val userInfo = driveClient.fetchGoogleUserInfo(accessToken)
        val resolvedEmail = accountEmail?.takeIf { it.isNotBlank() } ?: userInfo?.email
        val label = resolvedEmail ?: "Google Account"
        prefsStore.setGoogleBackupConnected(label, enabled = true)

        val prefs = prefsStore.preferences.first()
        val googleName = userInfo?.displayName
        if (prefs.displayName.isBlank() && !googleName.isNullOrBlank()) {
            prefsStore.setDisplayName(googleName)
        }
        val photoUrl = userInfo?.photoUrl
        if (!photoUrl.isNullOrBlank()) {
            val cachedAt = ProfilePhotoStore.downloadGooglePhoto(getApplication(), photoUrl) ?: 0L
            prefsStore.setGooglePhotoInfo(photoUrl, cachedAt)
        }

        when (action) {
            PendingDriveAction.CONNECT_AND_CHECK -> {
                val result = checkDriveForBackup(accessToken, label, alwaysPrompt = true)
                _isBackupBusy.value = false
                when (result) {
                    DriveCheckOutcome.Found -> Unit
                    is DriveCheckOutcome.Error -> _statusMessage.value = result.message
                    DriveCheckOutcome.NotFound -> {
                        val currentPrefs = prefsStore.preferences.first()
                        if (!currentPrefs.hasBackupPassphrase) {
                            _showPassphraseDialog.value = true
                            _statusMessage.value = "Connected to $label — set a passphrase to protect backups"
                        } else {
                            _statusMessage.value = "Connected to $label"
                        }
                    }
                }
            }

            PendingDriveAction.CHECK_RESTORE -> {
                val result = checkDriveForBackup(accessToken, label, alwaysPrompt = true)
                _isBackupBusy.value = false
                when (result) {
                    DriveCheckOutcome.Found -> Unit
                    DriveCheckOutcome.NotFound -> {
                        _statusMessage.value = "No backup found on $label yet — tap Back Up to save your data"
                    }
                    is DriveCheckOutcome.Error -> {
                        _statusMessage.value = result.message
                    }
                }
            }

            PendingDriveAction.BACKUP_NOW -> {
                uploadBackupNow(accessToken, label)
                _isBackupBusy.value = false
            }
        }
    }

    private sealed interface DriveCheckOutcome {
        data object Found : DriveCheckOutcome
        data object NotFound : DriveCheckOutcome
        data class Error(val message: String) : DriveCheckOutcome
    }

    private suspend fun checkDriveForBackup(
        accessToken: String,
        accountEmail: String?,
        alwaysPrompt: Boolean
    ): DriveCheckOutcome {
        return runCatching {
            val remote = driveClient.findLatestBackup(accessToken)
                ?: return DriveCheckOutcome.NotFound
            val prefs = prefsStore.preferences.first()
            if (!alwaysPrompt) {
                val isNewerThanLocal = remote.modifiedAtMillis > prefs.lastBackupAtMillis + 5_000L
                val notDismissed = remote.modifiedAtMillis > prefs.dismissedRemoteBackupMillis
                if (!isNewerThanLocal || !notDismissed) return DriveCheckOutcome.NotFound
            }
            val envelopeJson = driveClient.downloadBackup(accessToken, remote.fileId)
            val cleaned = envelopeJson.trimStart('\uFEFF').trim()
            val meta = BackupCrypto.peekMetadata(cleaned)
            val sourceLabel = accountEmail?.takeIf { it.isNotBlank() } ?: "your Google Account"
            if (meta != null) {
                _restorePrompt.value = RestorePromptState(
                    sourceLabel = sourceLabel,
                    encryptedEnvelopeJson = cleaned,
                    createdAtMillis = meta.createdAtMillis.takeIf { it > 0L } ?: remote.modifiedAtMillis,
                    entryCount = meta.entryCount,
                    remoteFileId = remote.fileId,
                    remoteModifiedAtMillis = remote.modifiedAtMillis,
                    needsPassphrase = !prefs.hasBackupPassphrase,
                    isEncrypted = true
                )
                return DriveCheckOutcome.Found
            }
            val plainMeta = runCatching {
                val root = org.json.JSONObject(cleaned)
                val logs = root.optJSONArray("logs") ?: return@runCatching null
                root.optLong("exportedAtMillis", 0L).coerceAtLeast(0L) to logs.length()
            }.getOrNull() ?: throw IllegalArgumentException("This backup file can't be read right now.")
            _restorePrompt.value = RestorePromptState(
                sourceLabel = sourceLabel,
                encryptedEnvelopeJson = cleaned,
                createdAtMillis = plainMeta.first.takeIf { it > 0L } ?: remote.modifiedAtMillis,
                entryCount = plainMeta.second,
                remoteFileId = remote.fileId,
                remoteModifiedAtMillis = remote.modifiedAtMillis,
                needsPassphrase = false,
                isEncrypted = false
            )
            DriveCheckOutcome.Found
        }.getOrElse { err ->
            val msg = err.localizedMessage?.takeIf {
                it.contains("reconnect", ignoreCase = true) ||
                    it.contains("isn't ready", ignoreCase = true) ||
                    it.contains("busy", ignoreCase = true) ||
                    it.contains("can't be read", ignoreCase = true)
            } ?: "Couldn't check your Google backup right now. Please try again."
            DriveCheckOutcome.Error(msg)
        }
    }

    private suspend fun uploadBackupNow(
        accessToken: String,
        accountEmail: String?,
        connectedBanner: String? = null
    ) {
        val prefs = prefsStore.preferences.first()
        val passphrase: String? = if (prefs.hasBackupPassphrase) {
            val decrypted = crypto.decrypt(prefs.wrappedBackupPassphrase)
            if (decrypted.isNullOrBlank()) {
                val msg = "Couldn't unlock your saved passphrase. Tap Change or Remove Passphrase."
                prefsStore.recordBackupStatus(msg)
                _statusMessage.value = msg
                return
            }
            decrypted
        } else {
            null
        }
        runCatching {
            val (payloadJson, count) = if (passphrase != null) {
                repository.exportEncryptedBackup(
                    config = prefs.cycleConfig,
                    displayName = prefs.displayName,
                    passphrase = passphrase,
                    profile = prefs.profile
                )
            } else {
                repository.exportJsonWithCount(
                    config = prefs.cycleConfig,
                    displayName = prefs.displayName,
                    profile = prefs.profile
                )
            }
            val remote = driveClient.uploadBackup(
                accessToken = accessToken,
                encryptedEnvelopeJson = payloadJson,
                existingFileId = prefs.driveBackupFileId.takeIf { it.isNotBlank() }
            )
            if (!accountEmail.isNullOrBlank()) {
                prefsStore.setGoogleBackupConnected(accountEmail, enabled = true)
            }
            prefsStore.recordBackupSuccess(remote.fileId, remote.modifiedAtMillis, count)
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = true,
                hasPassphrase = passphrase != null,
                frequency = prefs.backupFrequency,
                wifiOnly = prefs.backupWifiOnly
            )
            count
        }.onSuccess { count ->
            val dayWord = if (count == 1) "day" else "days"
            _statusMessage.value = if (connectedBanner != null) {
                "$connectedBanner — backed up $count $dayWord"
            } else {
                "Backup updated ($count $dayWord)"
            }
        }.onFailure { err ->
            val msg = err.localizedMessage?.takeIf {
                it.contains("reconnect", ignoreCase = true) ||
                    it.contains("isn't ready", ignoreCase = true) ||
                    it.contains("busy", ignoreCase = true) ||
                    it.contains("found", ignoreCase = true)
            } ?: "Couldn't update your Google backup right now"
            prefsStore.recordBackupStatus(msg)
            _statusMessage.value = msg
        }
    }

    fun confirmRestore(enteredPassphrase: String?) {
        val prompt = _restorePrompt.value ?: return
        _restorePrompt.value = prompt.copy(isRestoring = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.Default) {
            val prefs = prefsStore.preferences.first()

            if (!prompt.isEncrypted) {
                runCatching {
                    val count = repository.importJson(prompt.encryptedEnvelopeJson)
                    if (!prefs.onboardingCompleted) {
                        val updated = prefsStore.preferences.first()
                        prefsStore.completeOnboarding(updated.cycleConfig, updated.displayName)
                    }
                    if (prompt.remoteFileId != null) {
                        prefsStore.recordBackupSuccess(
                            fileId = prompt.remoteFileId,
                            timestampMillis = prompt.remoteModifiedAtMillis.takeIf { it > 0L } ?: prompt.createdAtMillis,
                            entryCount = count
                        )
                    }
                    count
                }.onSuccess { count ->
                    _restorePrompt.value = null
                    _showSetupScreen.value = false
                    _statusMessage.value = when (count) {
                        0 -> "Restored profile and settings"
                        1 -> "Restored 1 entry"
                        else -> "Restored $count entries"
                    }
                }.onFailure {
                    _restorePrompt.value = prompt.copy(
                        isRestoring = false,
                        errorMessage = "This backup file can't be opened."
                    )
                }
                return@launch
            }

            val passphrase = enteredPassphrase?.takeIf { it.isNotEmpty() }
                ?: crypto.decrypt(prefs.wrappedBackupPassphrase)

            if (passphrase.isNullOrEmpty()) {
                _restorePrompt.value = prompt.copy(
                    isRestoring = false,
                    needsPassphrase = true,
                    errorMessage = "Enter your backup passphrase to unlock."
                )
                return@launch
            }

            runCatching {
                val plaintext = BackupCrypto.decryptBackup(prompt.encryptedEnvelopeJson, passphrase)
                val count = repository.importJson(plaintext)
                if (enteredPassphrase != null && enteredPassphrase.length >= BackupCrypto.MIN_PASSPHRASE_LENGTH) {
                    prefsStore.saveWrappedBackupPassphrase(crypto.encrypt(enteredPassphrase))
                }
                if (!prefs.onboardingCompleted) {
                    val updated = prefsStore.preferences.first()
                    prefsStore.completeOnboarding(updated.cycleConfig, updated.displayName)
                }
                if (prompt.remoteFileId != null) {
                    prefsStore.recordBackupSuccess(
                        fileId = prompt.remoteFileId,
                        timestampMillis = prompt.remoteModifiedAtMillis.takeIf { it > 0L } ?: prompt.createdAtMillis,
                        entryCount = count
                    )
                }
                count
            }.onSuccess { count ->
                _restorePrompt.value = null
                _showSetupScreen.value = false
                _statusMessage.value = when (count) {
                    0 -> "Restored profile and settings"
                    1 -> "Restored 1 entry"
                    else -> "Restored $count entries"
                }
            }.onFailure {
                _restorePrompt.value = prompt.copy(
                    isRestoring = false,
                    needsPassphrase = true,
                    errorMessage = "Incorrect passphrase or this backup file can't be opened."
                )
            }
        }
    }

    fun skipRestorePrompt() {
        val prompt = _restorePrompt.value ?: return
        _restorePrompt.value = null
        if (prompt.remoteModifiedAtMillis > 0L) {
            viewModelScope.launch {
                prefsStore.setDismissedRemoteBackupMillis(prompt.remoteModifiedAtMillis)
            }
        }
        _statusMessage.value = "Kept current device data"
    }

    private fun triggerOnChangeBackup() {
        viewModelScope.launch {
            val prefs = prefsStore.preferences.first()
            BackupScheduler.enqueueDebouncedSync(
                context = getApplication(),
                enabled = prefs.backupEnabled,
                hasPassphrase = prefs.hasBackupPassphrase,
                frequency = prefs.backupFrequency,
                wifiOnly = prefs.backupWifiOnly
            )
        }
    }

    // --- Local Backup Export & Import (Supports Encrypted & Legacy Plaintext JSON) ---

    suspend fun buildLocalBackupExport(): Pair<String, Boolean> {
        val prefs = uiState.value.preferences
        val passphrase = if (prefs.hasBackupPassphrase) {
            crypto.decrypt(prefs.wrappedBackupPassphrase)
        } else null
        return if (!passphrase.isNullOrEmpty()) {
            repository.exportEncryptedBackup(prefs.cycleConfig, prefs.displayName, passphrase, prefs.profile).first to true
        } else {
            repository.exportJson(prefs.cycleConfig, prefs.displayName, prefs.profile) to false
        }
    }

    suspend fun buildExportJson(): String {
        val prefs = uiState.value.preferences
        return repository.exportJson(prefs.cycleConfig, prefs.displayName, prefs.profile)
    }

    suspend fun buildEncryptedExportJson(passphrase: String): String {
        val prefs = uiState.value.preferences
        return repository.exportEncryptedBackup(prefs.cycleConfig, prefs.displayName, passphrase, prefs.profile).first
    }

    fun importBackupJson(rawText: String, sourceLabel: String = "your local backup file") {
        val cleaned = rawText.trimStart('\uFEFF').trim()
        val meta = BackupCrypto.peekMetadata(cleaned)
        if (meta != null) {
            _restorePrompt.value = RestorePromptState(
                sourceLabel = sourceLabel,
                encryptedEnvelopeJson = cleaned,
                createdAtMillis = meta.createdAtMillis,
                entryCount = meta.entryCount,
                needsPassphrase = true,
                isEncrypted = true
            )
            return
        }
        val plainMeta = runCatching {
            val root = org.json.JSONObject(cleaned)
            val logs = root.optJSONArray("logs") ?: return@runCatching null
            val createdAt = root.optLong("exportedAtMillis", 0L).coerceAtLeast(0L)
            createdAt to logs.length()
        }.getOrNull()
        if (plainMeta != null) {
            _restorePrompt.value = RestorePromptState(
                sourceLabel = sourceLabel,
                encryptedEnvelopeJson = cleaned,
                createdAtMillis = plainMeta.first,
                entryCount = plainMeta.second,
                needsPassphrase = false,
                isEncrypted = false
            )
            return
        }
        _statusMessage.value = "That doesn't look like a Happy Flow backup file"
    }

    fun wipeAllData() {
        viewModelScope.launch {
            BackupScheduler.syncSchedule(
                context = getApplication(),
                enabled = false,
                hasPassphrase = false,
                frequency = BackupFrequency.MANUAL,
                wifiOnly = true
            )
            ProfilePhotoStore.clearAll(getApplication())
            repository.wipeAllDataAndDestroyKey()
            val today = CycleDate.today()
            _today.value = today
            _selectedDate.value = today
            _visibleMonth.value = today.firstOfMonth()
            _editorDate.value = null
            _showSetupScreen.value = false
            _isLocked.value = false
            _pinError.value = null
            _restorePrompt.value = null
            _showStartupGooglePrompt.value = false
            _selectedTab.value = MoonPhaseTab.TODAY
            _statusMessage.value = "All data cleared"
        }
    }

    private data class NavSlice(
        val tab: MoonPhaseTab,
        val selectedDate: CycleDate,
        val visibleMonth: CycleDate,
        val editorDate: CycleDate?,
        val showSetupScreen: Boolean
    )

    private data class BackupSlice(
        val isBusy: Boolean,
        val restorePrompt: RestorePromptState?,
        val consentIntent: PendingIntent?,
        val showPassphraseDialog: Boolean,
        val showGoogleSetupDialog: Boolean
    )

    private data class SecurityAndBackupSlice(
        val locked: Boolean?,
        val pinError: String?,
        val statusMessage: String?,
        val showStartupGooglePrompt: Boolean,
        val backup: BackupSlice
    )
}
