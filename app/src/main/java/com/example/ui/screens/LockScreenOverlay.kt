package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStyle
import com.example.model.DeviceTelemetry
import com.example.model.IDroidPreferences
import com.example.model.IslandTimerState
import com.example.ui.components.WallpaperBackground
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.StatusBatteryAmber
import com.example.ui.theme.StatusBatteryGreen
import com.example.ui.util.DateTimeHelper
import kotlinx.coroutines.delay
import java.util.Date
import kotlin.math.roundToInt

@Composable
fun LockScreenOverlay(
    visible: Boolean,
    preferences: IDroidPreferences,
    telemetry: DeviceTelemetry,
    timerState: IslandTimerState,
    onUnlock: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenCamera: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
    ) {
        BackHandler(onBack = onUnlock)

        var now by remember { mutableStateOf(Date()) }
        LaunchedEffect(Unit) {
            while (true) {
                now = Date()
                delay(15_000L)
            }
        }

        var dragOffsetY by remember { mutableFloatStateOf(0f) }
        val animatedOffsetY by animateFloatAsState(
            targetValue = dragOffsetY,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 350f),
            label = "lock_drag_offset",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, animatedOffsetY.roundToInt().coerceAtMost(0)) }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffsetY < -140f) {
                                dragOffsetY = 0f
                                onUnlock()
                            } else {
                                dragOffsetY = 0f
                            }
                        },
                        onDragCancel = { dragOffsetY = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragOffsetY = (dragOffsetY + dragAmount).coerceAtMost(0f)
                        },
                    )
                }
                .testTag("lock_screen_overlay"),
        ) {
            WallpaperBackground(
                preferences = preferences,
                darkenOverlayAlpha = 0.28f,
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top Lock glyph
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "مقفول",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Date line (Arabic Gregorian + optional Hijri)
                Text(
                    text = DateTimeHelper.formatGregorianDateAr(now),
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                )
                if (preferences.showHijriDate) {
                    val hijri = remember(now) { DateTimeHelper.formatHijriDateAr(now) }
                    if (hijri.isNotBlank()) {
                        Text(
                            text = hijri,
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                // Customizable Giant Clock
                val clockFont = when (preferences.clockStyle) {
                    ClockStyle.BOLD_MODERN -> ReadexProFontFamily
                    ClockStyle.CLASSIC -> CairoFontFamily
                    ClockStyle.SLEEK_LIGHT -> ReadexProFontFamily
                }
                val clockWeight = when (preferences.clockStyle) {
                    ClockStyle.BOLD_MODERN -> FontWeight.Bold
                    ClockStyle.CLASSIC -> FontWeight.SemiBold
                    ClockStyle.SLEEK_LIGHT -> FontWeight.Normal
                }
                val clockSize = when (preferences.clockStyle) {
                    ClockStyle.BOLD_MODERN -> 88.sp
                    ClockStyle.CLASSIC -> 80.sp
                    ClockStyle.SLEEK_LIGHT -> 92.sp
                }

                Text(
                    text = DateTimeHelper.formatTime12(now),
                    color = Color.White.copy(alpha = 0.95f),
                    fontFamily = clockFont,
                    fontWeight = clockWeight,
                    fontSize = clockSize,
                    lineHeight = clockSize,
                    letterSpacing = (-2).sp,
                    modifier = Modifier.graphicsLayer {
                        shadowElevation = 6f
                    },
                )

                Spacer(modifier = Modifier.weight(1f))

                // Translucent real status cards (no fake notifications!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (timerState.remainingSeconds > 0) {
                        LockStatusBanner(
                            icon = Icons.Rounded.Timer,
                            iconTint = StatusBatteryAmber,
                            title = "مؤقت الجزيرة التفاعلية",
                            subtitle = DateTimeHelper.formatSeconds(timerState.remainingSeconds) +
                                if (timerState.isRunning) " • قيد التشغيل" else " • متوقف مؤقتاً",
                        )
                    }

                    LockStatusBanner(
                        icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                        iconTint = StatusBatteryGreen,
                        title = "البطارية ${telemetry.batteryPercent}%" + if (telemetry.isCharging) " • جاري الشحن" else "",
                        subtitle = "الشبكة: ${telemetry.networkLabel}",
                        trailingIcon = Icons.Rounded.Wifi,
                    )

                    if (preferences.quickNote.isNotBlank()) {
                        LockStatusBanner(
                            icon = Icons.Rounded.EditNote,
                            iconTint = Color(0xFFFFC145),
                            title = "ملاحظتك المثبتة",
                            subtitle = preferences.quickNote,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Corner Flashlight & Camera Circular Glass Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onToggleFlashlight,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("lock_flashlight_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(
                                    if (telemetry.isFlashlightOn) Color.White
                                    else Color(0x70161D2B)
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (telemetry.isFlashlightOn) {
                                    Icons.Rounded.FlashlightOn
                                } else {
                                    Icons.Rounded.FlashlightOff
                                },
                                contentDescription = "الكشاف",
                                tint = if (telemetry.isFlashlightOn) Color.Black else Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }

                    // Swipe Up / Tap to Unlock prompt
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onUnlock)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("lock_unlock_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "فتح القفل",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "اسحب للأعلى للفتح",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }

                    IconButton(
                        onClick = onOpenCamera,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("lock_camera_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(0x70161D2B))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "الكاميرا",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Home Indicator bar
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.85f)),
                )
            }
        }
    }
}

@Composable
private fun LockStatusBanner(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailingIcon: ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0x7A161D2B))
            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
