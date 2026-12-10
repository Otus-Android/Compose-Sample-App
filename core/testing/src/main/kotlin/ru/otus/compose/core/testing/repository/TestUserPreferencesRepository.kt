package ru.otus.compose.core.testing.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import ru.otus.compose.core.data.repository.UserPreferencesRepository

class TestUserPreferencesRepository(darkTheme: Boolean = false) : UserPreferencesRepository {

    private val darkThemeFlow = MutableStateFlow(darkTheme)

    override val darkTheme: Flow<Boolean> = darkThemeFlow

    override suspend fun toggleDarkTheme() {
        darkThemeFlow.update { !it }
    }
}
