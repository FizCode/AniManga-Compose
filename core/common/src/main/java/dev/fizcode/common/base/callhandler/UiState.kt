package dev.fizcode.common.base.callhandler

import dev.fizcode.common.util.ErrorType

sealed class UiState<out T> {
    data object Empty: UiState<Nothing>()
    data object Loading: UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()

    /**
     * A failed load.
     */
    data class Error(
        val message: String? = null,
        val type: ErrorType = ErrorType.Unknown,
        val code: Int? = null,
        val cause: Exception? = null
    ) : UiState<Nothing>()
}
