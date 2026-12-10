package ru.otus.compose.feature.episodes.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.IOException
import ru.otus.compose.core.designsystem.component.ErrorView
import ru.otus.compose.core.designsystem.component.LoadingView
import ru.otus.compose.core.designsystem.icon.AppIcons
import ru.otus.compose.core.designsystem.preview.DevicePreviews
import ru.otus.compose.core.designsystem.preview.ThemePreviews
import ru.otus.compose.core.designsystem.theme.AppTheme
import ru.otus.compose.core.designsystem.theme.ComposeSampleAppTheme
import ru.otus.compose.core.model.Episode
import ru.otus.compose.feature.episodes.R
import ru.otus.compose.feature.episodes.previewEpisodes

@Composable
internal fun EpisodesRoute(
    selectedEpisodeId: Int?,
    onEpisodeClick: (episodeId: Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: EpisodesViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    EpisodesScreen(
        uiState = uiState,
        onEpisodeClick = onEpisodeClick,
        onRetry = viewModel::retry,
        onBackClick = onBackClick,
        modifier = modifier,
        selectedEpisodeId = selectedEpisodeId,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EpisodesScreen(
    uiState: EpisodesUiState,
    onEpisodeClick: (episodeId: Int) -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedEpisodeId: Int? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState is EpisodesUiState.Success) {
                            stringResource(R.string.feature_episodes_title_with_character, uiState.characterName)
                        } else {
                            stringResource(R.string.feature_episodes_title)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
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
            EpisodesUiState.Loading -> LoadingView(modifier = Modifier.padding(innerPadding))

            is EpisodesUiState.Error -> ErrorView(
                error = uiState.exception,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )

            is EpisodesUiState.Success -> if (uiState.episodes.isEmpty()) {
                CenteredText(
                    text = stringResource(R.string.feature_episodes_empty),
                    modifier = Modifier.padding(innerPadding),
                )
            } else {
                EpisodeList(
                    episodes = uiState.episodes,
                    selectedEpisodeId = selectedEpisodeId,
                    onEpisodeClick = onEpisodeClick,
                    innerPadding = innerPadding,
                )
            }
        }
    }
}

@Composable
private fun EpisodeList(
    episodes: List<Episode>,
    selectedEpisodeId: Int?,
    onEpisodeClick: (episodeId: Int) -> Unit,
    innerPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection) + 12.dp,
            end = innerPadding.calculateEndPadding(layoutDirection) + 12.dp,
            top = innerPadding.calculateTopPadding() + 12.dp,
            bottom = innerPadding.calculateBottomPadding() + 12.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = episodes, key = { it.id }) { episode ->
            EpisodeItem(
                episode = episode,
                selected = episode.id == selectedEpisodeId,
                onClick = { onEpisodeClick(episode.id) },
            )
        }
    }
}

@Composable
private fun EpisodeItem(
    episode: Episode,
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
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = episode.code,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = episode.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = episode.airDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CenteredText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun EpisodesDetailPlaceholder(modifier: Modifier = Modifier) {
    CenteredText(
        text = stringResource(R.string.feature_episodes_select_episode),
        modifier = modifier,
    )
}

@ThemePreviews
@DevicePreviews
@Composable
private fun EpisodesScreenPreview() {
    ComposeSampleAppTheme {
        EpisodesScreen(
            uiState = EpisodesUiState.Success(characterName = "Rick Sanchez", episodes = previewEpisodes),
            onEpisodeClick = {},
            onRetry = {},
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun EpisodesScreenLoadingPreview() {
    ComposeSampleAppTheme {
        EpisodesScreen(
            uiState = EpisodesUiState.Loading,
            onEpisodeClick = {},
            onRetry = {},
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun EpisodesScreenErrorPreview() {
    ComposeSampleAppTheme {
        EpisodesScreen(
            uiState = EpisodesUiState.Error(IOException("Unable to resolve host \"rickandmortyapi.com\"")),
            onEpisodeClick = {},
            onRetry = {},
            onBackClick = {},
        )
    }
}
