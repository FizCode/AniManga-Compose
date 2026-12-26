package dev.fizcode.mediadetails.presentation.info.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.fizcode.designsystem.util.base.shimmer
import dev.fizcode.mediadetails.presentation.info.model.AnimeStaffUiModel
import dev.fizcode.mediadetails.presentation.info.util.Constant
import dev.fizcode.designsystem.theme.AniMangaTheme
import dev.fizcode.mediadetails.presentation.MediaDetailsPreviewData
import androidx.compose.ui.tooling.preview.Preview

@Composable
internal fun Staffs(
    staffData: AnimeStaffUiModel,
    onCastImageClick: () -> Unit,
    modifier: Modifier = Modifier
) = Row(
    modifier = modifier.clickable { onCastImageClick() },
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    AsyncImage(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .shimmer()
            .width(50.dp)
            .height(72.dp),
        contentScale = ContentScale.Crop,
        contentDescription = Constant.STAFF_IMAGE,
        model = staffData.image
    )
    Column(
        modifier = Modifier.weight(1F)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Start,
            text = staffData.name
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Start,
            text = staffData.role
        )
    }
}

@Composable
internal fun StaffShimmer(modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .shimmer()
                .width(50.dp)
                .height(72.dp)
        )
        Column(
            modifier = Modifier.weight(1F),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(14.dp)
                    .shimmer(),
            )
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(14.dp)
                    .shimmer(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StaffsPreview() {
    AniMangaTheme {
        Staffs(
            staffData = MediaDetailsPreviewData.animeStaff.first(),
            onCastImageClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StaffShimmerPreview() {
    AniMangaTheme {
        StaffShimmer()
    }
}
