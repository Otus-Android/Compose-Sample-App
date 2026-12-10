package ru.otus.compose

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import ru.otus.compose.core.testing.repository.TestUserPreferencesRepository
import ru.otus.compose.core.testing.util.MainDispatcherRule

class MainActivityViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_beforeCollecting_isLoading() = runTest {
        val viewModel = MainActivityViewModel(TestUserPreferencesRepository(darkTheme = true))

        assertThat(viewModel.uiState.value).isEqualTo(MainActivityUiState.Loading)
    }

    @Test
    fun uiState_readsDarkThemeFromPreferences() = runTest {
        val viewModel = MainActivityViewModel(TestUserPreferencesRepository(darkTheme = true))

        viewModel.uiState.test {
            assertThat(expectMostRecentItem()).isEqualTo(MainActivityUiState.Success(darkTheme = true))
        }
    }

    @Test
    fun toggleDarkTheme_switchesThemeAndBackAgain() = runTest {
        val userPreferencesRepository = TestUserPreferencesRepository(darkTheme = false)
        val viewModel = MainActivityViewModel(userPreferencesRepository)

        viewModel.uiState.test {
            assertThat(expectMostRecentItem()).isEqualTo(MainActivityUiState.Success(darkTheme = false))

            viewModel.toggleDarkTheme()
            assertThat(awaitItem()).isEqualTo(MainActivityUiState.Success(darkTheme = true))
            assertThat(userPreferencesRepository.darkTheme.first()).isTrue()

            viewModel.toggleDarkTheme()
            assertThat(awaitItem()).isEqualTo(MainActivityUiState.Success(darkTheme = false))
            assertThat(userPreferencesRepository.darkTheme.first()).isFalse()
        }
    }
}
