package ru.otus.compose.core.model

data class Episode(
    val id: Int,
    val name: String,
    val airDate: String,
    val code: String,
    val characterIds: List<Int>,
)
