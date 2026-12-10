package ru.otus.compose.core.model

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val gender: String,
    val originName: String,
    val locationName: String,
    val imageUrl: String,
    val episodeIds: List<Int>,
)

enum class CharacterStatus {
    Alive,
    Dead,
    Unknown,
}
