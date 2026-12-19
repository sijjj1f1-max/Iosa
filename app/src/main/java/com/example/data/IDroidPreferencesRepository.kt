package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.IDroidPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.idroidDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "idroid_preferences"
)

class IDroidPreferencesRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val ICON_SHAPE_ID = stringPreferencesKey("icon_shape_id")
        val ACCENT_ID = stringPreferencesKey("accent_id")
        val THEME_MODE_ID = stringPreferencesKey("theme_mode_id")
        val CLOCK_STYLE_ID = stringPreferencesKey("clock_style_id")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val SHOW_HOME_WIDGETS = booleanPreferencesKey("show_home_widgets")
        val SHOW_DYNAMIC_ISLAND = booleanPreferencesKey("show_dynamic_island")
        val SHOW_BATTERY_IN_ISLAND = booleanPreferencesKey("show_battery_in_island")
        val SHOW_DOCK_BLUR = booleanPreferencesKey("show_dock_blur")
        val SHOW_HIJRI_DATE = booleanPreferencesKey("show_hijri_date")
        val START_WITH_LOCK_SCREEN = booleanPreferencesKey("start_with_lock_screen")
        val ICON_SIZE_SCALE = floatPreferencesKey("icon_size_scale")
        val QUICK_NOTE = stringPreferencesKey("quick_note")
        val PINNED_DOCK_IDS = stringPreferencesKey("pinned_dock_ids")
        val HIDDEN_APP_IDS = stringSetPreferencesKey("hidden_app_ids")
    }

    val preferencesFlow: Flow<IDroidPreferences> = context.idroidDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val defaults = IDroidPreferences()
            val dockRaw = prefs[Keys.PINNED_DOCK_IDS]
            val dockIds = if (dockRaw.isNullOrBlank()) {
                defaults.pinnedDockIds
            } else {
                dockRaw.split(",").filter { it.isNotBlank() }.take(4)
            }
            IDroidPreferences(
                wallpaperId = prefs[Keys.WALLPAPER_ID] ?: defaults.wallpaperId,
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.ifBlank { null },
                iconShapeId = prefs[Keys.ICON_SHAPE_ID] ?: defaults.iconShapeId,
                accentId = prefs[Keys.ACCENT_ID] ?: defaults.accentId,
                themeModeId = prefs[Keys.THEME_MODE_ID] ?: defaults.themeModeId,
                clockStyleId = prefs[Keys.CLOCK_STYLE_ID] ?: defaults.clockStyleId,
                showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: defaults.showAppLabels,
                showHomeWidgets = prefs[Keys.SHOW_HOME_WIDGETS] ?: defaults.showHomeWidgets,
                showDynamicIsland = prefs[Keys.SHOW_DYNAMIC_ISLAND] ?: defaults.showDynamicIsland,
                showBatteryInIsland = prefs[Keys.SHOW_BATTERY_IN_ISLAND] ?: defaults.showBatteryInIsland,
                showDockBlur = prefs[Keys.SHOW_DOCK_BLUR] ?: defaults.showDockBlur,
                showHijriDate = prefs[Keys.SHOW_HIJRI_DATE] ?: defaults.showHijriDate,
                startWithLockScreen = prefs[Keys.START_WITH_LOCK_SCREEN] ?: defaults.startWithLockScreen,
                iconSizeScale = prefs[Keys.ICON_SIZE_SCALE] ?: defaults.iconSizeScale,
                quickNote = prefs[Keys.QUICK_NOTE] ?: defaults.quickNote,
                pinnedDockIds = dockIds,
                hiddenAppIds = prefs[Keys.HIDDEN_APP_IDS] ?: emptySet(),
            )
        }

    suspend fun updateWallpaper(wallpaperId: String) {
        context.idroidDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_ID] = wallpaperId
            prefs[Keys.CUSTOM_WALLPAPER_URI] = ""
        }
    }

    suspend fun updateCustomWallpaper(uriString: String) {
        context.idroidDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_WALLPAPER_URI] = uriString
        }
    }

    suspend fun updateIconShape(shapeId: String) {
        context.idroidDataStore.edit { it[Keys.ICON_SHAPE_ID] = shapeId }
    }

    suspend fun updateAccent(accentId: String) {
        context.idroidDataStore.edit { it[Keys.ACCENT_ID] = accentId }
    }

    suspend fun updateThemeMode(themeModeId: String) {
        context.idroidDataStore.edit { it[Keys.THEME_MODE_ID] = themeModeId }
    }

    suspend fun updateClockStyle(clockStyleId: String) {
        context.idroidDataStore.edit { it[Keys.CLOCK_STYLE_ID] = clockStyleId }
    }

    suspend fun updateShowAppLabels(show: Boolean) {
        context.idroidDataStore.edit { it[Keys.SHOW_APP_LABELS] = show }
    }

    suspend fun updateShowHomeWidgets(show: Boolean) {
        context.idroidDataStore.edit { it[Keys.SHOW_HOME_WIDGETS] = show }
    }

    suspend fun updateShowDynamicIsland(show: Boolean) {
        context.idroidDataStore.edit { it[Keys.SHOW_DYNAMIC_ISLAND] = show }
    }

    suspend fun updateShowBatteryInIsland(show: Boolean) {
        context.idroidDataStore.edit { it[Keys.SHOW_BATTERY_IN_ISLAND] = show }
    }

    suspend fun updateShowDockBlur(show: Boolean) {
        context.idroidDataStore.edit { it[Keys.SHOW_DOCK_BLUR] = show }
    }

    suspend fun updateShowHijriDate(show: Boolean) {
        context.idroidDataStore.edit { it[Keys.SHOW_HIJRI_DATE] = show }
    }

    suspend fun updateStartWithLockScreen(startLocked: Boolean) {
        context.idroidDataStore.edit { it[Keys.START_WITH_LOCK_SCREEN] = startLocked }
    }

    suspend fun updateIconSizeScale(scale: Float) {
        context.idroidDataStore.edit { it[Keys.ICON_SIZE_SCALE] = scale.coerceIn(0.85f, 1.15f) }
    }

    suspend fun updateQuickNote(note: String) {
        context.idroidDataStore.edit { it[Keys.QUICK_NOTE] = note }
    }

    suspend fun updatePinnedDock(ids: List<String>) {
        context.idroidDataStore.edit { prefs ->
            prefs[Keys.PINNED_DOCK_IDS] = ids.distinct().take(4).joinToString(",")
        }
    }

    suspend fun toggleHiddenApp(appId: String) {
        context.idroidDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_APP_IDS] ?: emptySet()
            prefs[Keys.HIDDEN_APP_IDS] = if (appId in current) current - appId else current + appId
        }
    }

    suspend fun resetAll() {
        context.idroidDataStore.edit { it.clear() }
    }
}
