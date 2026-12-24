package dev.fizcode.manga.presentation.model

import dev.fizcode.common.base.callhandler.UiState
import kotlinx.collections.immutable.ImmutableList

/** The [state] of the list that was loaded for [request]. */
internal data class LoadedManga(
    val request: MangaRequest? = null,
    val state: UiState<ImmutableList<MangaUiModel>> = UiState.Loading
)
