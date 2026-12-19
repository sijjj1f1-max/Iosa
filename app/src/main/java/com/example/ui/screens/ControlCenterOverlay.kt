package com.example.ui.screens

import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessAlarm
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveModalScreen
import com.example.model.DeviceTelemetry
import com.example.system.SystemPanelType
import com.example.ui.theme.StatusAirplaneOrange
import com.example.ui.theme.StatusBatteryGreen
import com.example.ui.theme.StatusBtBlue
import com.example.ui.theme.StatusDataGreen
import com.example.ui.theme.StatusFlashYellow
import com.example.ui.theme.StatusWifiBlue
import com.example.ui.util.DateTimeHelper

@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    telemetry: DeviceTelemetry,
    onDismiss: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleRinger: () -> Unit,
    onOpenSystemPanel: (SystemPanelType) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenModal: (ActiveModalScreen) -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
            initialOffsetY = { -it / 4 },
        ),
        exit = fadeOut() + slideOutVertically(
            targetOffsetY = { -it / 4 },
        ),
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xE8080D17),
                        1f to Color(0xD80D1422),
                    )
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onDismiss,
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("control_center_overlay"),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {},
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "مركز التحكم",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = "${telemetry.networkLabel} • البطارية ${telemetry.batteryPercent}%",
                            color = Color.White.copy(alpha = 0.68f),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("control_center_close_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إغلاق مركز التحكم",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Top Row: Connectivity Cluster (2x2) + Quick Status/Lock Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 2x2 Connectivity Cluster
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(166.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0x991E2636))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp))
                            .padding(14.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ConnectivityCircleButton(
                                    icon = Icons.Rounded.AirplanemodeActive,
                                    label = "الطيران",
                                    isActive = telemetry.isAirplaneModeOn,
                                    activeColor = StatusAirplaneOrange,
                                    onClick = { onOpenSystemPanel(SystemPanelType.AIRPLANE) },
                                    testTag = "cc_airplane_button",
                                )
                                ConnectivityCircleButton(
                                    icon = Icons.Rounded.CellTower,
                                    label = "البيانات",
                                    isActive = telemetry.isMobileConnected,
                                    activeColor = StatusDataGreen,
                                    onClick = { onOpenSystemPanel(SystemPanelType.INTERNET) },
                                    testTag = "cc_data_button",
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ConnectivityCircleButton(
                                    icon = Icons.Rounded.Wifi,
                                    label = "واي فاي",
                                    isActive = telemetry.isWifiConnected || telemetry.isWifiEnabled,
                                    activeColor = StatusWifiBlue,
                                    onClick = { onOpenSystemPanel(SystemPanelType.WIFI) },
                                    testTag = "cc_wifi_button",
                                )
                                ConnectivityCircleButton(
                                    icon = Icons.Rounded.Bluetooth,
                                    label = "بلوتوث",
                                    isActive = telemetry.isBluetoothEnabled,
                                    activeColor = StatusBtBlue,
                                    onClick = { onOpenSystemPanel(SystemPanelType.BLUETOOTH) },
                                    testTag = "cc_bluetooth_button",
                                )
                            }
                        }
                    }

                    // Device Power & Mode Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(166.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0x991E2636))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(28.dp))
                            .padding(14.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "حالة الهاتف",
                                    color = Color.White.copy(alpha = 0.75f),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Icon(
                                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                                    contentDescription = "البطارية",
                                    tint = StatusBatteryGreen,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Column {
                                Text(
                                    text = "${telemetry.batteryPercent}%",
                                    color = Color.White,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                                Text(
                                    text = "تخزين: ${DateTimeHelper.formatGb(telemetry.storageUsedGb)}/${DateTimeHelper.formatGb(telemetry.storageTotalGb)} GB",
                                    color = Color.White.copy(alpha = 0.65f),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Surface(
                                onClick = onOpenLockScreen,
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("cc_lock_screen_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "شاشة القفل",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "شاشة القفل",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }

                // Middle Row: Tactile Vertical Sliders (Brightness & Volume) + Flashlight & Ringer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Left column: Flashlight + Ringer + Rotation
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ControlActionTile(
                            icon = if (telemetry.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            label = if (telemetry.isFlashlightOn) "الكشاف مفعّل" else "الكشاف",
                            isActive = telemetry.isFlashlightOn,
                            activeContainerColor = Color.White,
                            activeContentColor = Color(0xFF141821),
                            onClick = onToggleFlashlight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("cc_flashlight_button"),
                        )
                        val isVibrate = telemetry.ringerMode == AudioManager.RINGER_MODE_VIBRATE
                        ControlActionTile(
                            icon = if (isVibrate) Icons.Rounded.Vibration else Icons.Rounded.NotificationsActive,
                            label = if (isVibrate) "اهتزاز" else "الرنين عام",
                            isActive = isVibrate,
                            activeContainerColor = StatusAirplaneOrange,
                            activeContentColor = Color.White,
                            onClick = onToggleRinger,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("cc_ringer_button"),
                        )
                    }

                    // Brightness Vertical Capsule Slider
                    VerticalGlassSlider(
                        value = telemetry.screenBrightness,
                        icon = Icons.Rounded.BrightnessHigh,
                        label = "السطوع",
                        fillColor = Color.White,
                        iconActiveTint = Color(0xFF141821),
                        onValueChange = onBrightnessChange,
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight()
                            .testTag("cc_brightness_slider"),
                    )

                    // Volume Vertical Capsule Slider
                    VerticalGlassSlider(
                        value = telemetry.mediaVolume,
                        icon = Icons.Rounded.VolumeUp,
                        label = "الصوت",
                        fillColor = Color.White,
                        iconActiveTint = Color(0xFF141821),
                        onValueChange = onVolumeChange,
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight()
                            .testTag("cc_volume_slider"),
                    )
                }

                // Bottom Utility Grid (Real Android Intents + iDroid Customization)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SmallUtilityTile(
                        icon = Icons.Rounded.CameraAlt,
                        label = "الكاميرا",
                        onClick = {
                            onDismiss()
                            onOpenCamera()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    SmallUtilityTile(
                        icon = Icons.Rounded.AccessAlarm,
                        label = "الساعة",
                        onClick = {
                            onDismiss()
                            onOpenClock()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    SmallUtilityTile(
                        icon = Icons.Rounded.ScreenRotation,
                        label = "الشاشة",
                        isActive = telemetry.isRotationLocked,
                        onClick = { onOpenSystemPanel(SystemPanelType.DISPLAY) },
                        modifier = Modifier.weight(1f),
                    )
                    SmallUtilityTile(
                        icon = Icons.Rounded.Wallpaper,
                        label = "الخلفيات",
                        onClick = { onOpenModal(ActiveModalScreen.WALLPAPERS) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Settings shortcut strip
                Surface(
                    onClick = { onOpenModal(ActiveModalScreen.SETTINGS) },
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0x991E2636),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                        .testTag("cc_settings_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "إعدادات iDroid",
                                tint = if (telemetry.isFlashlightOn) StatusFlashYellow else Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "تخصيص واجهة iDroid والإعدادات",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Text(
                            text = if (telemetry.isDefaultLauncher) "رئيسي" else "تفعيل",
                            color = if (telemetry.isDefaultLauncher) StatusBatteryGreen else MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectivityCircleButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isActive) activeColor else Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 10.5.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun ControlActionTile(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    activeContainerColor: Color,
    activeContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (isActive) activeContainerColor else Color(0x991E2636),
        modifier = modifier
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) activeContentColor else Color.White,
                modifier = Modifier.size(26.dp),
            )
            Text(
                text = label,
                color = if (isActive) activeContentColor else Color.White,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    fillColor: Color,
    iconActiveTint: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var heightPx by remember { mutableFloatStateOf(1f) }
    val shape = RoundedCornerShape(28.dp)
    val clamped = value.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0x991E2636))
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / heightPx
                    onValueChange((clamped + delta).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(fillColor),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (clamped > 0.25f) iconActiveTint else Color.White,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = "${(clamped * 100).toInt()}%",
                color = if (clamped > 0.15f) iconActiveTint else Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SmallUtilityTile(
    icon: ImageVector,
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (isActive) Color.White else Color(0x991E2636),
        modifier = modifier
            .height(74.dp)
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) Color(0xFF141821) else Color.White,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = label,
                color = if (isActive) Color(0xFF141821) else Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
