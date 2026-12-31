package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Bundled Google Fonts closely recreating Windows Phone / Windows 10 Mobile Segoe UI & Segoe WP Light:
 * - Work Sans: crisp geometric humanist display font for oversized Metro headers & clock numerals
 * - Open Sans: ultra-legible humanist sans for tile captions, app list entries, and settings
 */
val MetroDisplayFont = FontFamily(
    Font(R.font.work_sans, FontWeight.Light),
    Font(R.font.work_sans, FontWeight.Normal),
    Font(R.font.work_sans, FontWeight.SemiBold)
)

val MetroBodyFont = FontFamily(
    Font(R.font.open_sans, FontWeight.Normal),
    Font(R.font.open_sans, FontWeight.Medium),
    Font(R.font.open_sans, FontWeight.SemiBold)
)

fun buildMetroTypography(scale: Float = 1.0f): Typography {
    fun s(size: Float) = (size * scale).sp
    return Typography(
        displayLarge = TextStyle(
            fontFamily = MetroDisplayFont,
            fontWeight = FontWeight.Light,
            fontSize = s(52f),
            lineHeight = s(54f),
            letterSpacing = (-1.6).sp
        ),
        displayMedium = TextStyle(
            fontFamily = MetroDisplayFont,
            fontWeight = FontWeight.Light,
            fontSize = s(38f),
            lineHeight = s(42f),
            letterSpacing = (-1.0).sp
        ),
        displaySmall = TextStyle(
            fontFamily = MetroDisplayFont,
            fontWeight = FontWeight.Light,
            fontSize = s(28f),
            lineHeight = s(32f),
            letterSpacing = (-0.6).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = MetroDisplayFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(24f),
            lineHeight = s(28f),
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(20f),
            lineHeight = s(24f),
            letterSpacing = (-0.2).sp
        ),
        titleLarge = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(17f),
            lineHeight = s(22f),
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(15f),
            lineHeight = s(20f),
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(15f),
            lineHeight = s(21f),
            letterSpacing = 0.1.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(13f),
            lineHeight = s(18f),
            letterSpacing = 0.15.sp
        ),
        labelLarge = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = s(13f),
            lineHeight = s(16f),
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = s(11.5f),
            lineHeight = s(14f),
            letterSpacing = 0.2.sp
        ),
        labelSmall = TextStyle(
            fontFamily = MetroBodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = s(10f),
            lineHeight = s(12f),
            letterSpacing = 0.4.sp
        )
    )
}
