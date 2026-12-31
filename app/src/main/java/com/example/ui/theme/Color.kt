package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.LumiaAccent

/**
 * Authentic Windows Phone 8.1 / Windows 10 Mobile / Nokia Lumia accent palette.
 */
val LumiaAccents: List<LumiaAccent> = listOf(
    LumiaAccent("Cobalt", Color(0xFF0078D7), 0xFF0078D7L),
    LumiaAccent("Cyan", Color(0xFF1BA1E2), 0xFF1BA1E2L),
    LumiaAccent("Lumia Blue", Color(0xFF0050EF), 0xFF0050EFL),
    LumiaAccent("Teal", Color(0xFF00ABA9), 0xFF00ABA9L),
    LumiaAccent("Emerald", Color(0xFF008A00), 0xFF008A00L),
    LumiaAccent("Green", Color(0xFF60A917), 0xFF60A917L),
    LumiaAccent("Lime", Color(0xFFA4C400), 0xFFA4C400L),
    LumiaAccent("Mango", Color(0xFFF0A30A), 0xFFF0A30AL),
    LumiaAccent("Amber", Color(0xFFE3C800), 0xFFE3C800L),
    LumiaAccent("Orange", Color(0xFFFA6800), 0xFFFA6800L),
    LumiaAccent("Vermilion", Color(0xFFD24726), 0xFFD24726L),
    LumiaAccent("Crimson", Color(0xFFA20025), 0xFFA20025L),
    LumiaAccent("Red", Color(0xFFE51400), 0xFFE51400L),
    LumiaAccent("Magenta", Color(0xFFD80073), 0xFFD80073L),
    LumiaAccent("Pink", Color(0xFFF472D0), 0xFFF472D0L),
    LumiaAccent("Violet", Color(0xFFAA00FF), 0xFFAA00FFL),
    LumiaAccent("Indigo", Color(0xFF6A00FF), 0xFF6A00FFL),
    LumiaAccent("Mauve", Color(0xFF76608A), 0xFF76608AL),
    LumiaAccent("Steel", Color(0xFF647687), 0xFF647687L),
    LumiaAccent("Slate", Color(0xFF3E4A59), 0xFF3E4A59L),
)

// Core Metro surface colors
val MetroPureBlack = Color(0xFF000000)
val MetroDarkSurface = Color(0xFF141414)
val MetroDarkElevated = Color(0xFF1F1F1F)
val MetroDarkBorder = Color(0xFF333333)
val MetroDarkMuted = Color(0xFFAAAAAA)

val MetroPureWhite = Color(0xFFFFFFFF)
val MetroLightSurface = Color(0xFFF2F2F2)
val MetroLightElevated = Color(0xFFE6E6E6)
val MetroLightBorder = Color(0xFFCCCCCC)
val MetroLightMuted = Color(0xFF555555)

fun accentColorFromArgb(argb: Long): Color = Color(argb.toInt())

fun contrastContentColor(background: Color): Color {
    val luminance = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    return if (luminance > 0.62f) Color(0xFF111111) else Color.White
}
