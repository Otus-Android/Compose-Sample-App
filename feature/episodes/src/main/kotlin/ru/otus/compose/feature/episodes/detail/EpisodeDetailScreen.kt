package ru.otus.compose.feature.episodes.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.IOException
import ru.otus.compose.core.designsystem.animation.sharedImage
import ru.otus.compose.core.designsystem.component.ErrorView
import ru.otus.compose.core.designsystem.component.LoadingView
import ru.otus.compose.core.designsystem.component.NetworkImage
import ru.otus.compose.core.designsystem.icon.AppIcons
import ru.otus.compose.core.designsystem.preview.DevicePreviews
import ru.otus.compose.core.designsystem.preview.ThemePreviews
import ru.otus.compose.core.designsystem.theme.AppTheme
import ru.otus.compose.core.designsystem.theme.ComposeSampleAppTheme
import ru.otus.compose.core.model.Character
import ru.otus.compose.core.model.Episode
import ru.otus.compose.feature.episodes.R
import ru.otus.compose.feature.episodes.previewCharacters
import ru.otus.compose.feature.episodes.previewEpisodes

@Composable
internal fun EpisodeDetailRoute(
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: EpisodeDetailViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EpisodeDetailScreen(
        uiState = uiState,
        onCharacterClick = onCharacterClick,
        onRetry = viewModel::retry,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodeDetailScreen(
    uiState: EpisodeDetailUiState,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    if (uiState is EpisodeDetailUiState.Success) {
                        Text(
                            text = uiState.episode.code,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = stringResource(R.string.feature_episodes_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppTheme.colors.toolbar),
            )
        },
    ) { innerPadding ->
        when (uiState) {
            EpisodeDetailUiState.Loading -> LoadingView(modifier = Modifier.padding(innerPadding))

            is EpisodeDetailUiState.Error -> ErrorView(
                error = uiState.exception,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )

            is EpisodeDetailUiState.Success -> EpisodeContent(
                episode = uiState.episode,
                characters = uiState.characters,
                onCharacterClick = onCharacterClick,
                innerPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun EpisodeContent(
    episode: Episode,
    characters: List<Character>,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + 12.dp,
            end = innerPadding.calculateEndPadding(layoutDirection) + 12.dp,
            top = innerPadding.calculateTopPadding() + 12.dp,
            bottom = innerPadding.calculateBottomPadding() + 12.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            EpisodeHeader(episode = episode, charactersCount = characters.size)
        }
        items(items = characters, key = { it.id }) { character ->
            CharacterCell(
                character = character,
                onClick = { onCharacterClick(character.id, character.imageUrl) },
            )
        }
    }
}

@Composable
private fun EpisodeHeader(
    episode: Episode,
    charactersCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = episode.name,
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.feature_episodes_detail_air_date, episode.airDate),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.feature_episodes_detail_characters, charactersCount),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

@Composable
private fun CharacterCell(
    character: Character,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = AppTheme.colors.card),
    ) {
        NetworkImage(
            imageUrl = character.imageUrl,
            contentDescription = null,
            modifier = Modifier
                .sharedImage(key = "image-${character.id}")
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        Text(
            text = character.name,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        )
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun EpisodeDetailScreenPreview() {
    ComposeSampleAppTheme {
        EpisodeDetailScreen(
            uiState = EpisodeDetailUiState.Success(
                episode = previewEpisodes.first(),
                characters = previewCharacters,
            ),
            onCharacterClick = { _, _ -> },
            onRetry = {},
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun EpisodeDetailScreenErrorPreview() {
    ComposeSampleAppTheme {
        EpisodeDetailScreen(
            uiState = EpisodeDetailUiState.Error(IOException("Unable to resolve host \"rickandmortyapi.com\"")),
            onCharacterClick = { _, _ -> },
            onRetry = {},
            onBackClick = {},
        )
    }
}
