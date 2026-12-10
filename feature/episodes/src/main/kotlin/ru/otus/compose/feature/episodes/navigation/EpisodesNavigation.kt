package ru.otus.compose.feature.episodes.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import ru.otus.compose.feature.episodes.detail.EpisodeDetailRoute
import ru.otus.compose.feature.episodes.detail.EpisodeDetailViewModel
import ru.otus.compose.feature.episodes.list.EpisodesDetailPlaceholder
import ru.otus.compose.feature.episodes.list.EpisodesRoute
import ru.otus.compose.feature.episodes.list.EpisodesViewModel

@Serializable
data class EpisodesKey(val characterId: Int) : NavKey

@Serializable
data class EpisodeDetailKey(val episodeId: Int) : NavKey

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
fun EntryProviderScope<NavKey>.episodesEntries(
    selectedEpisodeId: Int?,
    onEpisodeClick: (episodeId: Int) -> Unit,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    onBackClick: () -> Unit,
) {
    entry<EpisodesKey>(
        metadata = ListDetailSceneStrategy.listPane(
            sceneKey = EPISODES_SCENE_KEY,
            detailPlaceholder = { EpisodesDetailPlaceholder() },
        ),
    ) { key ->
        EpisodesRoute(
            selectedEpisodeId = selectedEpisodeId,
            onEpisodeClick = onEpisodeClick,
            onBackClick = onBackClick,
            viewModel = hiltViewModel<EpisodesViewModel, EpisodesViewModel.Factory>(
                creationCallback = { factory -> factory.create(key.characterId) },
            ),
        )
    }
    entry<EpisodeDetailKey>(
        metadata = ListDetailSceneStrategy.detailPane(sceneKey = EPISODES_SCENE_KEY),
    ) { key ->
        EpisodeDetailRoute(
            onCharacterClick = onCharacterClick,
            onBackClick = onBackClick,
            viewModel = hiltViewModel<EpisodeDetailViewModel, EpisodeDetailViewModel.Factory>(
                creationCallback = { factory -> factory.create(key.episodeId) },
            ),
        )
    }
}

// Own scene key per feature, otherwise the list-detail scene shows another feature's placeholder.
private const val EPISODES_SCENE_KEY = "episodes"
