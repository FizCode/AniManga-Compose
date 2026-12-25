package dev.fizcode.mediadetails.presentation.info.util

import dev.fizcode.mediadetails.presentation.info.model.AnimeInfo
import dev.fizcode.mediadetails.presentation.info.model.TextTableData
import dev.fizcode.mediadetails.presentation.info.util.Constant
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

internal fun buildInformationList(info: AnimeInfo): PersistentList<TextTableData> =
    persistentListOf(
        TextTableData(title = Constant.TYPE, desc = info.type),
        TextTableData(title = Constant.EPISODES, desc = info.episodes),
        TextTableData(title = Constant.STATUS, desc = info.status),
        TextTableData(title = Constant.AIRED, desc = info.aired),
        TextTableData(
            title = Constant.PREMIERED,
            desc = info.premiered,
            link = persistentListOf(info.premieredUrl)
        ),
        TextTableData(title = Constant.BROADCAST, desc = info.aired),
        TextTableData(
            title = Constant.PRODUCERS,
            listDesc = info.producers.map { it.name }.toImmutableList(),
            link = info.producers.map { it.link }.toImmutableList()),
        TextTableData(
            title = Constant.STUDIOS,
            listDesc = info.studios.map { it.name }.toImmutableList(),
            link = info.studios.map { it.link }.toImmutableList()),
        TextTableData(
            title = Constant.SOURCE,
            desc = info.source.name,
            link = persistentListOf(info.source.link)
        ),
        TextTableData(
            title = Constant.GENRES,
            listDesc = info.genre.map { it.name }.toImmutableList(),
            link = info.genre.map { it.link }.toImmutableList()),
        TextTableData(
            title = Constant.THEMES,
            listDesc = info.themes.map { it.name }.toImmutableList(),
            link = info.themes.map { it.link }.toImmutableList()),
        TextTableData(title = Constant.DURATION, desc = info.duration),
        TextTableData(title = Constant.RATING, desc = info.rating)
    )
