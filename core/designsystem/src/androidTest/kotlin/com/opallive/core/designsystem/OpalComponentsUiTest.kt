package com.opallive.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.opallive.core.designsystem.components.EmptyStateCard
import com.opallive.core.designsystem.components.EventListCard
import com.opallive.core.designsystem.components.FilterChipRow
import com.opallive.core.designsystem.components.FloatingPillNav
import com.opallive.core.designsystem.components.HeroBannerCard
import com.opallive.core.designsystem.components.OpalBadgeStatus
import com.opallive.core.designsystem.components.OpalEventCardAction
import com.opallive.core.designsystem.components.OpalFeedbackState
import com.opallive.core.designsystem.components.OpalFilterChipItem
import com.opallive.core.designsystem.components.OpalIcons
import com.opallive.core.designsystem.components.OpalLiveNavigationRail
import com.opallive.core.designsystem.components.OpalLiveSecondaryTopAppBar
import com.opallive.core.designsystem.components.OpalLiveTopAppBar
import com.opallive.core.designsystem.components.OpalNavItem
import com.opallive.core.designsystem.components.PracticeLiveHeroCard
import com.opallive.core.designsystem.components.StateFeedbackView
import com.opallive.core.designsystem.components.StatusBadge
import com.opallive.core.designsystem.theme.OpalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class OpalComponentsUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val sampleNavItems =
        listOf(
            OpalNavItem(id = "library", label = "Library", icon = OpalIcons.Calendar),
            OpalNavItem(id = "event", label = "Event", icon = OpalIcons.VideoCamera),
            OpalNavItem(id = "profile", label = "Profile", icon = OpalIcons.Lock),
        )

    @Test
    fun topAppBar_has64dpHeight_emptyLogoSlot_and48dpActions() {
        var notificationsClicked = false
        var chatClicked = false
        composeRule.setContent {
            OpalTheme {
                OpalLiveTopAppBar(
                    screenContext = "My Events",
                    onNotificationsClick = { notificationsClicked = true },
                    onChatClick = { chatClicked = true },
                    showUnreadDot = true,
                )
            }
        }

        composeRule
            .onNodeWithTag("opal_top_app_bar")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(64.dp)
        composeRule
            .onNodeWithTag("opal_top_bar_logo_slot")
            .assertWidthIsAtLeast(28.dp)
            .assertHeightIsAtLeast(28.dp)
        composeRule.onNodeWithText("OpalLive").assertDoesNotExist()
        composeRule.onNodeWithText("My Events").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_unread_dot").assertIsDisplayed()
        composeRule
            .onNodeWithTag("top_bar_notifications_button")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule
            .onNodeWithTag("top_bar_chat_button")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertTrue(notificationsClicked)
        assertTrue(chatClicked)
    }

    @Test
    fun secondaryTopAppBar_hasBackButtonAndTitle() {
        var backClicked = false
        composeRule.setContent {
            OpalTheme {
                OpalLiveSecondaryTopAppBar(
                    title = "Notifications",
                    onBackClick = { backClicked = true },
                )
            }
        }

        composeRule.onNodeWithTag("opal_secondary_top_app_bar").assertHeightIsAtLeast(64.dp)
        composeRule.onNodeWithText("Notifications").assertIsDisplayed()
        composeRule
            .onNodeWithTag("secondary_top_bar_back_button")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertTrue(backClicked)
    }

    @Test
    fun floatingPillNav_and_navigationRail_enforceSelectionAndTouchTargets() {
        var selected = "event"
        composeRule.setContent {
            OpalTheme {
                FloatingPillNav(
                    items = sampleNavItems,
                    selectedId = selected,
                    onSelect = { selected = it },
                )
            }
        }

        composeRule
            .onNodeWithTag("pill_nav_item_event")
            .assertIsSelected()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("pill_nav_item_library").performClick()
        assertEquals("library", selected)
    }

    @Test
    fun navigationRail_hasBoundedWidthAndSelectableItems() {
        var selected = "event"
        composeRule.setContent {
            OpalTheme {
                OpalLiveNavigationRail(
                    items = sampleNavItems,
                    selectedId = selected,
                    onSelect = { selected = it },
                    railWidth = 88.dp,
                )
            }
        }

        composeRule.onNodeWithTag("opal_navigation_rail").assertWidthIsAtLeast(80.dp)
        composeRule
            .onNodeWithTag("rail_nav_item_event")
            .assertIsSelected()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("rail_nav_item_profile").performClick()
        assertEquals("profile", selected)
    }

    @Test
    fun heroBannerCard_and_practiceLiveHeroCard_renderCtas() {
        val startClicked = mutableStateOf(false)
        val practiceClicked = mutableStateOf(false)
        composeRule.setContent {
            OpalTheme {
                Column {
                    HeroBannerCard(onStartFreeTestClick = { startClicked.value = true })
                    PracticeLiveHeroCard(
                        onPracticeLiveClick = { practiceClicked.value = true },
                        isHorizontal = true,
                    )
                }
            }
        }

        composeRule
            .onNodeWithTag("hero_start_free_test_cta")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule
            .onNodeWithTag("practice_live_cta")
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        composeRule.runOnIdle {
            assertTrue(startClicked.value)
            assertTrue(practiceClicked.value)
        }
    }

    @Test
    fun statusBadge_and_filterChipRow_supportAllStates() {
        var selectedFilter = "all"
        composeRule.setContent {
            OpalTheme {
                StatusBadge(status = OpalBadgeStatus.PAST)
                FilterChipRow(
                    items =
                        listOf(
                            OpalFilterChipItem("all", "All (4)"),
                            OpalFilterChipItem("live", "Live (1)", showLiveDot = true),
                            OpalFilterChipItem("disabled", "Disabled", enabled = false),
                        ),
                    selectedId = selectedFilter,
                    onSelect = { selectedFilter = it },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Past event").assertIsDisplayed()
        composeRule.onNodeWithText("PAST").assertIsDisplayed()
        composeRule
            .onNodeWithTag("filter_chip_all")
            .assertIsSelected()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("filter_chip_disabled").assertIsNotEnabled()
        composeRule.onNodeWithTag("filter_chip_live").performClick()
        assertEquals("live", selectedFilter)
    }

    @Test
    fun eventListCard_opensOverflowMenuWith48dpRows() {
        var chosenAction: OpalEventCardAction? = null
        composeRule.setContent {
            OpalTheme {
                EventListCard(
                    title = "Q3 Town Hall",
                    subtitle = "Recorded • Oct 12",
                    status = OpalBadgeStatus.PAST,
                    onCardClick = {},
                    onOverflowActionClick = { chosenAction = it },
                    thumbnailContentDescription = "Q3 Town Hall event thumbnail placeholder",
                )
            }
        }

        composeRule.onNodeWithContentDescription("Q3 Town Hall event thumbnail placeholder").assertIsDisplayed()
        composeRule
            .onNodeWithTag("event_card_overflow_button")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeRule
            .onNodeWithTag("event_overflow_item_view_details")
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertEquals(OpalEventCardAction.VIEW_DETAILS, chosenAction)
    }

    @Test
    fun stateFeedbackView_rendersLoadingErrorAndEmpty_withPoliteLiveRegion() {
        var retried = false
        var emptyActionClicked = false
        val feedbackState = mutableStateOf<OpalFeedbackState>(OpalFeedbackState.Loading)
        composeRule.setContent {
            OpalTheme {
                StateFeedbackView(
                    state = feedbackState.value,
                    onRetryClick = { retried = true },
                    onEmptyActionClick = { emptyActionClicked = true },
                )
            }
        }

        // 1. Loading state
        composeRule
            .onNodeWithTag("state_feedback_view")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        composeRule.onNodeWithTag("state_feedback_loading").assertIsDisplayed()
        composeRule.onNodeWithText("Loading events…").assertIsDisplayed()
        composeRule.onNodeWithText("Preparing your OpalLive workspace.").assertIsDisplayed()

        // 2. Error state + Retry CTA
        composeRule.runOnIdle { feedbackState.value = OpalFeedbackState.Error() }
        composeRule.onNodeWithTag("state_feedback_error").assertIsDisplayed()
        composeRule.onNodeWithText("Unable to load events").assertIsDisplayed()
        composeRule
            .onNodeWithTag("state_feedback_retry_button")
            .assertWidthIsAtLeast(128.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertTrue(retried)

        // 3. Empty state reusing EmptyStateCard through StateFeedbackView
        composeRule.runOnIdle {
            feedbackState.value =
                OpalFeedbackState.Empty(
                    title = "Planning your first event?",
                    body = "Create an event in seconds.",
                    actionLabel = "Create Event →",
                )
        }
        composeRule.onNodeWithTag("empty_state_card").assertIsDisplayed()
        composeRule.onNodeWithText("Planning your first event?").assertIsDisplayed()
        composeRule
            .onNodeWithTag("empty_state_action")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertTrue(emptyActionClicked)
    }

    @Test
    fun darkTheme_rendersCoreComponentsWithApprovedDarkTokens() {
        var resolvedIsDark = false
        var resolvedGradientStart = androidx.compose.ui.graphics.Color.Unspecified
        var resolvedGradientEnd = androidx.compose.ui.graphics.Color.Unspecified
        var resolvedCanvas = androidx.compose.ui.graphics.Color.Unspecified
        var resolvedPrimary = androidx.compose.ui.graphics.Color.Unspecified
        var selectedFilter = "all"
        var overflowClicked = false

        composeRule.setContent {
            OpalTheme(darkTheme = true) {
                val tokens = com.opallive.core.designsystem.theme.OpalThemeTokens.colors
                resolvedIsDark = tokens.isDark
                resolvedGradientStart = tokens.topBarGradientStart
                resolvedGradientEnd = tokens.topBarGradientEnd
                resolvedCanvas = tokens.canvasBase
                resolvedPrimary = tokens.amethystPrimary

                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OpalLiveTopAppBar(
                        screenContext = "My Events",
                        onNotificationsClick = {},
                        onChatClick = {},
                        showUnreadDot = true,
                    )
                    OpalLiveSecondaryTopAppBar(
                        title = "Notifications",
                        onBackClick = {},
                    )
                    HeroBannerCard(onStartFreeTestClick = {})
                    PracticeLiveHeroCard(onPracticeLiveClick = {}, isHorizontal = true)
                    FilterChipRow(
                        items =
                            listOf(
                                OpalFilterChipItem("all", "All (4)"),
                                OpalFilterChipItem("live", "Live (1)", showLiveDot = true),
                                OpalFilterChipItem("disabled", "Disabled", enabled = false),
                            ),
                        selectedId = selectedFilter,
                        onSelect = { selectedFilter = it },
                    )
                    StatusBadge(status = OpalBadgeStatus.LIVE)
                    StatusBadge(status = OpalBadgeStatus.UPCOMING)
                    EventListCard(
                        title = "Q3 Town Hall",
                        subtitle = "Recorded • Oct 12",
                        status = OpalBadgeStatus.PAST,
                        onCardClick = {},
                        onOverflowActionClick = { overflowClicked = true },
                        thumbnailContentDescription = "Q3 Town Hall event thumbnail placeholder",
                    )
                    StateFeedbackView(state = OpalFeedbackState.Loading)
                    StateFeedbackView(state = OpalFeedbackState.Error())
                    EmptyStateCard(title = "Empty", body = "No items")
                    FloatingPillNav(
                        items = sampleNavItems,
                        selectedId = "event",
                        onSelect = {},
                    )
                    OpalLiveNavigationRail(
                        items = sampleNavItems,
                        selectedId = "event",
                        onSelect = {},
                    )
                }
            }
        }

        assertTrue(resolvedIsDark)
        assertEquals(com.opallive.core.designsystem.theme.OpalLightColors.AmethystDeep, resolvedGradientStart)
        assertEquals(com.opallive.core.designsystem.theme.OpalLightColors.AmethystPrimary, resolvedGradientEnd)
        assertEquals(com.opallive.core.designsystem.theme.OpalDarkColors.CanvasBase, resolvedCanvas)
        assertEquals(com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary, resolvedPrimary)

        composeRule.onNodeWithTag("opal_top_app_bar").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("opal_secondary_top_app_bar").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("hero_banner_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("practice_live_hero_card").performScrollTo().assertIsDisplayed()
        composeRule
            .onNodeWithTag("filter_chip_all")
            .performScrollTo()
            .assertIsSelected()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("filter_chip_disabled").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("filter_chip_live").performScrollTo().performClick()
        assertEquals("live", selectedFilter)
        composeRule.onNodeWithTag("status_badge_live").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("status_badge_upcoming").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("status_badge_past").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("event_list_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("event_card_overflow_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("event_overflow_item_view_details").performClick()
        assertTrue(overflowClicked)
        composeRule.onNodeWithTag("state_feedback_loading").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("state_feedback_error").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("empty_state_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("floating_pill_nav").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("opal_navigation_rail").performScrollTo().assertIsDisplayed()

        // Verify normal, disabled, pressed, and focusable states on Dark interactive controls
        val focusableMatcher = SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus)
        val pxPerDp = composeRule.density.density
        composeRule
            .onNodeWithTag("filter_chip_all")
            .performScrollTo()
            .assertIsEnabled()
            .assert(focusableMatcher)
            .performSemanticsAction(SemanticsActions.RequestFocus)
            .assertIsFocused()
        val focusedChipPixels = composeRule.onNodeWithTag("filter_chip_all").captureToImage().toPixelMap()
        assertEquals(
            com.opallive.core.designsystem.theme.OpalDarkColors.AmethystFocus,
            focusedChipPixels[0, focusedChipPixels.height / 2],
        )
        assertEquals(
            com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary,
            focusedChipPixels[(4.dp.value * pxPerDp).roundToInt(), focusedChipPixels.height / 2],
        )
        composeRule.onNodeWithTag("filter_chip_disabled").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("filter_chip_all").assertIsSelected()
        composeRule
            .onNodeWithTag("pill_nav_item_library")
            .performScrollTo()
            .assertIsEnabled()
            .assert(focusableMatcher)
            .performSemanticsAction(SemanticsActions.RequestFocus)
            .assertIsFocused()
        composeRule
            .onNodeWithTag("rail_nav_item_library")
            .performScrollTo()
            .assertIsEnabled()
            .assert(focusableMatcher)
            .performSemanticsAction(SemanticsActions.RequestFocus)
            .assertIsFocused()

        // Verify Dark WCAG contrast (>= 4.5:1 text, >= 3.0:1 non-text controls & focus) and state distinction
        fun contrastRatio(
            fg: Color,
            bg: Color,
        ): Float {
            val l1 = fg.luminance()
            val l2 = bg.luminance()
            val lighter = max(l1, l2)
            val darker = min(l1, l2)
            return (lighter + 0.05f) / (darker + 0.05f)
        }

        val darkSurfaces =
            listOf(
                com.opallive.core.designsystem.theme.OpalDarkColors.CanvasBase,
                com.opallive.core.designsystem.theme.OpalDarkColors.Surface,
                com.opallive.core.designsystem.theme.OpalDarkColors.CardElevated,
            )
        darkSurfaces.forEach { surface ->
            assertTrue(contrastRatio(com.opallive.core.designsystem.theme.OpalDarkColors.OnSurface, surface) >= 4.5f)
            assertTrue(contrastRatio(com.opallive.core.designsystem.theme.OpalDarkColors.OnSurfaceVar, surface) >= 4.5f)
            assertTrue(
                contrastRatio(com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary, surface) >= 3.0f,
            )
            assertTrue(
                contrastRatio(com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPressed, surface) >= 3.0f,
            )
            assertTrue(
                contrastRatio(com.opallive.core.designsystem.theme.OpalDarkColors.AmethystFocus, surface) >= 3.0f,
            )
        }
        assertTrue(
            contrastRatio(
                com.opallive.core.designsystem.theme.OpalDarkColors.OnPrimary,
                com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary,
            ) >= 4.5f,
        )
        assertTrue(
            com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary !=
                com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPressed,
        )
        assertTrue(
            com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary !=
                com.opallive.core.designsystem.theme.OpalDarkColors.AmethystFocus,
        )
        assertTrue(
            com.opallive.core.designsystem.theme.OpalDarkColors.AmethystPrimary !=
                com.opallive.core.designsystem.theme.OpalDarkColors.DisabledBg,
        )
        assertTrue(
            com.opallive.core.designsystem.theme.OpalDarkColors.OnSurface !=
                com.opallive.core.designsystem.theme.OpalDarkColors.DisabledContent,
        )
    }
}
