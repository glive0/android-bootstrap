package com.opallive.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelInvariantsTest {
    @Test
    fun `event filter matches expected statuses`() {
        assertTrue(EventFilter.ALL.matches(EventStatus.LIVE))
        assertTrue(EventFilter.ALL.matches(EventStatus.UPCOMING))
        assertTrue(EventFilter.ALL.matches(EventStatus.PAST))

        assertTrue(EventFilter.LIVE.matches(EventStatus.LIVE))
        assertFalse(EventFilter.LIVE.matches(EventStatus.UPCOMING))

        assertTrue(EventFilter.UPCOMING.matches(EventStatus.UPCOMING))
        assertFalse(EventFilter.UPCOMING.matches(EventStatus.PAST))

        assertTrue(EventFilter.PAST.matches(EventStatus.PAST))
        assertFalse(EventFilter.PAST.matches(EventStatus.LIVE))
    }

    @Test
    fun `app error categories expose expected recoverability`() {
        assertTrue(AppError.Network().isRecoverable)
        assertTrue(AppError.Permission().isRecoverable)
        assertFalse(AppError.Configuration().isRecoverable)
        assertFalse(AppError.Unexpected().isRecoverable)
        assertEquals("error.network", AppError.Network().messageKey)
    }
}
