package dev.fizcode.mediadetails.presentation.mapper

import dev.fizcode.common.media.AiringStatus
import dev.fizcode.common.media.AnimeMediaType
import dev.fizcode.common.util.extensions.orDash
import dev.fizcode.common.util.extensions.toCapitalFirstChar
import dev.fizcode.mediadetails.presentation.header.model.AnimeDetailsHeaderUiModel
import dev.fizcode.mediadetails.presentation.info.model.AnimeCastUiModel
import dev.fizcode.mediadetails.presentation.info.model.AnimeDataWithLink
import dev.fizcode.mediadetails.presentation.info.model.AnimeDetails
import dev.fizcode.mediadetails.presentation.info.model.AnimeDetailsInfoUiModel
import dev.fizcode.mediadetails.presentation.info.model.AnimeInfo
import dev.fizcode.mediadetails.presentation.info.model.AnimeRelatedUiModel
import dev.fizcode.mediadetails.presentation.info.model.AnimeStaffUiModel
import dev.fizcode.mediadetails.presentation.info.model.AnimeThemes
import dev.fizcode.mediadetails.domain.model.AnimeDetailsDomainModel
import dev.fizcode.mediadetails.domain.model.AniListAnimeDetailsDomainModel
import dev.fizcode.mediadetails.domain.model.CastDomainModel
import dev.fizcode.mediadetails.domain.model.StaffDomainModel
import dev.fizcode.mediadetails.domain.model.MalAnimeDetailsDomainModel
import dev.fizcode.mediadetails.domain.model.RelatedAnime
import dev.fizcode.mediadetails.presentation.model.AnimeDetailsUiModel
import dev.fizcode.mediadetails.util.Constant
import dev.fizcode.mediadetails.util.toCommaSeparators
import dev.fizcode.mediadetails.util.toCompactNumber
import dev.fizcode.mediadetails.util.toFormattedTime
import dev.fizcode.mediadetails.util.toStringOrNa
import dev.fizcode.mediadetails.util.toStringWithComma
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import dev.fizcode.common.settings.MediaTitles

internal class AnimeDetailsUiMapper {

    fun mapToAnimeDetailsUiModel(domainModel: AnimeDetailsDomainModel): AnimeDetailsUiModel =
        AnimeDetailsUiModel(
            animeDetailsHeaderUiModel = domainModel.toHeaderUiModel(),
            animeDetailsInfoUiModel = domainModel.toInfoUiModel(),
        )

    private fun AnimeDetailsDomainModel.toHeaderUiModel() = AnimeDetailsHeaderUiModel(
        pictures = malDomainModel.pictures.map { it.medium }.toImmutableList(),
        largePicture = malDomainModel.pictures.map { it.large }.toImmutableList(),
        posterPath = malDomainModel.mainPicture.medium,
        title = malDomainModel.title,
        titles = MediaTitles(malDomainModel.title, malDomainModel.alternativeTitles.toCommon()),
        mediaType = AnimeMediaType.fromApi(malDomainModel.mediaType).label,
        releaseSeason = malDomainModel.startSeason.season.toCapitalFirstChar() +
                " ${malDomainModel.startSeason.year}",
        studio = malDomainModel.studios.toStringWithComma { it.name.orDash() },
        releaseInfo = episodeInfo(malDomainModel.numEpisodes) +
                ", ${AiringStatus.fromApi(malDomainModel.status).label}",
        duration = "${malDomainModel.averageEpisodeDuration.toFormattedTime()} per ep.",
        rank = "#${malDomainModel.rank.toCompactNumber()}",
        popularity = "#${malDomainModel.popularity.toCompactNumber()}",
        members = malDomainModel.numListUsers.toCompactNumber(),
        favorites = malDomainModel.numFavorites.toCompactNumber(zeroIsNa = true),
        score = malDomainModel.mean.toStringOrNa(),
        stars = malDomainModel.mean,
        totalVote = malDomainModel.numScoringUsers.toCompactNumber(),
        genre = malDomainModel.genres.map { it.name.orDash() }.toImmutableList(),
    )

    private fun AnimeDetailsDomainModel.toInfoUiModel(): AnimeDetailsInfoUiModel =
        AnimeDetailsInfoUiModel(
            animeDetails = mapToAnimeDetails(mal = malDomainModel),
            animeInfo = mapToAnimeInfo(aniList = aniListDomainModel, mal = malDomainModel),
            animeThemes = AnimeThemes(
                openingTheme = malDomainModel.openingThemes.toImmutableList(),
                endingTheme = malDomainModel.endingThemes.toImmutableList()
            ),
            isExtendedInfoAvailable = aniListDomainModel != null
        )

    private fun mapToAnimeDetails(
        mal: MalAnimeDetailsDomainModel
    ) = AnimeDetails(
        synonym = mal.alternativeTitles.synonyms.toStringWithComma(),
        japanese = mal.alternativeTitles.ja,
        english = mal.alternativeTitles.en,
        synopsis = mal.synopsis,
        background = mal.background
    )

    private fun mapToAnimeInfo(
        aniList: AniListAnimeDetailsDomainModel?,
        mal: MalAnimeDetailsDomainModel
    ): AnimeInfo {
        val premiered = "${mal.startSeason.season.toCapitalFirstChar()} ${mal.startSeason.year}"
        val duration = "${mal.averageEpisodeDuration.toFormattedTime()} per ep."
        val score = "${mal.mean} (scored by ${mal.numScoringUsers.toCommaSeparators()} users)"
        val ranked = "#${mal.rank.toCommaSeparators(zeroIsNa = true)}"
        val popularity = "#${mal.popularity.toCommaSeparators()}"
        val relatedAnime = mal.relatedAnime.filter {
            it.relationType in setOf("sequel", "prequel", "adaptation")
        }

        return AnimeInfo(
            type = AnimeMediaType.fromApi(mal.mediaType).label,
            episodes = episodeInfo(mal.numEpisodes),
            status = AiringStatus.fromApi(mal.status).label,
            aired = MalDateFormatter.range(mal.startDate, mal.endDate),
            premiered = premiered,
            premieredUrl = "https://google.com",
            producers = aniList?.producers.orEmpty().map {
                AnimeDataWithLink(name = it.name, link = it.url)
            }.toImmutableList(),
            studios = mal.studios.map {
                AnimeDataWithLink(
                    name = it.name.orDash(),
                    link = "${Constant.MAL_PRODUCER_URL}${it.id}"
                )
            }.toImmutableList(),
            source = AnimeDataWithLink(
                name = mal.source.orDash().replace('_', ' ').toCapitalFirstChar(),
                link = "https://google.com"
            ),
            genre = mal.genres.map {
                AnimeDataWithLink(
                    name = it.name.orDash(),
                    link = "${Constant.MAL_GENRE_URL}${it.id}"
                )
            }.toImmutableList(),
            themes = aniList?.themes.orEmpty().map {
                AnimeDataWithLink(name = it.name, link = it.url)
            }.toImmutableList(),
            duration = duration,
            rating = malRatingLabel(mal.rating),
            score = score,
            ranked = ranked,
            popularity = popularity,
            members = mal.numListUsers.toCommaSeparators(),
            favorites = mal.numFavorites.toCommaSeparators(zeroIsNa = true),
            relatedAnime = mapToRelatedAnime(relatedAnime = relatedAnime)
        )
    }

    private fun mapToRelatedAnime(
        relatedAnime: List<RelatedAnime>
    ): ImmutableList<AnimeRelatedUiModel> = relatedAnime.map {
        AnimeRelatedUiModel(
            relatedId = it.node.id,
            name = it.node.title,
            url = it.node.mainPicture.medium,
            relationType = it.relationTypeFormatted
        )
    }.toImmutableList()


    /** The main characters first, and only the first few for the details tab. */
    internal fun mapToAnimeCastUiModel(
        voiceActors: List<CastDomainModel>
    ): ImmutableList<AnimeCastUiModel> = voiceActors.sortedWith(
        compareBy(
            { it.role.lowercase() != Constant.SORT_MAIN },
            { it.character.id }
        )
    ).take(Constant.PEOPLE_PREVIEW_LIMIT).map { it.toCastUiModel() }.toImmutableList()

    /** A page of the full cast list, in the order AniList sends it. */
    internal fun mapToAnimeCastPage(
        voiceActors: List<CastDomainModel>
    ): ImmutableList<AnimeCastUiModel> = voiceActors.map { it.toCastUiModel() }.toImmutableList()

    internal fun mapToStaffUiModel(
        staffData: List<StaffDomainModel>
    ): ImmutableList<AnimeStaffUiModel> =
        staffData.map { it.toStaffUiModel() }.take(Constant.PEOPLE_PREVIEW_LIMIT).toImmutableList()

    /** A page of the full staff list, in the order AniList sends it. */
    internal fun mapToStaffPage(
        staffData: List<StaffDomainModel>
    ): ImmutableList<AnimeStaffUiModel> = staffData.map { it.toStaffUiModel() }.toImmutableList()

    private fun CastDomainModel.toCastUiModel() = AnimeCastUiModel(
        characterId = character.id,
        character = character.name,
        characterImage = character.images.jpg.imageUrl,
        characterRole = role,
        characterUrl = character.url,
        voiceActorId = voiceActors.person.id,
        voiceActorName = voiceActors.person.name,
        voiceActorImage = voiceActors.person.images.jpg.imageUrl,
        voiceActorLang = voiceActors.language,
        voiceActorUrl = voiceActors.person.url
    )

    private fun StaffDomainModel.toStaffUiModel() = AnimeStaffUiModel(
        staffId = person.id,
        name = person.name,
        role = positions.toStringWithComma(),
        image = person.images.jpg.imageUrl,
        url = person.url
    )

    private fun malRatingLabel(rating: String): String = MAL_RATINGS[rating] ?: rating

    private fun episodeInfo(numEpisodes: Int): String = when (numEpisodes) {
        0 -> Constant.UNKNOWN_EPISODE
        1 -> "${numEpisodes.toCommaSeparators()} ${Constant.EPISODE}"
        else -> "${numEpisodes.toCommaSeparators()} ${Constant.EPISODES}"
    }

    private companion object {
        val MAL_RATINGS = mapOf(
            "g" to "G - All Ages",
            "pg" to "PG - Children",
            "pg_13" to "PG-13 - Teens 13 or older",
            "r" to "R - 17+ (violence & profanity)",
            "r+" to "R+ - Mild Nudity",
            "rx" to "Rx - Hentai"
        )
    }
}
