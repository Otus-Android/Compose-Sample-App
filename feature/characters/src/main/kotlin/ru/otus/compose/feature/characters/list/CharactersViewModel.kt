package ru.otus.compose.feature.characters.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import ru.otus.compose.core.data.repository.CharactersRepository
import ru.otus.compose.core.model.Character

@HiltViewModel
class CharactersViewModel @Inject constructor(
    charactersRepository: CharactersRepository,
) : ViewModel() {

    val characters: Flow<PagingData<Character>> = charactersRepository.pagedCharacters()
        .cachedIn(viewModelScope)
}
