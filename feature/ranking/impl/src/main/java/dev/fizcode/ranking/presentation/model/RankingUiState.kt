package dev.fizcode.ranking.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal data class RankingUiState(
    val query: String = "",
    val ranking: UiState<ImmutableList<RankingUiModel>> = UiState.Loading
) {
    val result: UiState<ImmutableList<RankingUiModel>> = when {
        ranking is UiState.Success && query.isNotEmpty() -> ranking.data
            .filter { it.titles.matches(query) }
            .let { if (it.isEmpty()) UiState.Empty else UiState.Success(it.toImmutableList()) }
        else -> ranking
    }
}
