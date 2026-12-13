package dev.fizcode.mediadetails.di

import dev.fizcode.network.di.NetworkQualifier
import dev.fizcode.mediadetails.data.mapper.AniListDomainMapper
import dev.fizcode.mediadetails.data.mapper.AnimeDetailsDomainMapper
import dev.fizcode.mediadetails.data.mapper.BookmarkDomainMapper
import dev.fizcode.mediadetails.data.mapper.MangaDetailsDomainMapper
import dev.fizcode.mediadetails.data.repository.MangaDetailsRepositoryImpl
import dev.fizcode.mediadetails.domain.repository.MangaDetailsRepository
import dev.fizcode.mediadetails.domain.usecase.FetchMangaDetailsUseCase
import dev.fizcode.mediadetails.presentation.mapper.MangaDetailsUiMapper
import dev.fizcode.mediadetails.data.repository.MediaDetailsRepositoryImpl
import dev.fizcode.mediadetails.data.service.AniListService
import dev.fizcode.mediadetails.data.service.MediaDetailsService
import dev.fizcode.mediadetails.domain.repository.MediaDetailsRepository
import dev.fizcode.mediadetails.domain.usecase.FetchAnimeDetailsUseCase
import dev.fizcode.mediadetails.presentation.MediaDetailsViewModel
import dev.fizcode.mediadetails.presentation.mapper.AnimeBookmarkUiMapper
import dev.fizcode.mediadetails.presentation.mapper.AnimeDetailsUiMapper
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import dev.fizcode.mediadetails.presentation.people.MangaCharactersViewModel
import dev.fizcode.mediadetails.presentation.people.MediaCastViewModel
import dev.fizcode.mediadetails.presentation.people.MediaStaffViewModel
import org.koin.core.module.dsl.factoryOf

fun mediaDetailsKoinModule() = module {
    includes(
        mediaDetailsViewModelModule(),
        mediaDetailsPeopleViewModelModule(),
        mediaDetailsUiMapperModule(),
        mediaDetailsUseCaseModule(),
        mediaDetailsDomainMapperModule(),
        mediaDetailsRepositoryModule(),
        mediaDetailsMangaRepositoryModule(),
        mediaDetailsServiceModule(),
        mediaDetailsAniListModule()
    )
}

private fun mediaDetailsViewModelModule() = module {
    viewModel { (mediaId: Int, mediaType: String) ->
        MediaDetailsViewModel(
            mediaId = mediaId,
            mediaType = mediaType,
            animeDetailsUseCase = get(),
            animeRepository = get(),
            animeDetailsUiMapper = get(),
            animeBookmarkUiMapper = get(),
            mangaDetailsUseCase = get(),
            mangaRepository = get(),
            mangaDetailsUiMapper = get()
        )
    }
}

private fun mediaDetailsPeopleViewModelModule() = module {
    viewModel { (mediaId: Int) ->
        MediaCastViewModel(mediaId = mediaId, repository = get(), uiMapper = get())
    }
    viewModel { (mediaId: Int) ->
        MediaStaffViewModel(mediaId = mediaId, repository = get(), uiMapper = get())
    }
    viewModel { (mediaId: Int) ->
        MangaCharactersViewModel(mediaId = mediaId, repository = get(), uiMapper = get())
    }
}

private fun mediaDetailsUiMapperModule() = module {
    factoryOf(::AnimeDetailsUiMapper)
    factoryOf(::AnimeBookmarkUiMapper)
    factoryOf(::MangaDetailsUiMapper)
}

private fun mediaDetailsUseCaseModule() = module {
    factoryOf(::FetchAnimeDetailsUseCase)
    factoryOf(::FetchMangaDetailsUseCase)
}

private fun mediaDetailsDomainMapperModule() = module {
    factoryOf(::AnimeDetailsDomainMapper)
    factoryOf(::BookmarkDomainMapper)
    factoryOf(::AniListDomainMapper)
    factoryOf(::MangaDetailsDomainMapper)
}

private fun mediaDetailsRepositoryModule() = module {
    single<MediaDetailsRepository> {
        MediaDetailsRepositoryImpl(
            animeDetailsService = get(),
            aniListService = get(),
            bookmarkLocalDataSource = get(),
            animeDetailsDomainMapper = get(),
            aniListDomainMapper = get(),
            bookmarkDomainMapper = get(),
        )
    }
}

private fun mediaDetailsMangaRepositoryModule() = module {
    single<MangaDetailsRepository> {
        MangaDetailsRepositoryImpl(
            detailsService = get(),
            aniListService = get(),
            mangaDetailsDomainMapper = get(),
            aniListDomainMapper = get()
        )
    }
}

private fun mediaDetailsServiceModule() = module {
    factory { MediaDetailsService(get(named(NetworkQualifier.MAL))) }
}

private fun mediaDetailsAniListModule() = module {
    factory { AniListService(get(named(NetworkQualifier.ANILIST))) }
}
