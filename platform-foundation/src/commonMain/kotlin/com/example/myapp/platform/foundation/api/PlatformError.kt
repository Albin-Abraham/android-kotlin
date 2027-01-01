package com.example.myapp.platform.foundation.api

/**
 * Standardized error taxonomy across all Platform Core engines, extensions, and integrations.
 */
sealed interface PlatformError {
    val code: String
    val message: String

    data class ValidationError(
        override val code: String,
        override val message: String,
        val fieldKey: String? = null
    ) : PlatformError

    data class LifecycleError(
        override val code: String,
        override val message: String
    ) : PlatformError

    data class CompatibilityError(
        override val code: String,
        override val message: String,
        val requiredVersion: PlatformVersion? = null
    ) : PlatformError

    data class IntegrationError(
        override val code: String,
        override val message: String,
        val causeMessage: String? = null
    ) : PlatformError

    data class SecurityError(
        override val code: String,
        override val message: String
    ) : PlatformError
}

/**
 * Pure-Kotlin result wrapper for platform operations.
 */
sealed interface PlatformResult<out T> {
    data class Success<T>(val value: T) : PlatformResult<T>
    data class Failure(val error: PlatformError) : PlatformResult<Nothing>
}
