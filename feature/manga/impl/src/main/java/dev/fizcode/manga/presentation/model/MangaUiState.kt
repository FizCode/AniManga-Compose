package dev.fizcode.manga.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal data class MangaUiState(
    val type: MangaType = MangaType.ALL,
    val sort: MangaSort = MangaSort.RANKING,
    val query: String = "",
    val loaded: LoadedManga = LoadedManga()
) {
    val request: MangaRequest = MangaRequest.of(type, sort, query)

    val result: UiState<ImmutableList<MangaUiModel>> = resultOf(type)

    /** What the tab of [type] shows. It is loading when its list is not the one that was loaded. */
    fun resultOf(type: MangaType): UiState<ImmutableList<MangaUiModel>> = when {
        loaded.request != MangaRequest.of(type, sort, query) -> UiState.Loading
        loaded.state is UiState.Success -> loaded.state.data
            .filter { type.matches(it.mediaType) }
            .let { if (it.isEmpty()) UiState.Empty else UiState.Success(it.toImmutableList()) }
        else -> loaded.state
    }
}
