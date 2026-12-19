package com.example.model

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import com.example.R

enum class LauncherWallpaper(
    val id: String,
    val titleAr: String,
    @DrawableRes val resId: Int,
    val isLightBackground: Boolean = false,
) {
    AURORA("aurora", "الشفق الأزرق", R.drawable.img_wallpaper_aurora, false),
    DESERT("desert", "كثبان التيتانيوم", R.drawable.img_wallpaper_desert, false),
    OCEAN("ocean", "زجاج المحيط", R.drawable.img_wallpaper_ocean, false),
    PRISM("prism", "ضوء المنشور", R.drawable.img_wallpaper_prism, true);

    companion object {
        fun fromId(id: String): LauncherWallpaper = entries.firstOrNull { it.id == id } ?: AURORA
    }
}

enum class IconShapeStyle(val id: String, val titleAr: String, val cornerFraction: Float) {
    SQUIRCLE("squircle", "آيفون القياسي", 0.24f),
    ROUNDED("rounded", "زوايا ناعمة", 0.34f),
    CIRCLE("circle", "دائري", 0.50f);

    companion object {
        fun fromId(id: String): IconShapeStyle = entries.firstOrNull { it.id == id } ?: SQUIRCLE
    }
}

enum class AccentPalette(val id: String, val titleAr: String) {
    BLUE("blue", "أزرق"),
    TITANIUM("titanium", "سماوي"),
    VIOLET("violet", "بنفسجي"),
    EMERALD("emerald", "زمردي"),
    CORAL("coral", "مرجاني");

    companion object {
        fun fromId(id: String): AccentPalette = entries.firstOrNull { it.id == id } ?: BLUE
    }
}

enum class ClockStyle(val id: String, val titleAr: String) {
    BOLD_MODERN("bold", "عصري عريض"),
    CLASSIC("classic", "كلاسيكي"),
    SLEEK_LIGHT("sleek", "أنيق ناعم");

    companion object {
        fun fromId(id: String): ClockStyle = entries.firstOrNull { it.id == id } ?: BOLD_MODERN
    }
}

enum class ThemeMode(val id: String, val titleAr: String) {
    DARK("dark", "داكن"),
    LIGHT("light", "فاتح"),
    AUTO("auto", "تلقائي");

    companion object {
        fun fromId(id: String): ThemeMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class AppCategory(val titleAr: String) {
    COMMUNICATION("التواصل"),
    PRODUCTIVITY("الإنتاجية"),
    MEDIA("الوسائط والصور"),
    TOOLS("الأدوات"),
    SYSTEM("النظام"),
    OTHER("تطبيقات أخرى"),
}

enum class BuiltInAction {
    APP_STORE,
    IDROID_SETTINGS,
    WALLPAPERS,
    CONTROL_CENTER,
    LOCK_SCREEN,
    PHONE_DIAL,
    MESSAGES,
    CAMERA,
    BROWSER,
    GALLERY,
    MAPS,
    CLOCK,
    SYSTEM_SETTINGS,
}

data class AppItem(
    val id: String,
    val label: String,
    val packageName: String?,
    val activityName: String? = null,
    val category: AppCategory = AppCategory.OTHER,
    val iconDrawable: Drawable? = null,
    val builtInAction: BuiltInAction? = null,
    val badgeCount: Int = 0,
)

data class IDroidPreferences(
    val wallpaperId: String = LauncherWallpaper.AURORA.id,
    val customWallpaperUri: String? = null,
    val iconShapeId: String = IconShapeStyle.SQUIRCLE.id,
    val accentId: String = AccentPalette.BLUE.id,
    val themeModeId: String = ThemeMode.DARK.id,
    val clockStyleId: String = ClockStyle.BOLD_MODERN.id,
    val showAppLabels: Boolean = true,
    val showHomeWidgets: Boolean = true,
    val showDynamicIsland: Boolean = true,
    val showBatteryInIsland: Boolean = true,
    val showDockBlur: Boolean = true,
    val showHijriDate: Boolean = true,
    val startWithLockScreen: Boolean = false,
    val iconSizeScale: Float = 1.0f,
    val quickNote: String = "تخصيص واجهة iDroid وتجربة مركز التحكم والجزيرة التفاعلية",
    val pinnedDockIds: List<String> = listOf(
        "builtin_phone",
        "builtin_messages",
        "builtin_browser",
        "builtin_camera",
    ),
    val hiddenAppIds: Set<String> = emptySet(),
) {
    val wallpaper: LauncherWallpaper get() = LauncherWallpaper.fromId(wallpaperId)
    val iconShape: IconShapeStyle get() = IconShapeStyle.fromId(iconShapeId)
    val accent: AccentPalette get() = AccentPalette.fromId(accentId)
    val themeMode: ThemeMode get() = ThemeMode.fromId(themeModeId)
    val clockStyle: ClockStyle get() = ClockStyle.fromId(clockStyleId)
}

data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = false,
    val isWifiEnabled: Boolean = false,
    val isMobileConnected: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val isAirplaneModeOn: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val hasFlashlight: Boolean = false,
    val isRotationLocked: Boolean = false,
    val ringerMode: Int = 2, // AudioManager.RINGER_MODE_NORMAL
    val mediaVolume: Float = 0.5f,
    val screenBrightness: Float = 0.72f,
    val storageUsedGb: Float = 0f,
    val storageTotalGb: Float = 1f,
    val memoryUsedGb: Float = 0f,
    val memoryTotalGb: Float = 1f,
    val isDefaultLauncher: Boolean = false,
    val networkLabel: String = "غير متصل",
)

data class IslandTimerState(
    val isRunning: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 300,
)

enum class IpaDownloadStatus(val titleAr: String) {
    PENDING("بالانتظار"),
    RUNNING("جاري التحميل"),
    SUCCESSFUL("مكتمل"),
    FAILED("فشل التحميل"),
    IMPORTED("تم الاستيراد"),
}

data class IpaDownloadRecord(
    val id: String,
    val fileName: String,
    val sourceUrl: String,
    val downloadManagerId: Long = -1L,
    val status: IpaDownloadStatus = IpaDownloadStatus.PENDING,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = -1L,
    val bundleId: String? = null,
    val version: String? = null,
    val appDisplayName: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

enum class ActiveModalScreen {
    NONE,
    APP_STORE,
    SETTINGS,
    WALLPAPERS,
    SEARCH,
}
