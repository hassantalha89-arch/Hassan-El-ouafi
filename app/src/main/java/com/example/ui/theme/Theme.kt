package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LousinLightColorScheme = lightColorScheme(
    primary = BurnishedGold,
    onPrimary = Color.White,
    primaryContainer = BurnishedGoldContainer,
    onPrimaryContainer = EspressoInk,
    secondary = MajorelleBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3ECFB),
    onSecondaryContainer = Color(0xFF102A57),
    tertiary = DamaskRose,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE2E8),
    onTertiaryContainer = Color(0xFF5D1326),
    background = AlabasterBg,
    onBackground = EspressoInk,
    surface = AlabasterBg,
    onSurface = EspressoInk,
    surfaceVariant = WarmIvorySurface,
    onSurfaceVariant = MutedTaupe,
    surfaceContainerLow = CardIvoryElevated,
    surfaceContainer = WarmIvorySurface,
    surfaceContainerHigh = Color(0xFFEEE2D3),
    outline = HairlineSand,
    outlineVariant = HairlineSand
)

private val LousinDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBg,
    primaryContainer = ChampagneGoldContainer,
    onPrimaryContainer = CreamSilkText,
    secondary = MajorelleSky,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1C2F54),
    onSecondaryContainer = Color(0xFFDCE7FF),
    tertiary = Color(0xFFF07B96),
    onTertiary = ObsidianBg,
    tertiaryContainer = Color(0xFF4F1D2C),
    onTertiaryContainer = Color(0xFFFFD9E1),
    background = ObsidianBg,
    onBackground = CreamSilkText,
    surface = ObsidianBg,
    onSurface = CreamSilkText,
    surfaceVariant = SmokedSurface,
    onSurfaceVariant = WarmStoneMuted,
    surfaceContainerLow = SmokedSurface,
    surfaceContainer = CardSmokedElevated,
    surfaceContainerHigh = Color(0xFF2D233D),
    outline = DarkHairline,
    outlineVariant = DarkHairline
)

val LousinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LousinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LousinDarkColorScheme else LousinLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LousinTypography,
        shapes = LousinShapes,
        content = content
    )
}
