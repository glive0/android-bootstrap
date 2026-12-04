package com.opallive.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opallive.core.designsystem.theme.OpalAccessibility
import com.opallive.core.designsystem.theme.OpalLightColors
import com.opallive.core.designsystem.theme.OpalShapeTokens
import com.opallive.core.designsystem.theme.OpalSpacing
import com.opallive.core.designsystem.theme.OpalThemeTokens
import com.opallive.core.designsystem.theme.OpalTypography

private val GoldAccentYellow = Color(0xFFFFD65A)
private val HeroSubcopyColor = Color(0xFFF5F0FF)
private val HeroMicroLockColor = Color(0xFFFDE68A)

/**
 * Golden gradient pill CTA (`#FFE082 -> #F5B700 -> #D97706`, `#FFF3C4` `1.5 dp` border,
 * `#F59E0B` glow, `#1E0900` ink, `>= 48 dp` height).
 */
@Composable
fun OpalGoldCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "opal_gold_cta",
) {
    val colors = OpalThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val pillShape = OpalShapeTokens.Pill
    val goldGradient =
        Brush.horizontalGradient(
            colors = listOf(colors.goldCtaStart, colors.goldCtaMid, colors.goldCtaEnd),
        )

    Row(
        modifier =
            modifier
                .heightIn(min = OpalAccessibility.MinTouchTarget)
                .shadow(
                    elevation = 8.dp,
                    shape = pillShape,
                    ambientColor = colors.goldCtaGlow,
                    spotColor = colors.goldCtaGlow,
                ).clip(pillShape)
                .background(goldGradient)
                .border(
                    width = if (isFocused) OpalAccessibility.FocusOutlineWidth else OpalLightColors.GoldCtaBorderWidth,
                    color = if (isFocused) colors.amethystFocus else colors.goldCtaBorder,
                    shape = pillShape,
                ).clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = 20.dp, vertical = 12.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = text
                    this.testTag = testTag
                },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
    ) {
        Icon(
            imageVector = OpalIcons.VideoCamera,
            contentDescription = null,
            tint = colors.goldCtaInk,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = OpalTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.goldCtaInk,
            maxLines = 1,
        )
        Icon(
            imageVector = OpalIcons.ChevronRight,
            contentDescription = null,
            tint = colors.goldCtaInk,
            modifier = Modifier.size(16.dp),
        )
    }
}

/**
 * Case 1 `Start Free Test` Hero Banner Card.
 */
@Composable
fun HeroBannerCard(
    onStartFreeTestClick: () -> Unit,
    modifier: Modifier = Modifier,
    artworkPainter: Painter? = null,
    minHeight: Dp = 200.dp,
) {
    val colors = OpalThemeTokens.colors
    val cardShape = RoundedCornerShape(20.dp)
    val scrim =
        Brush.horizontalGradient(
            colors =
                listOf(
                    Color.Transparent,
                    OpalLightColors.HeroContrastScrimEnd.copy(alpha = OpalLightColors.HERO_SCRIM_END_ALPHA),
                ),
        )

    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .testTag("hero_banner_card"),
        shape = cardShape,
        color = colors.amethystDeep,
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = minHeight)) {
            if (artworkPainter != null) {
                Image(
                    painter = artworkPainter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(scrim),
            )
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(OpalSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
            ) {
                Text(
                    text =
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) {
                                append("Ready to go ")
                            }
                            withStyle(SpanStyle(color = GoldAccentYellow)) {
                                append("live?")
                            }
                            append("\n")
                            withStyle(SpanStyle(color = Color.White)) {
                                append("Your studio is waiting.")
                            }
                        },
                    style = OpalTypography.headlineSmall,
                )
                Text(
                    text = "Launch a private stream check before inviting your audience.",
                    style =
                        OpalTypography.bodyLarge.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    color = HeroSubcopyColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(OpalSpacing.xs))
                OpalGoldCtaButton(
                    text = "Start Free Test",
                    onClick = onStartFreeTestClick,
                    testTag = "hero_start_free_test_cta",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = OpalIcons.Lock,
                        contentDescription = null,
                        tint = HeroMicroLockColor,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Private test • No public audience",
                        style = OpalTypography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * Case 2 top-positioned compact `Practice Live` Hero Card.
 * Supports stacked Compact (`isHorizontal = false`) and 3-column Medium/Expanded (`isHorizontal = true`).
 */
@Composable
fun PracticeLiveHeroCard(
    onPracticeLiveClick: () -> Unit,
    modifier: Modifier = Modifier,
    artworkPainter: Painter? = null,
    isHorizontal: Boolean = false,
) {
    val colors = OpalThemeTokens.colors
    val cardShape = RoundedCornerShape(16.dp)
    val minHeight = if (isHorizontal) 104.dp else 124.dp
    val scrim =
        Brush.horizontalGradient(
            colors =
                listOf(
                    Color.Transparent,
                    OpalLightColors.HeroContrastScrimEnd.copy(alpha = OpalLightColors.HERO_SCRIM_END_ALPHA),
                ),
        )

    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .testTag("practice_live_hero_card"),
        shape = cardShape,
        color = colors.amethystDeep,
        border = BorderStroke(1.dp, colors.divider.copy(alpha = 0.25f)),
    ) {
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = minHeight)) {
            if (artworkPainter != null) {
                Image(
                    painter = artworkPainter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(scrim),
            )
            if (isHorizontal) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = OpalSpacing.lg, vertical = OpalSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PracticeLiveHeadline()
                        Text(
                            text = "Check cam, mic & stream privately.",
                            style = OpalTypography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                            color = HeroSubcopyColor,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = OpalIcons.Lock,
                                contentDescription = null,
                                tint = HeroMicroLockColor,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "Private test • No public audience",
                                style = OpalTypography.labelMedium.copy(fontSize = 11.sp),
                                color = Color.White,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(OpalSpacing.md))
                    OpalGoldCtaButton(
                        text = "Practice Live",
                        onClick = onPracticeLiveClick,
                        testTag = "practice_live_cta",
                    )
                }
            } else {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(OpalSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
                ) {
                    PracticeLiveHeadline()
                    Text(
                        text = "Check cam, mic & stream privately.",
                        style = OpalTypography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                        color = HeroSubcopyColor,
                    )
                    OpalGoldCtaButton(
                        text = "Practice Live",
                        onClick = onPracticeLiveClick,
                        testTag = "practice_live_cta",
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeLiveHeadline() {
    Text(
        text =
            buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White)) {
                    append("Test your ")
                }
                withStyle(SpanStyle(color = GoldAccentYellow)) {
                    append("setup?")
                }
            },
        style = OpalTypography.titleLarge,
    )
}
