package com.opallive.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opallive.core.designsystem.theme.OpalAccessibility
import com.opallive.core.designsystem.theme.OpalShapeTokens
import com.opallive.core.designsystem.theme.OpalSpacing
import com.opallive.core.designsystem.theme.OpalThemeTokens
import com.opallive.core.designsystem.theme.OpalTypography

enum class OpalBadgeStatus {
    LIVE,
    UPCOMING,
    PAST,
}

/**
 * Non-color-only status pill (`LIVE`, `Upcoming`, `PAST`).
 * `PAST` matches `OB-202` spec: `24 dp` height, `10 dp` H / `4 dp` V padding, `999 dp` pill,
 * `#E5DFEE` fill, `1 px #DFD4F0` border, `12x12 dp` clock icon + `4 dp` gap + `"PAST"` (`#5A4D70`).
 */
@Composable
fun StatusBadge(
    status: OpalBadgeStatus,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    val pillShape = OpalShapeTokens.Pill

    val bgColor: Color
    val borderColor: Color
    val contentColor: Color
    val label: String
    val a11yDescription: String

    when (status) {
        OpalBadgeStatus.LIVE -> {
            bgColor = colors.liveBadgeBg
            borderColor = colors.liveBadgeBorder
            contentColor = colors.liveBadgeInk
            label = "LIVE"
            a11yDescription = "Live event"
        }
        OpalBadgeStatus.UPCOMING -> {
            bgColor = colors.navIndicator
            borderColor = colors.divider
            contentColor = colors.amethystPrimary
            label = "Upcoming"
            a11yDescription = "Upcoming event"
        }
        OpalBadgeStatus.PAST -> {
            bgColor = colors.pastBadgeBg
            borderColor = colors.pastBadgeBorder
            contentColor = colors.pastBadgeInk
            label = "PAST"
            a11yDescription = "Past event"
        }
    }

    Row(
        modifier =
            modifier
                .height(24.dp)
                .clip(pillShape)
                .background(bgColor)
                .border(1.dp, borderColor, pillShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = a11yDescription
                }.testTag("status_badge_${status.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        when (status) {
            OpalBadgeStatus.LIVE -> {
                Box(
                    modifier =
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.liveBadgeInk),
                )
            }
            OpalBadgeStatus.UPCOMING -> {
                Icon(
                    imageVector = OpalIcons.Calendar,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp),
                )
            }
            OpalBadgeStatus.PAST -> {
                Icon(
                    imageVector = OpalIcons.Clock,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        Text(
            text = label,
            style = OpalTypography.labelMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 14.sp),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Immutable
data class OpalFilterChipItem(
    val id: String,
    val label: String,
    val showLiveDot: Boolean = false,
    val enabled: Boolean = true,
)

/**
 * Horizontal filter chip row with selected, unselected, pressed, focused (`2 dp` `#7B52B8`),
 * and disabled (`#E5DFEE`) states, plus `>= 48 dp` minimum touch height.
 */
@Composable
fun FilterChipRow(
    items: List<OpalFilterChipItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    val pillShape = OpalShapeTokens.Pill

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("filter_chip_row"),
        horizontalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val isSelected = item.id == selectedId
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val isFocused by interactionSource.collectIsFocusedAsState()

            val bgColor =
                when {
                    !item.enabled -> colors.disabledBg
                    isPressed && isSelected -> colors.amethystPressed
                    isSelected -> colors.amethystPrimary
                    isPressed -> colors.navIndicator
                    else -> colors.cardElevated
                }
            val textColor =
                when {
                    !item.enabled -> colors.disabledContent
                    isSelected -> colors.onPrimary
                    else -> colors.onSurface
                }
            val borderColor =
                when {
                    isFocused -> colors.amethystFocus
                    isSelected -> colors.amethystPrimary
                    else -> colors.divider
                }
            val borderWidth = if (isFocused) OpalAccessibility.FocusOutlineWidth else 1.dp

            Row(
                modifier =
                    Modifier
                        .heightIn(min = OpalAccessibility.MinTouchTarget)
                        .clip(pillShape)
                        .background(bgColor)
                        .border(borderWidth, borderColor, pillShape)
                        .focusable(interactionSource = interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = item.enabled,
                            role = Role.Tab,
                            onClick = { onSelect(item.id) },
                        ).semantics(mergeDescendants = true) {
                            selected = isSelected
                            contentDescription = item.label
                            testTag = "filter_chip_${item.id}"
                        }.padding(horizontal = OpalSpacing.md, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (item.showLiveDot) {
                    Box(
                        modifier =
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) colors.onPrimary else colors.liveBadgeInk),
                    )
                }
                Text(
                    text = item.label,
                    style =
                        OpalTypography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    color = textColor,
                    maxLines = 1,
                )
            }
        }
    }
}

enum class OpalEventCardAction(
    val label: String,
) {
    VIEW_DETAILS("View Event Details"),
    SHARE_LINK("Share Event Link"),
    EDIT_EVENT("Edit Event"),
}

/**
 * Event list card with `96x58 dp` thumbnail (or `#E6D9F7` placeholder tile with centered `24x24 dp`
 * `#5A4D70` calendar icon), title, subtitle, [StatusBadge], and `48x48 dp` `⋮` overflow menu
 * (`240 dp` wide, 3 `48 dp` rows separated by `1 dp` `#DFD4F0` dividers).
 */
@Composable
fun EventListCard(
    title: String,
    subtitle: String,
    status: OpalBadgeStatus,
    onCardClick: () -> Unit,
    onOverflowActionClick: (OpalEventCardAction) -> Unit,
    modifier: Modifier = Modifier,
    thumbnailPainter: Painter? = null,
    thumbnailContentDescription: String = "$title event thumbnail placeholder",
    enabled: Boolean = true,
) {
    val colors = OpalThemeTokens.colors
    val cardShape = RoundedCornerShape(16.dp)
    val thumbShape = RoundedCornerShape(10.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val cardBg =
        when {
            !enabled -> colors.disabledBg
            isPressed -> colors.navIndicator.copy(alpha = 0.45f)
            else -> colors.cardElevated
        }
    val borderColor = if (isFocused) colors.amethystFocus else colors.divider
    val borderWidth = if (isFocused) OpalAccessibility.FocusOutlineWidth else 1.dp

    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(cardShape)
                .border(borderWidth, borderColor, cardShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onCardClick,
                ).testTag("event_list_card"),
        shape = cardShape,
        color = cardBg,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(width = 96.dp, height = 58.dp)
                        .clip(thumbShape)
                        .background(colors.navIndicator)
                        .border(1.dp, colors.divider, thumbShape)
                        .semantics { contentDescription = thumbnailContentDescription }
                        .testTag("event_card_thumbnail"),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbnailPainter != null) {
                    Image(
                        painter = thumbnailPainter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                } else {
                    Icon(
                        imageVector = OpalIcons.Calendar,
                        contentDescription = null,
                        tint = colors.onSurfaceVar,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                StatusBadge(status = status)
                Text(
                    text = title,
                    style = OpalTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, lineHeight = 20.sp),
                    color = if (enabled) colors.onSurface else colors.onSurfaceVar,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = OpalTypography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                    color = colors.onSurfaceVar,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box {
                IconButton(
                    onClick = { if (enabled) menuExpanded = true },
                    enabled = enabled,
                    modifier =
                        Modifier
                            .size(OpalAccessibility.MinTouchTarget)
                            .testTag("event_card_overflow_button"),
                ) {
                    Icon(
                        imageVector = OpalIcons.MoreVert,
                        contentDescription = "More options for $title",
                        tint = colors.onSurfaceVar,
                        modifier = Modifier.size(20.dp),
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier =
                        Modifier
                            .width(240.dp)
                            .background(colors.dropdownMenuBg, RoundedCornerShape(12.dp))
                            .border(1.dp, colors.divider, RoundedCornerShape(12.dp))
                            .testTag("event_card_overflow_menu"),
                ) {
                    OpalEventCardAction.entries.forEachIndexed { index, action ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = action.label,
                                    style = OpalTypography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                    color = colors.onSurface,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onOverflowActionClick(action)
                            },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = OpalAccessibility.MinTouchTarget)
                                    .testTag("event_overflow_item_${action.name.lowercase()}"),
                        )
                        if (index < OpalEventCardAction.entries.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = colors.divider)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Approved EmptyStateCard (`28 dp` radius, `CardElevated`, `1 px #DFD4F0` border).
 */
@Composable
fun EmptyStateCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    icon: ImageVector? = null,
    iconTestTag: String = "empty_state_icon",
) {
    val colors = OpalThemeTokens.colors
    val cardShape = OpalShapeTokens.EmptyStateCard

    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("empty_state_card"),
        shape = cardShape,
        color = colors.cardElevated,
        border = BorderStroke(1.dp, colors.divider),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(OpalSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
        ) {
            if (icon != null) {
                Box(
                    modifier =
                        Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(colors.navIndicator)
                            .testTag(iconTestTag),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.amethystPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = title,
                style = OpalTypography.titleLarge,
                color = colors.onSurface,
            )
            Text(
                text = body,
                style = OpalTypography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = colors.onSurfaceVar,
            )
            if (actionLabel != null && onActionClick != null) {
                TextButton(
                    onClick = onActionClick,
                    modifier =
                        Modifier
                            .heightIn(min = OpalAccessibility.MinTouchTarget)
                            .testTag("empty_state_action"),
                ) {
                    Text(
                        text = actionLabel,
                        style = OpalTypography.labelLarge,
                        color = colors.amethystPrimary,
                    )
                }
            }
        }
    }
}

sealed interface OpalFeedbackState {
    data object Loading : OpalFeedbackState

    data class Error(
        val heading: String = "Unable to load events",
        val message: String = "Something went wrong. Please try again.",
        val retryLabel: String = "Retry",
    ) : OpalFeedbackState

    data class Empty(
        val title: String,
        val body: String,
        val actionLabel: String? = null,
    ) : OpalFeedbackState
}

/**
 * `StateFeedbackView` (`maxWidth = 420 dp`, `liveRegion = Polite`):
 * - `Loading`: `CardElevated`, `16 dp` radius, `1 px #DFD4F0`, centered `40 dp` `#5E3596` spinner.
 * - `Error`: `CardElevated`, `16 dp` radius, `1 px #FECACA`, `Retry` pill CTA (`>= 128x48 dp`).
 * - `Empty`: reuses [EmptyStateCard] (`28 dp` radius).
 */
@Composable
fun StateFeedbackView(
    state: OpalFeedbackState,
    modifier: Modifier = Modifier,
    onRetryClick: () -> Unit = {},
    onEmptyActionClick: (() -> Unit)? = null,
) {
    val colors = OpalThemeTokens.colors

    Box(
        modifier =
            modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite }
                .testTag("state_feedback_view"),
    ) {
        when (state) {
            OpalFeedbackState.Loading -> {
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("state_feedback_loading"),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, colors.divider),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(OpalSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = colors.amethystPrimary,
                            strokeWidth = 3.dp,
                        )
                        Text(
                            text = "Loading events…",
                            style = OpalTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Preparing your OpalLive workspace.",
                            style = OpalTypography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
                            color = colors.onSurfaceVar,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            is OpalFeedbackState.Error -> {
                val interactionSource = remember { MutableInteractionSource() }
                val isFocused by interactionSource.collectIsFocusedAsState()
                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("state_feedback_error"),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.cardElevated,
                    border = BorderStroke(1.dp, colors.errorBorder),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(OpalSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(OpalSpacing.sm),
                    ) {
                        Text(
                            text = state.heading,
                            style = OpalTypography.titleLarge,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = state.message,
                            style = OpalTypography.bodyLarge.copy(fontSize = 14.sp),
                            color = colors.onSurfaceVar,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(OpalSpacing.xs))
                        Button(
                            onClick = onRetryClick,
                            interactionSource = interactionSource,
                            shape = OpalShapeTokens.Pill,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = colors.amethystPrimary,
                                    contentColor = colors.onPrimary,
                                ),
                            border =
                                if (isFocused) {
                                    BorderStroke(OpalAccessibility.FocusOutlineWidth, colors.amethystFocus)
                                } else {
                                    null
                                },
                            modifier =
                                Modifier
                                    .widthIn(min = 128.dp)
                                    .heightIn(min = OpalAccessibility.MinTouchTarget)
                                    .testTag("state_feedback_retry_button"),
                        ) {
                            Text(
                                text = state.retryLabel,
                                style = OpalTypography.labelLarge,
                            )
                        }
                    }
                }
            }

            is OpalFeedbackState.Empty -> {
                EmptyStateCard(
                    title = state.title,
                    body = state.body,
                    actionLabel = state.actionLabel,
                    onActionClick = onEmptyActionClick,
                )
            }
        }
    }
}

/**
 * `DEC-09` Informational Snackbar (`#1F1630` surface, `12 dp` radius, `#FFFFFF` text).
 */
@Composable
fun OpalSnackbar(
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = OpalThemeTokens.colors
    Surface(
        modifier =
            modifier
                .testTag("opal_snackbar"),
        shape = RoundedCornerShape(12.dp),
        color = colors.snackbarSurface,
        shadowElevation = 6.dp,
    ) {
        Text(
            text = message,
            style = OpalTypography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
            color = colors.snackbarInk,
            modifier = Modifier.padding(horizontal = OpalSpacing.md, vertical = 12.dp),
        )
    }
}
