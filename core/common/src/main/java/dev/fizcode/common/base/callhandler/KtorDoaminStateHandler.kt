package dev.fizcode.common.base.callhandler

import dev.fizcode.common.util.ErrorType

/** Result of a network call in the domain layer: success, empty or a categorized error. */
sealed class DomainNetworkState<out T> {

    /** A successful response without content: null, a blank string or an empty collection. */
    data object Empty : DomainNetworkState<Nothing>()

    data class Success<T>(val data: T) : DomainNetworkState<T>()

    data class ErrorNetwork(
        val exception: Exception? = null,
        val message: String? = null,
        val code: Int? = null,
        val type: ErrorType = ErrorType.Unknown
    ) : DomainNetworkState<Nothing>()
}

/** Result of a local (database) read in the domain layer: success, empty or an error. */
sealed class DomainLocalState<out T> {

    data class Success<T>(val data: T) : DomainLocalState<T>()

    /** The query returned null, a blank string or an empty collection. */
    data object Empty : DomainLocalState<Nothing>()

    data class Error(
        val exception: Exception? = null,
        val message: String? = exception?.message
    ) : DomainLocalState<Nothing>()
}
