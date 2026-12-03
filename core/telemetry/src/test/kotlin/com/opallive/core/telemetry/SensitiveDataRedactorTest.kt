package com.opallive.core.telemetry

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveDataRedactorTest {
    @Test
    fun `redacts all five secret categories in message and tag before buffer and sink output`() {
        val buffer = DiagnosticBuffer()
        val sinkOutputs = mutableListOf<String>()
        val logger = OpalLogger(buffer) { _, tag, msg, _ -> sinkOutputs += "$tag|$msg" }

        val samples =
            listOf(
                "Auth header Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.secretPayload.sig123" to "eyJhbGciOiJIUzI1NiJ9",
                "User email alice.host@opallive.example failed" to "alice.host@opallive.example",
                "Stream key live_abc123456secret and stream_key=my_secret_99" to "my_secret_99",
                "Ingest rtmp://user:superpass@ingest.opallive.tv/live/secretKey42" to "superpass",
                "SRT srt://ingest.opallive.tv:9000?streamid=pub1&passphrase=topsecret" to "topsecret",
            )

        samples.forEach { (raw, secret) ->
            logger.info("Tag-$raw", raw)
            assertFalse("Secret leaked to sink: $secret", sinkOutputs.last().contains(secret))
            assertTrue(sinkOutputs.last().contains("[REDACTED]"))
        }

        val bufferedJson = buffer.snapshot().joinToString("\n") { it.encodedJson }
        samples.forEach { (_, secret) ->
            assertFalse("Secret leaked to buffer: $secret", bufferedJson.contains(secret))
        }
    }
}
