package ru.otus.compose.core.designsystem.component

import com.google.common.truth.Truth.assertThat
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import ru.otus.compose.core.designsystem.R

class ErrorMessageTest {

    @Test
    fun ioException_isNoConnection() {
        assertThat(IOException().errorMessageRes()).isEqualTo(R.string.core_designsystem_error_no_connection)
        assertThat(UnknownHostException("rickandmortyapi.com").errorMessageRes())
            .isEqualTo(R.string.core_designsystem_error_no_connection)
    }

    @Test
    fun timeout_isTimeoutNotNoConnection() {
        assertThat(SocketTimeoutException().errorMessageRes()).isEqualTo(R.string.core_designsystem_error_timeout)
    }

    @Test
    fun http429_isTooManyRequests() {
        assertThat(httpException(429).errorMessageRes()).isEqualTo(R.string.core_designsystem_error_too_many_requests)
    }

    @Test
    fun otherHttpErrors_areServerErrors() {
        assertThat(httpException(404).errorMessageRes()).isEqualTo(R.string.core_designsystem_error_server)
        assertThat(httpException(500).errorMessageRes()).isEqualTo(R.string.core_designsystem_error_server)
    }

    @Test
    fun otherExceptions_areUnknown() {
        assertThat(IllegalStateException("boom").errorMessageRes()).isEqualTo(R.string.core_designsystem_error_unknown)
    }

    private fun httpException(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))
}
