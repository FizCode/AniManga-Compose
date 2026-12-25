package dev.fizcode.bookmark.presentation.mapper

import dev.fizcode.bookmark.data.model.BookmarkDomainModel
import dev.fizcode.bookmark.presentation.model.BookmarkUiModel
import dev.fizcode.common.settings.MediaTitles
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

internal class BookmarkUiMapper {

    internal fun mapToBookmarkUiModel(
        model: List<BookmarkDomainModel>
    ): ImmutableList<BookmarkUiModel> = model.map {
        BookmarkUiModel(
            mediaId = it.mediaId,
            mediaType = it.mediaType,
            posterPath = it.posterPath,
            rating = it.rating,
            title = it.title,
            titles = MediaTitles(it.title, it.alternativeTitles),
            subTitle = subTitle(
                mediaType = it.mediaType,
                episodes = it.episodes,
                status = it.status
            ),
            studio = it.studio,
            genre = it.genres.toImmutableList()
        )
    }.toImmutableList()

    private fun subTitle(
        mediaType: String,
        episodes: String,
        status: String
    ): String = listOf(mediaType, episodes, status)
        .filter { it.isNotBlank() }
        .joinToString(" | ")

}
