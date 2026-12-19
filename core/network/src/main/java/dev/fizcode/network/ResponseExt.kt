package dev.fizcode.network

import dev.fizcode.common.base.callhandler.DomainNetworkState
import dev.fizcode.common.base.callhandler.isEmptyResult
import dev.fizcode.common.util.ErrorType
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs [response] and wraps it in [DomainNetworkState]: null, blank or empty results become
 * [DomainNetworkState.Empty] and a thrown exception becomes a categorized [DomainNetworkState.ErrorNetwork].
 */
@Suppress("TooGenericExceptionCaught")
inline fun <Response> processResponse(response: () -> Response): DomainNetworkState<Response> =
    try {
        val result = response()

        if (isEmptyResult(result)) DomainNetworkState.Empty
        else DomainNetworkState.Success(result)

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val (type, code) = when (e) {
            is RedirectResponseException -> ErrorType.Redirect to e.response.status.value
            is ClientRequestException -> ErrorType.Client to e.response.status.value
            is ServerResponseException -> ErrorType.Server to e.response.status.value
            is SocketTimeoutException, is IOException -> ErrorType.Network to null
            else -> ErrorType.Unknown to null
        }

        DomainNetworkState.ErrorNetwork(
            exception = e,
            message = e.message,
            code = code,
            type = type
        )
    }
