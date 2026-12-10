package ru.otus.compose.feature.characters.list

import androidx.paging.testing.asSnapshot
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import ru.otus.compose.core.testing.data.charactersTestData
import ru.otus.compose.core.testing.repository.TestCharactersRepository
import ru.otus.compose.core.testing.util.MainDispatcherRule

class CharactersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val charactersRepository = TestCharactersRepository()

    @Test
    fun characters_containsCharactersFromRepository() = runTest {
        charactersRepository.sendCharacters(charactersTestData)
        val viewModel = CharactersViewModel(charactersRepository)

        // take(1): the fake's flow never completes, so asSnapshot() would wait forever.
        val snapshot = viewModel.characters.take(1).asSnapshot()

        assertThat(snapshot).isEqualTo(charactersTestData)
    }
}
