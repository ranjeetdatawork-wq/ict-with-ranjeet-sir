package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class AccentPalette(
    val index: Int,
    val name: String,
    val primary: Color, // --t1
    val dark: Color,    // --t2
    val isQuad: Boolean = false
)

val AppPalettes: List<AccentPalette> = listOf(
    AccentPalette(0, "Indigo", Color(0xFF6366F1), Color(0xFF312E81)),
    AccentPalette(1, "Blue", Color(0xFF3B82F6), Color(0xFF1E3A8A)),
    AccentPalette(2, "Sky", Color(0xFF0EA5E9), Color(0xFF075985)),
    AccentPalette(3, "Teal", Color(0xFF14B8A6), Color(0xFF115E59)),
    AccentPalette(4, "Green", Color(0xFF22A755), Color(0xFF14532D)),
    AccentPalette(5, "Olive", Color(0xFF65A30D), Color(0xFF365314)),
    AccentPalette(6, "Orange", Color(0xFFF97316), Color(0xFF9A3412)),
    AccentPalette(7, "Red", Color(0xFFEF4444), Color(0xFF7F1D1D)),
    AccentPalette(8, "Pink", Color(0xFFEC4899), Color(0xFF831843)),
    AccentPalette(9, "Purple", Color(0xFFA855F7), Color(0xFF581C87)),
    AccentPalette(10, "Brown", Color(0xFFC08427), Color(0xFF5C3A10)),
    AccentPalette(11, "Slate", Color(0xFF64748B), Color(0xFF1E293B)),
    AccentPalette(12, "Yellow", Color(0xFFC9960C), Color(0xFF713F12)),
    AccentPalette(13, "Black", Color(0xFF6B7280), Color(0xFF111827)),
    AccentPalette(14, "Grey", Color(0xFF9CA3AF), Color(0xFF374151)),
    AccentPalette(15, "Yellow Blue Black Grey", Color(0xFF2563EB), Color(0xFF111827), isQuad = true)
)

// Core semantic colors from HTML CSS
val WarmCreamBg = Color(0xFFFFF9DB)
val CardWhite = Color(0xFFFFFFFF)
val InkNavy = Color(0xFF14213D)
val MutedSlate = Color(0xFF55617A)
val LineBorder = Color(0xFFDBE1EC)
val SoftGold = Color(0xFFFBF3E1)
val GoldAccent = Color(0xFFE0B45C)
val GoldBright = Color(0xFFFACC15)
val GoldBorder = Color(0xFFB8860B)
val GoldTitle = Color(0xFF8A6508)
val NeonCyan = Color(0xFF22D3EE)
val NeonMagenta = Color(0xFFFF2BD6)
val DealGreen = Color(0xFF16A34A)
val CorrectGreen = Color(0xFF15803D)
val CorrectGreenBorder = Color(0xFF86EFAC)
val WrongRed = Color(0xFFB91C1C)
val WrongRedBorder = Color(0xFFFCA5A5)
val CertCream = Color(0xFFFFFDF5)
val SilverTop = Color(0xFFFFFFFF)
val SilverMid = Color(0xFFEEF0F3)
val SilverBottom = Color(0xFFC9CED6)
val SilverBorder = Color(0xFFB6BCC6)
val SilverShadow = Color(0xFF8A919C)
val ActiveSlateTop = Color(0xFF7B8391)
val ActiveSlateMid = Color(0xFF4B5563)
val ActiveSlateBottom = Color(0xFF2F3845)
val ActiveSlateShadow = Color(0xFF1A202B)
val BadgeDarkBg = Color(0xFF0B1026)
