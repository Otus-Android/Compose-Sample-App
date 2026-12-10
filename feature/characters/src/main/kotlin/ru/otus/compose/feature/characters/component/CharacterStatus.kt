package ru.otus.compose.feature.characters.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.otus.compose.core.designsystem.theme.AppTheme
import ru.otus.compose.core.model.CharacterStatus
import ru.otus.compose.feature.characters.R

@Composable
internal fun CharacterStatusIndicator(
    status: CharacterStatus,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(8.dp)
            .background(color = status.color(), shape = CircleShape),
    )
}

@Composable
internal fun CharacterStatus.label(): String = stringResource(
    when (this) {
        CharacterStatus.Alive -> R.string.feature_characters_status_alive
        CharacterStatus.Dead -> R.string.feature_characters_status_dead
        CharacterStatus.Unknown -> R.string.feature_characters_status_unknown
    },
)

@Composable
private fun CharacterStatus.color(): Color = when (this) {
    CharacterStatus.Alive -> AppTheme.colors.success
    CharacterStatus.Dead -> AppTheme.colors.error
    CharacterStatus.Unknown -> AppTheme.colors.light
}
