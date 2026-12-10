package ru.otus.compose.core.data.repository

import kotlinx.coroutines.flow.Flow
import ru.otus.compose.core.model.Episode

interface EpisodesRepository {
    fun episode(id: Int): Flow<Episode>

    fun episodes(ids: List<Int>): Flow<List<Episode>>
}
