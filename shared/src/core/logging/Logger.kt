package com.cihatakyol.learning.core.logging

enum class LogLevel { Debug, Error }

/** Platform logging sink; only the platform source sets provide an implementation. */
expect fun platformLog(level: LogLevel, tag: String, message: String, cause: Throwable?)

/** Thin logger used by shared code so platform logs stay consistent. */
class Logger(private val tag: String) {
    fun debug(message: String) = platformLog(LogLevel.Debug, tag, message, null)
    fun error(message: String, cause: Throwable? = null) = platformLog(LogLevel.Error, tag, message, cause)
}
