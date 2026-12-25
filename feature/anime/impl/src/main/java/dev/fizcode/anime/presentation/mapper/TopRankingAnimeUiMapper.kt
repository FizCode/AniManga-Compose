package dev.fizcode.anime.presentation.mapper

import dev.fizcode.anime.domain.model.TopRankingDomainModel
import dev.fizcode.anime.presentation.model.TopRankingUiModel
import dev.fizcode.anime.util.Constant
import dev.fizcode.common.media.AiringStatus
import dev.fizcode.common.media.AnimeMediaType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import dev.fizcode.common.settings.MediaTitles

internal class TopRankingAnimeUiMapper {

    fun mapToTopRankingAnimeUiModel(domainModel: TopRankingDomainModel):
            ImmutableList<TopRankingUiModel> = domainModel.data.map { it.node.toUiData() }.toImmutableList()

    private fun TopRankingDomainModel.Node.toUiData() =
        TopRankingUiModel(
            id = id,
            mediaType = mediaType,
            posterPath = mainPicture.large,
            rating = mean.toString(),
            title = title,
            titles = MediaTitles(title, alternativeTitles),
            subTitle = subTitle(mediaType, numEpisodes, status),
            studio = studios.joinToString(", ") { it.name },
            genre = genres.map { it.name }.toImmutableList()
        )

    private fun subTitle(
        mediaType: String,
        numEpisodes: Int,
        status: String
    ): String {
        val animeMediaType = AnimeMediaType.fromApi(mediaType).label
        val airingStatus = AiringStatus.fromApi(status).label
        val episode = when (numEpisodes) {
            0 -> ""
            1 -> "$numEpisodes ${Constant.EPISODE}"
            else -> "$numEpisodes ${Constant.EPISODES}"
        }

        return listOf(animeMediaType, episode, airingStatus)
            .filter { it.isNotBlank() }
            .joinToString(" | ")
    }
}
