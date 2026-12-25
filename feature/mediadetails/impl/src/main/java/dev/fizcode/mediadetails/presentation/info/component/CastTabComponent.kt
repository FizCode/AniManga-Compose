package dev.fizcode.mediadetails.presentation.info.component

import dev.fizcode.designsystem.component.other.UnavailableNotice
import dev.fizcode.mediadetails.util.Constant as MediaDetailsConstant
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.common.base.callhandler.UiState
import dev.fizcode.designsystem.icon.CustomIcon
import dev.fizcode.designsystem.util.base.shimmer
import dev.fizcode.mediadetails.presentation.info.model.AnimeCastUiModel
import dev.fizcode.mediadetails.presentation.info.model.AnimeStaffUiModel
import dev.fizcode.mediadetails.presentation.info.util.Constant
import kotlinx.collections.immutable.ImmutableList
import dev.fizcode.designsystem.theme.AniMangaTheme
import dev.fizcode.mediadetails.presentation.MediaDetailsPreviewData

@Composable
internal fun CastTabComponent(
    castUiModel: UiState<ImmutableList<AnimeCastUiModel>>,
    staffUiModel: UiState<ImmutableList<AnimeStaffUiModel>>,
    onRetry: () -> Unit,
    onMoreCastClick: () -> Unit,
    onMoreStaffClick: () -> Unit,
    onCastImageClick: () -> Unit
) = Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    when (castUiModel) {
        is UiState.Loading -> {
            SectionContainerShimmer {
                repeat(MediaDetailsConstant.CAST_PREVIEW_LIMIT) {
                    CastShimmer()
                }
            }
        }

        is UiState.Success -> {
            SectionContainer(
                title = Constant.CHARACTERS_AND_VA,
                onMoreClick = onMoreCastClick
            ) {
                castUiModel.data.forEach { data ->
                    CharacterCast(
                        characterData = data,
                        onCastImageClick = onCastImageClick
                    )
                }
            }
        }

        else -> {}
    }

    when (staffUiModel) {
        is UiState.Loading -> {
            SectionContainerShimmer {
                TwoColumns(List(MediaDetailsConstant.STAFF_PREVIEW_LIMIT) { it }) { _, itemModifier ->
                    StaffShimmer(modifier = itemModifier)
                }
            }
        }

        is UiState.Success -> {
            SectionContainer(
                title = Constant.STAFF,
                onMoreClick = onMoreStaffClick
            ) {
                TwoColumns(staffUiModel.data) { data, itemModifier ->
                    Staffs(
                        staffData = data,
                        onCastImageClick = onCastImageClick,
                        modifier = itemModifier
                    )
                }
            }
        }

        else -> {

        }
    }
    if (castUiModel is UiState.Error && staffUiModel is UiState.Error) {
        UnavailableNotice(message = MediaDetailsConstant.CAST_UNAVAILABLE, onRetry = onRetry)
    }
    Spacer(Modifier.height(4.dp))
}

/** Lays [items] out side by side in pairs. A last item without a pair keeps to the left half. */
@Composable
internal fun <T> TwoColumns(
    items: List<T>,
    itemContent: @Composable (item: T, modifier: Modifier) -> Unit
) = items.chunked(2).forEach { pair ->
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        pair.forEach { item -> itemContent(item, Modifier.weight(1f)) }
        if (pair.size == 1) Spacer(Modifier.weight(1f))
    }
}

@Composable
internal fun SectionContainer(
    title: String,
    onMoreClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) = Column(
    modifier = Modifier
        .padding(horizontal = 16.dp, vertical = 8.dp)
) {
    Row(
        modifier = Modifier
            .height(40.dp)
            .fillMaxWidth()
            .clickable { onMoreClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(24.dp))
        Text(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            text = title
        )
        Icon(
            tint = MaterialTheme.colorScheme.onBackground,
            imageVector = CustomIcon.OUTL_ARROW_RIGHT,
            contentDescription = Constant.MORE_ICON
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
internal fun SectionContainerShimmer(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .fillMaxWidth()
                    .height(24.dp)
                    .shimmer()
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun CastTabPreviewContent(
    cast: UiState<ImmutableList<AnimeCastUiModel>>,
    staff: UiState<ImmutableList<AnimeStaffUiModel>>
) {
    AniMangaTheme {
        CastTabComponent(
            castUiModel = cast,
            staffUiModel = staff,
            onRetry = {},
            onMoreCastClick = {},
            onMoreStaffClick = {},
            onCastImageClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CastTabPreview() = CastTabPreviewContent(
    cast = UiState.Success(MediaDetailsPreviewData.animeCast),
    staff = UiState.Success(MediaDetailsPreviewData.animeStaff)
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CastTabLoadingPreview() = CastTabPreviewContent(
    cast = UiState.Loading,
    staff = UiState.Loading
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CastTabErrorPreview() = CastTabPreviewContent(
    cast = UiState.Error(message = "Something went wrong. Please try again."),
    staff = UiState.Error(message = "Something went wrong. Please try again.")
)
