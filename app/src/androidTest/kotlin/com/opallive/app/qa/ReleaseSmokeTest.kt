package com.opallive.app.qa

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.opallive.app.MainActivity
import com.opallive.app.feature.event.DEC09_FUTURE_FEATURE_MESSAGE
import org.junit.Rule
import org.junit.Test

/**
 * End-to-end smoke test for MainActivity launch, navigation, and DEC-09 Snackbar (OB-502 / AN-50).
 */
class ReleaseSmokeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mainActivity_launchesToEvent_switchesTabs_andShowsDec09Snackbar() {
        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.onNodeWithTag("event_case2_container").assertIsDisplayed()
            composeRule.onNodeWithTag("event_create_button").performClick()
            composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()

            composeRule.onNodeWithTag("pill_nav_item_library").performClick()
            composeRule.onNodeWithText("Your content, all in one place.").assertIsDisplayed()

            composeRule.onNodeWithTag("pill_nav_item_profile").performClick()
            composeRule.onNodeWithText("Your OpalLive account and preferences.").assertIsDisplayed()

            composeRule.onNodeWithTag("pill_nav_item_event").performClick()
            composeRule.onNodeWithTag("event_case2_container").assertIsDisplayed()
        }
    }
}
