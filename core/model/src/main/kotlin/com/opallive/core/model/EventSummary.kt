package com.opallive.core.model

/**
 * Immutable event summary model used by the Event screen and local fixtures.
 */
data class EventSummary(
    val id: String,
    val title: String,
    val dateTimeLabel: String,
    val audienceLabel: String,
    val status: EventStatus,
)
