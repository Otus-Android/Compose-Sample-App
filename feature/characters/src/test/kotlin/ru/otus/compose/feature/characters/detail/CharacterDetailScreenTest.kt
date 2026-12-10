package ru.otus.compose.feature.characters.detail

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import java.io.IOException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.otus.compose.core.designsystem.R as DesignSystemR
import ru.otus.compose.core.designsystem.theme.ComposeSampleAppTheme
import ru.otus.compose.core.testing.data.charactersTestData
import ru.otus.compose.feature.characters.R

@RunWith(AndroidJUnit4::class)
class CharacterDetailScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val character = charactersTestData.first()

    @Test
    fun success_showsCharacterInfo() {
        setScreen(CharacterDetailUiState.Success(character))

        composeTestRule.onAllNodesWithText(character.name).assertCountEquals(2)
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.feature_characters_status_alive))
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(character.originName).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun success_episodesButtonClick_invokesCallbackWithCharacterId() {
        var clickedCharacterId: Int? = null
        setScreen(
            uiState = CharacterDetailUiState.Success(character),
            onEpisodesClick = { clickedCharacterId = it },
        )

        val buttonText = composeTestRule.activity.getString(
            R.string.feature_characters_detail_episodes,
            character.episodeIds.size,
        )
        composeTestRule.onNodeWithText(buttonText).performScrollTo().performClick()

        assertThat(clickedCharacterId).isEqualTo(character.id)
    }

    @Test
    fun error_showsMessageAndRetryInvokesCallback() {
        var retryCount = 0
        setScreen(
            uiState = CharacterDetailUiState.Error(IOException("Unable to resolve host")),
            onRetry = { retryCount++ },
        )

        composeTestRule
            .onNodeWithText(
                composeTestRule.activity.getString(DesignSystemR.string.core_designsystem_error_no_connection),
            )
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Unable to resolve host").assertDoesNotExist()
        composeTestRule.onNodeWithText(retryLabel()).performScrollTo().performClick()

        assertThat(retryCount).isEqualTo(1)
    }

    private fun setScreen(
        uiState: CharacterDetailUiState,
        onEpisodesClick: (Int) -> Unit = {},
        onRetry: () -> Unit = {},
    ) {
        composeTestRule.setContent {
            ComposeSampleAppTheme {
                CharacterDetailScreen(
                    uiState = uiState,
                    characterId = character.id,
                    imageUrl = character.imageUrl,
                    onEpisodesClick = onEpisodesClick,
                    onRetry = onRetry,
                    onBackClick = {},
                )
            }
        }
    }

    private fun retryLabel(): String =
        composeTestRule.activity.getString(DesignSystemR.string.core_designsystem_retry)
}
