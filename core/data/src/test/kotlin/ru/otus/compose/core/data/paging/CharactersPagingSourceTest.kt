package ru.otus.compose.core.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Test
import ru.otus.compose.core.data.testdoubles.FakeRickAndMortyNetworkDataSource
import ru.otus.compose.core.data.testdoubles.characterDto
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.network.model.asExternalModel

class CharactersPagingSourceTest {

    private val characters = (1..5).map { characterDto(id = it) }
    private val network = FakeRickAndMortyNetworkDataSource(characters = characters, pageSize = 2)
    private val pagingSource = CharactersPagingSource(network)

    @Test
    fun refresh_withoutKey_loadsFirstPage() = runTest {
        val result = pagingSource.load(refresh(key = null))

        assertThat(result).isEqualTo(
            LoadResult.Page(
                data = characters.take(2).map { it.asExternalModel() },
                prevKey = null,
                nextKey = 2,
            ),
        )
    }

    @Test
    fun append_middlePage_hasPrevAndNextKeys() = runTest {
        val result = pagingSource.load(append(key = 2)) as LoadResult.Page

        assertThat(result.data.map(Character::id)).containsExactly(3, 4).inOrder()
        assertThat(result.prevKey).isEqualTo(1)
        assertThat(result.nextKey).isEqualTo(3)
    }

    @Test
    fun append_lastPage_hasNoNextKey() = runTest {
        val result = pagingSource.load(append(key = 3)) as LoadResult.Page

        assertThat(result.data.map(Character::id)).containsExactly(5)
        assertThat(result.nextKey).isNull()
    }

    @Test
    fun networkError_returnsLoadResultError() = runTest {
        val error = IOException("No internet")
        network.error = error

        val result = pagingSource.load(refresh(key = null))

        assertThat(result).isEqualTo(LoadResult.Error<Int, Character>(error))
    }

    @Test
    fun getRefreshKey_returnsPageOfAnchorItem() = runTest {
        val page1 = pagingSource.load(refresh(key = null)) as LoadResult.Page
        val page2 = pagingSource.load(append(key = 2)) as LoadResult.Page

        val state = PagingState(
            pages = listOf(page1, page2),
            anchorPosition = 2,
            config = PagingConfig(pageSize = 2),
            leadingPlaceholderCount = 0,
        )

        assertThat(pagingSource.getRefreshKey(state)).isEqualTo(2)
    }

    @Test
    fun getRefreshKey_withoutAnchor_returnsNull() {
        val state = PagingState<Int, Character>(
            pages = emptyList(),
            anchorPosition = null,
            config = PagingConfig(pageSize = 2),
            leadingPlaceholderCount = 0,
        )

        assertThat(pagingSource.getRefreshKey(state)).isNull()
    }

    private fun refresh(key: Int?) = LoadParams.Refresh(key = key, loadSize = 2, placeholdersEnabled = false)

    private fun append(key: Int) = LoadParams.Append(key = key, loadSize = 2, placeholdersEnabled = false)
}
