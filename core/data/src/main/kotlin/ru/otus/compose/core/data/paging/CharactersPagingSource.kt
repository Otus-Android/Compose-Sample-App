package ru.otus.compose.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlin.coroutines.cancellation.CancellationException
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.network.RickAndMortyNetworkDataSource
import ru.otus.compose.core.network.model.asExternalModel

internal class CharactersPagingSource(
    private val network: RickAndMortyNetworkDataSource,
) : PagingSource<Int, Character>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: FIRST_PAGE
        return try {
            val response = network.getCharactersPage(page)
            LoadResult.Page(
                data = response.results.map { it.asExternalModel() },
                prevKey = if (page == FIRST_PAGE) null else page - 1,
                nextKey = if (response.info.next == null) null else page + 1,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null
        return anchorPage.prevKey?.plus(1) ?: anchorPage.nextKey?.minus(1)
    }

    companion object {
        const val FIRST_PAGE = 1
    }
}
