package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SystemExtendedColors(
    val cyanGlow: Color = SystemCyanBright,
    val gold: Color = EstateGold,
    val goldDeep: Color = EstateGoldDeep,
    val emerald: Color = ClearEmerald,
    val emeraldContainer: Color = ClearEmeraldContainer,
    val crimson: Color = PenaltyCrimsonBright,
    val crimsonSoft: Color = PenaltyCrimson,
    val crimsonContainer: Color = PenaltyContainer,
    val violet: Color = RankViolet,
    val violetContainer: Color = RankVioletContainer,
    val frameBorder: Color = HologramBorder,
    val gridLine: Color = Color(0x1838BDF8),
    val surfaceGlass: Color = Color(0xCC0D1B33)
)

val LocalSystemColors = staticCompositionLocalOf { SystemExtendedColors() }

private val EstateDarkColorScheme = darkColorScheme(
    primary = SystemCyan,
    onPrimary = OnSystemCyan,
    primaryContainer = Color(0xFF0D2E4D),
    onPrimaryContainer = SystemCyanBright,
    secondary = EstateGold,
    onSecondary = OnEstateGold,
    secondaryContainer = Color(0xFF3A2706),
    onSecondaryContainer = EstateGold,
    tertiary = RankViolet,
    onTertiary = Color(0xFF1F0738),
    tertiaryContainer = RankVioletContainer,
    onTertiaryContainer = RankViolet,
    background = ObsidianVoid,
    onBackground = TextStarlight,
    surface = ObsidianNavy,
    onSurface = TextStarlight,
    surfaceVariant = HologramSurface,
    onSurfaceVariant = TextMist,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianNavy,
    surfaceContainer = HologramSurface,
    surfaceContainerHigh = HologramElevated,
    surfaceContainerHighest = Color(0xFF1D345C),
    outline = HologramBorder,
    outlineVariant = Color(0xFF152946),
    error = PenaltyCrimsonBright,
    onError = OnPenaltyCrimson,
    errorContainer = PenaltyContainer,
    onErrorContainer = PenaltyCrimson
)

@Composable
fun EstateSystemTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalSystemColors provides SystemExtendedColors()) {
        MaterialTheme(
            colorScheme = EstateDarkColorScheme,
            typography = EstateTypography,
            content = content
        )
    }
}

object EstateTheme {
    val systemColors: SystemExtendedColors
        @Composable get() = LocalSystemColors.current
}
