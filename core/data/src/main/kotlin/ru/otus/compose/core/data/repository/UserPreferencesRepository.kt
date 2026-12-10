package ru.otus.compose.core.data.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val darkTheme: Flow<Boolean>

    suspend fun toggleDarkTheme()
}
