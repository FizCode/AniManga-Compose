package dev.fizcode.manga.domain.usecase

import dev.fizcode.common.base.callhandler.DomainNetworkState
import dev.fizcode.manga.domain.model.MangaDomainModel
import dev.fizcode.manga.domain.repository.MangaRepository

internal class SearchMangaUseCase(
    private val mangaRepository: MangaRepository
) {
    suspend operator fun invoke(
        query: String,
        limit: Int
    ): DomainNetworkState<MangaDomainModel> = mangaRepository.searchManga(query = query, limit = limit)
}
