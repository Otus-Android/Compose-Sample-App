package ru.otus.compose.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import ru.otus.compose.core.common.network.AppDispatchers
import ru.otus.compose.core.common.network.Dispatcher
import ru.otus.compose.core.data.paging.CharactersPagingSource
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.network.RickAndMortyNetworkDataSource
import ru.otus.compose.core.network.model.asExternalModel

internal class DefaultCharactersRepository @Inject constructor(
    private val network: RickAndMortyNetworkDataSource,
    @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : CharactersRepository {

    override fun pagedCharacters(): Flow<PagingData<Character>> = Pager(
        config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
        pagingSourceFactory = { CharactersPagingSource(network) },
    ).flow

    override fun character(id: Int): Flow<Character> = flow {
        emit(network.getCharacter(id).asExternalModel())
    }.flowOn(ioDispatcher)

    override fun characters(ids: List<Int>): Flow<List<Character>> = flow {
        val charactersById = network.getCharacters(ids).associateBy { it.id }
        emit(ids.mapNotNull { id -> charactersById[id]?.asExternalModel() })
    }.flowOn(ioDispatcher)

    private companion object {
        const val PAGE_SIZE = 20
    }
}
