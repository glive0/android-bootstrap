package com.opallive.core.model

/**
 * Filter chips supported on the Event screen.
 */
enum class EventFilter {
    ALL,
    UPCOMING,
    LIVE,
    PAST,
    ;

    fun matches(status: EventStatus): Boolean =
        when (this) {
            ALL -> true
            UPCOMING -> status == EventStatus.UPCOMING
            LIVE -> status == EventStatus.LIVE
            PAST -> status == EventStatus.PAST
        }
}
