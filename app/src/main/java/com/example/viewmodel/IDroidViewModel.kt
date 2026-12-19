package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.IDroidPreferencesRepository
import com.example.data.IpaVaultRepository
import com.example.model.ActiveModalScreen
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.BuiltInAction
import com.example.model.DeviceTelemetry
import com.example.model.IDroidPreferences
import com.example.model.IpaDownloadRecord
import com.example.model.IpaDownloadStatus
import com.example.model.IslandTimerState
import com.example.system.DeviceController
import com.example.system.IpaEnqueueResult
import com.example.system.IpaManager
import com.example.system.SystemPanelType
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class IDroidUiState(
    val preferences: IDroidPreferences = IDroidPreferences(),
    val allApps: List<AppItem> = emptyList(),
    val isLoadingApps: Boolean = true,
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val activeModal: ActiveModalScreen = ActiveModalScreen.NONE,
    val isControlCenterOpen: Boolean = false,
    val isLockScreenVisible: Boolean = false,
    val isEditMode: Boolean = false,
    val isIslandExpanded: Boolean = false,
    val timerState: IslandTimerState = IslandTimerState(),
    val searchQuery: String = "",
    val ipaRecords: List<IpaDownloadRecord> = emptyList(),
) {
    val visibleHomeApps: List<AppItem>
        get() = allApps.filter { it.id !in preferences.hiddenAppIds && it.id !in preferences.pinnedDockIds }

    val dockApps: List<AppItem>
        get() = preferences.pinnedDockIds.mapNotNull { id -> allApps.firstOrNull { it.id == id } }

    val categorizedApps: Map<AppCategory, List<AppItem>>
        get() = allApps
            .filter { it.id !in preferences.hiddenAppIds }
            .groupBy { it.category }
            .filterValues { it.isNotEmpty() }

    val searchResults: List<AppItem>
        get() = if (searchQuery.isBlank()) {
            allApps.filter { it.id !in preferences.hiddenAppIds }.take(16)
        } else {
            val q = searchQuery.trim().lowercase()
            allApps.filter {
                it.label.lowercase().contains(q) ||
                    (it.packageName?.lowercase()?.contains(q) == true) ||
                    it.category.titleAr.contains(q)
            }
        }
}

class IDroidViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = IDroidPreferencesRepository(application)
    private val ipaRepo = IpaVaultRepository(application)

    private val _allApps = MutableStateFlow<List<AppItem>>(DeviceController.builtInApps())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    private val _activeModal = MutableStateFlow(ActiveModalScreen.NONE)
    private val _isControlCenterOpen = MutableStateFlow(false)
    private val _isLockScreenVisible = MutableStateFlow(false)
    private val _isEditMode = MutableStateFlow(false)
    private val _isIslandExpanded = MutableStateFlow(false)
    private val _timerState = MutableStateFlow(IslandTimerState())
    private val _searchQuery = MutableStateFlow("")
    private val _brightnessOverride = MutableStateFlow(0.75f)
    private val _flashlightOn = MutableStateFlow(false)

    private val _toastEvents = MutableSharedFlow<String>()
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _brightnessEvents = MutableSharedFlow<Float>(extraBufferCapacity = 1)
    val brightnessEvents: SharedFlow<Float> = _brightnessEvents.asSharedFlow()

    private var timerJob: Job? = null
    private var initialLockApplied = false

    val preferences: StateFlow<IDroidPreferences> = repo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = IDroidPreferences(),
    )

    val ipaRecords: StateFlow<List<IpaDownloadRecord>> = ipaRepo.recordsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    private val overlayFlow = combine(
        _activeModal,
        _isControlCenterOpen,
        _isLockScreenVisible,
        _isEditMode,
        _isIslandExpanded,
    ) { modal, cc, lock, edit, island ->
        OverlaySnapshot(modal, cc, lock, edit, island)
    }

    val uiState: StateFlow<IDroidUiState> = combine(
        preferences,
        _allApps,
        _isLoadingApps,
        _telemetry,
        overlayFlow,
    ) { prefs, apps, loading, tel, overlay ->
        IDroidUiState(
            preferences = prefs,
            allApps = apps,
            isLoadingApps = loading,
            telemetry = tel,
            activeModal = overlay.modal,
            isControlCenterOpen = overlay.cc,
            isLockScreenVisible = overlay.lock,
            isEditMode = overlay.edit,
            isIslandExpanded = overlay.island,
            timerState = _timerState.value,
            searchQuery = _searchQuery.value,
        )
    }.combine(_timerState) { state, timer ->
        state.copy(timerState = timer)
    }.combine(_searchQuery) { state, query ->
        state.copy(searchQuery = query)
    }.combine(ipaRecords) { state, records ->
        state.copy(ipaRecords = records)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = IDroidUiState(),
    )

    init {
        refreshInstalledApps()
        refreshTelemetry()
        viewModelScope.launch {
            repo.preferencesFlow.collect { prefs ->
                if (!initialLockApplied) {
                    initialLockApplied = true
                    if (prefs.startWithLockScreen) {
                        _isLockScreenVisible.value = true
                    }
                }
            }
        }
        // Periodic telemetry polling every 8 seconds so battery/network stay live
        viewModelScope.launch {
            while (true) {
                delay(8_000L)
                refreshTelemetry()
            }
        }
        // Poll active DownloadManager IPA jobs every 2 seconds while any download is active
        viewModelScope.launch {
            while (true) {
                delay(2_000L)
                val current = ipaRecords.value
                if (current.any { it.status == IpaDownloadStatus.PENDING || it.status == IpaDownloadStatus.RUNNING }) {
                    refreshIpaStatuses()
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val loaded = DeviceController.loadInstalledApps(getApplication())
            _allApps.value = loaded
            _isLoadingApps.value = false
        }
    }

    fun refreshTelemetry() {
        val tel = DeviceController.readDeviceTelemetry(
            context = getApplication(),
            isFlashlightOn = _flashlightOn.value,
            currentScreenBrightness = _brightnessOverride.value,
        )
        _telemetry.value = tel
    }

    fun onAppClick(item: AppItem) {
        if (_isEditMode.value) {
            togglePinToDock(item.id)
            return
        }
        when (item.builtInAction) {
            BuiltInAction.APP_STORE -> {
                _activeModal.value = ActiveModalScreen.APP_STORE
                refreshIpaStatuses()
            }
            BuiltInAction.IDROID_SETTINGS -> {
                _activeModal.value = ActiveModalScreen.SETTINGS
            }
            BuiltInAction.WALLPAPERS -> {
                _activeModal.value = ActiveModalScreen.WALLPAPERS
            }
            BuiltInAction.CONTROL_CENTER -> {
                _isControlCenterOpen.value = true
                refreshTelemetry()
            }
            BuiltInAction.LOCK_SCREEN -> {
                _isControlCenterOpen.value = false
                _isLockScreenVisible.value = true
            }
            else -> {
                val ok = DeviceController.launchApp(getApplication(), item)
                if (!ok) {
                    emitToast("تعذّر فتح ${item.label} على هذا الجهاز")
                }
            }
        }
    }

    fun openModal(screen: ActiveModalScreen) {
        _isControlCenterOpen.value = false
        _activeModal.value = screen
        if (screen != ActiveModalScreen.SEARCH) {
            _searchQuery.value = ""
        }
    }

    fun closeModal() {
        _activeModal.value = ActiveModalScreen.NONE
        _searchQuery.value = ""
    }

    fun setControlCenterOpen(open: Boolean) {
        _isControlCenterOpen.value = open
        if (open) {
            _isIslandExpanded.value = false
            refreshTelemetry()
        }
    }

    fun setLockScreenVisible(visible: Boolean) {
        _isLockScreenVisible.value = visible
        if (visible) {
            _isControlCenterOpen.value = false
            _isEditMode.value = false
            _isIslandExpanded.value = false
            refreshTelemetry()
        }
    }

    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
    }

    fun toggleIslandExpanded() {
        _isIslandExpanded.value = !_isIslandExpanded.value
        if (_isIslandExpanded.value) {
            refreshTelemetry()
        }
    }

    fun collapseIsland() {
        _isIslandExpanded.value = false
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Real Dynamic Island Countdown Timer
    fun startOrToggleTimer(defaultSeconds: Int = 300) {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
            return
        }
        val startFrom = if (current.remainingSeconds > 0) current.remainingSeconds else defaultSeconds
        val total = if (current.remainingSeconds > 0) current.totalSeconds else defaultSeconds
        _timerState.value = IslandTimerState(
            isRunning = true,
            remainingSeconds = startFrom,
            totalSeconds = total,
        )
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.remainingSeconds > 0 && _timerState.value.isRunning) {
                delay(1_000L)
                val next = _timerState.value.remainingSeconds - 1
                _timerState.value = _timerState.value.copy(
                    remainingSeconds = next,
                    isRunning = next > 0,
                )
            }
            if (_timerState.value.remainingSeconds == 0) {
                emitToast("انتهى مؤقت الجزيرة التفاعلية")
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.value = IslandTimerState(isRunning = false, remainingSeconds = 0, totalSeconds = 300)
    }

    // Real System Controls
    fun toggleFlashlight() {
        val tel = _telemetry.value
        if (!tel.hasFlashlight) {
            emitToast("الكشاف غير متوفر على هذا الجهاز")
            return
        }
        val next = !_flashlightOn.value
        val ok = DeviceController.setFlashlight(getApplication(), next)
        if (ok) {
            _flashlightOn.value = next
            _telemetry.value = tel.copy(isFlashlightOn = next)
        } else {
            emitToast("تعذّر التحكم بالكشاف الآن")
        }
    }

    fun setBrightness(value: Float) {
        val clamped = value.coerceIn(0.08f, 1.0f)
        _brightnessOverride.value = clamped
        _telemetry.value = _telemetry.value.copy(screenBrightness = clamped)
        _brightnessEvents.tryEmit(clamped)
    }

    fun setVolume(value: Float) {
        val applied = DeviceController.setMediaVolume(getApplication(), value)
        _telemetry.value = _telemetry.value.copy(mediaVolume = applied)
    }

    fun toggleRingerMode() {
        val changed = DeviceController.cycleRingerMode(getApplication())
        refreshTelemetry()
        if (changed) {
            val label = if (_telemetry.value.ringerMode == android.media.AudioManager.RINGER_MODE_VIBRATE) {
                "وضع الاهتزاز"
            } else {
                "وضع الرنين العام"
            }
            emitToast(label)
        }
    }

    fun openSystemPanel(type: SystemPanelType) {
        DeviceController.openSystemPanel(getApplication(), type)
    }

    fun applyCurrentWallpaperToSystem() {
        viewModelScope.launch {
            val prefs = preferences.value
            val ok = DeviceController.applySystemWallpaper(
                context = getApplication(),
                drawableResId = prefs.wallpaper.resId,
                customUriString = prefs.customWallpaperUri,
            )
            emitToast(
                if (ok) "تم تعيين الخلفية للجهاز بنجاح" else "تعذّر تعيين خلفية النظام"
            )
        }
    }

    // Preference mutations
    fun selectWallpaper(id: String) = viewModelScope.launch { repo.updateWallpaper(id) }
    fun selectCustomWallpaper(uri: Uri) = viewModelScope.launch {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                getApplication<Application>().contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        } catch (_: Exception) {
            // Photo Picker URIs may be read-only session URIs; still usable immediately
        }
        repo.updateCustomWallpaper(uri.toString())
        emitToast("تم اختيار خلفية مخصصة")
    }
    fun selectIconShape(id: String) = viewModelScope.launch { repo.updateIconShape(id) }
    fun selectAccent(id: String) = viewModelScope.launch { repo.updateAccent(id) }
    fun selectThemeMode(id: String) = viewModelScope.launch { repo.updateThemeMode(id) }
    fun selectClockStyle(id: String) = viewModelScope.launch { repo.updateClockStyle(id) }
    fun setShowAppLabels(show: Boolean) = viewModelScope.launch { repo.updateShowAppLabels(show) }
    fun setShowHomeWidgets(show: Boolean) = viewModelScope.launch { repo.updateShowHomeWidgets(show) }
    fun setShowDynamicIsland(show: Boolean) = viewModelScope.launch { repo.updateShowDynamicIsland(show) }
    fun setShowBatteryInIsland(show: Boolean) = viewModelScope.launch { repo.updateShowBatteryInIsland(show) }
    fun setShowDockBlur(show: Boolean) = viewModelScope.launch { repo.updateShowDockBlur(show) }
    fun setShowHijriDate(show: Boolean) = viewModelScope.launch { repo.updateShowHijriDate(show) }
    fun setStartWithLockScreen(startLocked: Boolean) = viewModelScope.launch { repo.updateStartWithLockScreen(startLocked) }
    fun setIconSizeScale(scale: Float) = viewModelScope.launch { repo.updateIconSizeScale(scale) }
    fun updateQuickNote(note: String) = viewModelScope.launch { repo.updateQuickNote(note) }

    fun togglePinToDock(appId: String) = viewModelScope.launch {
        val current = preferences.value.pinnedDockIds.toMutableList()
        if (appId in current) {
            if (current.size > 1) {
                current.remove(appId)
                repo.updatePinnedDock(current)
                emitToast("تمت إزالة التطبيق من الشريط السفلي")
            }
        } else {
            if (current.size >= 4) {
                current.removeAt(0)
            }
            current.add(appId)
            repo.updatePinnedDock(current)
            emitToast("تم تثبيت التطبيق في الشريط السفلي")
        }
    }

    fun toggleHideApp(appId: String) = viewModelScope.launch {
        repo.toggleHiddenApp(appId)
    }

    // Real IPA Downloader & Vault actions
    fun enqueueIpaDownload(rawUrl: String, customName: String) {
        when (val result = IpaManager.enqueueDownload(getApplication(), rawUrl, customName)) {
            is IpaEnqueueResult.Success -> {
                viewModelScope.launch {
                    ipaRepo.upsertRecord(result.record)
                    emitToast("بدأ تحميل ${result.record.fileName} إلى مجلد التنزيلات")
                }
            }
            is IpaEnqueueResult.Error -> {
                emitToast(result.messageAr)
            }
        }
    }

    fun importLocalIpa(uri: Uri) {
        viewModelScope.launch {
            val meta = IpaManager.inspectLocalIpa(getApplication(), uri)
            val record = IpaDownloadRecord(
                id = UUID.randomUUID().toString(),
                fileName = meta.fileName,
                sourceUrl = uri.toString(),
                downloadManagerId = -1L,
                status = IpaDownloadStatus.IMPORTED,
                bytesDownloaded = meta.sizeBytes,
                totalBytes = meta.sizeBytes,
                bundleId = meta.bundleId,
                version = meta.version,
                appDisplayName = meta.displayName,
                createdAtMillis = System.currentTimeMillis(),
            )
            ipaRepo.upsertRecord(record)
            val infoMsg = if (meta.displayName != null) {
                "تم فحص ${meta.displayName}"
            } else {
                "تم استيراد ${meta.fileName}"
            }
            emitToast(infoMsg)
        }
    }

    fun refreshIpaStatuses() {
        viewModelScope.launch {
            ipaRepo.updateRecords { list ->
                IpaManager.refreshDownloadStatuses(getApplication(), list)
            }
        }
    }

    fun removeIpaRecord(id: String) {
        viewModelScope.launch {
            ipaRepo.removeRecord(id)
            emitToast("تم حذف السجل")
        }
    }

    fun openSystemDownloads() {
        if (!IpaManager.openDownloadsFolder(getApplication())) {
            emitToast("تعذّر فتح تطبيق التنزيلات على هذا الجهاز")
        }
    }

    fun openPlayStoreSearch(query: String) {
        if (!IpaManager.openPlayStoreSearch(getApplication(), query)) {
            emitToast("تعذّر فتح متجر التطبيقات")
        }
    }

    fun openAndroidAppInfo(packageName: String) {
        IpaManager.openAppDetailsSettings(getApplication(), packageName)
    }

    fun resetPreferences() = viewModelScope.launch {
        repo.resetAll()
        emitToast("تمت استعادة الإعدادات الافتراضية")
    }

    private fun emitToast(message: String) {
        viewModelScope.launch { _toastEvents.emit(message) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

private data class OverlaySnapshot(
    val modal: ActiveModalScreen,
    val cc: Boolean,
    val lock: Boolean,
    val edit: Boolean,
    val island: Boolean,
)
