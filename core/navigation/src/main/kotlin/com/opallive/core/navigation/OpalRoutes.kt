package com.opallive.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation Compose route contracts for OpalLive Android Bootstrap (OB-301).
 * Primary destinations: Library, Event (default), Profile (no Home route).
 * Secondary destinations: Notifications, Chat.
 */
@Serializable
sealed interface OpalRoute

@Serializable
data object LibraryRoute : OpalRoute

@Serializable
data object EventRoute : OpalRoute

@Serializable
data object ProfileRoute : OpalRoute

@Serializable
data object NotificationsRoute : OpalRoute

@Serializable
data object ChatRoute : OpalRoute

enum class OpalPrimaryDestination(
    val id: String,
    val label: String,
    val screenContext: String,
    val route: OpalRoute,
) {
    LIBRARY(
        id = "library",
        label = "Library",
        screenContext = "My Library",
        route = LibraryRoute,
    ),
    EVENT(
        id = "event",
        label = "Event",
        screenContext = "My Events",
        route = EventRoute,
    ),
    PROFILE(
        id = "profile",
        label = "Profile",
        screenContext = "My Profile",
        route = ProfileRoute,
    ),
}
