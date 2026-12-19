package dev.fizcode.mediadetails.presentation.info.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.fizcode.common.util.extensions.orDash
import dev.fizcode.designsystem.component.other.HyperlinkText
import dev.fizcode.designsystem.component.other.MultipleHyperlinkText
import dev.fizcode.designsystem.component.other.UnavailableNotice
import dev.fizcode.designsystem.theme.AniMangaTheme
import dev.fizcode.mediadetails.presentation.MediaDetailsPreviewData
import dev.fizcode.mediadetails.presentation.info.model.AnimeInfo
import dev.fizcode.mediadetails.presentation.info.model.AnimeRelatedUiModel
import dev.fizcode.mediadetails.presentation.info.model.MangaInfo
import dev.fizcode.mediadetails.presentation.info.model.TextTableData
import dev.fizcode.mediadetails.presentation.info.util.Constant
import dev.fizcode.mediadetails.presentation.info.util.buildInformationList
import dev.fizcode.mediadetails.presentation.info.util.buildMangaInformationList
import dev.fizcode.mediadetails.presentation.info.util.buildMangaStatisticsList
import dev.fizcode.mediadetails.presentation.info.util.buildStatisticsList
import dev.fizcode.mediadetails.util.Constant as MediaDetailsConstant
import dev.fizcode.mediadetails.util.toStringWithComma
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun InformationTabComponent(
    animeInfo: AnimeInfo,
    isExtendedInfoAvailable: Boolean = true,
    onClickRelated: (Int) -> Unit
) {
    val informationList = remember(animeInfo) { buildInformationList(animeInfo) }
    val statisticsList = remember(animeInfo) { buildStatisticsList(animeInfo) }

    InformationTabContent(
        informationList = informationList,
        statisticsList = statisticsList,
        relatedEntries = animeInfo.relatedAnime,
        unavailableMessage = MediaDetailsConstant.EXTENDED_INFO_UNAVAILABLE
            .takeUnless { isExtendedInfoAvailable },
        onClickRelated = onClickRelated
    )
}

@Composable
internal fun MangaInformationTabComponent(
    mangaInfo: MangaInfo,
    isExtendedInfoAvailable: Boolean = true,
    onClickRelated: (Int) -> Unit
) {
    val informationList = remember(mangaInfo) { buildMangaInformationList(mangaInfo) }
    val statisticsList = remember(mangaInfo) { buildMangaStatisticsList(mangaInfo) }

    InformationTabContent(
        informationList = informationList,
        statisticsList = statisticsList,
        relatedEntries = mangaInfo.relatedManga,
        unavailableMessage = MediaDetailsConstant.MANGA_EXTENDED_INFO_UNAVAILABLE
            .takeUnless { isExtendedInfoAvailable },
        onClickRelated = onClickRelated
    )
}

@Composable
private fun InformationTabContent(
    informationList: ImmutableList<TextTableData>,
    statisticsList: ImmutableList<TextTableData>,
    relatedEntries: ImmutableList<AnimeRelatedUiModel>,
    unavailableMessage: String?,
    onClickRelated: (Int) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (unavailableMessage != null) {
            UnavailableNotice(message = unavailableMessage)
        }
        InfoTable(Constant.INFORMATION, informationList)
        InfoTable(Constant.STATISTICS, statisticsList)
        if (relatedEntries.isNotEmpty()) {
            RelatedAnimeList(
                relatedAnime = relatedEntries,
                onClickRelated = onClickRelated
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun InfoTable(
    title: String,
    items: ImmutableList<TextTableData>
) = Column(
    modifier = Modifier.padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.primaryContainer)
            .padding(8.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        textAlign = TextAlign.Center,
        text = title
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        items.forEach {
            TextTable(
                modifier = Modifier.weight(1F),
                title = it.title,
                desc = it.desc,
                listDesc = it.listDesc,
                link = it.link
            )
        }
    }
}

@Composable
private fun TextTable(
    modifier: Modifier,
    title: String,
    desc: String = "",
    listDesc: ImmutableList<String> = persistentListOf(),
    link: ImmutableList<String> = persistentListOf()
) = Row {
    Text(
        modifier = Modifier.width(100.dp),
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground,
        text = title
    )

    when {

        desc.isNotBlank() && listDesc.isNotEmpty() -> {
            HyperlinkText(
                modifier = modifier,
                style = MaterialTheme.typography.bodyMedium,
                text = desc,
                url = link.firstOrNull().orEmpty()
            )
        }

        listDesc.isNotEmpty() && link.size == listDesc.size -> {
            MultipleHyperlinkText(
                modifier = modifier,
                style = MaterialTheme.typography.bodyMedium,
                fullText = listDesc.toStringWithComma(),
                linkText = listDesc,
                hyperlinks = link
            )
        }

        else -> {
            Text(
                modifier = modifier,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                text = desc.orDash()
            )
        }
    }

}

@Composable
private fun RelatedAnimeList(
    relatedAnime: ImmutableList<AnimeRelatedUiModel>,
    onClickRelated: (Int) -> Unit
) = Column(
    modifier = Modifier.padding(top = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = MaterialTheme.colorScheme.primaryContainer)
            .padding(8.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        textAlign = TextAlign.Center,
        text = Constant.RELATED
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
    ) {
        relatedAnime.forEach { data ->
            key(data.relatedId) {
                RelatedAnime(
                    relatedData = data,
                    onClickRelated = onClickRelated
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun InformationTabPreview() {
    AniMangaTheme {
        InformationTabComponent(
            animeInfo = MediaDetailsPreviewData.anime.animeDetailsInfoUiModel.animeInfo,
            onClickRelated = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun InformationTabExtendedUnavailablePreview() {
    AniMangaTheme {
        InformationTabComponent(
            animeInfo = MediaDetailsPreviewData.anime.animeDetailsInfoUiModel.animeInfo,
            isExtendedInfoAvailable = false,
            onClickRelated = {}
        )
    }
}
