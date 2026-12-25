package dev.fizcode.manga.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentMap

/** [loaded] keeps the lists that were loaded, so going back to a tab does not load it again. */
internal data class MangaUiState(
    val type: MangaType = MangaType.ALL,
    val sort: MangaSort = MangaSort.RANKING,
    val query: String = "",
    val loaded: PersistentMap<MangaRequest, UiState<ImmutableList<MangaUiModel>>> = persistentMapOf()
) {
    val request: MangaRequest = requestOf(type)

    val result: UiState<ImmutableList<MangaUiModel>> = resultOf(type)

    fun requestOf(type: MangaType): MangaRequest = MangaRequest.of(type, sort, query)

    /** What the tab of [type] shows. It is loading when its list was not loaded yet. */
    fun resultOf(type: MangaType): UiState<ImmutableList<MangaUiModel>> =
        when (val state = loaded[requestOf(type)]) {
            null -> UiState.Loading
            is UiState.Success -> state.data
                .filter { type.matches(it.mediaType) }
                .let { if (it.isEmpty()) UiState.Empty else UiState.Success(it.toImmutableList()) }
            else -> state
        }

    /** Keeps [state] for [request]. Of the searches only the latest is kept, there is no end to them. */
    fun withLoaded(
        request: MangaRequest,
        state: UiState<ImmutableList<MangaUiModel>>
    ): MangaUiState {
        val kept = if (request is MangaRequest.Search) {
            loaded.filterKeys { it !is MangaRequest.Search }.toPersistentMap()
        } else {
            loaded
        }
        return copy(loaded = kept.putting(request, state))
    }
}
