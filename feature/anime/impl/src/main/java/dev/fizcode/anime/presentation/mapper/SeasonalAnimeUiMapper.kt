package dev.fizcode.anime.presentation.mapper

import dev.fizcode.anime.domain.model.Node
import dev.fizcode.anime.domain.model.SeasonalAnimeDomainModel
import dev.fizcode.anime.presentation.model.SeasonalUiModel
import dev.fizcode.common.util.extensions.releaseInfo
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import dev.fizcode.common.settings.MediaTitles

internal class SeasonalAnimeUiMapper {

    fun mapToSeasonalAnimeUiModel(domainModel: SeasonalAnimeDomainModel):
            ImmutableList<SeasonalUiModel> = domainModel.data.map { it.node.toUiData() }.toImmutableList()

    private fun Node.toUiData(): SeasonalUiModel {
        return SeasonalUiModel(
            id = id,
            mediaType = mediaType,
            title = title,
            titles = MediaTitles(title, alternativeTitles),
            posterPath = mainPicture.large,
            releaseInfo = releaseInfo(
                broadcastDay = broadcast.dayOfTheWeek,
                broadcastTime = broadcast.startTime,
                status = status,
                numEpisodes = numEpisodes
            ),
            studio = studios.joinToString(", ") { it.name },
            synopsis = synopsis,
            rating = mean.toString(),
            genre = genres.map { it.name }.toImmutableList()
        )
    }
}
