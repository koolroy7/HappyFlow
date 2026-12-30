package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.CycleRepository
import com.example.data.PreferencesStore
import com.example.data.db.MoonPhaseDatabase
import com.example.domain.CycleConfig
import com.example.domain.CycleDate
import com.example.domain.CyclePredictionEngine
import com.example.domain.CyclePredictionResult
import com.example.domain.DailyLog
import com.example.domain.FlowLevel
import com.example.security.CryptoManager
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MoonPhaseTab { TODAY, CALENDAR, INSIGHTS, PRIVACY }

@Immutable
data class MainUiState(
    val isReady: Boolean = false,
    val isLocked: Boolean = false,
    val pinError: String? = null,
    val preferences: AppPreferences = AppPreferences(),
    val prediction: CyclePredictionResult = CyclePredictionEngine.analyze(emptyList()),
    val totalSavedDays: Int = 0,
    val selectedTab: MoonPhaseTab = MoonPhaseTab.TODAY,
    val selectedDate: CycleDate = CycleDate.today(),
    val visibleMonth: CycleDate = CycleDate.today().firstOfMonth(),
    val editorDate: CycleDate? = null,
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val crypto = CryptoManager()
    private val prefsStore = PreferencesStore(application)
    private val database = MoonPhaseDatabase.getInstance(application)
    private val repository = CycleRepository(database.dailyLogDao(), crypto, prefsStore)

    private val _today = MutableStateFlow(CycleDate.today())
    private val _selectedTab = MutableStateFlow(MoonPhaseTab.TODAY)
    private val _selectedDate = MutableStateFlow(CycleDate.today())
    private val _visibleMonth = MutableStateFlow(CycleDate.today().firstOfMonth())
    private val _editorDate = MutableStateFlow<CycleDate?>(null)
    private val _isLocked = MutableStateFlow<Boolean?>(null)
    private val _pinError = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    init {
        // Warm Android Keystore master key off the main thread so cold start stays smooth.
        viewModelScope.launch(Dispatchers.IO) {
            crypto.getStatus()
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        prefsStore.preferences,
        repository.logsFlow,
        _today,
        combine(
            _selectedTab,
            _selectedDate,
            _visibleMonth,
            _editorDate
        ) { tab, selDate, visMonth, editDate ->
            NavSlice(tab, selDate, visMonth, editDate)
        },
        combine(
            _isLocked,
            _pinError,
            _statusMessage
        ) { locked, err, msg ->
            SecuritySlice(locked, err, msg)
        }
    ) { prefs, logs, today, nav, sec ->
        // Default to locked synchronously on first ready emission when a PIN is enabled
        // so private cycle data never flashes for a frame.
        val effectiveLocked = if (!prefs.isPinEnabled) {
            false
        } else {
            sec.locked ?: true
        }

        val prediction = CyclePredictionEngine.analyze(
            logs = logs,
            config = prefs.cycleConfig,
            today = today
        )
        MainUiState(
            isReady = true,
            isLocked = effectiveLocked,
            pinError = sec.pinError,
            preferences = prefs,
            prediction = prediction,
            totalSavedDays = logs.size,
            selectedTab = nav.tab,
            selectedDate = nav.selectedDate,
            visibleMonth = nav.visibleMonth,
            editorDate = nav.editorDate,
            statusMessage = sec.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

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

    fun completeOnboarding(lastPeriodStart: CycleDate?, cycleLength: Int, periodLength: Int, lutealLength: Int) {
        viewModelScope.launch {
            val config = CycleConfig(
                defaultCycleLength = cycleLength.coerceIn(21, 45),
                defaultPeriodLength = periodLength.coerceIn(2, 10),
                lutealPhaseLength = lutealLength.coerceIn(10, 16)
            )
            prefsStore.completeOnboarding(config)
            if (lastPeriodStart != null) {
                repository.savePeriodStart(lastPeriodStart, config.defaultPeriodLength)
            }
            _statusMessage.value = "Welcome to MoonPhase"
        }
    }

    fun saveLog(log: DailyLog) {
        viewModelScope.launch {
            repository.saveLog(log)
            _editorDate.value = null
            _statusMessage.value = if (log.hasContent) "Saved privately" else "Entry cleared"
        }
    }

    fun deleteLog(date: CycleDate) {
        viewModelScope.launch {
            repository.deleteLog(date)
            _editorDate.value = null
            _statusMessage.value = "Entry removed"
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
        }
    }

    fun logQuickPeriodStart(date: CycleDate = _today.value) {
        viewModelScope.launch {
            val periodLen = uiState.value.preferences.cycleConfig.defaultPeriodLength
            repository.savePeriodStart(date, periodLen)
            _statusMessage.value = "Marked $periodLen period days from ${date.formatMonthDay()}"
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
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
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

    suspend fun buildExportJson(): String {
        return repository.exportJson(uiState.value.preferences.cycleConfig)
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            runCatching { repository.importJson(json) }
                .onSuccess { count ->
                    _statusMessage.value = if (count == 1) {
                        "Restored 1 entry"
                    } else {
                        "Restored $count entries"
                    }
                }
                .onFailure {
                    _statusMessage.value = "Backup file is invalid or unrecognized"
                }
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            repository.wipeAllDataAndDestroyKey()
            val today = CycleDate.today()
            _today.value = today
            _selectedDate.value = today
            _visibleMonth.value = today.firstOfMonth()
            _editorDate.value = null
            _isLocked.value = false
            _pinError.value = null
            _selectedTab.value = MoonPhaseTab.TODAY
            _statusMessage.value = "All data cleared"
        }
    }

    private data class NavSlice(
        val tab: MoonPhaseTab,
        val selectedDate: CycleDate,
        val visibleMonth: CycleDate,
        val editorDate: CycleDate?
    )

    private data class SecuritySlice(
        val locked: Boolean?,
        val pinError: String?,
        val statusMessage: String?
    )
}
