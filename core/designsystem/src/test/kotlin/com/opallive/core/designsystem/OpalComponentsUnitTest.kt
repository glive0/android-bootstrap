package com.opallive.core.designsystem

import com.opallive.core.designsystem.components.OpalBadgeStatus
import com.opallive.core.designsystem.components.OpalEventCardAction
import com.opallive.core.designsystem.components.OpalFeedbackState
import com.opallive.core.designsystem.components.OpalFilterChipItem
import com.opallive.core.designsystem.components.OpalIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpalComponentsUnitTest {
    @Test
    fun `overflow actions match OB-202 approved labels and count`() {
        assertEquals(
            listOf("View Event Details", "Share Event Link", "Edit Event"),
            OpalEventCardAction.entries.map { it.label },
        )
    }

    @Test
    fun `badge statuses include LIVE UPCOMING and PAST`() {
        assertEquals(
            setOf(OpalBadgeStatus.LIVE, OpalBadgeStatus.UPCOMING, OpalBadgeStatus.PAST),
            OpalBadgeStatus.entries.toSet(),
        )
    }

    @Test
    fun `feedback error defaults match OB-202 copy`() {
        val error = OpalFeedbackState.Error()
        assertEquals("Unable to load events", error.heading)
        assertEquals("Something went wrong. Please try again.", error.message)
        assertEquals("Retry", error.retryLabel)
    }

    @Test
    fun `filter chip item preserves enabled and live dot flags`() {
        val live = OpalFilterChipItem(id = "live", label = "Live (1)", showLiveDot = true)
        val disabled = OpalFilterChipItem(id = "past", label = "Past (1)", enabled = false)
        assertTrue(live.showLiveDot)
        assertTrue(live.enabled)
        assertFalse(disabled.enabled)
    }

    @Test
    fun `all design system icons initialize cleanly`() {
        listOf(
            OpalIcons.ArrowBack,
            OpalIcons.Notifications,
            OpalIcons.Chat,
            OpalIcons.VideoCamera,
            OpalIcons.ChevronRight,
            OpalIcons.Lock,
            OpalIcons.Calendar,
            OpalIcons.Clock,
            OpalIcons.MoreVert,
            OpalIcons.Add,
        ).forEach { icon ->
            assertNotNull(icon)
        }
    }
}
