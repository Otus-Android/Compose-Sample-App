package ru.otus.compose.feature.characters.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import ru.otus.compose.feature.characters.detail.CharacterDetailRoute
import ru.otus.compose.feature.characters.detail.CharacterDetailViewModel
import ru.otus.compose.feature.characters.list.CharactersDetailPlaceholder
import ru.otus.compose.feature.characters.list.CharactersRoute

@Serializable
data object CharactersKey : NavKey

@Serializable
data class CharacterDetailKey(val id: Int, val imageUrl: String) : NavKey

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
fun EntryProviderScope<NavKey>.charactersEntries(
    selectedCharacterId: Int?,
    onCharacterClick: (id: Int, imageUrl: String) -> Unit,
    onEpisodesClick: (characterId: Int) -> Unit,
    onToggleTheme: () -> Unit,
    onBackClick: () -> Unit,
) {
    entry<CharactersKey>(
        metadata = ListDetailSceneStrategy.listPane(
            sceneKey = CHARACTERS_SCENE_KEY,
            detailPlaceholder = { CharactersDetailPlaceholder() },
        ),
    ) {
        CharactersRoute(
            selectedCharacterId = selectedCharacterId,
            onCharacterClick = onCharacterClick,
            onToggleTheme = onToggleTheme,
        )
    }
    entry<CharacterDetailKey>(
        metadata = ListDetailSceneStrategy.detailPane(sceneKey = CHARACTERS_SCENE_KEY),
    ) { key ->
        CharacterDetailRoute(
            characterId = key.id,
            imageUrl = key.imageUrl,
            onEpisodesClick = onEpisodesClick,
            onBackClick = onBackClick,
            viewModel = hiltViewModel<CharacterDetailViewModel, CharacterDetailViewModel.Factory>(
                creationCallback = { factory -> factory.create(key.id) },
            ),
        )
    }
}

// Own scene key per feature, otherwise the list-detail scene shows another feature's placeholder.
private const val CHARACTERS_SCENE_KEY = "characters"
