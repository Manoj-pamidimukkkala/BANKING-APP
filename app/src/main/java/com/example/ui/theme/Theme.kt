package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Helper color for dark container
private val ColorPrimaryContainerDark = androidx.compose.ui.graphics.Color(0xFF23252E)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimary,
    secondary = PurpleGradientEnd,
    tertiary = GreenIncome,
    background = OnBackgroundDark,
    surface = ColorPrimaryContainerDark,
    onPrimary = CardWhite,
    onSecondary = CardWhite,
    onBackground = BackgroundCool,
    onSurface = BackgroundCool
)

private val LightColorScheme = lightColorScheme(
    primary = SleekPrimary,
    secondary = SleekSecondary,
    tertiary = SleekTertiary,
    background = SleekBackground,
    surface = SleekSurface,
    onPrimary = SleekOnPrimary,
    onSecondary = SleekOnSecondary,
    onBackground = SleekOnBackground,
    onSurface = SleekOnSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
