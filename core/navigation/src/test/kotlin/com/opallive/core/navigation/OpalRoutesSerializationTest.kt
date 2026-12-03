package com.opallive.core.navigation

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpalRoutesSerializationTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun `all five OpalRoute destinations round-trip through kotlinx serialization`() {
        val routes: List<OpalRoute> =
            listOf(
                LibraryRoute,
                EventRoute,
                ProfileRoute,
                NotificationsRoute,
                ChatRoute,
            )

        routes.forEach { route ->
            val encoded = json.encodeToString(route)
            val decoded = json.decodeFromString<OpalRoute>(encoded)
            assertEquals(route, decoded)
        }
    }

    @Test
    fun `primary destinations contain only Library Event and Profile with Event default`() {
        assertEquals(3, OpalPrimaryDestination.entries.size)
        assertEquals(
            listOf("library", "event", "profile"),
            OpalPrimaryDestination.entries.map { it.id },
        )
        assertFalse(OpalPrimaryDestination.entries.any { it.id.equals("home", ignoreCase = true) })
        assertTrue(OpalPrimaryDestination.EVENT.route == EventRoute)
        assertEquals("My Events", OpalPrimaryDestination.EVENT.screenContext)
    }
}
