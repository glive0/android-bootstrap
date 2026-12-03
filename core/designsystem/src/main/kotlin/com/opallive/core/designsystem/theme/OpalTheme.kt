package com.opallive.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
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

/**
 * Approved Light Royal Amethyst theme.
 * Dark theme integration remains gated on DEC-10 Product Owner approval (OB-203).
 */
@Composable
fun OpalTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOpalColors provides LightOpalSemanticColors) {
        MaterialTheme(
            colorScheme = LightMaterialColorScheme,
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
