package com.opallive.core.telemetry

/**
 * Sink abstraction for structured log output (keeps raw android.util.Log out of domain/UI code).
 */
fun interface LogSink {
    fun write(
        level: DiagnosticLevel,
        tag: String,
        redactedMessage: String,
        exceptionType: String?,
    )
}

/**
 * Application-owned logger that redacts secrets before writing to DiagnosticBuffer or LogSink.
 */
class OpalLogger(
    private val buffer: DiagnosticBuffer,
    private val sink: LogSink = LogSink { _, _, _, _ -> },
) {
    fun debug(
        tag: String,
        message: String,
    ) = log(DiagnosticLevel.DEBUG, tag, message, null)

    fun info(
        tag: String,
        message: String,
    ) = log(DiagnosticLevel.INFO, tag, message, null)

    fun warn(
        tag: String,
        message: String,
        throwable: Throwable? = null,
    ) = log(DiagnosticLevel.WARN, tag, message, throwable?.javaClass?.name)

    fun error(
        tag: String,
        message: String,
        throwable: Throwable? = null,
    ) = log(DiagnosticLevel.ERROR, tag, message, throwable?.javaClass?.name)

    private fun log(
        level: DiagnosticLevel,
        tag: String,
        message: String,
        exceptionType: String?,
    ) {
        val redactedTag = SensitiveDataRedactor.redact(tag)
        val redactedMessage = SensitiveDataRedactor.redact(message)
        val redactedEx = exceptionType?.let { SensitiveDataRedactor.redact(it) }
        buffer.record(level = level, tag = redactedTag, message = redactedMessage, exceptionType = redactedEx)
        sink.write(level = level, tag = redactedTag, redactedMessage = redactedMessage, exceptionType = redactedEx)
    }
}

interface ErrorReporter {
    fun reportNonFatal(
        tag: String,
        message: String,
        throwable: Throwable,
    )
}

class LocalErrorReporter(
    private val logger: OpalLogger,
) : ErrorReporter {
    override fun reportNonFatal(
        tag: String,
        message: String,
        throwable: Throwable,
    ) {
        logger.error(tag, message, throwable)
    }
}

interface CrashReporter {
    fun recordFatalExceptionType(exceptionClassName: String)
}

class LocalCrashReporter(
    private val buffer: DiagnosticBuffer,
) : CrashReporter {
    override fun recordFatalExceptionType(exceptionClassName: String) {
        buffer.record(
            level = DiagnosticLevel.ERROR,
            tag = "CrashReporter",
            message = "Uncaught fatal exception",
            exceptionType = exceptionClassName,
        )
    }
}

/**
 * Global uncaught exception handler that records only the exception class name,
 * delegates to the captured prior handler exactly once, and never swallows the exception.
 */
class SafeUncaughtExceptionHandler(
    private val buffer: DiagnosticBuffer,
    private val previousHandler: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(
        thread: Thread,
        throwable: Throwable,
    ) {
        runCatching {
            buffer.record(
                level = DiagnosticLevel.ERROR,
                tag = "UncaughtException",
                message = "Fatal exception observed",
                exceptionType = throwable.javaClass.name,
            )
        }
        previousHandler?.uncaughtException(thread, throwable)
    }

    companion object {
        fun installOnce(buffer: DiagnosticBuffer): SafeUncaughtExceptionHandler {
            val current = Thread.getDefaultUncaughtExceptionHandler()
            if (current is SafeUncaughtExceptionHandler) return current
            val installed = SafeUncaughtExceptionHandler(buffer, current)
            Thread.setDefaultUncaughtExceptionHandler(installed)
            return installed
        }
    }
}

/**
 * Local-only startup and frame timing hooks (no remote telemetry vendor).
 */
class LocalTimingHooks(
    private val logger: OpalLogger,
) {
    fun recordMilestone(
        name: String,
        durationMs: Long,
    ) {
        logger.info("Timing", "$name=${durationMs}ms")
    }
}
