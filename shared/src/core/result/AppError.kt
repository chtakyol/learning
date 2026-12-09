package com.cihatakyol.learning.core.result

/**
 * Closed set of failure categories shared by transport, storage, and platform code.
 * Every shared operation reports failures through [Result] with one of these categories.
 */
sealed interface AppError {
    data class Network(val cause: Throwable? = null) : AppError
    data class Timeout(val cause: Throwable? = null) : AppError
    data class Http(val code: Int, val message: String? = null) : AppError
    data class Serialization(val cause: Throwable? = null) : AppError
    data class Storage(val cause: Throwable? = null) : AppError
    data class Unknown(val cause: Throwable) : AppError
}
