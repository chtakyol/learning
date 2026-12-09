package com.cihatakyol.learning.core.result

import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame

class AppResultTest {

    @Test
    fun successContainsValue() {
        val result = runCatchingApp { 42 }

        assertEquals(42, result.getOrNull())
        assertNull(result.appErrorOrNull())
    }

    @Test
    fun unknownExceptionKeepsOriginalCause() {
        val boom = IllegalStateException("boom")

        val result = runCatchingApp<Int> { throw boom }
        val error = result.appErrorOrNull()

        assertIs<AppError.Unknown>(error)
        assertSame(boom, error.cause)
    }

    @Test
    fun explicitErrorCategorySurvivesFailure() {
        val result = Result.failure<Int>(AppException(AppError.Http(404, "Not Found")))

        assertEquals(AppError.Http(404, "Not Found"), result.appErrorOrNull())
    }

    @Test
    fun cancellationIsRethrown() {
        assertFailsWith<CancellationException> {
            runCatchingApp<Int> { throw CancellationException("cancelled") }
        }
    }
}
