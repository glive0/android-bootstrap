package com.opallive.app.qa

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.WindowSize
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.opallive.app.feature.event.EventScreen
import com.opallive.app.feature.event.EventUiState
import com.opallive.app.feature.event.LocalEventRepository
import com.opallive.app.feature.placeholders.ChatScreen
import com.opallive.app.feature.placeholders.LibraryScreen
import com.opallive.app.feature.placeholders.NotificationsScreen
import com.opallive.app.feature.placeholders.ProfileScreen
import com.opallive.app.navigation.OpalAppShell
import com.opallive.app.navigation.OpalWindowSize
import com.opallive.core.designsystem.theme.OpalTheme
import com.opallive.core.model.EventFilter
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

enum class MatrixScreen(
    val expectedTag: String,
    val isSecondary: Boolean = false,
) {
    EVENT_CASE_1("event_case1_container"),
    EVENT_CASE_2("event_case2_container"),
    LIBRARY("screen_body_My Library"),
    PROFILE("screen_body_My Profile"),
    NOTIFICATIONS("screen_body_Notifications", isSecondary = true),
    CHAT("screen_body_Chat", isSecondary = true),
}

data class MatrixCase(
    val screen: MatrixScreen,
    val widthDp: Dp,
    val heightDp: Dp,
    val windowSize: OpalWindowSize,
    val darkTheme: Boolean,
    val fontScale: Float,
) {
    override fun toString(): String =
        "${screen.name}_${widthDp.value.toInt()}x${heightDp.value.toInt()}_${if (darkTheme) "Dark" else "Light"}_fs$fontScale"
}

/**
 * Parameterized 36-case baseline (6 screens x 3 sizes x 2 themes, fontScale = 1.0f) +
 * 24-case large-font (6 screens x 2 themes x 1.3x & 1.5x at Compact 412x915 dp) matrix (OB-501 / AN-46).
 */
@RunWith(Parameterized::class)
class OpalResponsiveMatrixTest(
    private val case: MatrixCase,
) {
    @get:Rule
    val composeRule = createComposeRule()
    private lateinit var testDensity: Density

    @Test
    fun renderMatrixCase_verifiesShellNavigationTargetsAndContent() {
        val case2Events = LocalEventRepository.bootstrapFixtures
        val case2Counts = EventFilter.entries.associateWith { f -> case2Events.count { f.matches(it.status) } }

        composeRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.WindowSize(DpSize(case.widthDp, case.heightDp)),
            ) {
                val baseDensity = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(baseDensity.density, fontScale = case.fontScale),
                ) {
                    testDensity = LocalDensity.current
                    OpalTheme(darkTheme = case.darkTheme) {
                        OpalAppShell(
                            windowSizeOverride = case.windowSize,
                            libraryContent = { LibraryScreen() },
                            eventContent = {
                                if (case.screen == MatrixScreen.EVENT_CASE_1) {
                                    EventScreen(
                                        uiState = EventUiState(),
                                        windowSize = case.windowSize,
                                        onSelectFilter = {},
                                        onSelectPreset = {},
                                        onFutureFeatureAction = {},
                                        onSnackbarDismissed = {},
                                        showDebugSwitcher = false,
                                    )
                                } else {
                                    EventScreen(
                                        uiState =
                                            EventUiState(
                                                allEvents = case2Events,
                                                filteredEvents = case2Events,
                                                counts = case2Counts,
                                            ),
                                        windowSize = case.windowSize,
                                        onSelectFilter = {},
                                        onSelectPreset = {},
                                        onFutureFeatureAction = {},
                                        onSnackbarDismissed = {},
                                        showDebugSwitcher = false,
                                    )
                                }
                            },
                            profileContent = { ProfileScreen() },
                            notificationsContent = { NotificationsScreen() },
                            chatContent = { ChatScreen() },
                        )
                    }
                }
            }
        }

        // Navigate to target destination when not Event
        when (case.screen) {
            MatrixScreen.LIBRARY -> {
                val tag =
                    if (case.windowSize ==
                        OpalWindowSize.COMPACT
                    ) {
                        "pill_nav_item_library"
                    } else {
                        "rail_nav_item_library"
                    }
                composeRule.onNodeWithTag(tag).performClick()
            }
            MatrixScreen.PROFILE -> {
                val tag =
                    if (case.windowSize ==
                        OpalWindowSize.COMPACT
                    ) {
                        "pill_nav_item_profile"
                    } else {
                        "rail_nav_item_profile"
                    }
                composeRule.onNodeWithTag(tag).performClick()
            }
            MatrixScreen.NOTIFICATIONS -> {
                composeRule.onNodeWithTag("top_bar_notifications_button").performClick()
            }
            MatrixScreen.CHAT -> {
                composeRule.onNodeWithTag("top_bar_chat_button").performClick()
            }
            MatrixScreen.EVENT_CASE_1, MatrixScreen.EVENT_CASE_2 -> Unit
        }

        // Verify TopAppBar & adaptive navigation per DEC-19
        if (case.screen.isSecondary) {
            composeRule.onNodeWithTag("opal_secondary_top_app_bar").assertIsDisplayed()
            assertHeightAtLeast("opal_secondary_top_app_bar", 64.dp)
            composeRule
                .onNodeWithTag("secondary_top_bar_back_button")
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
            if (case.windowSize == OpalWindowSize.COMPACT) {
                composeRule.onNodeWithTag("floating_pill_nav").assertDoesNotExist()
            } else {
                val expectedRailWidth = if (case.windowSize == OpalWindowSize.EXPANDED) 88.dp else 80.dp
                composeRule
                    .onNodeWithTag(
                        "opal_navigation_rail",
                    ).assertIsDisplayed()
                    .assertWidthIsAtLeast(expectedRailWidth)
            }
        } else {
            composeRule.onNodeWithTag("opal_top_app_bar").assertIsDisplayed()
            assertHeightAtLeast("opal_top_app_bar", 64.dp)
            composeRule
                .onNodeWithTag(
                    "top_bar_notifications_button",
                ).assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
            composeRule.onNodeWithTag("top_bar_chat_button").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            if (case.windowSize == OpalWindowSize.COMPACT) {
                composeRule.onNodeWithTag("floating_pill_nav").assertIsDisplayed()
                composeRule.onNodeWithTag("opal_navigation_rail").assertDoesNotExist()
            } else {
                val expectedRailWidth = if (case.windowSize == OpalWindowSize.EXPANDED) 88.dp else 80.dp
                composeRule
                    .onNodeWithTag(
                        "opal_navigation_rail",
                    ).assertIsDisplayed()
                    .assertWidthIsAtLeast(expectedRailWidth)
                composeRule.onNodeWithTag("floating_pill_nav").assertDoesNotExist()
            }
        }

        // Verify screen content & interactive touch targets
        composeRule.onNodeWithTag(case.screen.expectedTag).assertIsDisplayed()
        assertWithinViewport(case.screen.expectedTag)
        if (case.screen.isSecondary) {
            assertTouchTarget("secondary_top_bar_back_button")
            composeRule
                .onNodeWithTag("secondary_top_bar_back_button")
                .assert(hasContentDescription("Navigate back"))
        } else {
            assertTouchTarget("top_bar_notifications_button")
            assertTouchTarget("top_bar_chat_button")
            composeRule.onNodeWithTag("top_bar_notifications_button").assert(hasContentDescription("Notifications"))
            composeRule.onNodeWithTag("top_bar_chat_button").assert(hasContentDescription("Chat"))
        }
        when (case.screen) {
            MatrixScreen.EVENT_CASE_1 -> {
                assertTouchTarget("event_create_button")
                composeRule.onNodeWithTag("hero_start_free_test_cta").performScrollTo().assertIsDisplayed()
                assertTouchTarget("hero_start_free_test_cta")
                assertNoOverlap("event_create_button", "hero_start_free_test_cta")
            }
            MatrixScreen.EVENT_CASE_2 -> {
                assertTouchTarget("event_create_button")
                assertTouchTarget("practice_live_cta")
                assertTouchTarget("filter_chip_ALL")
                assertMinimumGap("filter_chip_ALL", "filter_chip_UPCOMING", 8.dp)
                composeRule
                    .onNodeWithTag("filter_chip_ALL")
                    .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus))
                    .performSemanticsAction(SemanticsActions.RequestFocus)
                    .assertIsFocused()
                composeRule.onNodeWithTag("status_badge_live").performScrollTo()
                composeRule
                    .onNodeWithTag("status_badge_live")
                    .assertIsDisplayed()
                    .assert(hasContentDescription("Live event"))
                composeRule.onAllNodesWithTag("event_card_overflow_button").get(0).performScrollTo()
                assertTouchTarget("event_card_overflow_button")
            }
            MatrixScreen.LIBRARY -> composeRule.onNodeWithTag("library_empty_icon").assertIsDisplayed()
            MatrixScreen.PROFILE -> composeRule.onNodeWithTag("profile_empty_icon").assertIsDisplayed()
            MatrixScreen.NOTIFICATIONS -> composeRule.onNodeWithTag("notifications_empty_icon").assertIsDisplayed()
            MatrixScreen.CHAT -> composeRule.onNodeWithTag("chat_empty_icon").assertIsDisplayed()
        }
    }

    private fun assertTouchTarget(tag: String) {
        val target =
            (
                if (tag == "event_card_overflow_button") {
                    composeRule.onAllNodesWithTag(tag).get(0)
                } else {
                    composeRule.onNodeWithTag(tag)
                }
            ).assertIsDisplayed()
                .assert(hasClickAction())
        val node = target.fetchSemanticsNode()
        val bounds = node.boundsInRoot
        val minimumPx = with(testDensity) { 48.dp.toPx() }
        assertTrue("$tag width is below 48dp: ${bounds.width}", bounds.width >= minimumPx)
        assertTrue("$tag height is below 48dp: ${bounds.height}", bounds.height >= minimumPx)
        assertWithinViewport(tag, bounds)
    }

    private fun assertHeightAtLeast(
        tag: String,
        minimum: Dp,
    ) {
        val heightPx =
            composeRule
                .onNodeWithTag(tag)
                .fetchSemanticsNode()
                .boundsInRoot.height
        val heightDp = with(testDensity) { heightPx.toDp() }
        assertTrue("$tag height is below $minimum: $heightDp", heightDp >= minimum)
    }

    private fun assertWithinViewport(tag: String) {
        assertWithinViewport(tag, composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot)
    }

    private fun assertWithinViewport(
        tag: String,
        bounds: androidx.compose.ui.geometry.Rect,
    ) {
        val widthPx = with(testDensity) { case.widthDp.toPx() }
        val heightPx = with(testDensity) { case.heightDp.toPx() }
        assertTrue("$tag is clipped on the left", bounds.left >= 0f)
        assertTrue("$tag is clipped on the top", bounds.top >= 0f)
        assertTrue("$tag is clipped on the right: ${bounds.right} > $widthPx", bounds.right <= widthPx)
        assertTrue("$tag is clipped on the bottom: ${bounds.bottom} > $heightPx", bounds.bottom <= heightPx)
    }

    private fun assertNoOverlap(
        firstTag: String,
        secondTag: String,
    ) {
        val first = composeRule.onNodeWithTag(firstTag).fetchSemanticsNode().boundsInRoot
        val second = composeRule.onNodeWithTag(secondTag).fetchSemanticsNode().boundsInRoot
        assertTrue("$firstTag overlaps $secondTag", !first.overlaps(second))
    }

    private fun assertMinimumGap(
        firstTag: String,
        secondTag: String,
        minimum: Dp,
    ) {
        val first = composeRule.onNodeWithTag(firstTag).fetchSemanticsNode().boundsInRoot
        val second = composeRule.onNodeWithTag(secondTag).fetchSemanticsNode().boundsInRoot
        val horizontalGap = maxOf(second.left - first.right, first.left - second.right)
        val verticalGap = maxOf(second.top - first.bottom, first.top - second.bottom)
        val minimumPx = with(testDensity) { minimum.toPx() }
        assertTrue(
            "$firstTag and $secondTag have less than $minimum dp clearance",
            horizontalGap >= minimumPx || verticalGap >= minimumPx,
        )
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun data(): List<Array<Any>> {
            val baselineSizes =
                listOf(
                    Triple(412.dp, 915.dp, OpalWindowSize.COMPACT),
                    Triple(700.dp, 915.dp, OpalWindowSize.MEDIUM),
                    Triple(1024.dp, 768.dp, OpalWindowSize.EXPANDED),
                )
            val largeFontScales = listOf(1.3f, 1.5f)
            val includeDark =
                InstrumentationRegistry.getArguments().getString("includeDark")?.toBooleanStrictOrNull() ?: true
            val themes = if (includeDark) listOf(false, true) else listOf(false)

            val baseline36 =
                MatrixScreen.entries.flatMap { screen ->
                    baselineSizes.flatMap { (w, h, ws) ->
                        themes.map { dark ->
                            arrayOf<Any>(MatrixCase(screen, w, h, ws, dark, 1.0f))
                        }
                    }
                }
            val largeFont24 =
                MatrixScreen.entries.flatMap { screen ->
                    themes.flatMap { dark ->
                        largeFontScales.map { fs ->
                            arrayOf<Any>(MatrixCase(screen, 412.dp, 915.dp, OpalWindowSize.COMPACT, dark, fs))
                        }
                    }
                }
            return baseline36 + largeFont24
        }
    }
}
