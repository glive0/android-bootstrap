package com.opallive.core.telemetry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

class DiagnosticBufferTest {
    @Test
    fun `enforces 16384 byte entry cap including metadata and unicode truncation marker`() {
        val buffer = DiagnosticBuffer()
        val fixedTime = Instant.parse("2026-12-03T10:00:00.000Z")

        // Multibyte emoji string exceeding 16 KiB
        val unicodeMessage = "🎬".repeat(6000)
        assertTrue(buffer.record(DiagnosticLevel.INFO, "Tag", unicodeMessage, timestamp = fixedTime))

        val record = buffer.snapshot().single()
        assertTrue(record.encodedByteSize <= DiagnosticBuffer.MAX_ENTRY_BYTES)
        assertTrue(record.message.endsWith(DiagnosticBuffer.TRUNCATION_MARKER))
        assertEquals(record.encodedByteSize, buffer.currentTotalBytes())

        // Verify exact 16,384-byte ASCII boundary and 16,385-byte boundary
        val baseOverhead =
            DiagnosticBuffer()
                .apply {
                    record(DiagnosticLevel.INFO, "T", "", timestamp = fixedTime)
                }.snapshot()
                .single()
                .encodedByteSize

        val exactFit = "a".repeat(DiagnosticBuffer.MAX_ENTRY_BYTES - baseOverhead)
        assertTrue(buffer.record(DiagnosticLevel.INFO, "T", exactFit, timestamp = fixedTime))
        val exactRec = buffer.snapshot().last()
        assertEquals(DiagnosticBuffer.MAX_ENTRY_BYTES, exactRec.encodedByteSize)
        assertFalse(exactRec.message.endsWith(DiagnosticBuffer.TRUNCATION_MARKER))

        val oneOver = "a".repeat(DiagnosticBuffer.MAX_ENTRY_BYTES - baseOverhead + 1)
        assertTrue(buffer.record(DiagnosticLevel.INFO, "T", oneOver, timestamp = fixedTime))
        val overRec = buffer.snapshot().last()
        assertTrue(overRec.encodedByteSize <= DiagnosticBuffer.MAX_ENTRY_BYTES)
        assertTrue(overRec.message.endsWith(DiagnosticBuffer.TRUNCATION_MARKER))
    }

    @Test
    fun `rejects entry when fixed metadata alone exceeds maxEntryBytes`() {
        val tinyBuffer = DiagnosticBuffer(maxEntryBytes = 32)
        assertFalse(tinyBuffer.record(DiagnosticLevel.INFO, "Tag", "hello"))
        assertEquals(0, tinyBuffer.currentCount())
        assertEquals(1, tinyBuffer.rejectedEntriesCount())
    }

    @Test
    fun `evicts oldest fifo by maxEntries and maxTotalBytes`() {
        val countBuffer = DiagnosticBuffer()
        for (i in 1..550) {
            countBuffer.record(DiagnosticLevel.DEBUG, "T", "msg-$i")
        }
        assertEquals(500, countBuffer.currentCount())
        assertTrue(countBuffer.snapshot().first().message == "msg-51")
        assertTrue(countBuffer.currentTotalBytes() <= DiagnosticBuffer.MAX_TOTAL_BYTES)

        val byteBuffer = DiagnosticBuffer()
        val bigMsg = "x".repeat(12_000)
        for (i in 1..60) {
            byteBuffer.record(DiagnosticLevel.INFO, "T", "$i-$bigMsg")
        }
        assertTrue(byteBuffer.currentTotalBytes() <= DiagnosticBuffer.MAX_TOTAL_BYTES)
        assertTrue(byteBuffer.currentCount() < 60)
        val recomputed = byteBuffer.snapshot().sumOf { it.encodedByteSize }
        assertEquals(recomputed, byteBuffer.currentTotalBytes())
    }

    @Test
    fun `concurrent insertions preserve invariants and recomputed byte sum`() {
        val buffer = DiagnosticBuffer()
        val pool = Executors.newFixedThreadPool(4)
        val latch = CountDownLatch(4)

        repeat(4) { worker ->
            pool.submit {
                try {
                    repeat(200) { idx ->
                        buffer.record(DiagnosticLevel.INFO, "W$worker", "entry-$idx-" + "y".repeat(2000))
                    }
                } finally {
                    latch.countDown()
                }
            }
        }
        latch.await()
        pool.shutdown()

        assertTrue(buffer.currentCount() <= DiagnosticBuffer.MAX_ENTRIES)
        assertTrue(buffer.currentTotalBytes() <= DiagnosticBuffer.MAX_TOTAL_BYTES)
        assertEquals(buffer.snapshot().sumOf { it.encodedByteSize }, buffer.currentTotalBytes())
    }
}
