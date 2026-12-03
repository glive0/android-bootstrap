package com.opallive.app.navigation

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.opallive.app.MainActivity
import com.opallive.core.designsystem.theme.OpalTheme
import org.junit.Rule
import org.junit.Test

class OpalAppShellNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun opalAppShell_compactSecondaryRoutesHideFloatingPillNav_andRestoreOriginTab() {
        val navController =
            TestNavHostController(ApplicationProvider.getApplicationContext()).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }

        composeRule.setContent {
            OpalTheme {
                OpalAppShell(
                    navController = navController,
                    windowSizeOverride = OpalWindowSize.COMPACT,
                )
            }
        }

        composeRule.onNodeWithTag("screen_body_My Events").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_nav_item_event").assertIsSelected()

        // Navigate to Profile
        composeRule.onNodeWithTag("pill_nav_item_profile").performClick()
        composeRule.onNodeWithTag("screen_body_My Profile").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_nav_item_profile").assertIsSelected()

        // Open Secondary Notifications (DEC-19 Option A: hide FloatingPillNav in Compact)
        composeRule.onNodeWithTag("top_bar_notifications_button").performClick()
        composeRule.onNodeWithTag("opal_secondary_top_app_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_body_Notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_pill_nav").assertDoesNotExist()

        // Back returns to Profile with FloatingPillNav restored
        composeRule.onNodeWithTag("secondary_top_bar_back_button").performClick()
        composeRule.onNodeWithTag("screen_body_My Profile").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_pill_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_nav_item_profile").assertIsSelected()

        // Open Chat then Back returns to Profile
        composeRule.onNodeWithTag("top_bar_chat_button").performClick()
        composeRule.onNodeWithTag("screen_body_Chat").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_pill_nav").assertDoesNotExist()
        composeRule.onNodeWithTag("secondary_top_bar_back_button").performClick()
        composeRule.onNodeWithTag("screen_body_My Profile").assertIsDisplayed()
    }

    @Test
    fun opalAppShell_mediumAndExpandedRetainRailOnSecondaryRoutes_andRespectBreakpoints() {
        val windowSize = mutableStateOf(OpalWindowSize.COMPACT)
        composeRule.setContent {
            OpalTheme {
                OpalAppShell(windowSizeOverride = windowSize.value)
            }
        }

        composeRule.onNodeWithTag("floating_pill_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("opal_navigation_rail").assertDoesNotExist()

        composeRule.runOnIdle { windowSize.value = OpalWindowSize.MEDIUM }
        composeRule
            .onNodeWithTag("opal_navigation_rail")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(80.dp)
        composeRule.onNodeWithTag("floating_pill_nav").assertDoesNotExist()

        // Medium secondary route retains NavigationRail with originating Event tab selected
        composeRule.onNodeWithTag("top_bar_notifications_button").performClick()
        composeRule.onNodeWithTag("screen_body_Notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("opal_navigation_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("rail_nav_item_event").assertIsSelected()

        // Direct primary tab navigation from rail on secondary route
        composeRule.onNodeWithTag("rail_nav_item_library").performClick()
        composeRule.onNodeWithTag("screen_body_My Library").assertIsDisplayed()

        composeRule.runOnIdle { windowSize.value = OpalWindowSize.EXPANDED }
        composeRule
            .onNodeWithTag("opal_navigation_rail")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(88.dp)
    }

    @Test
    fun stateRestorationTester_preservesDestinationSaveableStateAcrossTabSwitchAndRestore() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            OpalTheme {
                OpalAppShell(
                    windowSizeOverride = OpalWindowSize.COMPACT,
                    eventContent = {
                        var filterState by rememberSaveable { mutableStateOf("all") }
                        Button(
                            onClick = { filterState = "upcoming" },
                            modifier = Modifier.testTag("event_filter_toggle"),
                        ) {
                            Text(text = "Filter: $filterState")
                        }
                    },
                )
            }
        }

        // Mutate state inside Event destination
        composeRule.onNodeWithText("Filter: all").assertIsDisplayed()
        composeRule.onNodeWithTag("event_filter_toggle").performClick()
        composeRule.onNodeWithText("Filter: upcoming").assertIsDisplayed()

        // Switch Event -> Library -> Event and verify destination state is preserved
        composeRule.onNodeWithTag("pill_nav_item_library").performClick()
        composeRule.onNodeWithTag("screen_body_My Library").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_nav_item_event").performClick()
        composeRule.onNodeWithText("Filter: upcoming").assertIsDisplayed()

        // Emulate Activity/saved-state restoration and verify tab + destination state survive
        restorationTester.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithTag("pill_nav_item_event").assertIsSelected()
        composeRule.onNodeWithText("Filter: upcoming").assertIsDisplayed()
    }

    @Test
    fun activityScenario_preservesSelectedTabAndDestinationScrollStateAcrossRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.onNodeWithTag("screen_body_My Events").assertIsDisplayed()
            // Scroll Event destination past initial header (index 15)
            composeRule.onNodeWithTag("screen_body_My Events").performScrollToIndex(15)
            composeRule.onNodeWithTag("scroll_marker_My Events_14").assertIsDisplayed()

            // Switch to Library tab, recreate Activity, and verify Library stays selected
            composeRule.onNodeWithTag("pill_nav_item_library").performClick()
            composeRule.onNodeWithTag("screen_body_My Library").assertIsDisplayed()

            scenario.recreate()

            composeRule.onNodeWithTag("screen_body_My Library").assertIsDisplayed()
            composeRule.onNodeWithTag("pill_nav_item_library").assertIsSelected()

            // Return to Event tab and verify Event's scroll position survived tab switch + recreation
            composeRule.onNodeWithTag("pill_nav_item_event").performClick()
            composeRule.onNodeWithTag("scroll_marker_My Events_14").assertIsDisplayed()
        }
    }
}
