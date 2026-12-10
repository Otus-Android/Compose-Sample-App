package ru.otus.compose.core.testing.repository

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import ru.otus.compose.core.data.repository.CharactersRepository
import ru.otus.compose.core.model.Character

class TestCharactersRepository : CharactersRepository {

    private val charactersFlow = MutableSharedFlow<Result<List<Character>>>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    fun sendCharacters(characters: List<Character>) {
        charactersFlow.tryEmit(Result.success(characters))
    }

    fun sendError(throwable: Throwable) {
        charactersFlow.tryEmit(Result.failure(throwable))
    }

    override fun pagedCharacters(): Flow<PagingData<Character>> = charactersFlow.map { result ->
        result.fold(
            onSuccess = { characters -> PagingData.from(characters) },
            onFailure = { throwable ->
                PagingData.from(
                    data = emptyList(),
                    sourceLoadStates = LoadStates(
                        refresh = LoadState.Error(throwable),
                        prepend = LoadState.NotLoading(endOfPaginationReached = true),
                        append = LoadState.NotLoading(endOfPaginationReached = true),
                    ),
                )
            },
        )
    }

    override fun character(id: Int): Flow<Character> = charactersFlow.mapNotNull { result ->
        result.getOrThrow().find { it.id == id }
    }

    override fun characters(ids: List<Int>): Flow<List<Character>> = charactersFlow.map { result ->
        val charactersById = result.getOrThrow().associateBy { it.id }
        ids.mapNotNull { charactersById[it] }
    }
}
