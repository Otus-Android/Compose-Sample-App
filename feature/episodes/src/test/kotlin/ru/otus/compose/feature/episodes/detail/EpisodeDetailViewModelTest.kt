package ru.otus.compose.feature.episodes.detail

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
import ru.otus.compose.core.data.repository.EpisodesRepository
import ru.otus.compose.core.model.Episode
import ru.otus.compose.core.testing.data.charactersTestData
import ru.otus.compose.core.testing.data.episodesTestData
import ru.otus.compose.core.testing.repository.TestCharactersRepository
import ru.otus.compose.core.testing.repository.TestEpisodesRepository
import ru.otus.compose.core.testing.util.MainDispatcherRule

class EpisodeDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val episodesRepository = TestEpisodesRepository()
    private val charactersRepository = TestCharactersRepository()

    private val episode = episodesTestData.last()
    private val episodeCharacters = charactersTestData.filter { it.id in episode.characterIds }

    private val noInternet = IOException("No internet")

    private lateinit var viewModel: EpisodeDetailViewModel

    @Before
    fun setUp() {
        viewModel = EpisodeDetailViewModel(
            episodeId = episode.id,
            episodesRepository = episodesRepository,
            charactersRepository = charactersRepository,
        )
    }

    @Test
    fun uiState_whenCreated_isLoading() = runTest {
        assertThat(viewModel.uiState.value).isEqualTo(EpisodeDetailUiState.Loading)
    }

    @Test
    fun uiState_whenEpisodeAndCharactersAreLoaded_isSuccess() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodeDetailUiState.Loading)

            episodesRepository.sendEpisodes(episodesTestData)
            charactersRepository.sendCharacters(charactersTestData)

            assertThat(awaitItem()).isEqualTo(
                EpisodeDetailUiState.Success(episode = episode, characters = episodeCharacters),
            )
        }
    }

    @Test
    fun uiState_whenEpisodeFails_isError() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodeDetailUiState.Loading)

            episodesRepository.sendError(noInternet)

            assertIsNoInternetError(awaitItem())
        }
    }

    @Test
    fun retry_afterError_loadsEpisodeAgain() = runTest {
        viewModel.uiState.test {
            assertThat(awaitItem()).isEqualTo(EpisodeDetailUiState.Loading)
            episodesRepository.sendError(noInternet)
            assertIsNoInternetError(awaitItem())

            episodesRepository.sendEpisodes(episodesTestData)
            charactersRepository.sendCharacters(charactersTestData)
            viewModel.retry()

            assertThat(expectMostRecentItem()).isEqualTo(
                EpisodeDetailUiState.Success(episode = episode, characters = episodeCharacters),
            )
        }
    }

    @Test
    fun uiState_whenCollectedAgainAfterAWhile_isNotReloaded() = runTest {
        var requestCount = 0
        val viewModel = EpisodeDetailViewModel(
            episodeId = episode.id,
            episodesRepository = object : EpisodesRepository by episodesRepository {
                override fun episode(id: Int): Flow<Episode> {
                    requestCount++
                    return episodesRepository.episode(id)
                }
            },
            charactersRepository = charactersRepository,
        )
        val success = EpisodeDetailUiState.Success(episode = episode, characters = episodeCharacters)
        episodesRepository.sendEpisodes(episodesTestData)
        charactersRepository.sendCharacters(charactersTestData)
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

    private fun assertIsNoInternetError(state: EpisodeDetailUiState) {
        assertThat(state).isInstanceOf(EpisodeDetailUiState.Error::class.java)
        val exception = (state as EpisodeDetailUiState.Error).exception
        assertThat(exception).isInstanceOf(IOException::class.java)
        assertThat(exception).hasMessageThat().isEqualTo(noInternet.message)
    }
}
