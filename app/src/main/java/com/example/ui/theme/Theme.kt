package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Razor-sharp 0dp corner geometry faithful to Windows Phone / Windows 10 Mobile Metro design.
 */
val MetroShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

data class LumiaExtraColors(
    val accent: Color,
    val onAccent: Color,
    val mutedText: Color,
    val hairline: Color,
    val elevatedSurface: Color,
    val isDark: Boolean
)

val LocalLumiaColors = staticCompositionLocalOf {
    LumiaExtraColors(
        accent = Color(0xFF0078D7),
        onAccent = Color.White,
        mutedText = MetroDarkMuted,
        hairline = MetroDarkBorder,
        elevatedSurface = MetroDarkElevated,
        isDark = true
    )
}

@Composable
fun LumiaStartTheme(
    isDarkTheme: Boolean = true,
    accentColor: Color = Color(0xFF0078D7),
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val onAccent = contrastContentColor(accentColor)
    val colorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = 0.85f),
            onPrimaryContainer = onAccent,
            secondary = accentColor,
            onSecondary = onAccent,
            background = MetroPureBlack,
            onBackground = Color.White,
            surface = MetroDarkSurface,
            onSurface = Color.White,
            surfaceVariant = MetroDarkElevated,
            onSurfaceVariant = MetroDarkMuted,
            outline = MetroDarkBorder,
            error = Color(0xFFE51400),
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = 0.9f),
            onPrimaryContainer = onAccent,
            secondary = accentColor,
            onSecondary = onAccent,
            background = MetroPureWhite,
            onBackground = Color(0xFF111111),
            surface = MetroLightSurface,
            onSurface = Color(0xFF111111),
            surfaceVariant = MetroLightElevated,
            onSurfaceVariant = MetroLightMuted,
            outline = MetroLightBorder,
            error = Color(0xFFA20025),
            onError = Color.White
        )
    }

    val extra = LumiaExtraColors(
        accent = accentColor,
        onAccent = onAccent,
        mutedText = if (isDarkTheme) MetroDarkMuted else MetroLightMuted,
        hairline = if (isDarkTheme) MetroDarkBorder else MetroLightBorder,
        elevatedSurface = if (isDarkTheme) MetroDarkElevated else MetroLightElevated,
        isDark = isDarkTheme
    )

    CompositionLocalProvider(LocalLumiaColors provides extra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildMetroTypography(fontScale),
            shapes = MetroShapes,
            content = content
        )
    }
}
