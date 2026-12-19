package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceTelemetry
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.StatusBatteryAmber
import com.example.ui.theme.StatusBatteryGreen
import com.example.ui.theme.StatusBatteryRed
import com.example.ui.util.DateTimeHelper
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun GlassWidgetCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0x6E121824))
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.20f), shape = shape)
            .then(clickableMod)
            .padding(14.dp),
    ) {
        content()
    }
}

@Composable
fun ClockDateWidget(
    showHijriDate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }

    GlassWidgetCard(
        modifier = modifier
            .height(142.dp)
            .testTag("widget_clock"),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = DateTimeHelper.formatShortDayAr(now),
                color = AccentAmber,
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = DateTimeHelper.formatTime12(now),
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = DateTimeHelper.formatAmPmAr(now),
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = DateTimeHelper.formatGregorianDateAr(now),
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showHijriDate) {
                val hijri = remember(now) { DateTimeHelper.formatHijriDateAr(now) }
                if (hijri.isNotBlank()) {
                    Text(
                        text = hijri,
                        color = Color.White.copy(alpha = 0.68f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun BatteryTelemetryWidget(
    telemetry: DeviceTelemetry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val batteryColor = when {
        telemetry.isCharging -> StatusBatteryGreen
        telemetry.batteryPercent <= 20 -> StatusBatteryRed
        telemetry.batteryPercent <= 40 -> StatusBatteryAmber
        else -> StatusBatteryGreen
    }

    GlassWidgetCard(
        modifier = modifier
            .height(142.dp)
            .testTag("widget_battery"),
        onClick = onClick,
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "البطارية",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelLarge,
                )
                if (telemetry.isCharging) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "يشحن",
                        tint = batteryColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(58.dp),
                ) {
                    val sweep = (telemetry.batteryPercent / 100f).coerceIn(0f, 1f) * 360f
                    Canvas(modifier = Modifier.size(58.dp)) {
                        val stroke = 7.dp.toPx()
                        val inset = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = Color.White.copy(alpha = 0.16f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = batteryColor,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                    Icon(
                        imageVector = if (telemetry.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryFull
                        },
                        contentDescription = "نسبة البطارية",
                        tint = batteryColor,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Column {
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                    Text(
                        text = telemetry.networkLabel,
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceMetersWidget(
    telemetry: DeviceTelemetry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val storageRatio = (telemetry.storageUsedGb / telemetry.storageTotalGb).coerceIn(0f, 1f)
    val memRatio = (telemetry.memoryUsedGb / telemetry.memoryTotalGb).coerceIn(0f, 1f)

    GlassWidgetCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_meters"),
        onClick = onClick,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "حالة الجهاز الحقيقية",
                color = Color.White,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            MeterBarRow(
                icon = Icons.Rounded.Storage,
                label = "التخزين",
                valueText = "${DateTimeHelper.formatGb(telemetry.storageUsedGb)} / ${DateTimeHelper.formatGb(telemetry.storageTotalGb)} GB",
                progress = storageRatio,
                color = AccentBlue,
            )
            MeterBarRow(
                icon = Icons.Rounded.Memory,
                label = "الذاكرة RAM",
                valueText = "${DateTimeHelper.formatGb(telemetry.memoryUsedGb)} / ${DateTimeHelper.formatGb(telemetry.memoryTotalGb)} GB",
                progress = memRatio,
                color = AccentTeal,
            )
        }
    }
}

@Composable
private fun MeterBarRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valueText: String,
    progress: Float,
    color: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Text(
                text = valueText,
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color),
            )
        }
    }
}

@Composable
fun QuickNoteWidget(
    note: String,
    onSaveNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var editing by remember { mutableStateOf(false) }
    var draft by remember(note) { mutableStateOf(note) }

    GlassWidgetCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_quick_note"),
        onClick = {
            draft = note
            editing = true
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AccentAmber.copy(alpha = 0.25f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "ملاحظة سريعة",
                        tint = AccentAmber,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp),
                    )
                }
                Text(
                    text = "ملاحظة سريعة",
                    color = AccentAmber,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(
                text = note.ifBlank { "اضغط هنا لكتابة ملاحظة..." },
                color = Color.White.copy(alpha = if (note.isBlank()) 0.55f else 0.92f),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("تعديل الملاحظة") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("اكتب ملاحظتك هنا...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_note_input"),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveNote(draft.trim())
                        editing = false
                    },
                    modifier = Modifier.testTag("quick_note_save_button"),
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editing = false }) {
                    Text("إلغاء")
                }
            },
        )
    }
}
