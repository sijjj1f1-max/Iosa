package com.example.system

import android.app.ActivityManager
import android.app.WallpaperManager
import android.app.role.RoleManager
import android.bluetooth.BluetoothManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.BuiltInAction
import com.example.model.DeviceTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

enum class SystemPanelType {
    WIFI,
    BLUETOOTH,
    INTERNET,
    AIRPLANE,
    DISPLAY,
    SOUND,
    BATTERY,
    ROTATION,
    HOME_LAUNCHER,
    SYSTEM_SETTINGS,
}

object DeviceController {

    fun builtInApps(): List<AppItem> = listOf(
        AppItem("builtin_app_store", "آب ستور", null, category = AppCategory.SYSTEM, builtInAction = BuiltInAction.APP_STORE),
        AppItem("builtin_phone", "الهاتف", null, category = AppCategory.COMMUNICATION, builtInAction = BuiltInAction.PHONE_DIAL),
        AppItem("builtin_messages", "الرسائل", null, category = AppCategory.COMMUNICATION, builtInAction = BuiltInAction.MESSAGES),
        AppItem("builtin_browser", "المتصفح", null, category = AppCategory.COMMUNICATION, builtInAction = BuiltInAction.BROWSER),
        AppItem("builtin_camera", "الكاميرا", null, category = AppCategory.MEDIA, builtInAction = BuiltInAction.CAMERA),
        AppItem("builtin_gallery", "الصور", null, category = AppCategory.MEDIA, builtInAction = BuiltInAction.GALLERY),
        AppItem("builtin_maps", "الخرائط", null, category = AppCategory.TOOLS, builtInAction = BuiltInAction.MAPS),
        AppItem("builtin_clock", "الساعة", null, category = AppCategory.TOOLS, builtInAction = BuiltInAction.CLOCK),
        AppItem("builtin_wallpapers", "الخلفيات", null, category = AppCategory.SYSTEM, builtInAction = BuiltInAction.WALLPAPERS),
        AppItem("builtin_control_center", "مركز التحكم", null, category = AppCategory.SYSTEM, builtInAction = BuiltInAction.CONTROL_CENTER),
        AppItem("builtin_lock_screen", "شاشة القفل", null, category = AppCategory.SYSTEM, builtInAction = BuiltInAction.LOCK_SCREEN),
        AppItem("builtin_idroid_settings", "إعدادات iDroid", null, category = AppCategory.SYSTEM, builtInAction = BuiltInAction.IDROID_SETTINGS),
        AppItem("builtin_system_settings", "إعدادات الجهاز", null, category = AppCategory.SYSTEM, builtInAction = BuiltInAction.SYSTEM_SETTINGS),
    )

    suspend fun loadInstalledApps(context: Context): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val myPkg = context.packageName
        val deviceApps = resolved
            .filter { it.activityInfo.packageName != myPkg }
            .distinctBy { it.activityInfo.packageName + "/" + it.activityInfo.name }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val icon = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                AppItem(
                    id = "pkg_${pkg}_${act}",
                    label = label,
                    packageName = pkg,
                    activityName = act,
                    category = categorizePackage(pkg, label),
                    iconDrawable = icon,
                )
            }
            .sortedBy { it.label.lowercase() }

        builtInApps() + deviceApps
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val text = "$pkg $label".lowercase()
        return when {
            listOf("phone", "dialer", "mms", "message", "sms", "mail", "gmail", "whatsapp", "telegram", "chat", "contact", "chrome", "browser", "firefox", "edge", "social", "instagram", "twitter", "snap", "tiktok", "facebook", "هاتف", "رسائل", "تواصل", "بريد", "واتساب").any { text.contains(it) } ->
                AppCategory.COMMUNICATION
            listOf("camera", "gallery", "photo", "music", "spotify", "youtube", "video", "media", "netflix", "podcast", "recorder", "audio", "كاميرا", "صور", "موسيقى", "فيديو", "يوتيوب").any { text.contains(it) } ->
                AppCategory.MEDIA
            listOf("note", "calendar", "doc", "sheet", "drive", "office", "keep", "task", "todo", "pdf", "word", "slack", "zoom", "meet", "ملاحظ", "تقويم", "ملف").any { text.contains(it) } ->
                AppCategory.PRODUCTIVITY
            listOf("setting", "system", "security", "permission", "update", "launcher", "store", "vending", "play", "إعدادات", "النظام", "المتجر").any { text.contains(it) } ->
                AppCategory.SYSTEM
            listOf("calc", "clock", "alarm", "map", "weather", "compass", "flashlight", "file", "manager", "translate", "ساعة", "حاسبة", "خرائط", "طقس", "ملفات").any { text.contains(it) } ->
                AppCategory.TOOLS
            else -> AppCategory.OTHER
        }
    }

    fun readDeviceTelemetry(
        context: Context,
        isFlashlightOn: Boolean,
        currentScreenBrightness: Float,
    ): DeviceTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val network = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(network)
        val isWifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isMobileConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val isWifiEnabled = try {
            wifiManager?.isWifiEnabled == true
        } catch (_: Exception) {
            isWifiConnected
        }

        val btEnabled = try {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            btManager?.adapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }

        val airplaneOn = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        } catch (_: Exception) {
            false
        }

        val rotationLocked = try {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 0
        } catch (_: Exception) {
            false
        }

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        val currentVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 5
        val maxVol = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val volumeFraction = currentVol.toFloat() / maxVol.toFloat()

        // Storage stats (real device internal storage)
        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.blockCountLong * statFs.blockSizeLong
        val availBytes = statFs.availableBlocksLong * statFs.blockSizeLong
        val gb = 1024f * 1024f * 1024f
        val storageTotalGb = (totalBytes / gb).coerceAtLeast(1f)
        val storageUsedGb = ((totalBytes - availBytes) / gb).coerceAtLeast(0f)

        // Memory stats (real device RAM)
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val memTotalGb = (memInfo.totalMem / gb).coerceAtLeast(1f)
        val memUsedGb = ((memInfo.totalMem - memInfo.availMem) / gb).coerceAtLeast(0f)

        val hasFlash = findTorchCameraId(context) != null
        val isDefaultLauncher = isIDroidDefaultLauncher(context)

        val networkLabel = when {
            airplaneOn -> "وضع الطيران"
            isWifiConnected -> "واي فاي"
            isMobileConnected -> "بيانات الجوال"
            else -> "غير متصل"
        }

        return DeviceTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            isWifiConnected = isWifiConnected,
            isWifiEnabled = isWifiEnabled,
            isMobileConnected = isMobileConnected,
            isBluetoothEnabled = btEnabled,
            isAirplaneModeOn = airplaneOn,
            isFlashlightOn = isFlashlightOn && hasFlash,
            hasFlashlight = hasFlash,
            isRotationLocked = rotationLocked,
            ringerMode = ringerMode,
            mediaVolume = volumeFraction,
            screenBrightness = currentScreenBrightness,
            storageUsedGb = storageUsedGb,
            storageTotalGb = storageTotalGb,
            memoryUsedGb = memUsedGb,
            memoryTotalGb = memTotalGb,
            isDefaultLauncher = isDefaultLauncher,
            networkLabel = networkLabel,
        )
    }

    private fun findTorchCameraId(context: Context): String? {
        return try {
            val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
            camManager.cameraIdList.firstOrNull { id ->
                val chars = camManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
        } catch (_: Exception) {
            null
        }
    }

    fun setFlashlight(context: Context, enable: Boolean): Boolean {
        return try {
            val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
            val torchId = findTorchCameraId(context) ?: return false
            camManager.setTorchMode(torchId, enable)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun setMediaVolume(context: Context, fraction: Float): Float {
        val clamped = fraction.coerceIn(0f, 1f)
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return clamped
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (clamped * maxVol).toInt().coerceIn(0, maxVol)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            target.toFloat() / maxVol.toFloat()
        } catch (_: Exception) {
            clamped
        }
    }

    fun cycleRingerMode(context: Context): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
            val nextMode = when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_NORMAL
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            audioManager.ringerMode = nextMode
            true
        } catch (_: SecurityException) {
            openSystemPanel(context, SystemPanelType.SOUND)
            false
        }
    }

    fun isIDroidDefaultLauncher(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                }
            }
            val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
            val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            resolveInfo?.activityInfo?.packageName == context.packageName
        } catch (_: Exception) {
            false
        }
    }

    fun openSystemPanel(context: Context, type: SystemPanelType) {
        val intent = when (type) {
            SystemPanelType.WIFI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_WIFI)
            } else {
                Intent(Settings.ACTION_WIFI_SETTINGS)
            }
            SystemPanelType.INTERNET -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            } else {
                Intent(Settings.ACTION_WIRELESS_SETTINGS)
            }
            SystemPanelType.BLUETOOTH -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            SystemPanelType.AIRPLANE -> Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
            SystemPanelType.DISPLAY -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            SystemPanelType.SOUND -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_VOLUME)
            } else {
                Intent(Settings.ACTION_SOUND_SETTINGS)
            }
            SystemPanelType.BATTERY -> Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            SystemPanelType.ROTATION -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            SystemPanelType.HOME_LAUNCHER -> Intent(Settings.ACTION_HOME_SETTINGS)
            SystemPanelType.SYSTEM_SETTINGS -> Intent(Settings.ACTION_SETTINGS)
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                // Ignore if device has no settings handler
            }
        }
    }

    fun launchApp(context: Context, item: AppItem): Boolean {
        val action = item.builtInAction
        if (action != null) {
            return launchBuiltInIntent(context, action)
        }
        val pkg = item.packageName ?: return false
        return try {
            val intent = if (!item.activityName.isNullOrBlank()) {
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName(pkg, item.activityName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
            } else {
                context.packageManager.getLaunchIntentForPackage(pkg)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            if (intent != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun launchBuiltInIntent(context: Context, action: BuiltInAction): Boolean {
        val intent = when (action) {
            BuiltInAction.PHONE_DIAL -> Intent(Intent.ACTION_DIAL)
            BuiltInAction.MESSAGES -> Intent(Intent.ACTION_VIEW, Uri.parse("sms:"))
            BuiltInAction.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            BuiltInAction.BROWSER -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            BuiltInAction.GALLERY -> Intent(Intent.ACTION_VIEW).apply { type = "image/*" }
            BuiltInAction.MAPS -> Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))
            BuiltInAction.CLOCK -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            BuiltInAction.SYSTEM_SETTINGS -> Intent(Settings.ACTION_SETTINGS)
            else -> return false
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun applySystemWallpaper(
        context: Context,
        drawableResId: Int,
        customUriString: String?,
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val wm = WallpaperManager.getInstance(context)
            val bitmap: Bitmap? = if (!customUriString.isNullOrBlank()) {
                val uri = Uri.parse(customUriString)
                val stream: InputStream? = context.contentResolver.openInputStream(uri)
                stream.use { BitmapFactory.decodeStream(it) }
            } else {
                BitmapFactory.decodeResource(context.resources, drawableResId)
            }
            if (bitmap != null) {
                wm.setBitmap(bitmap)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }
}
