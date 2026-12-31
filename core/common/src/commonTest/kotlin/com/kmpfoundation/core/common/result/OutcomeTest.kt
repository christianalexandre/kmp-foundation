package com.kmpfoundation.core.common.result

import kotlin.test.Test
import kotlin.test.assertEquals

class OutcomeTest {

    @Test
    fun mapTransformsSuccessValue() {
        val result = Outcome.Success(2).map { it * 3 }

        assertEquals(Outcome.Success(6), result)
    }

    @Test
    fun mapPreservesFailureWithoutRunningTransform() {
        val failure: Outcome<Int> = Outcome.Failure(AppError.Connectivity)

        val result = failure.map { error("transform must not run") }

        assertEquals(Outcome.Failure(AppError.Connectivity), result)
    }

    @Test
    fun errorsKeepTheDetailTheyWereCreatedWith() {
        val cause = IllegalStateException("boom")

        assertEquals("bluetooth off", AppError.Platform("bluetooth off").reason)
        assertEquals(cause, AppError.Unexpected(cause).cause)
    }
}
