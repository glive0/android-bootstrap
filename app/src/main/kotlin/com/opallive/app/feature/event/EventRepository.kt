package com.opallive.app.feature.event

import com.opallive.core.model.EventStatus
import com.opallive.core.model.EventSummary
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

enum class EventFixturePreset(
    val label: String,
) {
    CASE_2_WITH_EVENTS("Case 2 (4)"),
    CASE_1_EMPTY("Case 1 (Empty)"),
    LOADING("Loading"),
    ERROR("Error"),
}

sealed interface EventDataState {
    data object Loading : EventDataState

    data object Error : EventDataState

    data class Success(
        val events: List<EventSummary>,
    ) : EventDataState
}

interface EventRepository {
    fun observeEvents(preset: EventFixturePreset): Flow<EventDataState>
}

@Singleton
class LocalEventRepository
    @Inject
    constructor() : EventRepository {
        override fun observeEvents(preset: EventFixturePreset): Flow<EventDataState> =
            when (preset) {
                EventFixturePreset.CASE_2_WITH_EVENTS -> flowOf(EventDataState.Success(bootstrapFixtures))
                EventFixturePreset.CASE_1_EMPTY -> flowOf(EventDataState.Success(emptyList()))
                EventFixturePreset.LOADING -> flowOf(EventDataState.Loading)
                EventFixturePreset.ERROR -> flowOf(EventDataState.Error)
            }

        companion object {
            val bootstrapFixtures: List<EventSummary> =
                listOf(
                    EventSummary(
                        id = "tech_summit_2026",
                        title = "Tech Summit 2026",
                        dateTimeLabel = "Live now • Main Stage",
                        audienceLabel = "1.2k watching",
                        status = EventStatus.LIVE,
                    ),
                    EventSummary(
                        id = "product_launch_opallive",
                        title = "Product Launch – OpalLive",
                        dateTimeLabel = "Tomorrow, 10:00 AM",
                        audienceLabel = "Public",
                        status = EventStatus.UPCOMING,
                    ),
                    EventSummary(
                        id = "annual_college_fest",
                        title = "Annual College Fest",
                        dateTimeLabel = "Fri, 6:00 PM",
                        audienceLabel = "Campus Hall",
                        status = EventStatus.UPCOMING,
                    ),
                    EventSummary(
                        id = "q3_town_hall",
                        title = "Q3 Town Hall",
                        dateTimeLabel = "Recorded • Oct 12",
                        audienceLabel = "Internal",
                        status = EventStatus.PAST,
                    ),
                )
        }
    }

@Module
@InstallIn(SingletonComponent::class)
abstract class EventModule {
    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: LocalEventRepository): EventRepository
}
