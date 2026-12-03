package com.opallive.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Approved Light Royal Amethyst color tokens (Confluence Page 3 / 04_Foundations.svg / IMPLEMENTATION_GUIDE.md).
 * Dark Royal Amethyst tokens remain gated on DEC-10 PO approval.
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

@Immutable
data class OpalSemanticColors(
    val amethystDeep: Color,
    val amethystPrimary: Color,
    val amethystPressed: Color,
    val amethystFocus: Color,
    val canvasBase: Color,
    val cardElevated: Color,
    val navIndicator: Color,
    val onSurface: Color,
    val onSurfaceVar: Color,
    val disabledBg: Color,
    val divider: Color,
    val goldCtaStart: Color,
    val goldCtaMid: Color,
    val goldCtaEnd: Color,
    val goldCtaBorder: Color,
    val goldCtaGlow: Color,
    val goldCtaInk: Color,
)

val LightOpalSemanticColors =
    OpalSemanticColors(
        amethystDeep = OpalLightColors.AmethystDeep,
        amethystPrimary = OpalLightColors.AmethystPrimary,
        amethystPressed = OpalLightColors.AmethystPressed,
        amethystFocus = OpalLightColors.AmethystFocus,
        canvasBase = OpalLightColors.CanvasBase,
        cardElevated = OpalLightColors.CardElevated,
        navIndicator = OpalLightColors.NavIndicator,
        onSurface = OpalLightColors.OnSurface,
        onSurfaceVar = OpalLightColors.OnSurfaceVar,
        disabledBg = OpalLightColors.DisabledBg,
        divider = OpalLightColors.Divider,
        goldCtaStart = OpalLightColors.GoldCtaStart,
        goldCtaMid = OpalLightColors.GoldCtaMid,
        goldCtaEnd = OpalLightColors.GoldCtaEnd,
        goldCtaBorder = OpalLightColors.GoldCtaBorder,
        goldCtaGlow = OpalLightColors.GoldCtaGlow,
        goldCtaInk = OpalLightColors.GoldCtaInk,
    )
