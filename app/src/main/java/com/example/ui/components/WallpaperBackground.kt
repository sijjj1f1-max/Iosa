package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.model.IDroidPreferences

@Composable
fun WallpaperBackground(
    preferences: IDroidPreferences,
    modifier: Modifier = Modifier,
    darkenOverlayAlpha: Float = 0.20f,
) {
    val wallpaper = preferences.wallpaper
    val customUri = preferences.customWallpaperUri

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = Pair(wallpaper.id, customUri),
            animationSpec = tween(durationMillis = 420),
            label = "wallpaper_crossfade",
        ) { (_, uri) ->
            if (!uri.isNullOrBlank()) {
                AsyncImage(
                    model = uri,
                    contentDescription = "خلفية مخصصة",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Image(
                    painter = painterResource(id = wallpaper.resId),
                    contentDescription = wallpaper.titleAr,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        // Subtle vertical gradient scrim so labels, widgets, and icons stay crisp on every wallpaper
        val baseDark = if (wallpaper.isLightBackground && customUri.isNullOrBlank()) {
            darkenOverlayAlpha.coerceAtLeast(0.32f)
        } else {
            darkenOverlayAlpha
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = (baseDark + 0.16f).coerceAtMost(0.62f)),
                        0.45f to Color.Black.copy(alpha = (baseDark * 0.55f).coerceAtLeast(0.06f)),
                        1f to Color.Black.copy(alpha = (baseDark + 0.22f).coerceAtMost(0.68f)),
                    )
                )
        )
    }
}
