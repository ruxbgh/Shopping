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

// "Professional Polish" M3 palette (Luminous Royal Lavender & Deep Plum vibes)
private val PolishPrimaryLight = Color(0xFF6750A4)
private val PolishSecondaryLight = Color(0xFF625B71)
private val PolishTertiaryLight = Color(0xFF7D5260)
private val PolishBackgroundLight = Color(0xFFFDF7FF)
private val PolishSurfaceLight = Color(0xFFFFFFFF)
private val PolishOnPrimaryLight = Color(0xFFFFFFFF)
private val PolishOnBackgroundLight = Color(0xFF1C1B1F)
private val PolishOnSurfaceLight = Color(0xFF1C1B1F)
private val PolishPrimaryContainerLight = Color(0xFFEADDFF)
private val PolishOnPrimaryContainerLight = Color(0xFF21005D)
private val PolishSecondaryContainerLight = Color(0xFFE8DEF8)
private val PolishOnSecondaryContainerLight = Color(0xFF1D192B)
private val PolishSurfaceVariantLight = Color(0xFFF3EDF7)
private val PolishOnSurfaceVariantLight = Color(0xFF49454F)
private val PolishOutlineLight = Color(0xFFCAC4D0)
private val PolishOutlineVariantLight = Color(0xFFE7E0EC)

private val PolishPrimaryDark = Color(0xFFD0BCFF)
private val PolishSecondaryDark = Color(0xFFCCC2DC)
private val PolishTertiaryDark = Color(0xFFEFB8C8)
private val PolishBackgroundDark = Color(0xFF141218)
private val PolishSurfaceDark = Color(0xFF1C1B1F)
private val PolishOnPrimaryDark = Color(0xFF381E72)
private val PolishOnBackgroundDark = Color(0xFFE6E1E5)
private val PolishOnSurfaceDark = Color(0xFFE6E1E5)
private val PolishPrimaryContainerDark = Color(0xFF4F378B)
private val PolishOnPrimaryContainerDark = Color(0xFFEADDFF)
private val PolishSecondaryContainerDark = Color(0xFF4A4458)
private val PolishOnSecondaryContainerDark = Color(0xFFE8DEF8)
private val PolishSurfaceVariantDark = Color(0xFF49454F)
private val PolishOnSurfaceVariantDark = Color(0xFFCAC4D0)
private val PolishOutlineDark = Color(0xFF938F99)

private val DarkColorScheme = darkColorScheme(
    primary = PolishPrimaryDark,
    secondary = PolishSecondaryDark,
    tertiary = PolishTertiaryDark,
    background = PolishBackgroundDark,
    surface = PolishSurfaceDark,
    onPrimary = PolishOnPrimaryDark,
    onBackground = PolishOnBackgroundDark,
    onSurface = PolishOnSurfaceDark,
    primaryContainer = PolishPrimaryContainerDark,
    onPrimaryContainer = PolishOnPrimaryContainerDark,
    secondaryContainer = PolishSecondaryContainerDark,
    onSecondaryContainer = PolishOnSecondaryContainerDark,
    surfaceVariant = PolishSurfaceVariantDark,
    onSurfaceVariant = PolishOnSurfaceVariantDark,
    outline = PolishOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PolishPrimaryLight,
    secondary = PolishSecondaryLight,
    tertiary = PolishTertiaryLight,
    background = PolishBackgroundLight,
    surface = PolishSurfaceLight,
    onPrimary = PolishOnPrimaryLight,
    onBackground = PolishOnBackgroundLight,
    onSurface = PolishOnSurfaceLight,
    primaryContainer = PolishPrimaryContainerLight,
    onPrimaryContainer = PolishOnPrimaryContainerLight,
    secondaryContainer = PolishSecondaryContainerLight,
    onSecondaryContainer = PolishOnSecondaryContainerLight,
    surfaceVariant = PolishSurfaceVariantLight,
    onSurfaceVariant = PolishOnSurfaceVariantLight,
    outline = PolishOutlineLight,
    outlineVariant = PolishOutlineVariantLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to maintain professional branding alignment
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

