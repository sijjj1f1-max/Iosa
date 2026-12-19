package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceTelemetry
import com.example.model.IslandTimerState
import com.example.ui.theme.DynamicIslandBlack
import com.example.ui.theme.StatusBatteryAmber
import com.example.ui.theme.StatusBatteryGreen
import com.example.ui.theme.StatusBatteryRed
import com.example.ui.util.DateTimeHelper

@Composable
fun DynamicIslandPill(
    isExpanded: Boolean,
    showBattery: Boolean,
    telemetry: DeviceTelemetry,
    timerState: IslandTimerState,
    onToggleExpand: () -> Unit,
    onStartOrToggleTimer: (Int) -> Unit,
    onResetTimer: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val batteryColor = when {
        telemetry.isCharging -> StatusBatteryGreen
        telemetry.batteryPercent <= 20 -> StatusBatteryRed
        telemetry.batteryPercent <= 40 -> StatusBatteryAmber
        else -> StatusBatteryGreen
    }

    val shape = RoundedCornerShape(if (isExpanded) 32.dp else 999.dp)

    Box(
        modifier = modifier
            .shadow(elevation = if (isExpanded) 20.dp else 8.dp, shape = shape)
            .clip(shape)
            .background(DynamicIslandBlack)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (isExpanded) 0.16f else 0.10f),
                shape = shape,
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = 380f,
                )
            )
            .clickable(onClick = onToggleExpand)
            .testTag("dynamic_island"),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = isExpanded,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "island_mode",
        ) { expanded ->
            if (!expanded) {
                // Compact interactive pill
                Row(
                    modifier = Modifier
                        .widthIn(min = 126.dp)
                        .height(36.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    if (timerState.remainingSeconds > 0) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "المؤقت",
                            tint = StatusBatteryAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = DateTimeHelper.formatSeconds(timerState.remainingSeconds),
                            color = StatusBatteryAmber,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    } else {
                        // Subtle sensor dot aesthetic
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A2233))
                                .border(1.dp, Color(0xFF334155), CircleShape),
                        )
                    }

                    if (showBattery) {
                        Spacer(modifier = Modifier.width(2.dp))
                        if (telemetry.isCharging) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "يشحن",
                                tint = batteryColor,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            color = batteryColor,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }
                }
            } else {
                // Expanded interactive dashboard inside Dynamic Island
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Live Battery badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (telemetry.isCharging) {
                                    Icons.Rounded.BatteryChargingFull
                                } else {
                                    Icons.Rounded.BatteryFull
                                },
                                contentDescription = "البطارية",
                                tint = batteryColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                            if (telemetry.isCharging) {
                                Text(
                                    text = "يشحن",
                                    color = batteryColor,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }

                        // Live Network badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (telemetry.isWifiConnected || telemetry.isMobileConnected) {
                                    Icons.Rounded.Wifi
                                } else {
                                    Icons.Rounded.WifiOff
                                },
                                contentDescription = telemetry.networkLabel,
                                tint = if (telemetry.isWifiConnected) Color(0xFF60A5FA) else Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = telemetry.networkLabel,
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    // Live Countdown Timer control row
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF141821),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "مؤقت سريع",
                                    tint = StatusBatteryAmber,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = if (timerState.remainingSeconds > 0) {
                                            DateTimeHelper.formatSeconds(timerState.remainingSeconds)
                                        } else {
                                            "مؤقت 05:00"
                                        },
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                    Text(
                                        text = if (timerState.isRunning) "يعمل الآن" else "اضغط للتشغيل",
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 11.sp,
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onResetTimer,
                                    modifier = Modifier.testTag("island_timer_reset"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "إعادة ضبط المؤقت",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { onStartOrToggleTimer(300) },
                                    modifier = Modifier.testTag("island_timer_toggle"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(StatusBatteryAmber),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (timerState.isRunning) {
                                                Icons.Rounded.Pause
                                            } else {
                                                Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = if (timerState.isRunning) "إيقاف المؤقت" else "تشغيل المؤقت",
                                            tint = Color.Black,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            onClick = onOpenControlCenter,
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1F2738),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("island_control_center_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "مركز التحكم",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "مركز التحكم",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenLockScreen,
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1F2738),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("island_lock_screen_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "شاشة القفل",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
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
        }
    }
}
