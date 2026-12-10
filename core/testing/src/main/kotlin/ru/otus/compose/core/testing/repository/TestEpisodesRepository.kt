package ru.otus.compose.core.testing.repository

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import ru.otus.compose.core.data.repository.EpisodesRepository
import ru.otus.compose.core.model.Episode

class TestEpisodesRepository : EpisodesRepository {

    private val episodesFlow = MutableSharedFlow<Result<List<Episode>>>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    fun sendEpisodes(episodes: List<Episode>) {
        episodesFlow.tryEmit(Result.success(episodes))
    }

    fun sendError(throwable: Throwable) {
        episodesFlow.tryEmit(Result.failure(throwable))
    }

    override fun episode(id: Int): Flow<Episode> = episodesFlow.mapNotNull { result ->
        result.getOrThrow().find { it.id == id }
    }

    override fun episodes(ids: List<Int>): Flow<List<Episode>> = episodesFlow.map { result ->
        val episodesById = result.getOrThrow().associateBy { it.id }
        ids.mapNotNull { episodesById[it] }
    }
}
