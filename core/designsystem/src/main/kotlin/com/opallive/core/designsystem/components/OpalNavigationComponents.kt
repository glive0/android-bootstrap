package com.opallive.core.designsystem.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opallive.core.designsystem.theme.OpalAccessibility
import com.opallive.core.designsystem.theme.OpalShapeTokens
import com.opallive.core.designsystem.theme.OpalSpacing
import com.opallive.core.designsystem.theme.OpalThemeTokens
import com.opallive.core.designsystem.theme.OpalTopBarBrandTextStyle
import com.opallive.core.designsystem.theme.OpalTopBarContextTextStyle
import com.opallive.core.designsystem.theme.OpalTypography

@Immutable
data class OpalNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String = label,
)

/**
 * Primary TopAppBar (`64 dp` height, Royal Amethyst gradient).
 * Includes the neutral empty `28x28 dp` logo slot per DEC-16, `"OpalLive"`,
 * `1x24 dp` divider, screen context label, and `Notifications` + `Chat` actions.
 */
@Composable
fun OpalLiveTopAppBar(
    screenContext: String,
    onNotificationsClick: () -> Unit,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier,
    showUnreadDot: Boolean = false,
) {
    val colors = OpalThemeTokens.colors
    val gradient =
        Brush.horizontalGradient(
            colors = listOf(colors.amethystDeep, colors.amethystPrimary),
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(OpalAccessibility.TopAppBarHeight)
                .background(gradient)
                .padding(horizontal = OpalSpacing.md)
                .testTag("opal_top_app_bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // DEC-16: Neutral empty 28x28 dp logo slot (no invented logo or wordmark)
        Spacer(
            modifier =
                Modifier
                    .size(OpalAccessibility.LogoSlotSize)
                    .testTag("opal_top_bar_logo_slot"),
        )
        Spacer(modifier = Modifier.width(OpalSpacing.sm))
        Text(
            text = "OpalLive",
            style = OpalTopBarBrandTextStyle,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(12.dp))
        VerticalDivider(
            modifier = Modifier.height(24.dp),
            thickness = 1.dp,
            color = Color.White.copy(alpha = 0.20f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = screenContext,
            style = OpalTopBarContextTextStyle,
            color = Color.White.copy(alpha = 0.86f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier.size(OpalAccessibility.MinTouchTarget),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(
                onClick = onNotificationsClick,
                modifier =
                    Modifier
                        .size(OpalAccessibility.MinTouchTarget)
                        .testTag("top_bar_notifications_button"),
            ) {
                Icon(
                    imageVector = OpalIcons.Notifications,
                    contentDescription = if (showUnreadDot) "Notifications, unread" else "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            if (showUnreadDot) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 10.dp)
                            .testTag("top_bar_unread_dot")
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.goldCtaMid),
                )
            }
        }
        Spacer(modifier = Modifier.width(OpalSpacing.sm))
        IconButton(
            onClick = onChatClick,
            modifier =
                Modifier
                    .size(OpalAccessibility.MinTouchTarget)
                    .testTag("top_bar_chat_button"),
        ) {
            Icon(
                imageVector = OpalIcons.Chat,
                contentDescription = "Chat",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/**
 * Secondary TopAppBar (`64 dp` height, Royal Amethyst gradient) for Notifications & Chat.
 */
@Composable
fun OpalLiveSecondaryTopAppBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    val gradient =
        Brush.horizontalGradient(
            colors = listOf(colors.amethystDeep, colors.amethystPrimary),
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(OpalAccessibility.TopAppBarHeight)
                .background(gradient)
                .padding(horizontal = OpalSpacing.sm)
                .testTag("opal_secondary_top_app_bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBackClick,
            modifier =
                Modifier
                    .size(OpalAccessibility.MinTouchTarget)
                    .testTag("secondary_top_bar_back_button"),
        ) {
            Icon(
                imageVector = OpalIcons.ArrowBack,
                contentDescription = "Navigate back",
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(OpalSpacing.xs))
        Text(
            text = title,
            style = OpalTopBarBrandTextStyle,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Compact bottom floating pill navigation bar (`Library`, `Event`, `Profile`).
 */
@Composable
fun FloatingPillNav(
    items: List<OpalNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    Surface(
        modifier =
            modifier
                .padding(horizontal = OpalSpacing.md, vertical = OpalSpacing.sm)
                .testTag("floating_pill_nav"),
        shape = OpalShapeTokens.Pill,
        color = colors.cardElevated,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, colors.divider),
    ) {
        Row(
            modifier =
                Modifier
                    .padding(horizontal = OpalSpacing.sm, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isSelected = item.id == selectedId
                val interactionSource = remember { MutableInteractionSource() }
                val isFocused by interactionSource.collectIsFocusedAsState()
                val bgColor = if (isSelected) colors.navIndicator else Color.Transparent
                val contentColor = if (isSelected) colors.amethystPrimary else colors.onSurfaceVar

                Row(
                    modifier =
                        Modifier
                            .heightIn(min = OpalAccessibility.MinTouchTarget)
                            .widthIn(min = 88.dp)
                            .clip(OpalShapeTokens.Pill)
                            .then(
                                if (isFocused) {
                                    Modifier.border(
                                        OpalAccessibility.FocusOutlineWidth,
                                        colors.amethystFocus,
                                        OpalShapeTokens.Pill,
                                    )
                                } else {
                                    Modifier
                                },
                            ).background(bgColor)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(item.id) },
                            ).semantics {
                                selected = isSelected
                                contentDescription = item.contentDescription
                            }.padding(horizontal = OpalSpacing.md, vertical = OpalSpacing.sm)
                            .testTag("pill_nav_item_${item.id}"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = item.label,
                        style =
                            OpalTypography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Medium (`80 dp`) & Expanded (`88 dp`–`104 dp`) left NavigationRail below `TopAppBar`.
 */
@Composable
fun OpalLiveNavigationRail(
    items: List<OpalNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    railWidth: Dp = 80.dp,
) {
    val colors = OpalThemeTokens.colors
    val boundedWidth = railWidth.coerceIn(80.dp, 104.dp)

    Row(
        modifier =
            modifier
                .width(boundedWidth)
                .fillMaxHeight()
                .background(colors.cardElevated)
                .testTag("opal_navigation_rail"),
    ) {
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = OpalSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(OpalSpacing.md),
        ) {
            items.forEach { item ->
                val isSelected = item.id == selectedId
                val interactionSource = remember { MutableInteractionSource() }
                val isFocused by interactionSource.collectIsFocusedAsState()
                val contentColor = if (isSelected) colors.amethystPrimary else colors.onSurfaceVar

                Column(
                    modifier =
                        Modifier
                            .widthIn(min = OpalAccessibility.MinTouchTarget)
                            .heightIn(min = OpalAccessibility.MinTouchTarget)
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isFocused) {
                                    Modifier.border(
                                        OpalAccessibility.FocusOutlineWidth,
                                        colors.amethystFocus,
                                        RoundedCornerShape(12.dp),
                                    )
                                } else {
                                    Modifier
                                },
                            ).clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(item.id) },
                            ).semantics {
                                selected = isSelected
                                contentDescription = item.contentDescription
                            }.padding(vertical = OpalSpacing.xs)
                            .testTag("rail_nav_item_${item.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(56.dp)
                                .height(32.dp)
                                .clip(OpalShapeTokens.Pill)
                                .background(if (isSelected) colors.navIndicator else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = item.label,
                        style =
                            OpalTypography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }
        VerticalDivider(
            thickness = 1.dp,
            color = colors.divider,
        )
    }
}
