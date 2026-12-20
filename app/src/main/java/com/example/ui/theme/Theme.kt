package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.BusinessPalette
import com.example.data.BusinessPreset
import com.example.data.BusinessPresets

val LocalBusinessPreset = staticCompositionLocalOf { BusinessPresets.byKey("other") }
val LocalBusinessPalette = staticCompositionLocalOf { BusinessPresets.byKey("other").palette }

@Composable
fun UpnessTheme(
    preset: BusinessPreset = BusinessPresets.byKey("other"),
    content: @Composable () -> Unit
) {
    val p: BusinessPalette = preset.palette
    val colorScheme = if (p.isDark) {
        darkColorScheme(
            primary = p.accent,
            onPrimary = p.onAccent,
            primaryContainer = p.tint,
            onPrimaryContainer = p.accent,
            secondary = p.mint,
            onSecondary = p.paper,
            secondaryContainer = p.soft,
            onSecondaryContainer = p.ink,
            tertiary = p.gold,
            background = p.paper,
            onBackground = p.ink,
            surface = p.card,
            onSurface = p.ink,
            surfaceVariant = p.soft,
            onSurfaceVariant = p.mute,
            outline = p.line,
            error = p.rose
        )
    } else {
        lightColorScheme(
            primary = p.accent,
            onPrimary = p.onAccent,
            primaryContainer = p.tint,
            onPrimaryContainer = p.accentDark,
            secondary = p.mint,
            onSecondary = p.card,
            secondaryContainer = p.soft,
            onSecondaryContainer = p.ink,
            tertiary = p.gold,
            background = p.paper,
            onBackground = p.ink,
            surface = p.card,
            onSurface = p.ink,
            surfaceVariant = p.soft,
            onSurfaceVariant = p.mute,
            outline = p.line,
            error = p.rose
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(p.buttonRadius),
        large = RoundedCornerShape(p.cardRadius),
        extraLarge = RoundedCornerShape(24.dp)
    )

    CompositionLocalProvider(
        LocalBusinessPreset provides preset,
        LocalBusinessPalette provides p
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildUpnessTypography(preset.fontKind),
            shapes = shapes,
            content = content
        )
    }
}
