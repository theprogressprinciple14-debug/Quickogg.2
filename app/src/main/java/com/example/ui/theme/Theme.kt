package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class QuickoggExtraColors(
    val wordmark: Color,
    val softGreen: Color,
    val line: Color,
    val muted: Color,
    val amber: Color,
    val warnBg: Color,
    val warnFg: Color,
    val badBg: Color,
    val badFg: Color,
    val blueBg: Color,
    val blueFg: Color,
    val orange: Color,
    val orangeLight: Color,
    val sun: Color,
)

private val LightExtraColors = QuickoggExtraColors(
    wordmark = QgWordmarkLight,
    softGreen = QgSoftLight,
    line = QgLineLight,
    muted = QgMutedLight,
    amber = QgAmberLight,
    warnBg = QgWarnBgLight,
    warnFg = QgWarnFgLight,
    badBg = QgBadBgLight,
    badFg = QgBadFgLight,
    blueBg = QgBlueBgLight,
    blueFg = QgBlueFgLight,
    orange = QgOrange,
    orangeLight = QgOrangeLight,
    sun = QgSun,
)

private val DarkExtraColors = QuickoggExtraColors(
    wordmark = QgWordmarkDark,
    softGreen = QgSoftDark,
    line = QgLineDark,
    muted = QgMutedDark,
    amber = QgAmberDark,
    warnBg = QgWarnBgDark,
    warnFg = QgWarnFgDark,
    badBg = QgBadBgDark,
    badFg = QgBadFgDark,
    blueBg = QgBlueBgDark,
    blueFg = QgBlueFgDark,
    orange = QgOrange,
    orangeLight = QgOrangeLight,
    sun = QgSun,
)

val LocalQuickoggColors = staticCompositionLocalOf { LightExtraColors }

private val QuickoggLightColorScheme = lightColorScheme(
    primary = QgGreenLight,
    onPrimary = QgOnGreenLight,
    primaryContainer = QgSoftLight,
    onPrimaryContainer = QgWordmarkLight,
    secondary = QgOrange,
    onSecondary = Color.White,
    background = QgBgLight,
    onBackground = QgInkLight,
    surface = QgSurfaceLight,
    onSurface = QgInkLight,
    surfaceVariant = QgSoftLight,
    onSurfaceVariant = QgMutedLight,
    outline = QgLineLight,
    error = QgRedLight,
    onError = Color.White,
)

private val QuickoggDarkColorScheme = darkColorScheme(
    primary = QgGreenDark,
    onPrimary = QgOnGreenDark,
    primaryContainer = QgSoftDark,
    onPrimaryContainer = QgWordmarkDark,
    secondary = QgOrangeLight,
    onSecondary = Color.White,
    background = QgBgDark,
    onBackground = QgInkDark,
    surface = QgSurfaceDark,
    onSurface = QgInkDark,
    surfaceVariant = QgSoftDark,
    onSurfaceVariant = QgMutedDark,
    outline = QgLineDark,
    error = QgRedDark,
    onError = Color.Black,
)

@Composable
fun QuickoggTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) QuickoggDarkColorScheme else QuickoggLightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalQuickoggColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuickoggTypography,
            content = content,
        )
    }
}

object QuickoggColors {
    val current: QuickoggExtraColors
        @Composable get() = LocalQuickoggColors.current
}
