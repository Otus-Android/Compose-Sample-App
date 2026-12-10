package ru.otus.compose.feature.episodes.detail

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.otus.compose.core.designsystem.R as DesignSystemR
import ru.otus.compose.core.designsystem.theme.ComposeSampleAppTheme
import ru.otus.compose.core.testing.data.charactersTestData
import ru.otus.compose.core.testing.data.episodesTestData

@RunWith(AndroidJUnit4::class)
class EpisodeDetailScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val episode = episodesTestData.first()
    private val characters = charactersTestData.filter { it.id in episode.characterIds }

    @Test
    fun success_showsEpisodeNameAndCode() {
        setScreen(EpisodeDetailUiState.Success(episode = episode, characters = characters))

        composeTestRule.onNodeWithText(episode.name).assertIsDisplayed()
        composeTestRule.onNodeWithText(episode.code).assertIsDisplayed()
    }

    @Test
    fun success_characterClick_invokesCallbackWithIdAndImage() {
        var clicked: Pair<Int, String>? = null
        setScreen(
            uiState = EpisodeDetailUiState.Success(episode = episode, characters = characters),
            onCharacterClick = { id, imageUrl -> clicked = id to imageUrl },
        )

        val character = characters.first()
        composeTestRule.onNodeWithText(character.name).performClick()

        assertThat(clicked).isEqualTo(character.id to character.imageUrl)
    }

    @Test
    fun error_retryClick_invokesCallback() {
        var retryCount = 0
        setScreen(
            uiState = EpisodeDetailUiState.Error(IOException("Unable to resolve host")),
            onRetry = { retryCount++ },
        )

        composeTestRule
            .onNodeWithText(
                composeTestRule.activity.getString(DesignSystemR.string.core_designsystem_error_no_connection),
            )
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText(composeTestRule.activity.getString(DesignSystemR.string.core_designsystem_retry))
            .performClick()

        assertThat(retryCount).isEqualTo(1)
    }

    private fun setScreen(
        uiState: EpisodeDetailUiState,
        onCharacterClick: (id: Int, imageUrl: String) -> Unit = { _, _ -> },
        onRetry: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            ComposeSampleAppTheme {
                EpisodeDetailScreen(
                    uiState = uiState,
                    onCharacterClick = onCharacterClick,
                    onRetry = onRetry,
                    onBackClick = {},
                )
            }
        }
    }
}
