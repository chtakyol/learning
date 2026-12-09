package com.cihatakyol.learning.core.result

import androidx.sqlite.SQLiteException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.JsonConvertException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/** Carries an [AppError] inside the failure slot of [Result]. */
class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.toString(), cause)

/** Maps an arbitrary throwable to the shared error contract. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    is HttpRequestTimeoutException,
    is ConnectTimeoutException,
    is SocketTimeoutException,
    -> AppError.Timeout(this)

    is ResponseException -> AppError.Http(response.status.value, message)
    is JsonConvertException,
    is SerializationException,
    -> AppError.Serialization(this)

    is SQLiteException -> AppError.Storage(this)
    is IOException -> AppError.Network(this)
    else -> AppError.Unknown(this)
}

/** Wraps a throwing block, rethrowing cancellation and mapping everything else. */
inline fun <T> runCatchingApp(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        Result.failure(AppException(throwable.toAppError(), throwable))
    }

/** Suspending variant of [runCatchingApp]. */
suspend fun <T> runCatchingAppSuspend(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        Result.failure(AppException(throwable.toAppError(), throwable))
    }

/** Extracts the shared error category from a failed [Result]. */
fun <T> Result<T>.appErrorOrNull(): AppError? =
    exceptionOrNull()?.let { throwable -> throwable.toAppError() }
