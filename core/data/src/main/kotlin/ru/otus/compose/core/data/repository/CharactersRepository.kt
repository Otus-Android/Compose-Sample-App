package ru.otus.compose.core.data.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.otus.compose.core.model.Character

interface CharactersRepository {
    fun pagedCharacters(): Flow<PagingData<Character>>

    fun character(id: Int): Flow<Character>

    fun characters(ids: List<Int>): Flow<List<Character>>
}
