package ru.otus.compose.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object AppColors {
    val primary = Color(0xFF3366FF)
    val background = Color(0xFFE7E7E7)
    val backgroundReverse = Color(0xFF141414)
    val onPrimaryReverse = Color(0xFFFFFFFF)
    val toolbar = Color(0xFFB0BEC5)
    val toolbarReverse = Color(0xFF1C2833)
    val card = Color(0xFFFFFFFF)
    val cardReverse = Color(0xFF252525)
    val text = Color(0xFF111111)
    val textSecondary = Color(0xFF333333)
    val textReverse = Color(0xFFEEEEEE)
    val textReverseSecondary = Color(0xFFCCCCCC)
    val success = Color(0xFF00E096)
    val error = Color(0xFFFF3D31)
    val light = Color(0xFFCCCCCC)
    val dark = Color(0xFF1E1E1E)
}

interface ColorPalette {
    val toolbar: Color
    val card: Color
    val success: Color
    val error: Color
    val light: Color

    val materialColors: ColorScheme
}

fun lightColorPalette(): ColorPalette = object : ColorPalette {
    override val toolbar: Color = AppColors.toolbar
    override val card: Color = AppColors.card
    override val success: Color = AppColors.success
    override val error: Color = AppColors.error
    override val light: Color = AppColors.light

    override val materialColors: ColorScheme = lightColorScheme(
        primary = AppColors.primary,
        background = AppColors.background,
        onBackground = AppColors.text,
        surface = AppColors.background,
        onSurface = AppColors.text,
        surfaceContainer = AppColors.card,
        surfaceVariant = AppColors.light,
        onSurfaceVariant = AppColors.textSecondary,
        error = AppColors.error,
    )
}

fun darkColorPalette(): ColorPalette = object : ColorPalette {
    override val toolbar: Color = AppColors.toolbarReverse
    override val card: Color = AppColors.cardReverse
    override val success: Color = AppColors.success
    override val error: Color = AppColors.error
    override val light: Color = AppColors.light

    override val materialColors: ColorScheme = darkColorScheme(
        primary = AppColors.primary,
        onPrimary = AppColors.onPrimaryReverse,
        background = AppColors.backgroundReverse,
        onBackground = AppColors.textReverse,
        surface = AppColors.backgroundReverse,
        onSurface = AppColors.textReverse,
        surfaceContainer = AppColors.cardReverse,
        surfaceVariant = AppColors.dark,
        onSurfaceVariant = AppColors.textReverseSecondary,
        error = AppColors.error,
    )
}
