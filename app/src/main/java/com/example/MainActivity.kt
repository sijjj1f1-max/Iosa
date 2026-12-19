package com.example

import android.app.Activity
import android.app.role.RoleManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ActiveModalScreen
import com.example.model.BuiltInAction
import com.example.model.ThemeMode
import com.example.system.DeviceController
import com.example.system.SystemPanelType
import com.example.ui.components.WallpaperBackground
import com.example.ui.screens.AppStoreScreen
import com.example.ui.screens.ControlCenterOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LockScreenOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpotlightSearchOverlay
import com.example.ui.screens.WallpapersScreen
import com.example.ui.theme.IDroidTheme
import com.example.viewmodel.IDroidViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: IDroidViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val prefs = state.preferences
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (prefs.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.AUTO -> systemDark
            }

            // Apply real screen brightness adjustments from Control Center slider
            LaunchedEffect(Unit) {
                viewModel.brightnessEvents.collect { brightness ->
                    val lp = window.attributes
                    lp.screenBrightness = brightness.coerceIn(0.08f, 1.0f)
                    window.attributes = lp
                }
            }

            // Show user feedback messages cleanly
            LaunchedEffect(Unit) {
                viewModel.toastEvents.collect { msg ->
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }

            // Refresh real telemetry & default launcher state whenever returning to the app
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshTelemetry()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            IDroidTheme(
                darkTheme = useDarkTheme,
                accentPalette = prefs.accent,
            ) {
                IDroidRootApp(
                    viewModel = viewModel,
                    activity = this,
                )
            }
        }
    }
}

@Composable
private fun IDroidRootApp(
    viewModel: IDroidViewModel,
    activity: Activity,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val homeRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshTelemetry()
    }

    val requestDefaultLauncher: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                homeRoleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
            } else {
                viewModel.openSystemPanel(SystemPanelType.HOME_LAUNCHER)
            }
        } else {
            viewModel.openSystemPanel(SystemPanelType.HOME_LAUNCHER)
        }
    }

    val openCameraAction: () -> Unit = {
        val camApp = state.allApps.firstOrNull { it.builtInAction == BuiltInAction.CAMERA }
        if (camApp != null) {
            DeviceController.launchApp(context, camApp)
        }
    }

    val openClockAction: () -> Unit = {
        val clockApp = state.allApps.firstOrNull { it.builtInAction == BuiltInAction.CLOCK }
        if (clockApp != null) {
            DeviceController.launchApp(context, clockApp)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 0: Full-bleed live animated wallpaper
        WallpaperBackground(preferences = state.preferences)

        // Layer 1: Multi-page iOS-style Home Screen
        HomeScreen(
            state = state,
            onAppClick = viewModel::onAppClick,
            onToggleEditMode = viewModel::setEditMode,
            onToggleIsland = viewModel::toggleIslandExpanded,
            onCollapseIsland = viewModel::collapseIsland,
            onStartOrToggleTimer = viewModel::startOrToggleTimer,
            onResetTimer = viewModel::resetTimer,
            onOpenControlCenter = { viewModel.setControlCenterOpen(true) },
            onOpenLockScreen = { viewModel.setLockScreenVisible(true) },
            onOpenModal = viewModel::openModal,
            onSaveQuickNote = viewModel::updateQuickNote,
            onOpenBatterySettings = { viewModel.openSystemPanel(SystemPanelType.BATTERY) },
            onOpenSystemClock = openClockAction,
        )

        // Layer 2: App Store / Settings / Wallpapers / Spotlight Search modals
        AnimatedVisibility(
            visible = state.activeModal == ActiveModalScreen.APP_STORE,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            AppStoreScreen(
                ipaRecords = state.ipaRecords,
                installedApps = state.allApps,
                iconShapeStyle = state.preferences.iconShape,
                onBack = viewModel::closeModal,
                onDownloadIpa = viewModel::enqueueIpaDownload,
                onImportLocalIpa = viewModel::importLocalIpa,
                onRefreshDownloads = viewModel::refreshIpaStatuses,
                onRemoveRecord = viewModel::removeIpaRecord,
                onOpenDownloadsFolder = viewModel::openSystemDownloads,
                onSearchPlayStore = viewModel::openPlayStoreSearch,
                onLaunchApp = viewModel::onAppClick,
                onOpenAppInfo = viewModel::openAndroidAppInfo,
            )
        }

        AnimatedVisibility(
            visible = state.activeModal == ActiveModalScreen.SETTINGS,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            SettingsScreen(
                preferences = state.preferences,
                telemetry = state.telemetry,
                onBack = viewModel::closeModal,
                onOpenWallpapers = { viewModel.openModal(ActiveModalScreen.WALLPAPERS) },
                onOpenLockScreenPreview = {
                    viewModel.closeModal()
                    viewModel.setLockScreenVisible(true)
                },
                onOpenControlCenterPreview = {
                    viewModel.closeModal()
                    viewModel.setControlCenterOpen(true)
                },
                onRequestDefaultLauncher = requestDefaultLauncher,
                onSelectIconShape = viewModel::selectIconShape,
                onSelectAccent = viewModel::selectAccent,
                onSelectThemeMode = viewModel::selectThemeMode,
                onSelectClockStyle = viewModel::selectClockStyle,
                onShowLabelsChange = viewModel::setShowAppLabels,
                onShowWidgetsChange = viewModel::setShowHomeWidgets,
                onShowDynamicIslandChange = viewModel::setShowDynamicIsland,
                onShowBatteryInIslandChange = viewModel::setShowBatteryInIsland,
                onShowDockBlurChange = viewModel::setShowDockBlur,
                onShowHijriDateChange = viewModel::setShowHijriDate,
                onStartWithLockScreenChange = viewModel::setStartWithLockScreen,
                onIconSizeChange = viewModel::setIconSizeScale,
                onRefreshApps = viewModel::refreshInstalledApps,
                onResetAll = viewModel::resetPreferences,
            )
        }

        AnimatedVisibility(
            visible = state.activeModal == ActiveModalScreen.WALLPAPERS,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            WallpapersScreen(
                preferences = state.preferences,
                onBack = viewModel::closeModal,
                onSelectWallpaper = viewModel::selectWallpaper,
                onSelectCustomUri = viewModel::selectCustomWallpaper,
                onApplyToSystem = viewModel::applyCurrentWallpaperToSystem,
            )
        }

        AnimatedVisibility(
            visible = state.activeModal == ActiveModalScreen.SEARCH,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            SpotlightSearchOverlay(
                query = state.searchQuery,
                results = state.searchResults,
                iconShapeStyle = state.preferences.iconShape,
                onQueryChange = viewModel::updateSearchQuery,
                onAppClick = viewModel::onAppClick,
                onDismiss = viewModel::closeModal,
            )
        }

        // Layer 3: Translucent Control Center overlay
        ControlCenterOverlay(
            visible = state.isControlCenterOpen,
            telemetry = state.telemetry,
            onDismiss = { viewModel.setControlCenterOpen(false) },
            onToggleFlashlight = viewModel::toggleFlashlight,
            onBrightnessChange = viewModel::setBrightness,
            onVolumeChange = viewModel::setVolume,
            onToggleRinger = viewModel::toggleRingerMode,
            onOpenSystemPanel = viewModel::openSystemPanel,
            onOpenCamera = openCameraAction,
            onOpenClock = openClockAction,
            onOpenLockScreen = { viewModel.setLockScreenVisible(true) },
            onOpenModal = viewModel::openModal,
        )

        // Layer 4: Full-screen Lock Screen overlay
        LockScreenOverlay(
            visible = state.isLockScreenVisible,
            preferences = state.preferences,
            telemetry = state.telemetry,
            timerState = state.timerState,
            onUnlock = { viewModel.setLockScreenVisible(false) },
            onToggleFlashlight = viewModel::toggleFlashlight,
            onOpenCamera = openCameraAction,
        )
    }

    @Suppress("UNUSED_EXPRESSION")
    activity
}
