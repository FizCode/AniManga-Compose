package dev.fizcode.anime.presentation.mapper

import dev.fizcode.anime.domain.model.TopAiringDomainModel
import dev.fizcode.anime.presentation.model.TopAiringUiModel
import dev.fizcode.common.settings.MediaTitles
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal class TopAiringAnimeUiMapper {

    fun mapToAiringAnimeUiModel(domainModel: TopAiringDomainModel):
            ImmutableList<TopAiringUiModel> = domainModel.data.map { it.node.toUiData() }.toImmutableList()

    private fun TopAiringDomainModel.Node.toUiData() = TopAiringUiModel(
        id = id,
        mediaType = mediaType,
        title = title,
        titles = MediaTitles(title, alternativeTitles),
        posterPath = mainPicture.large,
        rating = mean.toString()
    )
}
