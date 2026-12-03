package com.opallive.core.telemetry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashReporterTest {
    @Test
    fun `uncaught handler records only exception class and delegates once while restoring global handler`() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        try {
            var delegateCalls = 0
            val prior =
                Thread.UncaughtExceptionHandler { _, _ ->
                    delegateCalls++
                }
            Thread.setDefaultUncaughtExceptionHandler(prior)

            val buffer = DiagnosticBuffer()
            val installed = SafeUncaughtExceptionHandler.installOnce(buffer)
            val secretException = IllegalStateException("secret stack detail user@opallive.tv")

            installed.uncaughtException(Thread.currentThread(), secretException)

            assertEquals(1, delegateCalls)
            val record = buffer.snapshot().single()
            assertEquals("java.lang.IllegalStateException", record.exceptionType)
            assertFalse(record.encodedJson.contains("secret stack detail"))
            assertFalse(record.encodedJson.contains("user@opallive.tv"))
            assertTrue(record.message == "Fatal exception observed")
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original)
        }
    }

    @Test
    fun `uncaught handler handles null previous handler without throwing`() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        try {
            Thread.setDefaultUncaughtExceptionHandler(null)
            val buffer = DiagnosticBuffer()
            val installed = SafeUncaughtExceptionHandler.installOnce(buffer)

            installed.uncaughtException(Thread.currentThread(), RuntimeException("boom"))

            val record = buffer.snapshot().single()
            assertEquals("java.lang.RuntimeException", record.exceptionType)
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original)
        }
    }

    @Test
    fun `local crash reporter records provided exception class name`() {
        val buffer = DiagnosticBuffer()
        val reporter: CrashReporter = LocalCrashReporter(buffer)

        reporter.recordFatalExceptionType("com.opallive.TestFatalCrash")

        val record = buffer.snapshot().single()
        assertEquals(DiagnosticLevel.ERROR, record.level)
        assertEquals("CrashReporter", record.tag)
        assertEquals("com.opallive.TestFatalCrash", record.exceptionType)
    }
}
