package com.opallive.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Approved Light Royal Amethyst color tokens (Confluence Page 3 / 04_Foundations.svg / IMPLEMENTATION_GUIDE.md).
 */
object OpalLightColors {
    val AmethystDeep = Color(0xFF4A237A)
    val AmethystPrimary = Color(0xFF5E3596)
    val AmethystPressed = Color(0xFF3B1B63)
    val AmethystFocus = Color(0xFF7B52B8)
    val CanvasBase = Color(0xFFF6F2FC)
    val CardElevated = Color(0xFFFAF8FE)
    val NavIndicator = Color(0xFFE6D9F7)
    val OnSurface = Color(0xFF1F1630)
    val OnSurfaceVar = Color(0xFF5A4D70)
    val DisabledBg = Color(0xFFE5DFEE)
    val Divider = Color(0xFFDFD4F0)
    val White = Color(0xFFFFFFFF)

    val HeroContrastScrimEnd = Color(0xFF0E031C)
    const val HERO_SCRIM_END_ALPHA = 0.96f

    val GoldCtaStart = Color(0xFFFFE082)
    val GoldCtaMid = Color(0xFFF5B700)
    val GoldCtaEnd = Color(0xFFD97706)
    val GoldCtaBorder = Color(0xFFFFF3C4)
    val GoldCtaGlow = Color(0xFFF59E0B)
    val GoldCtaInk = Color(0xFF1E0900)
    val GoldCtaBorderWidth: Dp = 1.5.dp
}

/**
 * PO-Approved Dark Royal Amethyst color tokens (DEC-10, OB-203, Confluence 2162958, Penpot Page 10).
 */
object OpalDarkColors {
    val CanvasBase = Color(0xFF120C1C)
    val Surface = Color(0xFF1C142B)
    val CardElevated = Color(0xFF251B38)
    val AmethystPrimary = Color(0xFFB997F5)
    val OnPrimary = Color(0xFF280D52)
    val AmethystPressed = Color(0xFF9F78E8)
    val AmethystFocus = Color(0xFFD0BAFA)
    val NavIndicator = Color(0xFF3B2959)
    val OnSurface = Color(0xFFF3EEFC)
    val OnSurfaceVar = Color(0xFFBFB3D6)
    val Divider = Color(0xFF3A2D52)
    val DisabledBg = Color(0xFF261E36)
    val DisabledContent = Color(0xFF6E6187)
}

@Immutable
data class OpalSemanticColors(
    val isDark: Boolean,
    val amethystDeep: Color,
    val amethystPrimary: Color,
    val topBarGradientStart: Color,
    val topBarGradientEnd: Color,
    val onPrimary: Color,
    val amethystPressed: Color,
    val amethystFocus: Color,
    val canvasBase: Color,
    val surface: Color,
    val cardElevated: Color,
    val navIndicator: Color,
    val onSurface: Color,
    val onSurfaceVar: Color,
    val disabledBg: Color,
    val disabledContent: Color,
    val divider: Color,
    val dropdownMenuBg: Color,
    val errorBorder: Color,
    val liveBadgeBg: Color,
    val liveBadgeBorder: Color,
    val liveBadgeInk: Color,
    val pastBadgeBg: Color,
    val pastBadgeBorder: Color,
    val pastBadgeInk: Color,
    val snackbarSurface: Color,
    val snackbarInk: Color,
    val goldCtaStart: Color,
    val goldCtaMid: Color,
    val goldCtaEnd: Color,
    val goldCtaBorder: Color,
    val goldCtaGlow: Color,
    val goldCtaInk: Color,
)

val LightOpalSemanticColors =
    OpalSemanticColors(
        isDark = false,
        amethystDeep = OpalLightColors.AmethystDeep,
        amethystPrimary = OpalLightColors.AmethystPrimary,
        topBarGradientStart = OpalLightColors.AmethystDeep,
        topBarGradientEnd = OpalLightColors.AmethystPrimary,
        onPrimary = OpalLightColors.White,
        amethystPressed = OpalLightColors.AmethystPressed,
        amethystFocus = OpalLightColors.AmethystFocus,
        canvasBase = OpalLightColors.CanvasBase,
        surface = OpalLightColors.CanvasBase,
        cardElevated = OpalLightColors.CardElevated,
        navIndicator = OpalLightColors.NavIndicator,
        onSurface = OpalLightColors.OnSurface,
        onSurfaceVar = OpalLightColors.OnSurfaceVar,
        disabledBg = OpalLightColors.DisabledBg,
        disabledContent = OpalLightColors.OnSurfaceVar.copy(alpha = 0.6f),
        divider = OpalLightColors.Divider,
        dropdownMenuBg = OpalLightColors.White,
        errorBorder = Color(0xFFFECACA),
        liveBadgeBg = Color(0xFFDCFCE7),
        liveBadgeBorder = Color(0xFF86EFAC),
        liveBadgeInk = Color(0xFF15803D),
        pastBadgeBg = OpalLightColors.DisabledBg,
        pastBadgeBorder = OpalLightColors.Divider,
        pastBadgeInk = OpalLightColors.OnSurfaceVar,
        snackbarSurface = OpalLightColors.OnSurface,
        snackbarInk = OpalLightColors.White,
        goldCtaStart = OpalLightColors.GoldCtaStart,
        goldCtaMid = OpalLightColors.GoldCtaMid,
        goldCtaEnd = OpalLightColors.GoldCtaEnd,
        goldCtaBorder = OpalLightColors.GoldCtaBorder,
        goldCtaGlow = OpalLightColors.GoldCtaGlow,
        goldCtaInk = OpalLightColors.GoldCtaInk,
    )

val DarkOpalSemanticColors =
    OpalSemanticColors(
        isDark = true,
        amethystDeep = OpalLightColors.AmethystDeep,
        amethystPrimary = OpalDarkColors.AmethystPrimary,
        topBarGradientStart = OpalLightColors.AmethystDeep,
        topBarGradientEnd = OpalLightColors.AmethystPrimary,
        onPrimary = OpalDarkColors.OnPrimary,
        amethystPressed = OpalDarkColors.AmethystPressed,
        amethystFocus = OpalDarkColors.AmethystFocus,
        canvasBase = OpalDarkColors.CanvasBase,
        surface = OpalDarkColors.Surface,
        cardElevated = OpalDarkColors.CardElevated,
        navIndicator = OpalDarkColors.NavIndicator,
        onSurface = OpalDarkColors.OnSurface,
        onSurfaceVar = OpalDarkColors.OnSurfaceVar,
        disabledBg = OpalDarkColors.DisabledBg,
        disabledContent = OpalDarkColors.DisabledContent,
        divider = OpalDarkColors.Divider,
        dropdownMenuBg = OpalDarkColors.CardElevated,
        errorBorder = Color(0xFFF87171),
        liveBadgeBg = Color(0xFF14532D),
        liveBadgeBorder = Color(0xFF22C55E),
        liveBadgeInk = Color(0xFFDCFCE7),
        pastBadgeBg = OpalDarkColors.DisabledBg,
        pastBadgeBorder = OpalDarkColors.Divider,
        pastBadgeInk = OpalDarkColors.OnSurfaceVar,
        snackbarSurface = OpalDarkColors.CardElevated,
        snackbarInk = OpalDarkColors.OnSurface,
        goldCtaStart = OpalLightColors.GoldCtaStart,
        goldCtaMid = OpalLightColors.GoldCtaMid,
        goldCtaEnd = OpalLightColors.GoldCtaEnd,
        goldCtaBorder = OpalLightColors.GoldCtaBorder,
        goldCtaGlow = OpalLightColors.GoldCtaGlow,
        goldCtaInk = OpalLightColors.GoldCtaInk,
    )
