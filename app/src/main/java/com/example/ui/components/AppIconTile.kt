package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppItem
import com.example.model.BuiltInAction
import com.example.model.IconShapeStyle

fun iconShapeFor(style: IconShapeStyle, sizeDp: Dp): Shape {
    return if (style == IconShapeStyle.CIRCLE) {
        CircleShape
    } else {
        RoundedCornerShape(sizeDp * style.cornerFraction)
    }
}

private data class BuiltInIconSpec(
    val icon: ImageVector,
    val gradient: List<Color>,
    val tint: Color = Color.White,
)

private fun builtInSpec(action: BuiltInAction): BuiltInIconSpec = when (action) {
    BuiltInAction.APP_STORE -> BuiltInIconSpec(
        icon = Icons.Rounded.ShoppingBag,
        gradient = listOf(Color(0xFF2CC2FF), Color(0xFF0066FF)),
    )
    BuiltInAction.PHONE_DIAL -> BuiltInIconSpec(
        icon = Icons.Rounded.Phone,
        gradient = listOf(Color(0xFF4BE37A), Color(0xFF17B850)),
    )
    BuiltInAction.MESSAGES -> BuiltInIconSpec(
        icon = Icons.Rounded.ChatBubble,
        gradient = listOf(Color(0xFF64E676), Color(0xFF1CC24B)),
    )
    BuiltInAction.BROWSER -> BuiltInIconSpec(
        icon = Icons.Rounded.Explore,
        gradient = listOf(Color(0xFF39B9FF), Color(0xFF006EFF)),
    )
    BuiltInAction.CAMERA -> BuiltInIconSpec(
        icon = Icons.Rounded.CameraAlt,
        gradient = listOf(Color(0xFF4C5361), Color(0xFF1D222B)),
    )
    BuiltInAction.GALLERY -> BuiltInIconSpec(
        icon = Icons.Rounded.PhotoLibrary,
        gradient = listOf(Color(0xFFFF7A59), Color(0xFF9B51E0)),
    )
    BuiltInAction.MAPS -> BuiltInIconSpec(
        icon = Icons.Rounded.Map,
        gradient = listOf(Color(0xFF4CD9A4), Color(0xFF2196F3)),
    )
    BuiltInAction.CLOCK -> BuiltInIconSpec(
        icon = Icons.Rounded.AccessTimeFilled,
        gradient = listOf(Color(0xFF252A36), Color(0xFF0A0D14)),
    )
    BuiltInAction.WALLPAPERS -> BuiltInIconSpec(
        icon = Icons.Rounded.Wallpaper,
        gradient = listOf(Color(0xFF6D5DF6), Color(0xFF2575FC)),
    )
    BuiltInAction.CONTROL_CENTER -> BuiltInIconSpec(
        icon = Icons.Rounded.Tune,
        gradient = listOf(Color(0xFF536976), Color(0xFF292E49)),
    )
    BuiltInAction.LOCK_SCREEN -> BuiltInIconSpec(
        icon = Icons.Rounded.Lock,
        gradient = listOf(Color(0xFF00C6FF), Color(0xFF0052D4)),
    )
    BuiltInAction.IDROID_SETTINGS -> BuiltInIconSpec(
        icon = Icons.Rounded.Widgets,
        gradient = listOf(Color(0xFF8E9EAB), Color(0xFF46525E)),
    )
    BuiltInAction.SYSTEM_SETTINGS -> BuiltInIconSpec(
        icon = Icons.Rounded.Settings,
        gradient = listOf(Color(0xFF9BA4B5), Color(0xFF525866)),
    )
}

@Composable
fun AppIconVisual(
    app: AppItem,
    iconShapeStyle: IconShapeStyle,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val shape = iconShapeFor(iconShapeStyle, size)
    val builtIn = app.builtInAction

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        if (builtIn != null) {
            val spec = builtInSpec(builtIn)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(spec.gradient))
                    .border(
                        width = 0.75.dp,
                        color = Color.White.copy(alpha = 0.24f),
                        shape = shape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = app.label,
                    tint = spec.tint,
                    modifier = Modifier.size(size * 0.56f),
                )
            }
        } else {
            val bitmap = remember(app.id, app.iconDrawable) {
                app.iconDrawable?.toSafeBitmap(128)
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF4B6CB7), Color(0xFF182848)))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = app.label.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.4f).sp,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppItem,
    iconShapeStyle: IconShapeStyle,
    iconSize: Dp,
    showLabel: Boolean,
    isEditMode: Boolean,
    isPinnedToDock: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wiggleAngle = if (isEditMode) {
        val transition = rememberInfiniteTransition(label = "jiggle_${app.id}")
        val angle by transition.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 150, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "jiggle_angle",
        )
        angle
    } else {
        0f
    }

    Column(
        modifier = modifier
            .widthIn(min = 56.dp)
            .graphicsLayer { rotationZ = wiggleAngle }
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("app_tile_${app.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            AppIconVisual(
                app = app,
                iconShapeStyle = iconShapeStyle,
                size = iconSize,
            )

            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-5).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPinnedToDock) MaterialTheme.colorScheme.primary
                            else Color(0xE6FFFFFF)
                        )
                        .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPinnedToDock) Icons.Rounded.PushPin else Icons.Rounded.Add,
                        contentDescription = if (isPinnedToDock) "مثبّت في الشريط" else "تثبيت في الشريط",
                        tint = if (isPinnedToDock) Color.White else Color.Black,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .graphicsLayer {
                        shadowElevation = 2f
                    },
            )
        }
    }
}

private fun Drawable.toSafeBitmap(targetPx: Int): Bitmap? {
    return try {
        if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
            return bitmap
        }
        val width = if (intrinsicWidth > 0) intrinsicWidth.coerceAtMost(targetPx) else targetPx
        val height = if (intrinsicHeight > 0) intrinsicHeight.coerceAtMost(targetPx) else targetPx
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    } catch (_: Exception) {
        null
    }
}
