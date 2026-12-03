package com.opallive.core.telemetry

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

enum class DiagnosticLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR,
}

data class DiagnosticRecord(
    val timestamp: String,
    val level: DiagnosticLevel,
    val tag: String,
    val message: String,
    val exceptionType: String?,
    val encodedJson: String,
    val encodedByteSize: Int,
)

/**
 * Bounded in-memory FIFO diagnostic buffer.
 * Enforces 500 max entries, 524,288 UTF-8 bytes aggregate payload, and 16,384 UTF-8 bytes per complete entry.
 */
class DiagnosticBuffer(
    val maxEntries: Int = MAX_ENTRIES,
    val maxTotalBytes: Int = MAX_TOTAL_BYTES,
    val maxEntryBytes: Int = MAX_ENTRY_BYTES,
) {
    private val lock = Any()
    private val entries = ArrayDeque<DiagnosticRecord>()
    private var totalBytes: Int = 0
    private var rejectedCount: Int = 0

    fun record(
        level: DiagnosticLevel,
        tag: String,
        message: String,
        exceptionType: String? = null,
        timestamp: Instant = Instant.now(),
    ): Boolean {
        val formattedTime = ISO_MILLIS.format(timestamp.atOffset(ZoneOffset.UTC))
        val redactedTag = SensitiveDataRedactor.redact(tag)
        val redactedMessage = SensitiveDataRedactor.redact(message)
        val redactedEx = exceptionType?.let { SensitiveDataRedactor.redact(it) }
        val boundedTag = truncateUtf8ByCodePoints(redactedTag, MAX_FIELD_BYTES)
        val boundedEx = redactedEx?.let { truncateUtf8ByCodePoints(it, MAX_FIELD_BYTES) }
        val encoded =
            encodeBounded(formattedTime, level, boundedTag, redactedMessage, boundedEx) ?: run {
                synchronized(lock) { rejectedCount++ }
                return false
            }

        synchronized(lock) {
            entries.addLast(encoded)
            totalBytes += encoded.encodedByteSize
            while (entries.size > maxEntries || totalBytes > maxTotalBytes) {
                val removed = entries.removeFirst()
                totalBytes -= removed.encodedByteSize
            }
        }
        return true
    }

    fun snapshot(): List<DiagnosticRecord> = synchronized(lock) { entries.toList() }

    fun currentCount(): Int = synchronized(lock) { entries.size }

    fun currentTotalBytes(): Int = synchronized(lock) { totalBytes }

    fun rejectedEntriesCount(): Int = synchronized(lock) { rejectedCount }

    private fun encodeBounded(
        timestamp: String,
        level: DiagnosticLevel,
        tag: String,
        message: String,
        exceptionType: String?,
    ): DiagnosticRecord? {
        val fullJson = buildJson(timestamp, level, tag, message, exceptionType)
        val fullBytes = fullJson.toByteArray(Charsets.UTF_8).size
        if (fullBytes <= maxEntryBytes) {
            return DiagnosticRecord(timestamp, level, tag, message, exceptionType, fullJson, fullBytes)
        }

        val emptyMarkerJson = buildJson(timestamp, level, tag, TRUNCATION_MARKER, exceptionType)
        if (emptyMarkerJson.toByteArray(Charsets.UTF_8).size > maxEntryBytes) {
            return null
        }

        val codePointCount = message.codePointCount(0, message.length)
        var low = 0
        var high = codePointCount
        var bestPrefix = ""
        var bestJson = emptyMarkerJson
        var bestBytes = emptyMarkerJson.toByteArray(Charsets.UTF_8).size

        while (low <= high) {
            val mid = (low + high) ushr 1
            val endIndex = message.offsetByCodePoints(0, mid)
            val candidateMsg = message.substring(0, endIndex) + TRUNCATION_MARKER
            val candidateJson = buildJson(timestamp, level, tag, candidateMsg, exceptionType)
            val candidateBytes = candidateJson.toByteArray(Charsets.UTF_8).size
            if (candidateBytes <= maxEntryBytes) {
                bestPrefix = candidateMsg
                bestJson = candidateJson
                bestBytes = candidateBytes
                low = mid + 1
            } else {
                high = mid - 1
            }
        }

        return DiagnosticRecord(timestamp, level, tag, bestPrefix, exceptionType, bestJson, bestBytes)
    }

    private fun buildJson(
        timestamp: String,
        level: DiagnosticLevel,
        tag: String,
        message: String,
        exceptionType: String?,
    ): String {
        val sb = StringBuilder(128)
        sb.append("{\"timestamp\":\"").append(escapeJson(timestamp)).append('"')
        sb.append(",\"level\":\"").append(level.name).append('"')
        sb.append(",\"tag\":\"").append(escapeJson(tag)).append('"')
        sb.append(",\"message\":\"").append(escapeJson(message)).append('"')
        if (exceptionType != null) {
            sb.append(",\"exceptionType\":\"").append(escapeJson(exceptionType)).append('"')
        } else {
            sb.append(",\"exceptionType\":null")
        }
        sb.append('}')
        return sb.toString()
    }

    private fun escapeJson(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun truncateUtf8ByCodePoints(
        value: String,
        maxBytes: Int,
    ): String {
        if (value.toByteArray(Charsets.UTF_8).size <= maxBytes) return value
        var i = 0
        var bytes = 0
        while (i < value.length) {
            val cp = value.codePointAt(i)
            val charCount = Character.charCount(cp)
            val cpBytes = value.substring(i, i + charCount).toByteArray(Charsets.UTF_8).size
            if (bytes + cpBytes > maxBytes) break
            bytes += cpBytes
            i += charCount
        }
        return value.substring(0, i)
    }

    companion object {
        const val MAX_ENTRIES = 500
        const val MAX_TOTAL_BYTES = 524_288
        const val MAX_ENTRY_BYTES = 16_384
        const val MAX_FIELD_BYTES = 512
        const val TRUNCATION_MARKER = "...[truncated]"
        private val ISO_MILLIS: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSX")
    }
}
