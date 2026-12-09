package com.cihatakyol.learning.core.logging

actual fun platformLog(level: LogLevel, tag: String, message: String, cause: Throwable?) {
    val suffix = cause?.let { ": $it" }.orEmpty()
    println("[${level.name}] $tag: $message$suffix")
}
