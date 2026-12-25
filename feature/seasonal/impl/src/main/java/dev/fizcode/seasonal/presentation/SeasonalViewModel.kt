package dev.fizcode.seasonal.presentation

import androidx.lifecycle.viewModelScope
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.common.base.mvi.MviViewModel
import dev.fizcode.common.base.presentationhandler.loadAsUiState
import dev.fizcode.common.settings.NsfwFilterProvider
import dev.fizcode.common.settings.changes
import dev.fizcode.mal.util.SeasonHelper
import dev.fizcode.seasonal.domain.usecase.FetchSeasonalAnimeUseCase
import dev.fizcode.seasonal.presentation.mapper.SeasonalUiMapper
import dev.fizcode.seasonal.presentation.model.SeasonRequest
import dev.fizcode.seasonal.presentation.model.SeasonalIntent
import dev.fizcode.seasonal.presentation.model.SeasonalUiModel
import dev.fizcode.seasonal.presentation.model.SeasonalUiState
import dev.fizcode.seasonal.util.Constant
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

internal class SeasonalViewModel(
    private val fetchSeasonalAnimeUseCase: FetchSeasonalAnimeUseCase,
    private val seasonalUiMapper: SeasonalUiMapper,
    seasonHelper: SeasonHelper,
    nsfwFilterProvider: NsfwFilterProvider
) : MviViewModel<SeasonalUiState, SeasonalIntent, Nothing>(initialState(seasonHelper)) {

    private val retries = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        merge(
            retries.map { uiState.value.loaded.removing(uiState.value.request) },
            // The filter changes what every season contains, so none of them can be kept.
            nsfwFilterProvider.changes().map { persistentMapOf() }
        )
            .onStart { emit(persistentMapOf()) }
            .flatMapLatest { kept ->
                setState { copy(loaded = kept) }
                uiState.map { it.request }.distinctUntilChanged().flatMapLatest(::loadIfMissing)
            }
            .launchIn(viewModelScope)
    }

    /** The result is stored in here, so a load that was replaced by a newer one cannot store its own. */
    private fun loadIfMissing(request: SeasonRequest): Flow<UiState<ImmutableList<SeasonalUiModel>>> =
        if (uiState.value.loaded[request] is UiState.Success) {
            emptyFlow()
        } else {
            loadAsUiState(seasonalUiMapper::mapToSeasonalUiModel) {
                fetchSeasonalAnimeUseCase(
                    year = request.year,
                    season = request.season.apiValue,
                    limit = Constant.RESULT_LIMIT
                )
            }.onEach { state -> setState { withLoaded(request, state) } }
        }

    override fun onIntent(intent: SeasonalIntent) {
        when (intent) {
            is SeasonalIntent.SelectSeason -> setState { copy(season = intent.season, year = intent.year) }
            is SeasonalIntent.SelectYear -> setState { copy(year = intent.year) }
            is SeasonalIntent.QueryChanged -> setState { copy(query = intent.query.trim()) }
            SeasonalIntent.Retry -> retries.tryEmit(Unit)
        }
    }
}

private fun initialState(seasonHelper: SeasonHelper) = SeasonalUiState(
    season = seasonHelper.getCurrentSeason(),
    year = seasonHelper.getCurrentYear(),
    years = (seasonHelper.getCurrentYear() + Constant.UPCOMING_YEARS downTo Constant.FIRST_YEAR)
        .toImmutableList()
)
