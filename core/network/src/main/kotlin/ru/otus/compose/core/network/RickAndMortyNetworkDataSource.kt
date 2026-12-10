package ru.otus.compose.core.network

import ru.otus.compose.core.network.model.CharacterDto
import ru.otus.compose.core.network.model.CharactersPageDto
import ru.otus.compose.core.network.model.EpisodeDto

interface RickAndMortyNetworkDataSource {
    suspend fun getCharactersPage(page: Int): CharactersPageDto

    suspend fun getCharacter(id: Int): CharacterDto

    suspend fun getCharacters(ids: List<Int>): List<CharacterDto>

    suspend fun getEpisode(id: Int): EpisodeDto

    suspend fun getEpisodes(ids: List<Int>): List<EpisodeDto>
}
