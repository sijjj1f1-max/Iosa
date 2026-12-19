package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AccentPalette
import com.example.model.ClockStyle
import com.example.model.DeviceTelemetry
import com.example.model.IDroidPreferences
import com.example.model.IconShapeStyle
import com.example.model.ThemeMode
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.StatusBatteryGreen
import com.example.ui.theme.accentColorFor

@Composable
fun SettingsScreen(
    preferences: IDroidPreferences,
    telemetry: DeviceTelemetry,
    onBack: () -> Unit,
    onOpenWallpapers: () -> Unit,
    onOpenLockScreenPreview: () -> Unit,
    onOpenControlCenterPreview: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onSelectIconShape: (String) -> Unit,
    onSelectAccent: (String) -> Unit,
    onSelectThemeMode: (String) -> Unit,
    onSelectClockStyle: (String) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onShowWidgetsChange: (Boolean) -> Unit,
    onShowDynamicIslandChange: (Boolean) -> Unit,
    onShowBatteryInIslandChange: (Boolean) -> Unit,
    onShowDockBlurChange: (Boolean) -> Unit,
    onShowHijriDateChange: (Boolean) -> Unit,
    onStartWithLockScreenChange: (Boolean) -> Unit,
    onIconSizeChange: (Float) -> Unit,
    onRefreshApps: () -> Unit,
    onResetAll: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Text(
                        text = "إعدادات iDroid",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                IconButton(
                    onClick = onRefreshApps,
                    modifier = Modifier.testTag("settings_refresh_apps_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "تحديث قائمة التطبيقات",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Hero Default Launcher Card
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                        AccentViolet.copy(alpha = 0.85f),
                                    )
                                )
                            )
                            .testTag("launcher_hero_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (telemetry.isDefaultLauncher) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.PhoneIphone
                                        },
                                        contentDescription = "المشغل الرئيسي",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (telemetry.isDefaultLauncher) {
                                            "iDroid هو المشغل الرئيسي الآن"
                                        } else {
                                            "حوّل هاتفك إلى واجهة آيفون"
                                        },
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        text = if (telemetry.isDefaultLauncher) {
                                            "جميع تطبيقاتك تعمل بنمط iDroid بسلاسة"
                                        } else {
                                            "عيّن iDroid كمشغل رئيسي ليظهر عند الضغط على زر الرئيسية"
                                        },
                                        color = Color.White.copy(alpha = 0.86f),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            Button(
                                onClick = onRequestDefaultLauncher,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0E172A),
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("set_default_launcher_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = if (telemetry.isDefaultLauncher) "إدارة المشغل الافتراضي" else "تعيين كمشغل رئيسي",
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Quick Preview Group
                item {
                    SettingsSectionTitle("معاينة فورية")
                    SettingsCardGroup {
                        SettingsActionRow(
                            icon = Icons.Rounded.Wallpaper,
                            iconBg = AccentViolet,
                            title = "الخلفيات والمظهر",
                            subtitle = if (!preferences.customWallpaperUri.isNullOrBlank()) "صورة مخصصة" else preferences.wallpaper.titleAr,
                            onClick = onOpenWallpapers,
                            testTag = "settings_wallpapers_row",
                        )
                        SettingsDivider()
                        SettingsActionRow(
                            icon = Icons.Rounded.Lock,
                            iconBg = AccentBlue,
                            title = "معاينة شاشة القفل",
                            subtitle = "اسحب للأعلى للفتح",
                            onClick = onOpenLockScreenPreview,
                            testTag = "settings_lock_preview_row",
                        )
                        SettingsDivider()
                        SettingsActionRow(
                            icon = Icons.Rounded.Tune,
                            iconBg = AccentTeal,
                            title = "فتح مركز التحكم",
                            subtitle = "الكشاف، السطوع، الصوت والشبكات",
                            onClick = onOpenControlCenterPreview,
                            testTag = "settings_cc_preview_row",
                        )
                    }
                }

                // Appearance & Theme Group
                item {
                    SettingsSectionTitle("الألوان والنمط")
                    SettingsCardGroup {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SquircleSettingIcon(Icons.Rounded.Palette, AccentCoral)
                                Text(
                                    text = "نمط المظهر",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    val selected = preferences.themeMode == mode
                                    ChoiceChipPill(
                                        label = mode.titleAr,
                                        selected = selected,
                                        onClick = { onSelectThemeMode(mode.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                            Text(
                                text = "لون التمييز",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AccentPalette.entries.forEach { palette ->
                                    val swatchColor = accentColorFor(palette)
                                    val selected = preferences.accent == palette
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectAccent(palette.id) }
                                            .padding(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(
                                                    width = if (selected) 3.dp else 0.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = palette.titleAr,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = palette.titleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Icons & Home Screen Layout
                item {
                    SettingsSectionTitle("الشاشة الرئيسية والأيقونات")
                    SettingsCardGroup {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SquircleSettingIcon(Icons.Rounded.GridView, AccentEmerald)
                                Text(
                                    text = "شكل الأيقونات",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                IconShapeStyle.entries.forEach { style ->
                                    ChoiceChipPill(
                                        label = style.titleAr,
                                        selected = preferences.iconShape == style,
                                        onClick = { onSelectIconShape(style.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "حجم الأيقونات",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${(preferences.iconSizeScale * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Slider(
                                value = preferences.iconSizeScale,
                                onValueChange = onIconSizeChange,
                                valueRange = 0.85f..1.15f,
                                modifier = Modifier.testTag("icon_size_slider"),
                            )
                        }
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Label,
                            iconBg = AccentBlue,
                            title = "إظهار أسماء التطبيقات",
                            checked = preferences.showAppLabels,
                            onCheckedChange = onShowLabelsChange,
                            testTag = "toggle_show_labels",
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Widgets,
                            iconBg = AccentAmber,
                            title = "إظهار الأدوات العلوية (الساعة والبطارية)",
                            checked = preferences.showHomeWidgets,
                            onCheckedChange = onShowWidgetsChange,
                            testTag = "toggle_show_widgets",
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.BlurOn,
                            iconBg = AccentViolet,
                            title = "ضبابية الشريط السفلي (Dock)",
                            checked = preferences.showDockBlur,
                            onCheckedChange = onShowDockBlurChange,
                            testTag = "toggle_dock_blur",
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.CalendarMonth,
                            iconBg = AccentCoral,
                            title = "إظهار التاريخ الهجري",
                            checked = preferences.showHijriDate,
                            onCheckedChange = onShowHijriDateChange,
                            testTag = "toggle_hijri_date",
                        )
                    }
                }

                // Dynamic Island & Lock Screen Group
                item {
                    SettingsSectionTitle("الجزيرة التفاعلية وشاشة القفل")
                    SettingsCardGroup {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Smartphone,
                            iconBg = Color(0xFF1E293B),
                            title = "تفعيل الجزيرة التفاعلية",
                            checked = preferences.showDynamicIsland,
                            onCheckedChange = onShowDynamicIslandChange,
                            testTag = "toggle_dynamic_island",
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.BatteryFull,
                            iconBg = StatusBatteryGreen,
                            title = "عرض البطارية داخل الجزيرة",
                            checked = preferences.showBatteryInIsland,
                            onCheckedChange = onShowBatteryInIslandChange,
                            testTag = "toggle_island_battery",
                        )
                        SettingsDivider()
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Lock,
                            iconBg = AccentBlue,
                            title = "بدء التشغيل بشاشة القفل",
                            checked = preferences.startWithLockScreen,
                            onCheckedChange = onStartWithLockScreenChange,
                            testTag = "toggle_start_locked",
                        )
                        SettingsDivider()
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SquircleSettingIcon(Icons.Rounded.Schedule, AccentTeal)
                                Text(
                                    text = "خط ساعة شاشة القفل",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ClockStyle.entries.forEach { style ->
                                    ChoiceChipPill(
                                        label = style.titleAr,
                                        selected = preferences.clockStyle == style,
                                        onClick = { onSelectClockStyle(style.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                // Reset option
                item {
                    SettingsCardGroup {
                        SettingsActionRow(
                            icon = Icons.Rounded.RestartAlt,
                            iconBg = AccentCoral,
                            title = "استعادة الإعدادات الافتراضية",
                            subtitle = "إعادة ضبط الخلفية والأيقونات والاختصارات",
                            onClick = { showResetConfirm = true },
                            testTag = "settings_reset_row",
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("استعادة الإعدادات الافتراضية") },
            text = { Text("هل تريد إعادة جميع إعدادات واجهة iDroid إلى الوضع الافتراضي؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetAll()
                    },
                ) {
                    Text("استعادة", color = AccentCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("إلغاء")
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
    )
}

@Composable
private fun SettingsCardGroup(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(22.dp),
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f),
    )
}

@Composable
private fun SquircleSettingIcon(icon: ImageVector, bgColor: Color) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SquircleSettingIcon(icon, iconBg)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SquircleSettingIcon(icon, iconBg)
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun ChoiceChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = modifier.height(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
