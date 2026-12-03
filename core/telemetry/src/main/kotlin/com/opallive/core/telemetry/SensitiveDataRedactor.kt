package com.opallive.core.telemetry

/**
 * Redacts sensitive tokens, credentials, stream keys, and PII before diagnostic storage or logging.
 */
object SensitiveDataRedactor {
    private const val REDACTED = "[REDACTED]"

    private val bearerRegex = Regex("""(?i)\bBearer\s+[A-Za-z0-9._~+/=-]+""")
    private val rtmpUrlRegex = Regex("""(?i)\brtmps?://[^\s"']+""")
    private val srtUrlRegex = Regex("""(?i)\bsrt://[^\s"']+""")
    private val streamKeyParamRegex = Regex("""(?i)\b(stream[_-]?key|streamid|passphrase)\s*[:=]\s*[^\s&,"']+""")
    private val standaloneLiveKeyRegex = Regex("""\blive_[A-Za-z0-9_-]{6,}""")
    private val emailRegex = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")

    fun redact(input: String): String {
        var result = input
        result = bearerRegex.replace(result, "Bearer $REDACTED")
        result = rtmpUrlRegex.replace(result, REDACTED)
        result = srtUrlRegex.replace(result, REDACTED)
        result =
            streamKeyParamRegex.replace(result) { match ->
                "${match.groupValues[1]}=$REDACTED"
            }
        result = standaloneLiveKeyRegex.replace(result, REDACTED)
        result = emailRegex.replace(result, REDACTED)
        return result
    }
}
