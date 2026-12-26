package dev.fizcode.search.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import kotlinx.collections.immutable.ImmutableList

internal data class SearchUiState(
    val query: String = "",
    val result: UiState<ImmutableList<SearchResultUiModel>> = UiState.Empty
)
