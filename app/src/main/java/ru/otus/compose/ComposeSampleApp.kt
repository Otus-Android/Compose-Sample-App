package ru.otus.compose

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation.BackNavigationBehavior
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ru.otus.compose.core.designsystem.animation.LocalSharedTransitionScope
import ru.otus.compose.core.designsystem.reveal.CircularReveal
import ru.otus.compose.core.designsystem.theme.ComposeSampleAppTheme
import ru.otus.compose.feature.characters.navigation.CharacterDetailKey
import ru.otus.compose.feature.characters.navigation.CharactersKey
import ru.otus.compose.feature.characters.navigation.charactersEntries
import ru.otus.compose.feature.episodes.navigation.EpisodeDetailKey
import ru.otus.compose.feature.episodes.navigation.EpisodesKey
import ru.otus.compose.feature.episodes.navigation.episodesEntries

@Composable
fun ComposeSampleApp(
    darkTheme: Boolean,
    // No current-theme argument: NavDisplay keeps entry content until the back stack changes,
    // so a lambda capturing the theme would go stale.
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(CharactersKey)

    CircularReveal(
        targetState = darkTheme,
        modifier = modifier,
        animationSpec = tween(durationMillis = 500),
    ) { isDarkTheme ->
        ComposeSampleAppTheme(darkTheme = isDarkTheme) {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppNavigation(
                    backStack = backStack,
                    onToggleTheme = onToggleTheme,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun AppNavigation(
    backStack: NavBackStack<NavKey>,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onBack: () -> Unit = { backStack.removeLastOrNull() }

    val topKey = backStack.lastOrNull()

    SharedTransitionLayout(modifier = modifier) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavDisplay(
                backStack = backStack,
                onBack = onBack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                sceneStrategies = listOf(
                    rememberListDetailSceneStrategy(
                        // Default pops until the layout changes, so in two-pane system Back closes the app.
                        backNavigationBehavior = BackNavigationBehavior.PopLatest,
                    ),
                ),
                sharedTransitionScope = this,
                entryProvider = entryProvider {
                    charactersEntries(
                        selectedCharacterId = (topKey as? CharacterDetailKey)?.id,
                        onCharacterClick = { id, imageUrl ->
                            backStack.navigateToDetailFromList(CharacterDetailKey(id, imageUrl))
                        },
                        onEpisodesClick = { characterId -> backStack.navigateTo(EpisodesKey(characterId)) },
                        onToggleTheme = onToggleTheme,
                        onBackClick = onBack,
                    )
                    episodesEntries(
                        selectedEpisodeId = (topKey as? EpisodeDetailKey)?.episodeId,
                        onEpisodeClick = { episodeId ->
                            backStack.navigateToDetailFromList(EpisodeDetailKey(episodeId))
                        },
                        onCharacterClick = { id, imageUrl -> backStack.navigateTo(CharacterDetailKey(id, imageUrl)) },
                        onBackClick = onBack,
                    )
                },
            )
        }
    }
}

// Keys must be unique on the back stack, so a key that is already there is moved to the top.
private fun NavBackStack<NavKey>.navigateTo(key: NavKey) {
    remove(key)
    add(key)
}

// Replaces the trailing detail keys, otherwise in two-pane Back walks through every clicked item.
private fun NavBackStack<NavKey>.navigateToDetailFromList(key: NavKey) {
    while (lastOrNull()?.isDetail() == true) {
        removeAt(lastIndex)
    }
    navigateTo(key)
}

private fun NavKey.isDetail(): Boolean = this is CharacterDetailKey || this is EpisodeDetailKey
