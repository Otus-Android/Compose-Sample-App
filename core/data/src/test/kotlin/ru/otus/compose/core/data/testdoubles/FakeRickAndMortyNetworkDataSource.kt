package ru.otus.compose.core.data.testdoubles

import ru.otus.compose.core.network.RickAndMortyNetworkDataSource
import ru.otus.compose.core.network.model.CharacterDto
import ru.otus.compose.core.network.model.CharactersPageDto
import ru.otus.compose.core.network.model.EpisodeDto
import ru.otus.compose.core.network.model.LocationReferenceDto
import ru.otus.compose.core.network.model.PageInfoDto

class FakeRickAndMortyNetworkDataSource(
    private val characters: List<CharacterDto> = emptyList(),
    private val episodes: List<EpisodeDto> = emptyList(),
    private val pageSize: Int = 2,
) : RickAndMortyNetworkDataSource {

    var error: Exception? = null

    override suspend fun getCharactersPage(page: Int): CharactersPageDto {
        error?.let { throw it }
        val pages = characters.chunked(pageSize)
        return CharactersPageDto(
            info = PageInfoDto(
                count = characters.size,
                pages = pages.size,
                next = if (page < pages.size) "$BASE_URL/character?page=${page + 1}" else null,
                prev = if (page > 1) "$BASE_URL/character?page=${page - 1}" else null,
            ),
            results = pages.getOrElse(page - 1) { emptyList() },
        )
    }

    override suspend fun getCharacter(id: Int): CharacterDto {
        error?.let { throw it }
        return characters.first { it.id == id }
    }

    override suspend fun getCharacters(ids: List<Int>): List<CharacterDto> {
        error?.let { throw it }
        return characters.filter { it.id in ids }.reversed()
    }

    override suspend fun getEpisode(id: Int): EpisodeDto {
        error?.let { throw it }
        return episodes.first { it.id == id }
    }

    override suspend fun getEpisodes(ids: List<Int>): List<EpisodeDto> {
        error?.let { throw it }
        return episodes.filter { it.id in ids }.reversed()
    }
}

private const val BASE_URL = "https://rickandmortyapi.com/api"

fun characterDto(id: Int, episodeIds: List<Int> = listOf(1)) = CharacterDto(
    id = id,
    name = "Character $id",
    status = "Alive",
    species = "Human",
    gender = "Male",
    origin = LocationReferenceDto(name = "Earth", url = "$BASE_URL/location/1"),
    location = LocationReferenceDto(name = "Earth", url = "$BASE_URL/location/1"),
    image = "$BASE_URL/character/avatar/$id.jpeg",
    episode = episodeIds.map { "$BASE_URL/episode/$it" },
    url = "$BASE_URL/character/$id",
    created = "2017-11-04T18:48:46.250Z",
)

fun episodeDto(id: Int, characterIds: List<Int> = listOf(1)) = EpisodeDto(
    id = id,
    name = "Episode $id",
    airDate = "December 2, 2013",
    episode = "S01E%02d".format(id),
    characters = characterIds.map { "$BASE_URL/character/$it" },
    url = "$BASE_URL/episode/$id",
    created = "2017-11-10T12:56:33.798Z",
)
