package ru.otus.compose.feature.episodes.list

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
import ru.otus.compose.core.model.Episode

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = EpisodesViewModel.Factory::class)
class EpisodesViewModel @AssistedInject constructor(
    @Assisted private val characterId: Int,
    private val charactersRepository: CharactersRepository,
    private val episodesRepository: EpisodesRepository,
) : ViewModel() {

    private val loadTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    ).apply { tryEmit(Unit) }

    val uiState: StateFlow<EpisodesUiState> = loadTrigger
        .flatMapLatest {
            charactersRepository.character(characterId)
                .flatMapLatest { character ->
                    episodesRepository.episodes(character.episodeIds).map { episodes ->
                        EpisodesUiState.Success(characterName = character.name, episodes = episodes)
                    }
                }
                .asResult()
        }
        .map { result ->
            when (result) {
                Result.Loading -> EpisodesUiState.Loading
                is Result.Success -> result.data
                is Result.Error -> EpisodesUiState.Error(result.exception)
            }
        }
        .stateIn(
            scope = viewModelScope,
            // Not WhileSubscribed: it would refetch the one-shot request and lose the scroll after 5 s.
            started = SharingStarted.Lazily,
            initialValue = EpisodesUiState.Loading,
        )

    fun retry() {
        loadTrigger.tryEmit(Unit)
    }

    @AssistedFactory
    interface Factory {
        fun create(characterId: Int): EpisodesViewModel
    }
}

sealed interface EpisodesUiState {
    data object Loading : EpisodesUiState

    data class Success(
        val characterName: String,
        val episodes: List<Episode>,
    ) : EpisodesUiState

    data class Error(val exception: Throwable) : EpisodesUiState
}
