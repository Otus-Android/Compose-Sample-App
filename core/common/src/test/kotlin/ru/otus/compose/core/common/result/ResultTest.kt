package ru.otus.compose.core.common.result

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ResultTest {
    @Test
    fun asResult_emitsLoadingThenSuccessThenError() = runTest {
        val error = IllegalStateException("Boom")

        flow {
            emit(1)
            throw error
        }.asResult().test {
            assertThat(awaitItem()).isEqualTo(Result.Loading)
            assertThat(awaitItem()).isEqualTo(Result.Success(1))
            assertThat(awaitItem()).isEqualTo(Result.Error(error))
            awaitComplete()
        }
    }
}
