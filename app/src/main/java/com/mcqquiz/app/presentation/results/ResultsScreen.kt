package com.mcqquiz.app.presentation.results

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mcqquiz.app.presentation.quiz.formatTimerSeconds
import com.mcqquiz.app.presentation.quiz.QuizUiState
import com.mcqquiz.app.presentation.results.components.ResultStatCard
import com.mcqquiz.app.presentation.results.components.ScoreRing
import com.mcqquiz.app.presentation.theme.Dimens
import com.mcqquiz.app.presentation.theme.StreakColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    state: QuizUiState.Finished,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val contentAlpha = remember { Animatable(0f) }
    val slideUp = remember { Animatable(40f) }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(700))
        slideUp.animateTo(0f, tween(700))
    }

    val scorePercent = if (state.totalQuestions > 0) {
        (state.correctCount * 100) / state.totalQuestions
    } else {
        0
    }

    val streakColors = StreakColors

    val headline = when {
        scorePercent >= 80 -> "Excellent work!"
        scorePercent >= 60 -> "Good job!"
        scorePercent >= 40 -> "Keep practicing!"
        else -> "Better luck next time!"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f),
        topBar = {
            TopAppBar(
                title = { Text("Results") },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.semantics { contentDescription = "Open settings" },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f),
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(
                    horizontal = Dimens.screenHorizontal,
                    vertical = Dimens.screenVertical,
                )
                .alpha(contentAlpha.value)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Quiz Complete",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(Dimens.sectionSpacing))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.cardRadius),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ScoreRing(
                        correct = state.correctCount,
                        total = state.totalQuestions,
                        modifier = Modifier.semantics {
                            contentDescription =
                                "Score ${state.correctCount} out of ${state.totalQuestions}, $scorePercent percent"
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing),
            ) {
                ResultStatCard(
                    icon = Icons.Default.Star,
                    label = "Correct",
                    value = "${state.correctCount}/${state.totalQuestions}",
                    modifier = Modifier.weight(1f),
                    animationDelayMs = 200,
                )
                ResultStatCard(
                    icon = Icons.Default.LocalFireDepartment,
                    label = "Best Streak",
                    value = "${state.longestStreak}",
                    modifier = Modifier.weight(1f),
                    animationDelayMs = 350,
                    iconBackgroundColor = streakColors.container,
                    iconTint = streakColors.active,
                )
            }

            if (state.skippedCount > 0) {
                Spacer(modifier = Modifier.height(Dimens.itemSpacing))
                ResultStatCard(
                    icon = Icons.Default.SkipNext,
                    label = "Skipped",
                    value = "${state.skippedCount}",
                    modifier = Modifier.fillMaxWidth(),
                    animationDelayMs = 500,
                )
            }

            ResultStatCard(
                icon = Icons.Default.Timer,
                label = "Total Time",
                value = formatTimerSeconds(state.totalElapsedSeconds),
                modifier = Modifier.fillMaxWidth(),
                animationDelayMs = 650,
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.buttonHeight)
                    .semantics { contentDescription = "Restart quiz" },
                shape = RoundedCornerShape(Dimens.optionRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            ) {
                Text(
                    text = "Restart Quiz",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
