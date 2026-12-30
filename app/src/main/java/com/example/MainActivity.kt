package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.CycleDate
import com.example.ui.MainViewModel
import com.example.ui.MoonPhaseTab
import com.example.ui.components.LogEditorSheet
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.MoonPhaseTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            // Apply FLAG_SECURE dynamically when user enables screenshot protection
            LaunchedEffect(state.preferences.screenshotProtection) {
                if (state.preferences.screenshotProtection) {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE
                    )
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            // Auto-lock vault when app genuinely moves to background (ignore rotations)
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> viewModel.refreshToday()
                        Lifecycle.Event.ON_STOP -> {
                            if (!this@MainActivity.isChangingConfigurations) {
                                viewModel.onAppBackgrounded()
                            }
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // Status toast feedback
            LaunchedEffect(state.statusMessage) {
                val msg = state.statusMessage ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(msg)
                viewModel.clearStatusMessage()
            }

            // Zero-permission SAF JSON Export
            val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                if (uri != null) {
                    scope.launch {
                        runCatching {
                            val json = viewModel.buildExportJson()
                            withContext(Dispatchers.IO) {
                                context.contentResolver.openOutputStream(uri)?.use { out ->
                                    out.write(json.toByteArray(Charsets.UTF_8))
                                }
                            }
                        }.onSuccess {
                            snackbarHostState.showSnackbar("Backup exported locally")
                        }.onFailure {
                            snackbarHostState.showSnackbar("Export failed")
                        }
                    }
                }
            }

            // Zero-permission SAF JSON Import
            val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    scope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) {
                                context.contentResolver.openInputStream(uri)?.use { input ->
                                    input.bufferedReader(Charsets.UTF_8).readText()
                                }
                            }
                        }.onSuccess { text ->
                            if (!text.isNullOrBlank()) {
                                viewModel.importBackupJson(text)
                            } else {
                                snackbarHostState.showSnackbar("Backup file is empty")
                            }
                        }.onFailure {
                            snackbarHostState.showSnackbar("Could not read backup file")
                        }
                    }
                }
            }

            MoonPhaseTheme(
                themeMode = state.preferences.themeMode,
                forceDarkSystemBars = state.isLocked
            ) {
                when {
                    !state.isReady -> {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    state.isLocked -> {
                        LockScreen(
                            discreetHeader = state.preferences.discreetHeader,
                            errorMessage = state.pinError,
                            onUnlockAttempt = viewModel::unlockWithPin,
                            onClearError = viewModel::clearPinError
                        )
                    }

                    !state.preferences.onboardingCompleted -> {
                        OnboardingScreen(onComplete = viewModel::completeOnboarding)
                    }

                    else -> {
                        // Navigate back to Today tab from secondary tabs before exiting
                        BackHandler(enabled = state.selectedTab != MoonPhaseTab.TODAY) {
                            viewModel.selectTab(MoonPhaseTab.TODAY)
                        }

                        val navItems = remember {
                            listOf(
                                NavItem(
                                    tab = MoonPhaseTab.TODAY,
                                    labelRes = R.string.nav_today,
                                    selectedIcon = Icons.Rounded.Pets,
                                    unselectedIcon = Icons.Outlined.Pets,
                                    tag = "nav_tab_today"
                                ),
                                NavItem(
                                    tab = MoonPhaseTab.CALENDAR,
                                    labelRes = R.string.nav_calendar,
                                    selectedIcon = Icons.Rounded.CalendarMonth,
                                    unselectedIcon = Icons.Outlined.CalendarMonth,
                                    tag = "nav_tab_calendar"
                                ),
                                NavItem(
                                    tab = MoonPhaseTab.INSIGHTS,
                                    labelRes = R.string.nav_insights,
                                    selectedIcon = Icons.Rounded.AutoGraph,
                                    unselectedIcon = Icons.Outlined.AutoGraph,
                                    tag = "nav_tab_insights"
                                ),
                                NavItem(
                                    tab = MoonPhaseTab.PRIVACY,
                                    labelRes = R.string.nav_privacy,
                                    selectedIcon = Icons.Rounded.Shield,
                                    unselectedIcon = Icons.Outlined.Shield,
                                    tag = "nav_tab_privacy"
                                )
                            )
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 600.dp

                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = {
                                    SnackbarHost(snackbarHostState) { data ->
                                        Snackbar(
                                            snackbarData = data,
                                            shape = RoundedCornerShape(16.dp),
                                            containerColor = MaterialTheme.colorScheme.inverseSurface,
                                            contentColor = MaterialTheme.colorScheme.inverseOnSurface
                                        )
                                    }
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 0.dp
                                        ) {
                                            navItems.forEach { item ->
                                                val selected = state.selectedTab == item.tab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { viewModel.selectTab(item.tab) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                            contentDescription = stringResource(id = item.labelRes)
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = stringResource(id = item.labelRes),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                                    ),
                                                    modifier = Modifier.testTag(item.tag)
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    if (useRail) {
                                        NavigationRail(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .statusBarsPadding()
                                        ) {
                                            navItems.forEach { item ->
                                                val selected = state.selectedTab == item.tab
                                                NavigationRailItem(
                                                    selected = selected,
                                                    onClick = { viewModel.selectTab(item.tab) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                            contentDescription = stringResource(id = item.labelRes)
                                                        )
                                                    },
                                                    label = { Text(stringResource(id = item.labelRes)) },
                                                    modifier = Modifier.testTag(item.tag)
                                                )
                                            }
                                        }
                                    }

                                    Crossfade(
                                        targetState = state.selectedTab,
                                        label = "moonphase_tab_crossfade",
                                        modifier = Modifier.weight(1f)
                                    ) { tab ->
                                        when (tab) {
                                            MoonPhaseTab.TODAY -> TodayScreen(
                                                prediction = state.prediction,
                                                discreetHeader = state.preferences.discreetHeader,
                                                onOpenLogEditor = viewModel::openLogEditor,
                                                onQuickPeriodStart = { viewModel.logQuickPeriodStart(state.prediction.today) },
                                                onQuickAddWater = { viewModel.incrementWater(state.prediction.today) },
                                                onOpenPrivacy = { viewModel.selectTab(MoonPhaseTab.PRIVACY) },
                                                onOpenInsights = { viewModel.selectTab(MoonPhaseTab.INSIGHTS) }
                                            )

                                            MoonPhaseTab.CALENDAR -> CalendarScreen(
                                                visibleMonth = state.visibleMonth,
                                                selectedDate = state.selectedDate,
                                                prediction = state.prediction,
                                                defaultPeriodLength = state.preferences.cycleConfig.defaultPeriodLength,
                                                onSelectDate = viewModel::selectDate,
                                                onPreviousMonth = viewModel::previousMonth,
                                                onNextMonth = viewModel::nextMonth,
                                                onJumpToday = viewModel::jumpToToday,
                                                onTogglePeriod = viewModel::togglePeriodForDate,
                                                onOpenLogEditor = viewModel::openLogEditor
                                            )

                                            MoonPhaseTab.INSIGHTS -> InsightsScreen(
                                                prediction = state.prediction
                                            )

                                            MoonPhaseTab.PRIVACY -> PrivacyScreen(
                                                preferences = state.preferences,
                                                totalSavedDays = state.totalSavedDays,
                                                onSetPin = viewModel::setPin,
                                                onRemovePin = viewModel::removePin,
                                                onLockNow = viewModel::lockNow,
                                                onSetAutoLock = viewModel::setAutoLock,
                                                onSetDiscreetHeader = viewModel::setDiscreetHeader,
                                                onSetScreenshotProtection = viewModel::setScreenshotProtection,
                                                onSetThemeMode = viewModel::setThemeMode,
                                                onUpdateCycleConfig = viewModel::updateCycleConfig,
                                                onExportBackup = {
                                                    exportLauncher.launch("moonphase-backup-${CycleDate.today().toIso()}.json")
                                                },
                                                onImportBackup = {
                                                    importLauncher.launch(arrayOf("application/json", "text/plain"))
                                                },
                                                onWipeAllData = viewModel::wipeAllData
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Daily Log Modal Sheet
                        val editorDate = state.editorDate
                        if (editorDate != null) {
                            LogEditorSheet(
                                date = editorDate,
                                existingLog = state.prediction.logsByDate[editorDate],
                                onSave = viewModel::saveLog,
                                onDelete = viewModel::deleteLog,
                                onDismiss = viewModel::closeLogEditor
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavItem(
    val tab: MoonPhaseTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)
