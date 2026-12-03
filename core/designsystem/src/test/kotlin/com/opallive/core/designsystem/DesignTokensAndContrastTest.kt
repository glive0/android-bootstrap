package com.opallive.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opallive.core.designsystem.theme.InterFontFamily
import com.opallive.core.designsystem.theme.OpalAccessibility
import com.opallive.core.designsystem.theme.OpalDarkColors
import com.opallive.core.designsystem.theme.OpalLightColors
import com.opallive.core.designsystem.theme.OpalShapeTokens
import com.opallive.core.designsystem.theme.OpalShapes
import com.opallive.core.designsystem.theme.OpalSpacing
import com.opallive.core.designsystem.theme.OpalTopBarBrandTextStyle
import com.opallive.core.designsystem.theme.OpalTopBarContextTextStyle
import com.opallive.core.designsystem.theme.OpalTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class DesignTokensAndContrastTest {
    @Test
    fun `light tokens match authoritative Confluence Design System values`() {
        assertEquals(Color(0xFF4A237A), OpalLightColors.AmethystDeep)
        assertEquals(Color(0xFF5E3596), OpalLightColors.AmethystPrimary)
        assertEquals(Color(0xFF3B1B63), OpalLightColors.AmethystPressed)
        assertEquals(Color(0xFF7B52B8), OpalLightColors.AmethystFocus)
        assertEquals(Color(0xFFF6F2FC), OpalLightColors.CanvasBase)
        assertEquals(Color(0xFFFAF8FE), OpalLightColors.CardElevated)
        assertEquals(Color(0xFFE6D9F7), OpalLightColors.NavIndicator)
        assertEquals(Color(0xFF1F1630), OpalLightColors.OnSurface)
        assertEquals(Color(0xFF5A4D70), OpalLightColors.OnSurfaceVar)
        assertEquals(Color(0xFFE5DFEE), OpalLightColors.DisabledBg)
        assertEquals(Color(0xFFDFD4F0), OpalLightColors.Divider)
        assertEquals(Color(0xFF0E031C), OpalLightColors.HeroContrastScrimEnd)
        assertEquals(Color(0xFFFFE082), OpalLightColors.GoldCtaStart)
        assertEquals(Color(0xFFF5B700), OpalLightColors.GoldCtaMid)
        assertEquals(Color(0xFFD97706), OpalLightColors.GoldCtaEnd)
        assertEquals(Color(0xFFFFF3C4), OpalLightColors.GoldCtaBorder)
        assertEquals(Color(0xFFF59E0B), OpalLightColors.GoldCtaGlow)
        assertEquals(Color(0xFF1E0900), OpalLightColors.GoldCtaInk)
        assertEquals(1.5.dp, OpalLightColors.GoldCtaBorderWidth)
        assertEquals(0.96f, OpalLightColors.HERO_SCRIM_END_ALPHA, 0.0001f)
    }

    @Test
    fun `spacing shapes accessibility and Inter typography match spec`() {
        assertEquals(4.dp, OpalSpacing.xs)
        assertEquals(8.dp, OpalSpacing.sm)
        assertEquals(16.dp, OpalSpacing.md)
        assertEquals(24.dp, OpalSpacing.lg)
        assertEquals(32.dp, OpalSpacing.xl)
        assertEquals(48.dp, OpalSpacing.xxl)

        assertEquals(48.dp, OpalAccessibility.MinTouchTarget)
        assertEquals(8.dp, OpalAccessibility.ClearSpace)
        assertEquals(2.dp, OpalAccessibility.FocusOutlineWidth)
        assertEquals(64.dp, OpalAccessibility.TopAppBarHeight)
        assertEquals(28.dp, OpalAccessibility.LogoSlotSize)

        val allStyles =
            listOf(
                OpalTypography.headlineSmall,
                OpalTypography.titleLarge,
                OpalTypography.bodyLarge,
                OpalTypography.labelLarge,
                OpalTypography.labelMedium,
                OpalTopBarBrandTextStyle,
                OpalTopBarContextTextStyle,
            )
        allStyles.forEach { style ->
            assertEquals(InterFontFamily, style.fontFamily)
        }

        assertEquals(24.sp, OpalTypography.headlineSmall.fontSize)
        assertEquals(32.sp, OpalTypography.headlineSmall.lineHeight)
        assertEquals(20.sp, OpalTypography.titleLarge.fontSize)
        assertEquals(28.sp, OpalTypography.titleLarge.lineHeight)
        assertEquals(16.sp, OpalTypography.bodyLarge.fontSize)
        assertEquals(24.sp, OpalTypography.bodyLarge.lineHeight)
        assertEquals(14.sp, OpalTypography.labelLarge.fontSize)
        assertEquals(20.sp, OpalTypography.labelLarge.lineHeight)
        assertEquals(12.sp, OpalTypography.labelMedium.fontSize)
        assertEquals(16.sp, OpalTypography.labelMedium.lineHeight)
        assertEquals(19.sp, OpalTopBarBrandTextStyle.fontSize)
        assertEquals(24.sp, OpalTopBarBrandTextStyle.lineHeight)
        assertEquals(17.sp, OpalTopBarContextTextStyle.fontSize)
        assertEquals(24.sp, OpalTopBarContextTextStyle.lineHeight)

        assertEquals(RoundedCornerShape(12.dp), OpalShapeTokens.IconTarget)
        assertEquals(RoundedCornerShape(16.dp), OpalShapeTokens.Card)
        assertEquals(RoundedCornerShape(24.dp), OpalShapeTokens.Sheet)
        assertEquals(RoundedCornerShape(28.dp), OpalShapeTokens.EmptyStateCard)
        assertEquals(RoundedCornerShape(999.dp), OpalShapeTokens.Pill)
        assertEquals(OpalShapeTokens.EmptyStateCard, OpalShapes.extraLarge)

        val licenseFile =
            listOf(File("INTER_OFL_LICENSE.txt"), File("core/designsystem/INTER_OFL_LICENSE.txt"))
                .firstOrNull { it.exists() }
        assertTrue("INTER_OFL_LICENSE.txt must exist", licenseFile != null)
        assertTrue(
            "INTER_OFL_LICENSE.txt must contain SIL OFL attribution",
            licenseFile!!.readText().contains("SIL OPEN FONT LICENSE", ignoreCase = true),
        )

        val fontBase =
            listOf(File("src/main/res/font"), File("core/designsystem/src/main/res/font"))
                .first { it.exists() }
        listOf("inter_regular.ttf", "inter_medium.ttf", "inter_semibold.ttf", "inter_bold.ttf").forEach { fontName ->
            val fontFile = File(fontBase, fontName)
            assertTrue("Missing bundled Inter font asset: $fontName", fontFile.exists() && fontFile.length() > 0L)
        }
    }

    @Test
    fun `light text and surface pairs meet WCAG AA 4_5 to 1 contrast`() {
        val requiredLightPairs =
            listOf(
                "OnSurface on CanvasBase" to (OpalLightColors.OnSurface to OpalLightColors.CanvasBase),
                "OnSurface on CardElevated" to (OpalLightColors.OnSurface to OpalLightColors.CardElevated),
                "OnSurfaceVar on CanvasBase" to (OpalLightColors.OnSurfaceVar to OpalLightColors.CanvasBase),
                "OnSurfaceVar on CardElevated" to (OpalLightColors.OnSurfaceVar to OpalLightColors.CardElevated),
                "White on AmethystPrimary" to (OpalLightColors.White to OpalLightColors.AmethystPrimary),
                "White on AmethystDeep" to (OpalLightColors.White to OpalLightColors.AmethystDeep),
                "White on HeroContrastScrimEnd" to (OpalLightColors.White to OpalLightColors.HeroContrastScrimEnd),
                "GoldCtaInk on GoldCtaStart" to (OpalLightColors.GoldCtaInk to OpalLightColors.GoldCtaStart),
                "GoldCtaInk on GoldCtaMid" to (OpalLightColors.GoldCtaInk to OpalLightColors.GoldCtaMid),
                "GoldCtaInk on GoldCtaEnd" to (OpalLightColors.GoldCtaInk to OpalLightColors.GoldCtaEnd),
                "OnSurface on NavIndicator" to (OpalLightColors.OnSurface to OpalLightColors.NavIndicator),
            )

        requiredLightPairs.forEach { (label, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            println("CONTRAST_REPORT: $label = ${"%.2f".format(ratio)}:1")
            assertTrue("$label contrast $ratio < 4.5", ratio >= 4.5)
        }
    }

    @Test
    fun `dark tokens match DEC-10 PO-approved values and meet WCAG AA 4_5 to 1 contrast`() {
        assertEquals(Color(0xFF120C1C), OpalDarkColors.CanvasBase)
        assertEquals(Color(0xFF1C142B), OpalDarkColors.Surface)
        assertEquals(Color(0xFF251B38), OpalDarkColors.CardElevated)
        assertEquals(Color(0xFFB997F5), OpalDarkColors.AmethystPrimary)
        assertEquals(Color(0xFF280D52), OpalDarkColors.OnPrimary)
        assertEquals(Color(0xFF9F78E8), OpalDarkColors.AmethystPressed)
        assertEquals(Color(0xFFD0BAFA), OpalDarkColors.AmethystFocus)
        assertEquals(Color(0xFF3B2959), OpalDarkColors.NavIndicator)
        assertEquals(Color(0xFFF3EEFC), OpalDarkColors.OnSurface)
        assertEquals(Color(0xFFBFB3D6), OpalDarkColors.OnSurfaceVar)
        assertEquals(Color(0xFF3A2D52), OpalDarkColors.Divider)
        assertEquals(Color(0xFF261E36), OpalDarkColors.DisabledBg)
        assertEquals(Color(0xFF6E6187), OpalDarkColors.DisabledContent)

        val requiredDarkPairs =
            listOf(
                "Dark OnSurface on CanvasBase" to (OpalDarkColors.OnSurface to OpalDarkColors.CanvasBase),
                "Dark OnSurface on Surface" to (OpalDarkColors.OnSurface to OpalDarkColors.Surface),
                "Dark OnSurface on CardElevated" to (OpalDarkColors.OnSurface to OpalDarkColors.CardElevated),
                "Dark OnSurfaceVar on CanvasBase" to (OpalDarkColors.OnSurfaceVar to OpalDarkColors.CanvasBase),
                "Dark OnSurfaceVar on CardElevated" to (OpalDarkColors.OnSurfaceVar to OpalDarkColors.CardElevated),
                "Dark AmethystPrimary on CanvasBase" to (OpalDarkColors.AmethystPrimary to OpalDarkColors.CanvasBase),
                "Dark OnPrimary on AmethystPrimary" to (OpalDarkColors.OnPrimary to OpalDarkColors.AmethystPrimary),
                "Dark OnSurface on NavIndicator" to (OpalDarkColors.OnSurface to OpalDarkColors.NavIndicator),
            )

        requiredDarkPairs.forEach { (label, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            println("DARK_CONTRAST_REPORT: $label = ${"%.2f".format(ratio)}:1")
            assertTrue("$label contrast $ratio < 4.5", ratio >= 4.5)
        }
    }

    private fun contrastRatio(
        fg: Color,
        bg: Color,
    ): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(c: Color): Double {
        fun channel(v: Float): Double = if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }
}
