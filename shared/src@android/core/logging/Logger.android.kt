package com.cihatakyol.learning.core.logging

import android.util.Log

actual fun platformLog(level: LogLevel, tag: String, message: String, cause: Throwable?) {
    when (level) {
        LogLevel.Debug -> Log.d(tag, message)
        LogLevel.Error -> Log.e(tag, message, cause)
    }
}
