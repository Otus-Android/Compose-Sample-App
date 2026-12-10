package ru.otus.compose.feature.characters.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.IOException
import ru.otus.compose.core.designsystem.animation.sharedImage
import ru.otus.compose.core.designsystem.component.ErrorView
import ru.otus.compose.core.designsystem.component.NetworkImage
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
internal fun CharacterDetailRoute(
    characterId: Int,
    imageUrl: String,
    onEpisodesClick: (characterId: Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: CharacterDetailViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CharacterDetailScreen(
        uiState = uiState,
        characterId = characterId,
        imageUrl = imageUrl,
        onEpisodesClick = onEpisodesClick,
        onRetry = viewModel::retry,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    uiState: CharacterDetailUiState,
    characterId: Int,
    imageUrl: String,
    onEpisodesClick: (characterId: Int) -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    if (uiState is CharacterDetailUiState.Success) {
                        Text(
                            text = uiState.character.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = AppIcons.ArrowBack,
                            contentDescription = stringResource(R.string.feature_characters_detail_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppTheme.colors.toolbar),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NetworkImage(
                imageUrl = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .sharedImage(key = "image-$characterId")
                    .size(240.dp)
                    .clip(RoundedCornerShape(32.dp)),
            )
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (uiState) {
                    CharacterDetailUiState.Loading -> CircularProgressIndicator(Modifier.padding(32.dp))

                    is CharacterDetailUiState.Error -> ErrorView(
                        error = uiState.exception,
                        onRetry = onRetry,
                    )

                    is CharacterDetailUiState.Success -> CharacterInfo(
                        character = uiState.character,
                        onEpisodesClick = { onEpisodesClick(uiState.character.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterInfo(
    character: Character,
    onEpisodesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = character.name,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        InfoRow(label = stringResource(R.string.feature_characters_detail_status)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CharacterStatusIndicator(status = character.status)
                Text(text = character.status.label())
            }
        }
        InfoRow(label = stringResource(R.string.feature_characters_detail_species)) {
            Text(text = character.species)
        }
        InfoRow(label = stringResource(R.string.feature_characters_detail_gender)) {
            Text(text = character.gender)
        }
        InfoRow(label = stringResource(R.string.feature_characters_detail_origin)) {
            Text(text = character.originName)
        }
        InfoRow(label = stringResource(R.string.feature_characters_detail_location)) {
            Text(text = character.locationName)
        }
        Button(
            onClick = onEpisodesClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(text = stringResource(R.string.feature_characters_detail_episodes, character.episodeIds.size))
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
) {
    ListItem(
        overlineContent = { Text(text = label) },
        headlineContent = value,
        modifier = modifier,
    )
}

@ThemePreviews
@DevicePreviews
@Composable
private fun CharacterDetailScreenPreview() {
    val character = previewCharacters.first()
    ComposeSampleAppTheme {
        CharacterDetailScreen(
            uiState = CharacterDetailUiState.Success(character),
            characterId = character.id,
            imageUrl = character.imageUrl,
            onEpisodesClick = {},
            onRetry = {},
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun CharacterDetailScreenLoadingPreview() {
    ComposeSampleAppTheme {
        CharacterDetailScreen(
            uiState = CharacterDetailUiState.Loading,
            characterId = 1,
            imageUrl = "",
            onEpisodesClick = {},
            onRetry = {},
            onBackClick = {},
        )
    }
}

@ThemePreviews
@Composable
private fun CharacterDetailScreenErrorPreview() {
    ComposeSampleAppTheme {
        CharacterDetailScreen(
            uiState = CharacterDetailUiState.Error(IOException("Unable to resolve host \"rickandmortyapi.com\"")),
            characterId = 1,
            imageUrl = "",
            onEpisodesClick = {},
            onRetry = {},
            onBackClick = {},
        )
    }
}
