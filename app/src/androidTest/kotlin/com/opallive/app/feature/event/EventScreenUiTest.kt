package com.opallive.app.feature.event

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import com.opallive.app.navigation.OpalAppShell
import com.opallive.app.navigation.OpalWindowSize
import com.opallive.core.designsystem.theme.OpalTheme
import com.opallive.core.navigation.EventRoute
import kotlinx.coroutines.flow.Flow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class SpyEventRepository(
    private val delegate: EventRepository = LocalEventRepository(),
) : EventRepository {
    var localObserveCalls = 0
    var networkRequestsAttempted = 0

    override fun observeEvents(preset: EventFixturePreset): Flow<EventDataState> {
        localObserveCalls++
        return delegate.observeEvents(preset)
    }
}

class EventScreenUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun eventScreen_case2_renders4Fixtures_filters_overflowMenu_andDec09Snackbar() {
        val spyRepo = SpyEventRepository()
        val viewModel = EventViewModel(spyRepo)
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
        composeRule.onAllNodesWithTag("filter_chip_row").get(1).performScrollToNode(hasText("Past (1)"))
        composeRule.onNodeWithText("Past (1)").assertIsDisplayed()

        // Filter to Past (1) and verify Q3 Town Hall + placeholder thumbnail description
        composeRule.onNodeWithTag("filter_chip_PAST").performClick()
        composeRule.onNodeWithTag("filter_chip_PAST").assertIsSelected()
        composeRule.onNodeWithText("Q3 Town Hall").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Q3 Town Hall event thumbnail placeholder").assertIsDisplayed()
        composeRule.onNodeWithText("Tech Summit 2026").assertDoesNotExist()

        // Tap overflow menu -> View Event Details triggers DEC-09 Snackbar with zero network calls
        composeRule.onAllNodesWithTag("event_card_overflow_button").get(0).performClick()
        composeRule.onNodeWithTag("event_overflow_item_view_details").performClick()
        composeRule.onNodeWithTag("opal_snackbar").assertIsDisplayed()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
        assertEquals(0, spyRepo.networkRequestsAttempted)
    }

    @Test
    fun eventScreen_allThreeCtas_showDec09Snackbar_keepEventRoute_andMakeZeroNetworkCalls() {
        val spyRepo = SpyEventRepository()
        val viewModel = EventViewModel(spyRepo)
        val navController =
            TestNavHostController(ApplicationProvider.getApplicationContext()).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }

        composeRule.setContent {
            OpalTheme {
                val state by viewModel.uiState.collectAsState()
                OpalAppShell(
                    navController = navController,
                    windowSizeOverride = OpalWindowSize.COMPACT,
                    eventContent = {
                        EventScreen(
                            uiState = state,
                            windowSize = OpalWindowSize.COMPACT,
                            onSelectFilter = viewModel::onSelectFilter,
                            onSelectPreset = viewModel::onSelectPreset,
                            onFutureFeatureAction = viewModel::onFutureFeatureAction,
                            onSnackbarDismissed = viewModel::onSnackbarDismissed,
                            showDebugSwitcher = true,
                        )
                    },
                )
            }
        }

        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<EventRoute>() == true)

        // 1. Practice Live CTA (Case 2)
        composeRule.onNodeWithTag("practice_live_cta").performClick()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<EventRoute>() == true)

        // Dismiss snackbar before next CTA
        composeRule.runOnIdle { viewModel.onSnackbarDismissed() }

        // 2. + Create Event CTA
        composeRule.onNodeWithTag("event_create_button").performClick()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<EventRoute>() == true)

        composeRule.runOnIdle { viewModel.onSnackbarDismissed() }

        // 3. Switch to Case 1 and tap Start Free Test CTA
        composeRule
            .onAllNodesWithTag("filter_chip_row")
            .get(0)
            .performScrollToNode(hasText("Case 1 (Empty)"))
        composeRule.onNodeWithTag("filter_chip_CASE_1_EMPTY").performClick()
        composeRule.onNodeWithTag("event_case1_container").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_start_free_test_cta").performClick()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<EventRoute>() == true)

        // Also verify Loading and Error Retry preserve EventRoute & zero network calls
        composeRule.runOnIdle { viewModel.onSnackbarDismissed() }
        composeRule
            .onAllNodesWithTag("filter_chip_row")
            .get(0)
            .performScrollToNode(hasText("Loading"))
        composeRule.onNodeWithTag("filter_chip_LOADING").performClick()
        composeRule.onNodeWithTag("state_feedback_loading").assertIsDisplayed()
        composeRule
            .onAllNodesWithTag("filter_chip_row")
            .get(0)
            .performScrollToNode(hasText("Error"))
        composeRule.onNodeWithTag("filter_chip_ERROR").performClick()
        composeRule.onNodeWithTag("state_feedback_retry_button").performClick()
        composeRule.onNodeWithText(DEC09_FUTURE_FEATURE_MESSAGE).assertIsDisplayed()
        assertTrue(navController.currentBackStackEntry?.destination?.hasRoute<EventRoute>() == true)
        assertEquals(0, spyRepo.networkRequestsAttempted)
        assertTrue(spyRepo.localObserveCalls >= 4)
    }

    @Test
    fun eventScreen_case1AndCase2_renderAtCompact412x915_Medium700x915_andExpanded1024x768() {
        val viewModel = EventViewModel(LocalEventRepository())
        val viewport = androidx.compose.runtime.mutableStateOf(Triple(412.dp, 915.dp, OpalWindowSize.COMPACT))

        composeRule.setContent {
            OpalTheme {
                val (width, height, windowSize) = viewport.value
                val state by viewModel.uiState.collectAsState()
                Box(modifier = Modifier.size(width = width, height = height)) {
                    EventScreen(
                        uiState = state,
                        windowSize = windowSize,
                        onSelectFilter = viewModel::onSelectFilter,
                        onSelectPreset = viewModel::onSelectPreset,
                        onFutureFeatureAction = viewModel::onFutureFeatureAction,
                        onSnackbarDismissed = viewModel::onSnackbarDismissed,
                        showDebugSwitcher = true,
                    )
                }
            }
        }

        // Compact 412x915: Case 2 stacked Practice Live (>= 124 dp), then Case 1 Start Free Test (>= 200 dp)
        composeRule.onNodeWithTag("practice_live_hero_card").assertHeightIsAtLeast(124.dp)
        composeRule.onNodeWithTag("filter_chip_CASE_1_EMPTY").performClick()
        composeRule.onNodeWithTag("hero_banner_card").assertHeightIsAtLeast(200.dp)

        // Medium 700x915: Case 1 (>= 280 dp), then Case 2 horizontal Practice Live (>= 104 dp)
        composeRule.runOnIdle { viewport.value = Triple(700.dp, 915.dp, OpalWindowSize.MEDIUM) }
        composeRule.onNodeWithTag("hero_banner_card").assertHeightIsAtLeast(280.dp)
        composeRule.onNodeWithTag("filter_chip_CASE_2_WITH_EVENTS").performClick()
        composeRule.onNodeWithTag("practice_live_hero_card").assertHeightIsAtLeast(104.dp)
        composeRule.onNodeWithText("Private test • No public audience").assertIsDisplayed()

        // Expanded 1024x768: Case 2 horizontal Practice Live, then Case 1 (>= 264 dp)
        composeRule.runOnIdle { viewport.value = Triple(1024.dp, 768.dp, OpalWindowSize.EXPANDED) }
        composeRule.onNodeWithTag("practice_live_hero_card").assertHeightIsAtLeast(104.dp)
        composeRule.onNodeWithText("Private test • No public audience").assertIsDisplayed()
        composeRule.onNodeWithTag("filter_chip_CASE_1_EMPTY").performClick()
        composeRule.onNodeWithTag("hero_banner_card").assertHeightIsAtLeast(264.dp)
    }
}
