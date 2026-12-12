package dev.fizcode.mediadetails.presentation.info.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class AnimeStaffUiModel(
    val staffId: Int = 0,
    val name: String = "",
    val role: String = "",
    val image: String = "",
    val url: String = ""
)
