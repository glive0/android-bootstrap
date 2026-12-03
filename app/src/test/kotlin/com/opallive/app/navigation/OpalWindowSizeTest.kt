package com.opallive.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class OpalWindowSizeTest {
    @Test
    fun `resolveWindowSizeFromWidthDp enforces 599-600 and 839-840 dp breakpoints`() {
        assertEquals(OpalWindowSize.COMPACT, resolveWindowSizeFromWidthDp(412))
        assertEquals(OpalWindowSize.COMPACT, resolveWindowSizeFromWidthDp(599))
        assertEquals(OpalWindowSize.MEDIUM, resolveWindowSizeFromWidthDp(600))
        assertEquals(OpalWindowSize.MEDIUM, resolveWindowSizeFromWidthDp(700))
        assertEquals(OpalWindowSize.MEDIUM, resolveWindowSizeFromWidthDp(839))
        assertEquals(OpalWindowSize.EXPANDED, resolveWindowSizeFromWidthDp(840))
        assertEquals(OpalWindowSize.EXPANDED, resolveWindowSizeFromWidthDp(1024))
    }
}
