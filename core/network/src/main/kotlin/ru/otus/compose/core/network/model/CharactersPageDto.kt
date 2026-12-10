package ru.otus.compose.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class CharactersPageDto(
    val info: PageInfoDto,
    val results: List<CharacterDto>,
)

@Serializable
data class PageInfoDto(
    val count: Int,
    val pages: Int,
    val next: String? = null,
    val prev: String? = null,
)
