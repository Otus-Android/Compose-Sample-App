package ru.otus.compose.feature.episodes

import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.CharacterStatus
import ru.otus.compose.core.model.Episode

internal val previewEpisodes: List<Episode> = listOf(
    Episode(id = 1, name = "Pilot", airDate = "December 2, 2013", code = "S01E01", characterIds = listOf(1, 2)),
    Episode(id = 2, name = "Lawnmower Dog", airDate = "December 9, 2013", code = "S01E02", characterIds = listOf(1, 2)),
    Episode(id = 3, name = "Anatomy Park", airDate = "December 16, 2013", code = "S01E03", characterIds = listOf(1, 2)),
    Episode(
        id = 28,
        name = "The Ricklantis Mixup",
        airDate = "September 10, 2017",
        code = "S03E07",
        characterIds = listOf(1, 2, 8),
    ),
)

internal val previewCharacters: List<Character> = listOf(
    previewCharacter(id = 1, name = "Rick Sanchez"),
    previewCharacter(id = 2, name = "Morty Smith"),
    previewCharacter(id = 8, name = "Adjudicator Rick", status = CharacterStatus.Dead),
    previewCharacter(id = 4, name = "Beth Smith"),
    previewCharacter(id = 5, name = "Jerry Smith"),
)

private fun previewCharacter(
    id: Int,
    name: String,
    status: CharacterStatus = CharacterStatus.Alive,
) = Character(
    id = id,
    name = name,
    status = status,
    species = "Human",
    gender = "Male",
    originName = "Earth (C-137)",
    locationName = "Citadel of Ricks",
    imageUrl = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
    episodeIds = listOf(1, 2, 28),
)
