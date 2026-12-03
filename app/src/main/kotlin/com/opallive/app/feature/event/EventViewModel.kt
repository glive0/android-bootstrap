package com.opallive.app.feature.event

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opallive.core.model.EventFilter
import com.opallive.core.model.EventSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

const val DEC09_FUTURE_FEATURE_MESSAGE = "This feature will be available in a future release."

data class EventUiState(
    val preset: EventFixturePreset = EventFixturePreset.CASE_2_WITH_EVENTS,
    val selectedFilter: EventFilter = EventFilter.ALL,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val allEvents: List<EventSummary> = emptyList(),
    val filteredEvents: List<EventSummary> = emptyList(),
    val counts: Map<EventFilter, Int> =
        EventFilter.entries.associateWith { 0 },
    val snackbarMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EventViewModel
    @Inject
    constructor(
        private val repository: EventRepository,
    ) : ViewModel() {
        private val selectedPreset = MutableStateFlow(EventFixturePreset.CASE_2_WITH_EVENTS)
        private val selectedFilter = MutableStateFlow(EventFilter.ALL)
        private val snackbarMessage = MutableStateFlow<String?>(null)

        val uiState: StateFlow<EventUiState> =
            combine(
                selectedPreset.flatMapLatest { preset ->
                    repository.observeEvents(preset).map { dataState -> preset to dataState }
                },
                selectedFilter,
                snackbarMessage,
            ) { (preset, dataState), filter, snackbar ->
                when (dataState) {
                    EventDataState.Loading ->
                        EventUiState(
                            preset = preset,
                            selectedFilter = filter,
                            isLoading = true,
                            snackbarMessage = snackbar,
                        )
                    EventDataState.Error ->
                        EventUiState(
                            preset = preset,
                            selectedFilter = filter,
                            isError = true,
                            snackbarMessage = snackbar,
                        )
                    is EventDataState.Success -> {
                        val events = dataState.events
                        val counts =
                            EventFilter.entries.associateWith { f ->
                                events.count { f.matches(it.status) }
                            }
                        val filtered = events.filter { filter.matches(it.status) }
                        EventUiState(
                            preset = preset,
                            selectedFilter = filter,
                            allEvents = events,
                            filteredEvents = filtered,
                            counts = counts,
                            snackbarMessage = snackbar,
                        )
                    }
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = EventUiState(),
            )

        fun onSelectFilter(filter: EventFilter) {
            selectedFilter.value = filter
        }

        fun onSelectPreset(preset: EventFixturePreset) {
            selectedPreset.value = preset
            if (preset == EventFixturePreset.CASE_2_WITH_EVENTS) {
                selectedFilter.value = EventFilter.ALL
            }
        }

        fun onFutureFeatureAction() {
            snackbarMessage.value = DEC09_FUTURE_FEATURE_MESSAGE
        }

        fun onSnackbarDismissed() {
            snackbarMessage.value = null
        }
    }
