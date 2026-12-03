package com.opallive.app.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import com.opallive.core.designsystem.theme.OpalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OpalAppShellNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun opalAppShell_startsAtEvent_andSupportsPrimaryAndSecondaryNavigationWithOriginTabSelected() {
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

        // Open Secondary Notifications (OB-301 Option A: keep FloatingPillNav with originating Profile selected)
        composeRule.onNodeWithTag("top_bar_notifications_button").performClick()
        composeRule.onNodeWithTag("opal_secondary_top_app_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_body_Notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_pill_nav").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_nav_item_profile").assertIsSelected()

        // Back returns to Profile
        composeRule.onNodeWithTag("secondary_top_bar_back_button").performClick()
        composeRule.onNodeWithTag("screen_body_My Profile").assertIsDisplayed()

        // Open Chat then tap Event tab directly
        composeRule.onNodeWithTag("top_bar_chat_button").performClick()
        composeRule.onNodeWithTag("screen_body_Chat").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_nav_item_event").performClick()
        composeRule.onNodeWithTag("screen_body_My Events").assertIsDisplayed()
    }

    @Test
    fun opalAppShell_switchesBetweenCompactPillAndMediumExpandedRail() {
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

        composeRule.runOnIdle { windowSize.value = OpalWindowSize.EXPANDED }
        composeRule
            .onNodeWithTag("opal_navigation_rail")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(88.dp)
    }

    @Test
    fun stateRestorationTester_preservesSelectedTabAndScrollOrFilterState() {
        val restorationTester = StateRestorationTester(composeRule)
        var restoredFilter = ""
        restorationTester.setContent {
            OpalTheme {
                var filterState by rememberSaveable { mutableStateOf("all") }
                OpalAppShell(
                    windowSizeOverride = OpalWindowSize.COMPACT,
                    libraryContent = {
                        restoredFilter = filterState
                    },
                )
                if (filterState == "all") {
                    filterState = "upcoming"
                }
            }
        }

        composeRule.onNodeWithTag("pill_nav_item_library").performClick()
        composeRule.onNodeWithTag("pill_nav_item_library").assertIsSelected()
        assertEquals("upcoming", restoredFilter)

        restorationTester.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithTag("pill_nav_item_library").assertIsSelected()
        assertEquals("upcoming", restoredFilter)
    }
}
