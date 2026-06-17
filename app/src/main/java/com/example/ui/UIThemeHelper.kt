package com.example.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle

data class ColorPalette(
    val primary: Color,
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val btnNormal: Color,
    val btnOperator: Color,
    val btnResult: Color,
    val gridBorder: Color,
    val glowColor: Color
)

object UIThemeHelper {

    fun getPalette(themeName: String): ColorPalette {
        return when (themeName) {
            "Cyber Neon" -> ColorPalette(
                primary = Color(0xFF00E6FF), // Neon Cyan
                background = Color(0xFF030303), // Deep Void Black
                surface = Color(0x1800E6FF), // Glowing transparent Cyan Card
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFF00E6FF),
                accent = Color(0xFFFF007F), // Neon Fuchsia Pink
                btnNormal = Color(0xFF121212),
                btnOperator = Color(0xFF222222),
                btnResult = Color(0xFFFF007F),
                gridBorder = Color(0x3300E6FF),
                glowColor = Color(0xFF00E6FF)
            )
            "Liquid Glass" -> ColorPalette(
                primary = Color(0xFF00C6FF), // Ice blue
                background = Color(0xFF0A1128), // Frozen midnight Navy
                surface = Color(0x22FFFFFF), // Opal glassmorphic translucency
                textPrimary = Color(0xFFF1F5F9),
                textSecondary = Color(0xFF94A3B8),
                accent = Color(0xFF0072FF), // Royal cobalt
                btnNormal = Color(0x1A64748B),
                btnOperator = Color(0x33475569),
                btnResult = Color(0xFF00C6FF),
                gridBorder = Color(0x26FFFFFF),
                glowColor = Color(0x5500C6FF)
            )
            "Tesla Minimal" -> ColorPalette(
                primary = Color(0xFFFFFFFF), // Stark white
                background = Color(0xFF090909), // Satin black carbon
                surface = Color(0xFF1E1E1E), // Matte alloy charcoal
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0x88FFFFFF),
                accent = Color(0xFFE5E5EA),
                btnNormal = Color(0xFF141414),
                btnOperator = Color(0xFF2C2C2E),
                btnResult = Color(0xFFFFFFFF),
                gridBorder = Color(0x1AFFFFFF),
                glowColor = Color(0x22FFFFFF)
            )
            "Iron Man HUD" -> ColorPalette(
                primary = Color(0xFFFF9500), // Holographic Amber Orange
                background = Color(0xFF0A0202), // Stark deep Crimson Void
                surface = Color(0x1CFF3B30), // Warning red glass matrix
                textPrimary = Color(0xFFFFE4C4),
                textSecondary = Color(0xFFFF9500),
                accent = Color(0xFF00D2FF), // Reactant core blue
                btnNormal = Color(0xFF1C0A0A),
                btnOperator = Color(0xFF330C0C),
                btnResult = Color(0xFFFF3B30),
                gridBorder = Color(0x33FF9500),
                glowColor = Color(0xFFFF9500)
            )
            "Cosmic Slate" -> ColorPalette(
                primary = Color(0xFFBF5AF2), // Nebula violet
                background = Color(0xFF050510), // Deep space black void
                surface = Color(0x1A7D52FF), // Galaxy dust purple
                textPrimary = Color(0xFFF2F2F7),
                textSecondary = Color(0xFFA2A2B5),
                accent = Color(0xFF30D158), // Emerald alien green
                btnNormal = Color(0xFF0B0A1A),
                btnOperator = Color(0xFF191632),
                btnResult = Color(0xFFBF5AF2),
                gridBorder = Color(0x26BF5AF2),
                glowColor = Color(0xFFBF5AF2)
            )
            else -> getPalette("Cyber Neon")
        }
    }

    fun getFontFamily(fontName: String): FontFamily {
        return when (fontName) {
            "Space Grotesk" -> FontFamily.SansSerif
            "JetBrains Mono" -> FontFamily.Monospace
            "Cyberpunk" -> FontFamily.Serif
            "Futuristic" -> FontFamily.Monospace
            "Tech HUD" -> FontFamily.Monospace
            "Rounded" -> FontFamily.Default
            else -> FontFamily.Default
        }
    }

    fun getTextStyle(fontName: String, sizeSpan: Int, palette: ColorPalette): TextStyle {
        val baseFont = getFontFamily(fontName)
        return when (fontName) {
            "Space Grotesk" -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = sizeSpan.sp,
                letterSpacing = (-0.5).sp,
                color = palette.textPrimary
            )
            "JetBrains Mono" -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.Medium,
                fontSize = sizeSpan.sp,
                letterSpacing = 0.sp,
                color = palette.textPrimary
            )
            "Cyberpunk" -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.Bold,
                fontSize = sizeSpan.sp,
                letterSpacing = 1.sp,
                color = palette.textPrimary
            )
            "Futuristic" -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = sizeSpan.sp,
                letterSpacing = 1.5.sp,
                color = palette.textPrimary
            )
            "Tech HUD" -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.Bold,
                fontSize = sizeSpan.sp,
                letterSpacing = 0.8.sp,
                color = palette.textPrimary
            )
            "Rounded" -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.Normal,
                fontSize = sizeSpan.sp,
                letterSpacing = (-0.2).sp,
                color = palette.textPrimary
            )
            else -> TextStyle(
                fontFamily = baseFont,
                fontWeight = FontWeight.Normal,
                fontSize = sizeSpan.sp,
                color = palette.textPrimary
            )
        }
    }
}
