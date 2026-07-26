package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.AccentColorOption
import com.example.data.model.ThemeMode

@Composable
fun NovaChatTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentOption: AccentColorOption = AccentColorOption.CYAN,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val primaryColor = Color(accentOption.hexColor)
    val secondaryColor = when (accentOption) {
        AccentColorOption.CYAN -> SecondaryCyan
        AccentColorOption.PURPLE -> SecondaryPurple
        AccentColorOption.EMERALD -> SecondaryEmerald
        AccentColorOption.ROSE -> SecondaryRose
        AccentColorOption.AMBER -> SecondaryAmber
    }

    val darkScheme = darkColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        tertiary = NeonCyan,
        background = DarkCanvasBackground,
        surface = DarkSurfaceBackground,
        surfaceVariant = DarkCardSurface,
        onBackground = Color.White,
        onSurface = Color.White,
        onPrimary = Color.Black,
        outline = DarkGlassBorder
    )

    val lightScheme = lightColorScheme(
        primary = primaryColor,
        secondary = secondaryColor,
        tertiary = CosmicPurple,
        background = LightCanvasBackground,
        surface = LightSurfaceBackground,
        surfaceVariant = LightCardSurface,
        onBackground = Color(0xFF0F0C20),
        onSurface = Color(0xFF0F0C20),
        onPrimary = Color.White,
        outline = LightGlassBorder
    )

    val colors = if (isDark) darkScheme else lightScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
