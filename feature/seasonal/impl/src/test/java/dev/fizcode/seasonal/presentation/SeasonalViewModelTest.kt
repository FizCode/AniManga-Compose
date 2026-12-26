package dev.fizcode.seasonal.presentation

import dev.fizcode.common.base.callhandler.DomainNetworkState
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.mal.util.Season
import dev.fizcode.mal.util.SeasonHelper
import dev.fizcode.seasonal.MainDispatcherRule
import dev.fizcode.seasonal.awaitValue
import dev.fizcode.seasonal.domain.model.SeasonalDomainModel
import dev.fizcode.seasonal.domain.repository.SeasonalRepository
import dev.fizcode.seasonal.domain.usecase.FetchSeasonalAnimeUseCase
import dev.fizcode.seasonal.presentation.mapper.SeasonalUiMapper
import dev.fizcode.seasonal.presentation.model.SeasonRequest
import dev.fizcode.seasonal.presentation.model.SeasonalIntent
import dev.fizcode.seasonal.presentation.model.SeasonalUiModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.fizcode.common.settings.NsfwFilter
import dev.fizcode.common.settings.NsfwFilterProvider
import kotlinx.coroutines.flow.MutableStateFlow

class SeasonalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeSeasonalRepository : SeasonalRepository {
        val requests = mutableListOf<Pair<Int, String>>()
        var items = listOf(
            SeasonalDomainModel.Item(id = 1, title = "Bleach"),
            SeasonalDomainModel.Item(id = 2, title = "Naruto")
        )

        override suspend fun fetchSeasonalAnime(
            year: Int,
            season: String,
            sortBy: String,
            limit: Int
        ): DomainNetworkState<SeasonalDomainModel> {
            requests += year to season
            return DomainNetworkState.Success(SeasonalDomainModel(items))
        }
    }

    private class FakeSeasonHelper(private val season: Season) : SeasonHelper {
        override fun getCurrentSeason() = season
        override fun getCurrentYear() = 2026
    }

    private val filter = MutableStateFlow(NsfwFilter.SAFE)
    private val nsfwFilterProvider = object : NsfwFilterProvider {
        override val nsfwFilter = filter
    }

    private fun viewModel(
        repository: SeasonalRepository,
        currentSeason: Season = Season.SPRING
    ) = SeasonalViewModel(
        fetchSeasonalAnimeUseCase = FetchSeasonalAnimeUseCase(repository),
        seasonalUiMapper = SeasonalUiMapper(),
        seasonHelper = FakeSeasonHelper(currentSeason),
        nsfwFilterProvider = nsfwFilterProvider
    )

    private suspend fun SeasonalViewModel.awaitResult(
        predicate: (UiState<List<SeasonalUiModel>>) -> Boolean
    ) = uiState.awaitValue { predicate(it.result) }.result

    @Test
    fun `selects the current season and year on start`() {
        val vm = viewModel(FakeSeasonalRepository(), currentSeason = Season.FALL)

        assertEquals(Season.FALL, vm.uiState.value.season)
        assertEquals(2026, vm.uiState.value.year)
        assertEquals(2027, vm.uiState.value.years.first())
    }

    @Test
    fun `loads the current season then reloads when another is selected`() = runBlocking<Unit> {
        val repository = FakeSeasonalRepository()
        val vm = viewModel(repository, currentSeason = Season.SPRING)

        vm.awaitResult { it is UiState.Success }
        vm.onIntent(SeasonalIntent.SelectSeason(Season.WINTER, 2026))
        vm.awaitResult { repository.requests.size == 2 && it is UiState.Success }

        assertEquals(listOf(2026 to "spring", 2026 to "winter"), repository.requests)
    }

    @Test
    fun `a season without any anime yet is empty`() = runBlocking<Unit> {
        val repository = FakeSeasonalRepository()
        val vm = viewModel(repository)
        vm.awaitResult { it is UiState.Success }

        repository.items = emptyList()
        vm.onIntent(SeasonalIntent.SelectSeason(Season.FALL, 2027))

        assertEquals(UiState.Empty, vm.awaitResult { it !is UiState.Loading && repository.requests.size == 2 })
    }

    @Test
    fun `going back to a season does not load it again until the filter changes`() = runBlocking<Unit> {
        val repository = FakeSeasonalRepository()
        val vm = viewModel(repository, currentSeason = Season.SPRING)
        vm.awaitResult { it is UiState.Success }
        vm.onIntent(SeasonalIntent.SelectSeason(Season.WINTER, 2026))
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(SeasonalIntent.SelectSeason(Season.SPRING, 2026))
        assertTrue(vm.uiState.value.result is UiState.Success)
        assertEquals(2, repository.requests.size)

        filter.value = NsfwFilter.entries.first { it != NsfwFilter.SAFE }
        vm.awaitResult { repository.requests.size == 3 && it is UiState.Success }
        assertEquals(UiState.Loading, vm.uiState.value.resultOf(SeasonRequest(Season.WINTER, 2026)))
    }

    @Test
    fun `only the seasons loaded last are kept`() = runBlocking<Unit> {
        val vm = viewModel(FakeSeasonalRepository())
        vm.awaitResult { it is UiState.Success }

        val years = 2010..2018
        years.forEach { year ->
            vm.onIntent(SeasonalIntent.SelectSeason(Season.FALL, year))
            vm.awaitResult { it is UiState.Success }
        }

        assertEquals(
            years.drop(1).map { SeasonRequest(Season.FALL, it) },
            vm.uiState.value.loaded.keys.toList()
        )
    }

    @Test
    fun `query filters loaded titles and reports empty when nothing matches`() = runBlocking<Unit> {
        val vm = viewModel(FakeSeasonalRepository())
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(SeasonalIntent.QueryChanged("blea"))
        val filtered = vm.awaitResult { it is UiState.Success && it.data.size == 1 }
        assertEquals("Bleach", (filtered as UiState.Success).data.single().title)

        vm.onIntent(SeasonalIntent.QueryChanged("zzz"))
        assertTrue(vm.awaitResult { it is UiState.Empty } is UiState.Empty)
    }
}
