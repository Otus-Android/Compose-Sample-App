package ru.otus.compose.core.data.repository

import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import ru.otus.compose.core.common.network.AppDispatchers
import ru.otus.compose.core.common.network.Dispatcher
import ru.otus.compose.core.model.Episode
import ru.otus.compose.core.network.RickAndMortyNetworkDataSource
import ru.otus.compose.core.network.model.asExternalModel

internal class DefaultEpisodesRepository @Inject constructor(
    private val network: RickAndMortyNetworkDataSource,
    @Dispatcher(AppDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : EpisodesRepository {

    override fun episode(id: Int): Flow<Episode> = flow {
        emit(network.getEpisode(id).asExternalModel())
    }.flowOn(ioDispatcher)

    override fun episodes(ids: List<Int>): Flow<List<Episode>> = flow {
        val episodesById = network.getEpisodes(ids).associateBy { it.id }
        emit(ids.mapNotNull { id -> episodesById[id]?.asExternalModel() })
    }.flowOn(ioDispatcher)
}
