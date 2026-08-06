package com.mcqquiz.app.presentation.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.mcqquiz.app.domain.model.AppTheme

@Composable
fun AppBackground(
    appTheme: AppTheme = AppTheme.PURPLE,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(appTheme)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.gradientTop,
                        palette.gradientMid,
                        palette.gradientBottom,
                    ),
                ),
            ),
    ) {
        content()
    }
}
