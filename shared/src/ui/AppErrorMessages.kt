package com.cihatakyol.learning.ui

import com.cihatakyol.learning.core.result.AppError

internal fun AppError.toUserMessage(): String = when (this) {
    is AppError.Network -> "Can't reach the server."
    is AppError.Timeout -> "The server took too long to respond."
    is AppError.Http -> "The server returned an error ($code)."
    is AppError.Serialization -> "The server response could not be read."
    is AppError.Storage -> "Saved topics could not be read."
    is AppError.Unknown -> "Something went wrong."
}
