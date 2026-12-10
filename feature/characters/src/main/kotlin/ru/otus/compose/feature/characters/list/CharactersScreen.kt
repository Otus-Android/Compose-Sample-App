package ru.otus.compose.feature.characters.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import java.io.IOException
import kotlinx.coroutines.flow.flowOf
import ru.otus.compose.core.designsystem.R as DesignSystemR
import ru.otus.compose.core.designsystem.animation.sharedImage
import ru.otus.compose.core.designsystem.component.ErrorItem
import ru.otus.compose.core.designsystem.component.ErrorView
import ru.otus.compose.core.designsystem.component.LoadingItem
import ru.otus.compose.core.designsystem.component.LoadingView
import ru.otus.compose.core.designsystem.component.NetworkImage
import ru.otus.compose.core.designsystem.component.errorMessageRes
import ru.otus.compose.core.designsystem.icon.AppIcons
import ru.otus.compose.core.designsystem.preview.DevicePreviews
import ru.otus.compose.core.designsystem.preview.ThemePreviews
import ru.otus.compose.core.designsystem.theme.AppTheme
import ru.otus.compose.core.designsystem.theme.ComposeSampleAppTheme
import ru.otus.compose.core.model.Character
import ru.otus.compose.feature.characters.R
import ru.otus.compose.feature.characters.component.CharacterStatusIndicator
import ru.otus.compose.feature.characters.component.label
import ru.otus.compose.feature.characters.previewCharacters

@Composable
internal fun CharactersRoute(
    selectedCharacterId: Int?,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharactersViewModel = hiltViewModel(),
) {
    val characters = viewModel.characters.collectAsLazyPagingItems()
    CharactersScreen(
        characters = characters,
        selectedCharacterId = selectedCharacterId,
        onCharacterClick = onCharacterClick,
        onToggleTheme = onToggleTheme,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersScreen(
    characters: LazyPagingItems<Character>,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    selectedCharacterId: Int? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    RefreshErrorSnackbar(characters = characters, snackbarHostState = snackbarHostState)

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.feature_characters_title)) },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = AppIcons.ThemeToggle,
                            contentDescription = stringResource(DesignSystemR.string.core_designsystem_toggle_theme),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppTheme.colors.toolbar),
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val refreshState = characters.loadState.refresh
        PullToRefreshBox(
            isRefreshing = refreshState is LoadState.Loading && characters.itemCount > 0,
            onRefresh = characters::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            when {
                characters.itemCount > 0 -> CharacterList(
                    characters = characters,
                    selectedCharacterId = selectedCharacterId,
                    onCharacterClick = onCharacterClick,
                    contentPadding = PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection) + 12.dp,
                        end = innerPadding.calculateEndPadding(layoutDirection) + 12.dp,
                        top = 12.dp,
                        bottom = innerPadding.calculateBottomPadding() + 12.dp,
                    ),
                )

                refreshState is LoadState.Loading -> LoadingView()

                refreshState is LoadState.Error -> ErrorView(
                    error = refreshState.error,
                    onRetry = characters::retry,
                )

                else -> EmptyView()
            }
        }
    }
}

@Composable
private fun RefreshErrorSnackbar(
    characters: LazyPagingItems<Character>,
    snackbarHostState: SnackbarHostState,
) {
    val refreshError = (characters.loadState.refresh as? LoadState.Error)?.error
    if (refreshError == null || characters.itemCount == 0) return

    val message = stringResource(refreshError.errorMessageRes())
    val retryLabel = stringResource(DesignSystemR.string.core_designsystem_retry)
    LaunchedEffect(refreshError) {
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = retryLabel,
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) characters.retry()
    }
}

@Composable
private fun CharacterList(
    characters: LazyPagingItems<Character>,
    selectedCharacterId: Int?,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            count = characters.itemCount,
            key = characters.itemKey { it.id },
            contentType = characters.itemContentType { "character" },
        ) { index ->
            val character = characters[index]
            if (character != null) {
                CharacterItem(
                    character = character,
                    selected = character.id == selectedCharacterId,
                    onClick = { onCharacterClick(character.id, character.imageUrl) },
                )
            }
        }

        when (val appendState = characters.loadState.append) {
            is LoadState.Loading -> item(key = "append-loading") { LoadingItem() }
            is LoadState.Error -> item(key = "append-error") {
                ErrorItem(
                    error = appendState.error,
                    onRetry = characters::retry,
                )
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun CharacterItem(
    character: Character,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NetworkImage(
                imageUrl = character.imageUrl,
                contentDescription = stringResource(R.string.feature_characters_image_description, character.name),
                modifier = Modifier
                    .sharedImage(key = "image-${character.id}")
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CharacterStatusIndicator(status = character.status)
                    Text(
                        text = stringResource(
                            R.string.feature_characters_status_and_species,
                            character.status.label(),
                            character.species,
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Text(
                    text = pluralStringResource(
                        R.plurals.feature_characters_episode_count,
                        character.episodeIds.size,
                        character.episodeIds.size,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.feature_characters_empty),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
internal fun CharactersDetailPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.feature_characters_select_character),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun CharactersScreenPreview() {
    ComposeSampleAppTheme {
        CharactersScreen(
            characters = flowOf(PagingData.from(previewCharacters)).collectAsLazyPagingItems(),
            onCharacterClick = { _, _ -> },
            onToggleTheme = {},
            selectedCharacterId = previewCharacters.first().id,
        )
    }
}

@ThemePreviews
@Composable
private fun CharactersScreenErrorPreview() {
    ComposeSampleAppTheme {
        CharactersScreen(
            characters = flowOf(
                PagingData.from(
                    data = emptyList<Character>(),
                    sourceLoadStates = LoadStates(
                        refresh = LoadState.Error(IOException("Unable to resolve host \"rickandmortyapi.com\"")),
                        prepend = LoadState.NotLoading(endOfPaginationReached = true),
                        append = LoadState.NotLoading(endOfPaginationReached = true),
                    ),
                ),
            ).collectAsLazyPagingItems(),
            onCharacterClick = { _, _ -> },
            onToggleTheme = {},
        )
    }
}
