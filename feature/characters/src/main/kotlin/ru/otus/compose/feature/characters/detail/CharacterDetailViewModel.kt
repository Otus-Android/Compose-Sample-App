package ru.otus.compose.feature.characters.detail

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
import ru.otus.compose.core.model.Character

@HiltViewModel(assistedFactory = CharacterDetailViewModel.Factory::class)
class CharacterDetailViewModel @AssistedInject constructor(
    @Assisted private val characterId: Int,
    private val charactersRepository: CharactersRepository,
) : ViewModel() {

    private val loadTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    ).apply { tryEmit(Unit) }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CharacterDetailUiState> = loadTrigger
        .flatMapLatest { charactersRepository.character(characterId).asResult() }
        .map { result ->
            when (result) {
                Result.Loading -> CharacterDetailUiState.Loading
                is Result.Success -> CharacterDetailUiState.Success(result.data)
                is Result.Error -> CharacterDetailUiState.Error(result.exception)
            }
        }
        .stateIn(
            scope = viewModelScope,
            // Not WhileSubscribed: it would refetch the one-shot request and lose the scroll after 5 s.
            started = SharingStarted.Lazily,
            initialValue = CharacterDetailUiState.Loading,
        )

    fun retry() {
        loadTrigger.tryEmit(Unit)
    }

    @AssistedFactory
    interface Factory {
        fun create(characterId: Int): CharacterDetailViewModel
    }
}

sealed interface CharacterDetailUiState {
    data object Loading : CharacterDetailUiState

    data class Success(val character: Character) : CharacterDetailUiState

    data class Error(val exception: Throwable) : CharacterDetailUiState
}
