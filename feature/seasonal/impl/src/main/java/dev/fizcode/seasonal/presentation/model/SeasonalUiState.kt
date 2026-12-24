package dev.fizcode.seasonal.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.mal.util.Season
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal data class SeasonalUiState(
    val season: Season,
    val year: Int,
    val years: ImmutableList<Int>,
    val query: String = "",
    val seasonal: UiState<ImmutableList<SeasonalUiModel>> = UiState.Loading
) {
    val result: UiState<ImmutableList<SeasonalUiModel>> = when {
        // A season without any anime yet loads fine, as an empty list.
        seasonal is UiState.Success -> seasonal.data
            .filter { it.titles.matches(query) }
            .let { if (it.isEmpty()) UiState.Empty else UiState.Success(it.toImmutableList()) }
        else -> seasonal
    }
}
