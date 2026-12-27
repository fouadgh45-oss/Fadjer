package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alarm.NotificationHelper
import com.example.ui.components.FajrNavigationBar
import com.example.ui.components.FajrNavigationRail
import com.example.ui.components.IslamicNocturnalBackground
import com.example.ui.screens.CheckInScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LogScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.AppDestination
import com.example.ui.state.FajrViewModel
import com.example.ui.theme.QumtLilFajrTheme

class MainActivity : ComponentActivity() {

    private val viewModel: FajrViewModel by viewModels {
        val container = (application as QumtLilFajrApp).container
        FajrViewModel.Factory(
            repository = container.repository,
            settingsStore = container.settingsStore,
            alarmScheduler = container.alarmScheduler,
            soundPreviewPlayer = container.soundPreviewPlayer
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDeepLink(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()

            QumtLilFajrTheme(darkTheme = state.settings.darkMode) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    QumtLilFajrRoot(
                        state = state,
                        currentTab = currentTab,
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshExactAlarmStatus()
    }

    private fun handleDeepLink(intent: Intent?) {
        if (intent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_CHECKIN, false) == true) {
            viewModel.navigateTo(AppDestination.CHECKIN)
        }
    }
}

@Composable
private fun QumtLilFajrRoot(
    state: com.example.ui.state.FajrUiState,
    currentTab: AppDestination,
    viewModel: FajrViewModel
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    BackHandler(enabled = currentTab != AppDestination.HOME) {
        viewModel.navigateTo(AppDestination.HOME)
    }

    IslamicNocturnalBackground(darkMode = state.settings.darkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        FajrNavigationBar(
                            current = currentTab,
                            onSelect = viewModel::navigateTo
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (useRail) Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            else Modifier
                        )
                ) {
                    if (useRail) {
                        FajrNavigationRail(
                            current = currentTab,
                            onSelect = viewModel::navigateTo
                        )
                    }

                    Crossfade(
                        targetState = currentTab,
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = innerPadding.calculateTopPadding()),
                        label = "tab_crossfade"
                    ) { destination ->
                        when (destination) {
                            AppDestination.HOME -> HomeScreen(
                                state = state,
                                onToggleAlarm = viewModel::toggleAlarm,
                                onOpenCheckIn = { viewModel.navigateTo(AppDestination.CHECKIN) },
                                onOpenLocationSettings = { viewModel.navigateTo(AppDestination.SETTINGS) },
                                onSendTestReminder = { viewModel.sendPreviewCheckInNotification(context) },
                                onOpenLog = { viewModel.navigateTo(AppDestination.LOG) },
                                contentPadding = innerPadding
                            )
                            AppDestination.CHECKIN -> CheckInScreen(
                                state = state,
                                onConfirmFajr = viewModel::confirmFajrToday,
                                onPhotoReady = viewModel::saveTodayPhoto,
                                onShare = { preferWhatsApp -> viewModel.shareToday(context, preferWhatsApp) },
                                contentPadding = innerPadding
                            )
                            AppDestination.LOG -> LogScreen(
                                state = state,
                                onToggleDateLog = viewModel::toggleDateLog,
                                contentPadding = innerPadding
                            )
                            AppDestination.SETTINGS -> SettingsScreen(
                                state = state,
                                onSelectMethod = viewModel::setCalculationMethod,
                                onSelectCity = viewModel::selectPresetCity,
                                onDetectLocation = { viewModel.detectLocation(context) },
                                onSelectTone = viewModel::setAlarmTone,
                                onCustomRingtonePicked = viewModel::setCustomRingtone,
                                onPreviewSound = viewModel::previewAlarmSound,
                                onSelectPreAlarm = viewModel::setPreAlarmMinutes,
                                onToggleWeekday = viewModel::toggleWeekday,
                                onSelectAllWeekdays = viewModel::selectAllWeekdays,
                                onSelectReminderDelay = viewModel::setReminderDelayMinutes,
                                onToggleNotifications = viewModel::setNotificationsEnabled,
                                onToggleDarkMode = viewModel::setDarkMode,
                                contentPadding = innerPadding
                            )
                        }
                    }
                }
            }
        }
    }
}
