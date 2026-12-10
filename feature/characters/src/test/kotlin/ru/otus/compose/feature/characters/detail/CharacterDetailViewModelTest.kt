package ru.otus.compose.feature.characters.detail

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ru.otus.compose.core.data.repository.CharactersRepository
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.testing.data.charactersTestData
import ru.otus.compose.core.testing.repository.TestCharactersRepository
import ru.otus.compose.core.testing.util.MainDispatcherRule

class CharacterDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val charactersRepository = TestCharactersRepository()
    private val character = charactersTestData.first()
    private val noInternet = IOException("No internet")

    private lateinit var viewModel: CharacterDetailViewModel

    @Before
    fun setUp() {
        viewModel = CharacterDetailViewModel(
            characterId = character.id,
            charactersRepository = charactersRepository,
        )
    }

    @Test
    fun uiState_whenCreated_isLoading() = runTest {
        assertThat(viewModel.uiState.value).isEqualTo(CharacterDetailUiState.Loading)
    }

    @Test
    fun uiState_whenCharacterIsLoaded_isSuccess() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(CharacterDetailUiState.Loading)

            charactersRepository.sendCharacters(charactersTestData)

            assertThat(awaitItem()).isEqualTo(CharacterDetailUiState.Success(character))
        }
    }

    @Test
    fun uiState_whenRepositoryFails_isError() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(CharacterDetailUiState.Loading)

            charactersRepository.sendError(noInternet)

            assertIsNoInternetError(awaitItem())
        }
    }

    @Test
    fun retry_afterError_loadsCharacterAgain() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(CharacterDetailUiState.Loading)
            charactersRepository.sendError(noInternet)
            assertIsNoInternetError(awaitItem())

            charactersRepository.sendCharacters(charactersTestData)
            expectNoEvents()

            viewModel.retry()

            assertThat(expectMostRecentItem()).isEqualTo(CharacterDetailUiState.Success(character))
        }
    }

    @Test
    fun uiState_whenCollectedAgainAfterAWhile_isNotReloaded() = runTest {
        var requestCount = 0
        val viewModel = CharacterDetailViewModel(
            characterId = character.id,
            charactersRepository = object : CharactersRepository by charactersRepository {
                override fun character(id: Int): Flow<Character> {
                    requestCount++
                    return charactersRepository.character(id)
                }
            },
        )
        charactersRepository.sendCharacters(charactersTestData)
        viewModel.uiState.test {
            assertThat(expectMostRecentItem()).isEqualTo(CharacterDetailUiState.Success(character))
        }

        advanceTimeBy(10.seconds)

        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(CharacterDetailUiState.Success(character))
            expectNoEvents()
        }
        assertThat(requestCount).isEqualTo(1)
    }

    private fun assertIsNoInternetError(state: CharacterDetailUiState) {
        assertThat(state).isInstanceOf(CharacterDetailUiState.Error::class.java)
        val exception = (state as CharacterDetailUiState.Error).exception
        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat(exception).hasMessageThat().isEqualTo(noInternet.message)
    }
}
