package ru.otus.compose.core.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import ru.otus.compose.core.data.testdoubles.FakeRickAndMortyNetworkDataSource
import ru.otus.compose.core.data.testdoubles.characterDto
import ru.otus.compose.core.model.Character

class DefaultCharactersRepositoryTest {

    private val network = FakeRickAndMortyNetworkDataSource(
        characters = listOf(characterDto(id = 1, episodeIds = listOf(1, 2)), characterDto(2), characterDto(3)),
    )
    private val repository = DefaultCharactersRepository(network, UnconfinedTestDispatcher())

    @Test
    fun character_isMappedToModel() = runTest {
        repository.character(1).test {
            val character = awaitItem()
            assertThat(character.id).isEqualTo(1)
            assertThat(character.episodeIds).containsExactly(1, 2).inOrder()
            awaitComplete()
        }
    }

    @Test
    fun characters_keepTheOrderOfRequestedIds() = runTest {
        repository.characters(listOf(3, 1, 2)).test {
            assertThat(awaitItem().map(Character::id)).containsExactly(3, 1, 2).inOrder()
            awaitComplete()
        }
    }

    @Test
    fun networkError_isPropagated() = runTest {
        network.error = IOException("No internet")

        repository.character(1).test {
            assertThat(awaitError()).isInstanceOf(IOException::class.java)
        }
    }
}
