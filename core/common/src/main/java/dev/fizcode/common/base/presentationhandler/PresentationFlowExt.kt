package dev.fizcode.common.base.presentationhandler

import dev.fizcode.common.base.callhandler.DomainLocalState
import dev.fizcode.common.base.callhandler.DomainNetworkState
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.common.base.callhandler.catchAsNetworkError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/** Maps a [DomainNetworkState] to a [UiState], keeping the error's message, type, code and cause. */
fun <T, R> DomainNetworkState<T>.toUiState(mapper: (T) -> R): UiState<R> = when (this) {
    is DomainNetworkState.Success -> UiState.Success(mapper(data))
    is DomainNetworkState.Empty -> UiState.Empty
    is DomainNetworkState.ErrorNetwork -> UiState.Error(message, type, code, exception)
}

fun <T, R> DomainLocalState<T>.toUiState(mapper: (T) -> R): UiState<R> = when (this) {
    is DomainLocalState.Success -> UiState.Success(mapper(data))
    is DomainLocalState.Empty -> UiState.Empty
    is DomainLocalState.Error -> UiState.Error(message = message, cause = exception)
}

/**
 * Turns a stream of local results into a stream of [UiState]: [UiState.Loading] first, then one
 * state per result. It is cold and has no thread of its own, so the caller decides where to
 * collect it and how to hold the state.
 */
fun <T, R> Flow<DomainLocalState<T>>.asUiState(mapper: (T) -> R): Flow<UiState<R>> =
    map { it.toUiState(mapper) }.onStart { emit(UiState.Loading) }

/**
 * Runs [call] once when collected: [UiState.Loading] first, then the mapped result. Like
 * [asUiState] it is cold and has no thread of its own.
 */
fun <T, R> loadAsUiState(
    mapper: (T) -> R,
    call: suspend () -> DomainNetworkState<T>
): Flow<UiState<R>> = flow {
    emit(UiState.Loading)
    emit(catchAsNetworkError { call() }.toUiState(mapper))
}
