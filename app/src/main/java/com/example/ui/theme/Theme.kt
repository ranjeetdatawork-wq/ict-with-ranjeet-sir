package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalAccentPalette = staticCompositionLocalOf { AppPalettes[0] }

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun IctRanjeetTheme(
    paletteIndex: Int = 0,
    content: @Composable () -> Unit
) {
    val palette = AppPalettes.getOrElse(paletteIndex) { AppPalettes[0] }
    val colorScheme = lightColorScheme(
        primary = palette.primary,
        onPrimary = Color.White,
        primaryContainer = palette.primary.copy(alpha = 0.14f),
        onPrimaryContainer = palette.dark,
        secondary = palette.dark,
        onSecondary = Color.White,
        secondaryContainer = SoftGold,
        onSecondaryContainer = InkNavy,
        tertiary = GoldAccent,
        onTertiary = InkNavy,
        background = WarmCreamBg,
        onBackground = InkNavy,
        surface = CardWhite,
        onSurface = InkNavy,
        surfaceVariant = Color.White,
        onSurfaceVariant = MutedSlate,
        outline = palette.primary.copy(alpha = 0.35f),
        outlineVariant = LineBorder,
        error = WrongRed,
        onError = Color.White
    )

    CompositionLocalProvider(LocalAccentPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
