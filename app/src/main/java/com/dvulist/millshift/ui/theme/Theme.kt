package com.dvulist.millshift.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Pine, onPrimary = Color.White,
    background = Color(0xFFF3F6F4), onBackground = Color(0xFF152D27),
    surface = Color.White, onSurface = Color(0xFF152D27),
    onSurfaceVariant = Color(0xFF536860), surfaceVariant = Color(0xFFE7EEEA),
    primaryContainer = Color(0xFFD6F5E4), onPrimaryContainer = Color(0xFF10553C),
    outlineVariant = Color(0xFFDCE6E0), outline = Color(0xFF73877E),
    secondaryContainer = Color(0xFFFCECCA), onSecondaryContainer = Color(0xFF774509)
)

private val Dark = darkColorScheme(
    primary = Mint, onPrimary = Pine,
    background = Color(0xFF101A17), onBackground = Color(0xFFE4F1EB),
    surface = Color(0xFF1B2925), onSurface = Color(0xFFE4F1EB),
    onSurfaceVariant = Color(0xFFB4C9C0), surfaceVariant = Color(0xFF2D4039),
    primaryContainer = Color(0xFF214F3C), onPrimaryContainer = Mint,
    outlineVariant = Color(0xFF3B5049), outline = Color(0xFF849D94),
    secondaryContainer = Color(0xFF503B1D), onSecondaryContainer = Color(0xFFFFDC9A)
)

@Composable
fun MillShiftTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Dark else Light, typography = Typography, content = content)
}
