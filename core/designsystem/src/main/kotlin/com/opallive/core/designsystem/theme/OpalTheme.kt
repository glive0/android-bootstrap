package com.opallive.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalOpalColors = staticCompositionLocalOf { LightOpalSemanticColors }

private val LightMaterialColorScheme =
    lightColorScheme(
        primary = OpalLightColors.AmethystPrimary,
        onPrimary = OpalLightColors.White,
        primaryContainer = OpalLightColors.NavIndicator,
        onPrimaryContainer = OpalLightColors.OnSurface,
        secondary = OpalLightColors.AmethystDeep,
        onSecondary = OpalLightColors.White,
        background = OpalLightColors.CanvasBase,
        onBackground = OpalLightColors.OnSurface,
        surface = OpalLightColors.CanvasBase,
        onSurface = OpalLightColors.OnSurface,
        surfaceVariant = OpalLightColors.CardElevated,
        onSurfaceVariant = OpalLightColors.OnSurfaceVar,
        outline = OpalLightColors.Divider,
    )

private val DarkMaterialColorScheme =
    darkColorScheme(
        primary = OpalDarkColors.AmethystPrimary,
        onPrimary = OpalDarkColors.OnPrimary,
        primaryContainer = OpalDarkColors.NavIndicator,
        onPrimaryContainer = OpalDarkColors.OnSurface,
        secondary = OpalLightColors.AmethystDeep,
        onSecondary = OpalDarkColors.OnSurface,
        background = OpalDarkColors.CanvasBase,
        onBackground = OpalDarkColors.OnSurface,
        surface = OpalDarkColors.Surface,
        onSurface = OpalDarkColors.OnSurface,
        surfaceVariant = OpalDarkColors.CardElevated,
        onSurfaceVariant = OpalDarkColors.OnSurfaceVar,
        outline = OpalDarkColors.Divider,
    )

/**
 * Royal Amethyst Material 3 theme supporting Light and PO-approved Dark (DEC-10 / OB-203).
 */
@Composable
fun OpalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val semanticColors = if (darkTheme) DarkOpalSemanticColors else LightOpalSemanticColors
    val colorScheme = if (darkTheme) DarkMaterialColorScheme else LightMaterialColorScheme

    CompositionLocalProvider(LocalOpalColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OpalTypography,
            shapes = OpalShapes,
            content = content,
        )
    }
}

object OpalThemeTokens {
    val colors: OpalSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOpalColors.current
}
