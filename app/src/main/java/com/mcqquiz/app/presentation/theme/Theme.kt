package com.mcqquiz.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Purple = Color(0xFF6750A4)
private val PurpleLight = Color(0xFFD0BCFF)
private val PurpleDark = Color(0xFF381E72)
private val Teal = Color(0xFF03DAC5)
private val Background = Color(0xFFFEF7FF)
private val Surface = Color(0xFFFFFFFF)
private val OnBackground = Color(0xFF1C1B1F)
private val CorrectGreen = Color(0xFF4CAF50)
private val WrongRed = Color(0xFFE53935)
private val StreakGold = Color(0xFFFFB300)

val CorrectAnswer = CorrectGreen
val WrongAnswer = WrongRed
val StreakBadge = StreakGold

private val LightColorScheme = lightColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    primaryContainer = PurpleLight,
    onPrimaryContainer = PurpleDark,
    secondary = Teal,
    onSecondary = Color.Black,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnBackground,
)

private val DarkColorScheme = darkColorScheme(
    primary = PurpleLight,
    onPrimary = PurpleDark,
    primaryContainer = Purple,
    onPrimaryContainer = PurpleLight,
    secondary = Teal,
    onSecondary = Color.Black,
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF2B2930),
    onSurface = Color(0xFFE6E1E5),
)

@Composable
fun McqQuizTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = McqTypography,
        content = content,
    )
}
