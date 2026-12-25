package dev.fizcode.mediadetails.presentation.header.anime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.designsystem.component.chip.GenreChip
import dev.fizcode.designsystem.theme.AniMangaTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun GenreChips(genre: ImmutableList<String>) = FlowRow(
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    maxLines = 2
) {
    genre.forEach { item ->
        GenreChip(item)
    }
}

@Preview(showBackground = true)
@Composable
private fun GenreChipsPreview() {
    AniMangaTheme {
        GenreChips(genre = persistentListOf("Action", "Adventure", "Fantasy"))
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun GenreChipsWrappedPreview() {
    AniMangaTheme {
        GenreChips(
            genre = persistentListOf("Action", "Adventure", "Award Winning", "Drama", "Fantasy", "Romance", "Suspense")
        )
    }
}
