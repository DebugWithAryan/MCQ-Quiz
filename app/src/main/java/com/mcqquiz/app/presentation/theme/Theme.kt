package com.mcqquiz.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.mcqquiz.app.domain.model.AppTheme

val LocalThemePalette = staticCompositionLocalOf { paletteFor(AppTheme.PURPLE) }

val CorrectAnswer: Color
    @Composable get() = LocalThemePalette.current.correct

val WrongAnswer: Color
    @Composable get() = LocalThemePalette.current.wrong

val StreakColors: StreakPalette
    @Composable get() = LocalThemePalette.current.streak

@Deprecated("Use StreakColors.active", ReplaceWith("StreakColors.active"))
val StreakBadge: Color
    @Composable get() = LocalThemePalette.current.streak.active

@Composable
fun McqQuizTheme(
    appTheme: AppTheme = AppTheme.PURPLE,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(appTheme)
    CompositionLocalProvider(LocalThemePalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = McqTypography,
            content = content,
        )
    }
}
