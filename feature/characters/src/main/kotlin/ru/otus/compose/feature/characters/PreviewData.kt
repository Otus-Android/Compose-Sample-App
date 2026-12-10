package ru.otus.compose.feature.characters

import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.CharacterStatus

internal val previewCharacters: List<Character> = listOf(
    Character(
        id = 1,
        name = "Rick Sanchez",
        status = CharacterStatus.Alive,
        species = "Human",
        gender = "Male",
        originName = "Earth (C-137)",
        locationName = "Citadel of Ricks",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episodeIds = (1..51).toList(),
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
        episodeIds = (1..51).toList(),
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
    Character(
        id = 6,
        name = "Abadango Cluster Princess",
        status = CharacterStatus.Unknown,
        species = "Alien",
        gender = "Female",
        originName = "Abadango",
        locationName = "Abadango",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/6.jpeg",
        episodeIds = listOf(27),
    ),
)
