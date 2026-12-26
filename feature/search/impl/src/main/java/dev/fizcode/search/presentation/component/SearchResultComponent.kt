package dev.fizcode.search.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.designsystem.component.card.EmptyCardComponent
import dev.fizcode.designsystem.component.card.ErrorCardComponent
import dev.fizcode.designsystem.component.card.MovieCardMedium
import dev.fizcode.designsystem.component.card.SearchPromptCardComponent
import dev.fizcode.designsystem.component.shimmer.MovieCardSmallShimmer
import dev.fizcode.search.presentation.model.SearchResultUiModel
import dev.fizcode.search.presentation.model.dummySearchResultUiModel
import dev.fizcode.search.util.Constant
import dev.fizcode.designsystem.theme.AniMangaTheme
import dev.fizcode.designsystem.theme.LocalTitleStyle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun SearchResultComponent(
    result: UiState<ImmutableList<SearchResultUiModel>>,
    query: String,
    onCardClick: (mediaType: String, mediaId: Int) -> Unit,
    modifier: Modifier = Modifier
) = when (result) {
    is UiState.Loading -> Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(SHIMMER_COUNT) { MovieCardSmallShimmer() }
    }

    is UiState.Success -> LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = result.data, key = { it.id }) { item ->
            MovieCardMedium(
                posterPath = item.posterPath,
                title = item.titles.resolve(LocalTitleStyle.current),
                query = query,
                rating = item.rating,
                subTitle = item.subTitle,
                genre = item.genre,
                onCardClick = { onCardClick(item.mediaType, item.id) }
            )
        }
    }

    is UiState.Empty -> if (query.isEmpty()) {
        SearchPromptCardComponent(modifier = modifier, desc = Constant.EMPTY_QUERY)
    } else {
        EmptyCardComponent(modifier = modifier, desc = Constant.EMPTY_RESULT)
    }

    is UiState.Error -> SearchErrorComponent(result.message, modifier)
}

@Composable
private fun SearchErrorComponent(
    message: String?,
    modifier: Modifier
) = ErrorCardComponent(
    modifier = modifier,
    errorCode = Constant.ERROR_TITLE,
    errorDesc = message ?: Constant.ERROR_UNKNOWN
)

private const val SHIMMER_COUNT = 5

@Composable
private fun SearchResultPreviewContent(
    result: UiState<ImmutableList<SearchResultUiModel>>,
    query: String = "Ble"
) {
    AniMangaTheme {
        SearchResultComponent(
            result = result,
            query = query,
            onCardClick = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultComponentPreview() = SearchResultPreviewContent(
    UiState.Success(persistentListOf(dummySearchResultUiModel, dummySearchResultUiModel.copy(id = 1)))
)

@Preview(showBackground = true)
@Composable
private fun SearchResultComponentLoadingPreview() = SearchResultPreviewContent(UiState.Loading)

@Preview(showBackground = true)
@Composable
private fun SearchResultComponentPromptPreview() =
    SearchResultPreviewContent(UiState.Empty, query = "")

@Preview(showBackground = true)
@Composable
private fun SearchResultComponentEmptyPreview() =
    SearchResultPreviewContent(UiState.Empty, query = "Zzz")

@Preview(showBackground = true)
@Composable
private fun SearchResultComponentErrorPreview() = SearchResultPreviewContent(
    UiState.Error(message = "Something went wrong. Please try again.")
)
