package ru.otus.compose.feature.episodes.list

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
import ru.otus.compose.core.testing.data.episodesTestData
import ru.otus.compose.core.testing.repository.TestCharactersRepository
import ru.otus.compose.core.testing.repository.TestEpisodesRepository
import ru.otus.compose.core.testing.util.MainDispatcherRule

class EpisodesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val charactersRepository = TestCharactersRepository()
    private val episodesRepository = TestEpisodesRepository()

    private val character = charactersTestData.first()
    private val characterEpisodes = episodesTestData.filter { it.id in character.episodeIds }

    private val noInternet = IOException("No internet")

    private lateinit var viewModel: EpisodesViewModel

    @Before
    fun setUp() {
        viewModel = EpisodesViewModel(
            characterId = character.id,
            charactersRepository = charactersRepository,
            episodesRepository = episodesRepository,
        )
    }

    @Test
    fun uiState_whenCreated_isLoading() = runTest {
        assertThat(viewModel.uiState.value).isEqualTo(EpisodesUiState.Loading)
    }

    @Test
    fun uiState_whenOnlyCharacterIsLoaded_isStillLoading() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodesUiState.Loading)

            charactersRepository.sendCharacters(charactersTestData)

            expectNoEvents()
        }
    }

    @Test
    fun uiState_whenCharacterAndEpisodesAreLoaded_isSuccess() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodesUiState.Loading)

            charactersRepository.sendCharacters(charactersTestData)
            episodesRepository.sendEpisodes(episodesTestData)

            assertThat(awaitItem()).isEqualTo(
                EpisodesUiState.Success(characterName = character.name, episodes = characterEpisodes),
            )
        }
    }

    @Test
    fun uiState_whenEpisodesFail_isError() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodesUiState.Loading)

            charactersRepository.sendCharacters(charactersTestData)
            episodesRepository.sendError(noInternet)

            assertIsNoInternetError(awaitItem())
        }
    }

    @Test
    fun uiState_whenCharacterFails_isError() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodesUiState.Loading)

            charactersRepository.sendError(noInternet)

            assertIsNoInternetError(awaitItem())
        }
    }

    @Test
    fun retry_afterError_loadsEpisodesAgain() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodesUiState.Loading)
            charactersRepository.sendCharacters(charactersTestData)
            episodesRepository.sendError(noInternet)
            assertIsNoInternetError(awaitItem())

            episodesRepository.sendEpisodes(episodesTestData)
            viewModel.retry()

            assertThat(expectMostRecentItem()).isEqualTo(
                EpisodesUiState.Success(characterName = character.name, episodes = characterEpisodes),
            )
        }
    }

    @Test
    fun uiState_whenCollectedAgainAfterAWhile_isNotReloaded() = runTest {
        var requestCount = 0
        val viewModel = EpisodesViewModel(
            characterId = character.id,
            charactersRepository = object : CharactersRepository by charactersRepository {
                override fun character(id: Int): Flow<Character> {
                    requestCount++
                    return charactersRepository.character(id)
                }
            },
            episodesRepository = episodesRepository,
        )
        val success = EpisodesUiState.Success(characterName = character.name, episodes = characterEpisodes)
        charactersRepository.sendCharacters(charactersTestData)
        episodesRepository.sendEpisodes(episodesTestData)
        viewModel.uiState.test {
            assertThat(expectMostRecentItem()).isEqualTo(success)
        }

        advanceTimeBy(10.seconds)

        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(success)
            expectNoEvents()
        }
        assertThat(requestCount).isEqualTo(1)
    }

    private fun assertIsNoInternetError(state: EpisodesUiState) {
        assertThat(state).isInstanceOf(EpisodesUiState.Error::class.java)
        val exception = (state as EpisodesUiState.Error).exception
        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat(exception).hasMessageThat().isEqualTo(noInternet.message)
    }
}
