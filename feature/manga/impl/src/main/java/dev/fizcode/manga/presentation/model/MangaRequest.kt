package dev.fizcode.manga.presentation.model

import dev.fizcode.manga.util.Constant

/** What to load from MyAnimeList: a ranking, or a search as soon as there is a query. */
internal sealed interface MangaRequest {

    data class Ranking(val rankingType: String, val limit: Int) : MangaRequest

    /** Searches every type, MyAnimeList cannot narrow a search, so the tabs filter what it finds. */
    data class Search(val query: String) : MangaRequest

    companion object {
        fun of(type: MangaType, sort: MangaSort, query: String = ""): MangaRequest =
            if (query.isEmpty()) ranking(type, sort) else Search(query)

        private fun ranking(type: MangaType, sort: MangaSort) = Ranking(
            rankingType = sort.rankingType ?: type.rankingType,
            limit = when {
                sort.rankingType == null -> type.limit
                type == MangaType.ALL -> Constant.RANKING_LIMIT
                // These rankings mix every type, so a tab needs more entries to filter from.
                else -> Constant.RANKING_LIMIT_MAX
            }
        )
    }
}
