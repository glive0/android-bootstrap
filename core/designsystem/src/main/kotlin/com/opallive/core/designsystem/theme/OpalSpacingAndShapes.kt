package com.opallive.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 4 dp base spacing scale and accessibility dimension constants.
 */
object OpalSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}

object OpalAccessibility {
    val MinTouchTarget = 48.dp
    val ClearSpace = 8.dp
    val FocusOutlineWidth = 2.dp
    val TopAppBarHeight = 64.dp
    val LogoSlotSize = 28.dp
}

object OpalShapeTokens {
    val IconTarget = RoundedCornerShape(12.dp)
    val Card = RoundedCornerShape(16.dp)
    val Sheet = RoundedCornerShape(24.dp)
    val EmptyStateCard = RoundedCornerShape(28.dp)
    val Pill = RoundedCornerShape(999.dp)
}

val OpalShapes =
    Shapes(
        small = OpalShapeTokens.IconTarget,
        medium = OpalShapeTokens.Card,
        large = OpalShapeTokens.Sheet,
        extraLarge = OpalShapeTokens.EmptyStateCard,
    )
