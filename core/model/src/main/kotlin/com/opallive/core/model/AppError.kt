package com.opallive.core.model

/**
 * Standard application error hierarchy without UI or telemetry framework coupling.
 */
sealed interface AppError {
    val messageKey: String
    val isRecoverable: Boolean

    data class Network(
        override val messageKey: String = "error.network",
        override val isRecoverable: Boolean = true,
    ) : AppError

    data class Permission(
        override val messageKey: String = "error.permission",
        override val isRecoverable: Boolean = true,
    ) : AppError

    data class Configuration(
        override val messageKey: String = "error.configuration",
        override val isRecoverable: Boolean = false,
    ) : AppError

    data class Unexpected(
        override val messageKey: String = "error.unexpected",
        override val isRecoverable: Boolean = false,
    ) : AppError
}
