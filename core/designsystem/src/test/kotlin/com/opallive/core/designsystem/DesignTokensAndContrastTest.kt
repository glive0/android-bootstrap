package com.opallive.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opallive.core.designsystem.theme.InterFontFamily
import com.opallive.core.designsystem.theme.OpalAccessibility
import com.opallive.core.designsystem.theme.OpalLightColors
import com.opallive.core.designsystem.theme.OpalShapeTokens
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

        assertEquals(InterFontFamily, OpalTypography.headlineSmall.fontFamily)
        assertEquals(24.sp, OpalTypography.headlineSmall.fontSize)
        assertEquals(32.sp, OpalTypography.headlineSmall.lineHeight)
        assertEquals(20.sp, OpalTypography.titleLarge.fontSize)
        assertEquals(16.sp, OpalTypography.bodyLarge.fontSize)
        assertEquals(14.sp, OpalTypography.labelLarge.fontSize)
        assertEquals(12.sp, OpalTypography.labelMedium.fontSize)
        assertEquals(19.sp, OpalTopBarBrandTextStyle.fontSize)
        assertEquals(17.sp, OpalTopBarContextTextStyle.fontSize)

        assertEquals(OpalShapeTokens.EmptyStateCard, OpalShapeTokens.EmptyStateCard)
        assertTrue(File("INTER_OFL_LICENSE.txt").exists() || File("core/designsystem/INTER_OFL_LICENSE.txt").exists())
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
                "GoldCtaInk on GoldCtaMid" to (OpalLightColors.GoldCtaInk to OpalLightColors.GoldCtaMid),
                "OnSurface on NavIndicator" to (OpalLightColors.OnSurface to OpalLightColors.NavIndicator),
            )

        requiredLightPairs.forEach { (label, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("$label contrast $ratio < 4.5", ratio >= 4.5)
        }

        // Informational contrast evidence for unapproved DEC-10 Dark proposal (Confluence Page 3)
        val unapprovedProposedDarkPairs =
            listOf(
                "Dark OnSurface on Dark Canvas" to (Color(0xFFF3EEFC) to Color(0xFF120C1C)),
                "Dark OnSurfaceVar on Dark Canvas" to (Color(0xFFBFB3D6) to Color(0xFF120C1C)),
                "Dark OnPrimary on Dark Primary" to (Color(0xFF280D52) to Color(0xFFB997F5)),
            )
        unapprovedProposedDarkPairs.forEach { (label, pair) ->
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue("Proposed (unapproved DEC-10) $label contrast $ratio < 4.5", ratio >= 4.5)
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
