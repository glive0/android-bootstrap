package com.opallive.app.feature.event

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.opallive.app.navigation.OpalWindowSize
import com.opallive.core.designsystem.theme.OpalTheme
import org.junit.Rule
import org.junit.Test

class EventScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun eventScreen_case2_renders4Fixtures_filters_overflowMenu_andDec09Snackbar() {
        val viewModel = EventViewModel(LocalEventRepository())
        composeRule.setContent {
            OpalTheme {
                val state by viewModel.uiState.collectAsState()
                EventScreen(
                    uiState = state,
                    windowSize = OpalWindowSize.COMPACT,
                    onSelectFilter = viewModel::onSelectFilter,
                    onSelectPreset = viewModel::onSelectPreset,
                    onFutureFeatureAction = viewModel::onFutureFeatureAction,
                    onSnackbarDismissed = viewModel::onSnackbarDismissed,
                    showDebugSwitcher = true,
                )
            }
        }

        // Case 2 container, Practice Live hero, and 4 fixture counts
        composeRule.onNodeWithTag("event_case2_container").assertIsDisplayed()
        composeRule.onNodeWithTag("practice_live_hero_card").assertIsDisplayed()
        composeRule.onNodeWithText("All (4)").assertIsDisplayed()
        composeRule.onNodeWithText("Upcoming (2)").assertIsDisplayed()
        composeRule.onNodeWithText("Live (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Past (1)").assertIsDisplayed()

        // Filter to Past (1) and verify Q3 Town Hall + placeholder thumbnail description
        composeRule.onNodeWithTag("filter_chip_PAST").performClick()
        composeRule.onNodeWithTag("filter_chip_PAST").assertIsSelected()
        composeRule.onNodeWithText("Q3 Town Hall").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Q3 Town Hall event thumbnail placeholder").assertIsDisplayed()
        composeRule.onNodeWithText("Tech Summit 2026").assertDoesNotExist()

        // Tap overflow menu -> View Event Details triggers DEC-09 Snackbar
        composeRule.onNodeWithTag("event_card_overflow_button").performClick()
        composeRule.onNodeWithTag("event_overflow_item_view_details").performClick()
        composeRule.onNodeWithTag("opal_snackbar").assertIsDisplayed()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
    }

    @Test
    fun eventScreen_debugSwitcher_transitionsCase1_Loading_Error_andCtasTriggerSnackbar() {
        val viewModel = EventViewModel(LocalEventRepository())
        composeRule.setContent {
            OpalTheme {
                val state by viewModel.uiState.collectAsState()
                EventScreen(
                    uiState = state,
                    windowSize = OpalWindowSize.MEDIUM,
                    onSelectFilter = viewModel::onSelectFilter,
                    onSelectPreset = viewModel::onSelectPreset,
                    onFutureFeatureAction = viewModel::onFutureFeatureAction,
                    onSnackbarDismissed = viewModel::onSnackbarDismissed,
                    showDebugSwitcher = true,
                )
            }
        }

        // Switch to Case 1 (Empty)
        composeRule.onNodeWithTag("filter_chip_CASE_1_EMPTY").performClick()
        composeRule.onNodeWithTag("event_case1_container").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()
        composeRule.onNodeWithText("Planning your first event?").assertIsDisplayed()
        composeRule.onNodeWithText("Go live in 3 simple steps").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_start_free_test_cta").performClick()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()

        // Switch to Loading
        composeRule.onNodeWithTag("filter_chip_LOADING").performClick()
        composeRule.onNodeWithTag("state_feedback_loading").assertIsDisplayed()

        // Switch to Error and tap Retry -> DEC-09 Snackbar
        composeRule.onNodeWithTag("filter_chip_ERROR").performClick()
        composeRule.onNodeWithTag("state_feedback_error").assertIsDisplayed()
        composeRule.onNodeWithTag("state_feedback_retry_button").performClick()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
    }
}
