package dev.fizcode.manga.data.repository

import dev.fizcode.common.base.callhandler.DomainNetworkState
import dev.fizcode.mal.util.MangaFieldsConstant
import dev.fizcode.mal.util.fieldsPicker
import dev.fizcode.network.processResponse
import dev.fizcode.common.settings.NsfwFilterProvider
import dev.fizcode.common.settings.allows
import dev.fizcode.common.settings.current
import dev.fizcode.common.settings.includesNsfw
import dev.fizcode.mal.response.MalListResponse
import dev.fizcode.mal.response.MalMangaNode
import dev.fizcode.mal.service.MalMangaService
import dev.fizcode.manga.data.mapper.MangaDomainMapper
import dev.fizcode.manga.domain.model.MangaDomainModel
import dev.fizcode.manga.domain.repository.MangaRepository

private val MANGA_FIELDS = fieldsPicker(
    MangaFieldsConstant.ALTERNATIVE_TITLES,
    MangaFieldsConstant.NSFW,
    MangaFieldsConstant.MEDIA_TYPE,
    MangaFieldsConstant.MEAN,
    MangaFieldsConstant.STATUS,
    MangaFieldsConstant.NUM_VOLUMES,
    MangaFieldsConstant.NUM_CHAPTERS,
    MangaFieldsConstant.SYNOPSIS,
    MangaFieldsConstant.GENRES
)

internal class MangaRepositoryImpl(
    private val mangaService: MalMangaService,
    private val mangaDomainMapper: MangaDomainMapper,
    private val nsfwFilterProvider: NsfwFilterProvider
) : MangaRepository {

    override suspend fun fetchMangaRanking(
        rankingType: String,
        limit: Int
    ): DomainNetworkState<MangaDomainModel> = fetchManga { nsfw ->
        mangaService.fetchRanking(
            rankingType = rankingType,
            limit = limit,
            fields = MANGA_FIELDS,
            nsfw = nsfw
        )
    }

    override suspend fun searchManga(
        query: String,
        limit: Int
    ): DomainNetworkState<MangaDomainModel> = fetchManga { nsfw ->
        mangaService.search(
            query = query,
            limit = limit,
            fields = MANGA_FIELDS,
            nsfw = nsfw
        )
    }

    /** Runs [fetch] and leaves out what the user's NSFW filter does not allow. */
    private suspend fun fetchManga(
        fetch: suspend (nsfw: Boolean) -> MalListResponse<MalMangaNode>
    ): DomainNetworkState<MangaDomainModel> = processResponse {
        val nsfwFilter = nsfwFilterProvider.current()
        val response = fetch(nsfwFilter.includesNsfw)
        mangaDomainMapper.mapToManga(
            response.copy(data = response.data?.filter { nsfwFilter.allows(it.node?.nsfw) })
        )
    }
}
