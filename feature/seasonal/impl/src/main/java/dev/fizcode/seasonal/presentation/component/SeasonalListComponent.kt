package dev.fizcode.seasonal.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.designsystem.component.card.ComingSoonCardComponent
import dev.fizcode.designsystem.component.card.EmptyCardComponent
import dev.fizcode.designsystem.component.card.MovieCardLarge
import dev.fizcode.designsystem.component.other.ErrorWithRetry
import dev.fizcode.designsystem.component.shimmer.MovieCardLargeShimmer
import dev.fizcode.seasonal.presentation.model.SeasonalUiModel
import dev.fizcode.seasonal.presentation.model.dummySeasonalUiModel
import dev.fizcode.seasonal.util.Constant
import dev.fizcode.designsystem.theme.AniMangaTheme
import dev.fizcode.designsystem.theme.LocalTitleStyle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun SeasonalListComponent(
    result: UiState<ImmutableList<SeasonalUiModel>>,
    isFiltering: Boolean,
    onCardClick: (mediaType: String, mediaId: Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) = when (result) {
    is UiState.Loading -> Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(Constant.SHIMMER_COUNT) { MovieCardLargeShimmer(Modifier.fillMaxWidth()) }
    }

    is UiState.Success -> LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = result.data, key = { it.id }) { item ->
            MovieCardLarge(
                modifier = Modifier.fillMaxWidth(),
                posterPath = item.posterPath,
                rating = item.rating,
                title = "${item.rank}. ${item.titles.resolve(LocalTitleStyle.current)}",
                subTitle = item.releaseInfo,
                studio = item.studio,
                synopsis = item.synopsis,
                genre = item.genre,
                onCardClick = { onCardClick(item.mediaType, item.id) }
            )
        }
    }

    is UiState.Empty -> if (isFiltering) {
        EmptyCardComponent(modifier = modifier, desc = Constant.EMPTY_QUERY_RESULT)
    } else {
        ComingSoonCardComponent(modifier = modifier, desc = Constant.EMPTY_RESULT)
    }

    is UiState.Error -> ErrorWithRetry(
        onRetry = onRetry,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    )
}

@Composable
private fun SeasonalListPreviewContent(
    result: UiState<ImmutableList<SeasonalUiModel>>,
    isFiltering: Boolean = false
) {
    AniMangaTheme {
        SeasonalListComponent(
            result = result,
            isFiltering = isFiltering,
            onCardClick = { _, _ -> },
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SeasonalListComponentPreview() = SeasonalListPreviewContent(
    UiState.Success(persistentListOf(dummySeasonalUiModel, dummySeasonalUiModel.copy(id = 1, rank = 2)))
)

@Preview(showBackground = true)
@Composable
private fun SeasonalListComponentLoadingPreview() = SeasonalListPreviewContent(UiState.Loading)

@Preview(showBackground = true)
@Composable
private fun SeasonalListComponentEmptyPreview() = SeasonalListPreviewContent(UiState.Empty)

@Preview(showBackground = true)
@Composable
private fun SeasonalListComponentEmptyFilterPreview() =
    SeasonalListPreviewContent(UiState.Empty, isFiltering = true)

@Preview(showBackground = true)
@Composable
private fun SeasonalListComponentErrorPreview() = SeasonalListPreviewContent(
    UiState.Error(message = "Something went wrong. Please try again.")
)
