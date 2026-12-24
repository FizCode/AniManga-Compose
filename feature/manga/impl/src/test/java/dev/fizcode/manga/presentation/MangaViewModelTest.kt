package dev.fizcode.manga.presentation

import dev.fizcode.common.base.callhandler.DomainNetworkState
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.manga.MainDispatcherRule
import dev.fizcode.manga.awaitValue
import dev.fizcode.manga.domain.model.MangaDomainModel
import dev.fizcode.manga.domain.repository.MangaRepository
import dev.fizcode.manga.domain.usecase.FetchMangaRankingUseCase
import dev.fizcode.manga.domain.usecase.SearchMangaUseCase
import dev.fizcode.manga.presentation.mapper.MangaUiMapper
import dev.fizcode.manga.presentation.model.MangaIntent
import dev.fizcode.manga.presentation.model.MangaSort
import dev.fizcode.manga.presentation.model.MangaType
import dev.fizcode.manga.presentation.model.MangaUiModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import dev.fizcode.common.settings.NsfwFilter
import dev.fizcode.common.settings.NsfwFilterProvider
import kotlinx.coroutines.flow.MutableStateFlow

class MangaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeMangaRepository : MangaRepository {
        val requests = mutableListOf<Pair<String, Int>>()
        val items = listOf(
            MangaDomainModel.Item(id = 1, title = "Berserk", mediaType = "manga"),
            MangaDomainModel.Item(id = 2, title = "Bleach Novel", mediaType = "light_novel"),
            MangaDomainModel.Item(id = 3, title = "Bleach Short", mediaType = "one_shot"),
            MangaDomainModel.Item(id = 4, title = "Solo Leveling", mediaType = "manhwa")
        )

        val queries = mutableListOf<String>()
        val found = listOf(
            MangaDomainModel.Item(id = 10, title = "Kumo desu ga, Nani ka?", mediaType = "manga"),
            MangaDomainModel.Item(id = 11, title = "Kumo desu ga, Nani ka?", mediaType = "light_novel"),
            MangaDomainModel.Item(id = 12, title = "So I'm a Spider", mediaType = "manhua")
        )

        override suspend fun searchManga(
            query: String,
            limit: Int
        ): DomainNetworkState<MangaDomainModel> {
            queries += query
            return DomainNetworkState.Success(MangaDomainModel(found))
        }

        override suspend fun fetchMangaRanking(
            rankingType: String,
            limit: Int
        ): DomainNetworkState<MangaDomainModel> {
            requests += rankingType to limit
            return DomainNetworkState.Success(MangaDomainModel(items))
        }
    }

    private val filter = MutableStateFlow(NsfwFilter.SAFE)
    private val nsfwFilterProvider = object : NsfwFilterProvider {
        override val nsfwFilter = filter
    }

    private fun viewModel(repository: MangaRepository) = MangaViewModel(
        fetchMangaRankingUseCase = FetchMangaRankingUseCase(repository),
        searchMangaUseCase = SearchMangaUseCase(repository),
        mangaUiMapper = MangaUiMapper(),
        nsfwFilterProvider = nsfwFilterProvider
    )

    private fun MangaViewModel.type(text: String) {
        onIntent(MangaIntent.QueryChanged(text))
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
    }

    private suspend fun MangaViewModel.awaitResult(
        predicate: (UiState<List<MangaUiModel>>) -> Boolean
    ) = uiState.awaitValue { predicate(it.result) }.result

    private fun UiState<List<MangaUiModel>>.ids() =
        (this as UiState.Success).data.map { it.id }

    @Test
    fun `starts on All sorted by ranking`() {
        val vm = viewModel(FakeMangaRepository())

        assertEquals(MangaType.ALL, vm.uiState.value.type)
        assertEquals(MangaSort.RANKING, vm.uiState.value.sort)
    }

    @Test
    fun `ranking sort fetches per tab and a popularity sort shares one list`() = runBlocking<Unit> {
        val repository = FakeMangaRepository()
        val vm = viewModel(repository)

        vm.awaitResult { it is UiState.Success }
        vm.onIntent(MangaIntent.SelectType(MangaType.ONE_SHOT))
        vm.awaitResult { repository.requests.size == 2 && it is UiState.Success }

        vm.onIntent(MangaIntent.SelectSort(MangaSort.POPULARITY))
        vm.awaitResult { repository.requests.size == 3 && it is UiState.Success }

        // Switching the tab while sorted by popularity must not refetch, it only filters.
        vm.onIntent(MangaIntent.SelectType(MangaType.MANGA))
        val filtered = vm.awaitResult { it is UiState.Success && it.data.map { m -> m.id } == listOf(1) }

        assertEquals(listOf(1), filtered.ids())
        assertEquals(
            listOf("all" to 100, "oneshots" to 100, "bypopularity" to 500),
            repository.requests
        )
    }

    @Test
    fun `other tab asks for the maximum`() = runBlocking<Unit> {
        val repository = FakeMangaRepository()
        val vm = viewModel(repository)
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(MangaIntent.SelectType(MangaType.OTHER))
        val other = vm.awaitResult { it is UiState.Success && it.data.map { m -> m.id } == listOf(4) }
        assertEquals("all" to 500, repository.requests.last())
        assertEquals(listOf(4), other.ids())
    }

    @Test
    fun `a query searches once and each tab shows its own types`() = runBlocking<Unit> {
        val repository = FakeMangaRepository()
        val vm = viewModel(repository)
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(MangaIntent.QueryChanged("ku"))
        vm.type(" kumo ")
        // The last one matches by a title that is not the shown one, it must not be dropped.
        assertEquals(listOf(10, 11, 12), vm.awaitResult { it is UiState.Success }.ids())

        val idsPerTab = MangaType.entries.associateWith { type ->
            vm.onIntent(MangaIntent.SelectType(type))
            when (val result = vm.uiState.value.result) {
                is UiState.Success -> result.ids()
                else -> emptyList<Int>().also { assertEquals(UiState.Empty, result) }
            }
        }

        assertEquals(
            mapOf(
                MangaType.ALL to listOf(10, 11, 12),
                MangaType.MANGA to listOf(10),
                MangaType.NOVEL to listOf(11),
                MangaType.DOUJINSHI to emptyList(),
                MangaType.ONE_SHOT to emptyList(),
                MangaType.OTHER to listOf(12)
            ),
            idsPerTab
        )
        assertEquals(listOf("kumo"), repository.queries)
    }

    @Test
    fun `a neighbour tab shows its own part of a shared list and loads otherwise`() = runBlocking<Unit> {
        val vm = viewModel(FakeMangaRepository())
        vm.awaitResult { it is UiState.Success }
        assertEquals(UiState.Loading, vm.uiState.value.resultOf(MangaType.MANGA))

        vm.type("kumo")
        vm.awaitResult { it is UiState.Success && it.data.size == 3 }

        assertEquals(listOf(10), vm.uiState.value.resultOf(MangaType.MANGA).ids())
        assertEquals(listOf(11), vm.uiState.value.resultOf(MangaType.NOVEL).ids())
    }

    @Test
    fun `clearing the query shows the ranking again`() = runBlocking<Unit> {
        val vm = viewModel(FakeMangaRepository())
        vm.type("kumo")
        vm.awaitResult { it is UiState.Success && it.data.size == 3 }

        vm.type("")

        assertEquals(
            listOf(1, 2, 3, 4),
            vm.awaitResult { it is UiState.Success && it.data.size == 4 }.ids()
        )
    }

    @Test
    fun `novel tab has its own ranking and All keeps the smaller limit`() = runBlocking<Unit> {
        val repository = FakeMangaRepository()
        val vm = viewModel(repository)
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(MangaIntent.SelectType(MangaType.NOVEL))
        val novels = vm.awaitResult { it is UiState.Success && it.data.size == 1 }
        assertEquals("novels" to 100, repository.requests.last())
        assertEquals(listOf(2), novels.ids())

        vm.onIntent(MangaIntent.SelectType(MangaType.ALL))
        vm.awaitResult { it is UiState.Success && it.data.size == 4 }
        vm.onIntent(MangaIntent.SelectSort(MangaSort.FAVORITES))
        vm.awaitResult { repository.requests.last().first == "favorite" && it is UiState.Success }
        assertEquals("favorite" to 100, repository.requests.last())
    }

    @Test
    fun `going back to a tab does not load it again until the filter changes`() = runBlocking<Unit> {
        val repository = FakeMangaRepository()
        val vm = viewModel(repository)
        vm.awaitResult { it is UiState.Success }
        vm.onIntent(MangaIntent.SelectType(MangaType.MANGA))
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(MangaIntent.SelectType(MangaType.ALL))
        assertEquals(listOf(1, 2, 3, 4), vm.uiState.value.result.ids())
        assertEquals(listOf("all" to 100, "manga" to 100), repository.requests)

        filter.value = NsfwFilter.entries.first { it != NsfwFilter.SAFE }
        vm.awaitResult { repository.requests.size == 3 && it is UiState.Success }
        assertEquals("all" to 100, repository.requests.last())
        assertEquals(UiState.Loading, vm.uiState.value.resultOf(MangaType.MANGA))
    }

    @Test
    fun `retry loads the same list again`() = runBlocking<Unit> {
        val repository = FakeMangaRepository()
        val vm = viewModel(repository)
        vm.awaitResult { it is UiState.Success }

        vm.onIntent(MangaIntent.Retry)

        vm.awaitResult { repository.requests.size == 2 && it is UiState.Success }
        assertEquals(repository.requests[0], repository.requests[1])
    }
}
