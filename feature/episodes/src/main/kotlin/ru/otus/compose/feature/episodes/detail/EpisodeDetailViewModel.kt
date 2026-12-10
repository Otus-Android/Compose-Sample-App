package ru.otus.compose.feature.episodes.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.otus.compose.core.common.result.Result
import ru.otus.compose.core.common.result.asResult
import ru.otus.compose.core.data.repository.CharactersRepository
import ru.otus.compose.core.data.repository.EpisodesRepository
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.Episode

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = EpisodeDetailViewModel.Factory::class)
class EpisodeDetailViewModel @AssistedInject constructor(
    @Assisted private val episodeId: Int,
    private val episodesRepository: EpisodesRepository,
    private val charactersRepository: CharactersRepository,
) : ViewModel() {

    private val loadTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    ).apply { tryEmit(Unit) }

    val uiState: StateFlow<EpisodeDetailUiState> = loadTrigger
        .flatMapLatest {
            episodesRepository.episode(episodeId)
                .flatMapLatest { episode ->
                    charactersRepository.characters(episode.characterIds).map { characters ->
                        EpisodeDetailUiState.Success(episode = episode, characters = characters)
                    }
                }
                .asResult()
        }
        .map { result ->
            when (result) {
                Result.Loading -> EpisodeDetailUiState.Loading
                is Result.Success -> result.data
                is Result.Error -> EpisodeDetailUiState.Error(result.exception)
            }
        }
        .stateIn(
            scope = viewModelScope,
            // Not WhileSubscribed: it would refetch the one-shot request and lose the scroll after 5 s.
            started = SharingStarted.Lazily,
            initialValue = EpisodeDetailUiState.Loading,
        )

    fun retry() {
        loadTrigger.tryEmit(Unit)
    }

    @AssistedFactory
    interface Factory {
        fun create(episodeId: Int): EpisodeDetailViewModel
    }
}

sealed interface EpisodeDetailUiState {
    data object Loading : EpisodeDetailUiState

    data class Success(
        val episode: Episode,
        val characters: List<Character>,
    ) : EpisodeDetailUiState

    data class Error(val exception: Throwable) : EpisodeDetailUiState
}
