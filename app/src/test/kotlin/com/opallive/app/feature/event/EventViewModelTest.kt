package com.opallive.app.feature.event

import app.cash.turbine.test
import com.opallive.core.model.EventFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial Case 2 state exposes 4 deterministic fixtures and exact filter counts`() =
        runTest {
            val viewModel = EventViewModel(LocalEventRepository())
            viewModel.uiState.test {
                // Skip initial default before collection
                awaitItem()
                val state = awaitItem()
                assertEquals(4, state.allEvents.size)
                assertEquals(4, state.filteredEvents.size)
                assertEquals(4, state.counts[EventFilter.ALL])
                assertEquals(2, state.counts[EventFilter.UPCOMING])
                assertEquals(1, state.counts[EventFilter.LIVE])
                assertEquals(1, state.counts[EventFilter.PAST])

                viewModel.onSelectFilter(EventFilter.UPCOMING)
                val upcoming = awaitItem()
                assertEquals(2, upcoming.filteredEvents.size)

                viewModel.onSelectFilter(EventFilter.LIVE)
                val live = awaitItem()
                assertEquals(listOf("Tech Summit 2026"), live.filteredEvents.map { it.title })

                viewModel.onSelectFilter(EventFilter.PAST)
                val past = awaitItem()
                assertEquals(listOf("Q3 Town Hall"), past.filteredEvents.map { it.title })

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `preset switching covers Case 1 Empty Loading Error and DEC-09 snackbar`() =
        runTest {
            val viewModel = EventViewModel(LocalEventRepository())
            viewModel.uiState.test {
                awaitItem()
                awaitItem()

                viewModel.onSelectPreset(EventFixturePreset.CASE_1_EMPTY)
                val empty = awaitItem()
                assertTrue(empty.allEvents.isEmpty())
                assertFalse(empty.isLoading)
                assertFalse(empty.isError)

                viewModel.onSelectPreset(EventFixturePreset.LOADING)
                val loading = awaitItem()
                assertTrue(loading.isLoading)

                viewModel.onSelectPreset(EventFixturePreset.ERROR)
                val error = awaitItem()
                assertTrue(error.isError)

                viewModel.onFutureFeatureAction()
                val withSnackbar = awaitItem()
                assertEquals(DEC09_FUTURE_FEATURE_MESSAGE, withSnackbar.snackbarMessage)

                viewModel.onSnackbarDismissed()
                val dismissed = awaitItem()
                assertNull(dismissed.snackbarMessage)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `manifest declares zero INTERNET permission for Bootstrap no-network guarantee`() {
        val manifest = java.io.File("src/main/AndroidManifest.xml").readText()
        assertFalse(manifest.contains("android.permission.INTERNET"))
    }
}
