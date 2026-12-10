package ru.otus.compose.core.network.model

import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import org.junit.Test
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.CharacterStatus
import ru.otus.compose.core.model.Episode

class MappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun characterDto_isDecodedAndMappedToCharacter() {
        val dto = json.decodeFromString<CharacterDto>(CHARACTER_JSON)

        assertThat(dto.asExternalModel()).isEqualTo(
            Character(
                id = 1,
                name = "Rick Sanchez",
                status = CharacterStatus.Alive,
                species = "Human",
                gender = "Male",
                originName = "Earth (C-137)",
                locationName = "Citadel of Ricks",
                imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                episodeIds = listOf(1, 2, 51),
            ),
        )
    }

    @Test
    fun episodeDto_isDecodedAndMappedToEpisode() {
        val dto = json.decodeFromString<EpisodeDto>(EPISODE_JSON)

        assertThat(dto.asExternalModel()).isEqualTo(
            Episode(
                id = 28,
                name = "The Ricklantis Mixup",
                airDate = "September 10, 2017",
                code = "S03E07",
                characterIds = listOf(1, 2, 183),
            ),
        )
    }

    @Test
    fun trailingId_parsesLastPathSegment() {
        assertThat("https://rickandmortyapi.com/api/episode/28".trailingId()).isEqualTo(28)
        assertThat("https://rickandmortyapi.com/api/episode/28/".trailingId()).isEqualTo(28)
        assertThat("https://rickandmortyapi.com/api/episode/".trailingId()).isNull()
        assertThat("".trailingId()).isNull()
    }

    @Test
    fun status_isMappedCaseInsensitively() {
        assertThat("Alive".toCharacterStatus()).isEqualTo(CharacterStatus.Alive)
        assertThat("Dead".toCharacterStatus()).isEqualTo(CharacterStatus.Dead)
        assertThat("unknown".toCharacterStatus()).isEqualTo(CharacterStatus.Unknown)
        assertThat("something new".toCharacterStatus()).isEqualTo(CharacterStatus.Unknown)
    }
}

private val CHARACTER_JSON = """
    {
      "id": 1,
      "name": "Rick Sanchez",
      "status": "Alive",
      "species": "Human",
      "type": "",
      "gender": "Male",
      "origin": { "name": "Earth (C-137)", "url": "https://rickandmortyapi.com/api/location/1" },
      "location": { "name": "Citadel of Ricks", "url": "https://rickandmortyapi.com/api/location/3" },
      "image": "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
      "episode": [
        "https://rickandmortyapi.com/api/episode/1",
        "https://rickandmortyapi.com/api/episode/2",
        "https://rickandmortyapi.com/api/episode/51"
      ],
      "url": "https://rickandmortyapi.com/api/character/1",
      "created": "2017-11-04T18:48:46.250Z",
      "someNewField": true
    }
""".trimIndent()

private val EPISODE_JSON = """
    {
      "id": 28,
      "name": "The Ricklantis Mixup",
      "air_date": "September 10, 2017",
      "episode": "S03E07",
      "characters": [
        "https://rickandmortyapi.com/api/character/1",
        "https://rickandmortyapi.com/api/character/2",
        "https://rickandmortyapi.com/api/character/183"
      ],
      "url": "https://rickandmortyapi.com/api/episode/28",
      "created": "2017-11-10T12:56:36.618Z"
    }
""".trimIndent()
