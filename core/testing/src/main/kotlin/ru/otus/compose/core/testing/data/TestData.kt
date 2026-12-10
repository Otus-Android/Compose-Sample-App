package ru.otus.compose.core.testing.data

import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.CharacterStatus
import ru.otus.compose.core.model.Episode

val charactersTestData: List<Character> = listOf(
    Character(
        id = 1,
        name = "Rick Sanchez",
        status = CharacterStatus.Alive,
        species = "Human",
        gender = "Male",
        originName = "Earth (C-137)",
        locationName = "Citadel of Ricks",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeIds = listOf(1, 2),
    ),
    Character(
        id = 2,
        name = "Morty Smith",
        status = CharacterStatus.Alive,
        species = "Human",
        gender = "Male",
        originName = "unknown",
        locationName = "Citadel of Ricks",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
        episodeIds = listOf(1, 2),
    ),
    Character(
        id = 8,
        name = "Adjudicator Rick",
        status = CharacterStatus.Dead,
        species = "Human",
        gender = "Male",
        originName = "unknown",
        locationName = "Citadel of Ricks",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/8.jpeg",
        episodeIds = listOf(28),
    ),
)

val episodesTestData: List<Episode> = listOf(
    Episode(id = 1, name = "Pilot", airDate = "December 2, 2013", code = "S01E01", characterIds = listOf(1, 2)),
    Episode(id = 2, name = "Lawnmower Dog", airDate = "December 9, 2013", code = "S01E02", characterIds = listOf(1, 2)),
    Episode(
        id = 28,
        name = "The Ricklantis Mixup",
        airDate = "September 10, 2017",
        code = "S03E07",
        characterIds = listOf(1, 2, 8),
    ),
)
