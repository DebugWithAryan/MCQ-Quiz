package com.mcqquiz.app.presentation.results.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.mcqquiz.app.presentation.theme.CorrectAnswer

@Composable
fun ScoreRing(
    correct: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val targetProgress = if (total > 0) correct.toFloat() / total.toFloat() else 0f
    val animatedProgress = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.85f) }

    LaunchedEffect(correct, total) {
        animatedProgress.snapTo(0f)
        ringScale.snapTo(0.85f)
        ringScale.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        animatedProgress.animateTo(
            targetValue = targetProgress,
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        )
    }

    val percent = (animatedProgress.value * 100).toInt()

    Box(
        modifier = modifier
            .size(180.dp)
            .scale(ringScale.value),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { 1f },
            modifier = Modifier.size(180.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            strokeWidth = 14.dp,
            strokeCap = StrokeCap.Round,
        )
        CircularProgressIndicator(
            progress = { animatedProgress.value },
            modifier = Modifier.size(180.dp),
            color = CorrectAnswer,
            strokeWidth = 14.dp,
            strokeCap = StrokeCap.Round,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$correct/$total",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
