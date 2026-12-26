package dev.fizcode.common.base.callhandler

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Wraps a local database [Flow] in [DomainLocalState]: null, blank or empty results become
 * [DomainLocalState.Empty] and a thrown exception becomes [DomainLocalState.Error].
 */
fun <T> processDatabaseCall(block: () -> Flow<T>): Flow<DomainLocalState<T>> =
    block()
        .map<T, DomainLocalState<T>> { data ->
            if (isEmptyResult(data)) DomainLocalState.Empty else DomainLocalState.Success(data)
        }
        .catch { e -> emit(DomainLocalState.Error(e as? Exception)) }
