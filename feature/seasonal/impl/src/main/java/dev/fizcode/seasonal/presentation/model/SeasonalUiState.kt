package dev.fizcode.seasonal.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.mal.util.Season
import dev.fizcode.seasonal.util.Constant
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList

/** [loaded] keeps the seasons that were loaded last, so going back to one does not load it again. */
internal data class SeasonalUiState(
    val season: Season,
    val year: Int,
    val years: ImmutableList<Int>,
    val query: String = "",
    val loaded: PersistentMap<SeasonRequest, UiState<ImmutableList<SeasonalUiModel>>> = persistentMapOf()
) {
    val request: SeasonRequest = SeasonRequest(season, year)

    val result: UiState<ImmutableList<SeasonalUiModel>> = resultOf(request)

    /** What the page of [request] shows. It is loading when that season was not loaded yet. */
    fun resultOf(request: SeasonRequest): UiState<ImmutableList<SeasonalUiModel>> =
        when (val state = loaded[request]) {
            null -> UiState.Loading
            // A season without any anime yet loads fine, as an empty list.
            is UiState.Success -> state.data
                .filter { it.titles.matches(query) }
                .let { if (it.isEmpty()) UiState.Empty else UiState.Success(it.toImmutableList()) }
            else -> state
        }

    /** Keeps [state] for [request] as the newest, and lets go of the oldest season when there are too many. */
    fun withLoaded(
        request: SeasonRequest,
        state: UiState<ImmutableList<SeasonalUiModel>>
    ): SeasonalUiState {
        val others = loaded.removing(request)
        val kept = if (others.size < Constant.MAX_LOADED_SEASONS) others else others.removing(others.keys.first())
        return copy(loaded = kept.putting(request, state))
    }
}
