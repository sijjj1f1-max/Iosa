package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.AccentPalette

val IDroidShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

fun accentColorFor(palette: AccentPalette): Color = when (palette) {
    AccentPalette.BLUE -> AccentBlue
    AccentPalette.TITANIUM -> AccentTeal
    AccentPalette.VIOLET -> AccentViolet
    AccentPalette.EMERALD -> AccentEmerald
    AccentPalette.CORAL -> AccentCoral
}

@Composable
fun IDroidTheme(
    darkTheme: Boolean = true,
    accentPalette: AccentPalette = AccentPalette.BLUE,
    content: @Composable () -> Unit,
) {
    val accent = accentColorFor(accentPalette)
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = Color.White,
            secondary = AccentTeal,
            onSecondary = ObsidianBg,
            tertiary = AccentViolet,
            background = ObsidianBg,
            onBackground = OnDarkPrimary,
            surface = ObsidianSurface,
            onSurface = OnDarkPrimary,
            surfaceVariant = ObsidianElevated,
            onSurfaceVariant = OnDarkSecondary,
            outline = GlassDarkBorder,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.14f),
            onPrimaryContainer = accent,
            secondary = AccentTeal,
            onSecondary = OnLightPrimary,
            tertiary = AccentViolet,
            background = LightBg,
            onBackground = OnLightPrimary,
            surface = LightSurface,
            onSurface = OnLightPrimary,
            surfaceVariant = LightElevated,
            onSurfaceVariant = OnLightSecondary,
            outline = Color(0x22000000),
        )
    }

    // Enforce native Arabic RTL layout across the entire iDroid experience
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IDroidTypography,
            shapes = IDroidShapes,
            content = content,
        )
    }
}
