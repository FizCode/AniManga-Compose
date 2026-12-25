package dev.fizcode.mediadetails.presentation.info.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

internal data class TextTableData(
    val title: String,
    val desc: String = "",
    val listDesc: ImmutableList<String> = persistentListOf(),
    val link: ImmutableList<String> = persistentListOf()
)
