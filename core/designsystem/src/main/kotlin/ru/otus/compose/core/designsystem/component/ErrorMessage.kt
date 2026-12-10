package ru.otus.compose.core.designsystem.component

import androidx.annotation.StringRes
import java.io.IOException
import java.net.SocketTimeoutException
import retrofit2.HttpException
import ru.otus.compose.core.designsystem.R

@StringRes
fun Throwable.errorMessageRes(): Int = when (this) {
    is SocketTimeoutException -> R.string.core_designsystem_error_timeout
    is IOException -> R.string.core_designsystem_error_no_connection
    is HttpException -> when (code()) {
        HTTP_TOO_MANY_REQUESTS -> R.string.core_designsystem_error_too_many_requests
        else -> R.string.core_designsystem_error_server
    }
    else -> R.string.core_designsystem_error_unknown
}

private const val HTTP_TOO_MANY_REQUESTS = 429
