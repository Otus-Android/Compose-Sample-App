package ru.otus.compose.core.network.model

import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.CharacterStatus
import ru.otus.compose.core.model.Episode

fun CharacterDto.asExternalModel(): Character = Character(
    id = id,
    name = name,
    status = status.toCharacterStatus(),
    species = species,
    gender = gender,
    originName = origin.name,
    locationName = location.name,
    imageUrl = image,
    episodeIds = episode.mapNotNull(String::trailingId),
)

fun EpisodeDto.asExternalModel(): Episode = Episode(
    id = id,
    name = name,
    airDate = airDate,
    code = episode,
    characterIds = characters.mapNotNull(String::trailingId),
)

internal fun String.toCharacterStatus(): CharacterStatus = when (lowercase()) {
    "alive" -> CharacterStatus.Alive
    "dead" -> CharacterStatus.Dead
    else -> CharacterStatus.Unknown
}

internal fun String.trailingId(): Int? = trimEnd('/').substringAfterLast('/').toIntOrNull()
