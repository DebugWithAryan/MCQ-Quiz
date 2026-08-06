package com.mcqquiz.app.presentation.quiz

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mcqquiz.app.presentation.quiz.components.CorrectFeedbackBanner
import com.mcqquiz.app.presentation.quiz.components.FeedbackBanner
import com.mcqquiz.app.presentation.quiz.components.OptionCard
import com.mcqquiz.app.presentation.quiz.components.OptionRevealState
import com.mcqquiz.app.presentation.quiz.components.QuestionTimerBar
import com.mcqquiz.app.presentation.quiz.components.QuizProgressHeader
import com.mcqquiz.app.presentation.quiz.components.QuizTimerBadge
import com.mcqquiz.app.presentation.quiz.components.StreakBadge
import com.mcqquiz.app.presentation.quiz.components.TimeoutFeedbackBanner
import com.mcqquiz.app.presentation.quiz.components.WrongFeedbackBanner
import com.mcqquiz.app.presentation.quiz.components.swipeRightToSkip
import com.mcqquiz.app.presentation.theme.Dimens
import com.mcqquiz.app.presentation.theme.StreakColors
import com.mcqquiz.app.presentation.theme.WrongAnswer
import kotlinx.coroutines.delay

private val OPTION_LABELS = listOf("A", "B", "C", "D")

@Composable
fun QuizScreen(
    onQuizFinished: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel(LocalContext.current as ComponentActivity),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is QuizUiState.Finished) {
            onQuizFinished()
        }
    }

    when (val state = uiState) {
        is QuizUiState.InProgress -> QuizContent(
            state = state,
            onOptionSelected = viewModel::selectOption,
            onSkip = viewModel::skipQuestion,
            onOpenSettings = onOpenSettings,
        )
        QuizUiState.Loading -> Unit
        is QuizUiState.Error -> ErrorContent(message = state.message, onRetry = viewModel::loadQuestions)
        is QuizUiState.Finished -> Unit
    }
}

@Composable
private fun QuizContent(
    state: QuizUiState.InProgress,
    onOptionSelected: (Int) -> Unit,
    onSkip: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val interactionLocked = state.isAnswerRevealed
    val streakColors = StreakColors

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .swipeRightToSkip(
                enabled = !interactionLocked,
                onSwipe = onSkip,
            ),
        containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0f),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.screenHorizontal)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(Dimens.screenVertical))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(Dimens.topBarIconSize)
                        .semantics { contentDescription = "Open settings" },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            QuizProgressHeader(
                currentQuestion = state.questionNumber,
                totalQuestions = state.totalQuestions,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StreakBadge(
                    currentStreak = state.currentStreak,
                    isActive = state.isStreakActive,
                    streakBroken = state.streakBroken,
                )

                Column(horizontalAlignment = Alignment.End) {
                    if (state.showTotalTimer) {
                        QuizTimerBadge(totalElapsedSeconds = state.totalElapsedSeconds)
                    }
                    if (state.showTotalTimer && state.isQuestionTimerActive) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    if (state.isQuestionTimerActive) {
                        Text(
                            text = "${state.questionTimeLimitSeconds}s per question",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (!state.isQuestionTimerActive) {
                        Text(
                            text = "No time limit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = state.streakBroken && state.isAnswerRevealed && !state.timedOut,
                enter = fadeIn(tween(300)) + slideInVertically { it / 2 },
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    FeedbackBanner(
                        text = "Streak lost!",
                        color = WrongAnswer,
                        icon = Icons.Default.Error,
                    )
                }
            }

            AnimatedVisibility(
                visible = state.isStreakActive && state.isAnswerRevealed && !state.streakBroken,
                enter = fadeIn(tween(300)) + slideInVertically { it / 2 },
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    FeedbackBanner(
                        text = "You're on fire!",
                        color = streakColors.active,
                        icon = Icons.Default.Whatshot,
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimens.sectionSpacing))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.cardRadius),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                    AnimatedContent(
                        targetState = state.currentIndex,
                        transitionSpec = {
                            slideInHorizontally { it / 4 } + fadeIn(tween(350)) togetherWith
                                slideOutHorizontally { -it / 4 } + fadeOut(tween(250))
                        },
                        label = "questionTransition",
                    ) {
                        QuestionPage(
                            state = state,
                            onOptionSelected = onOptionSelected,
                            interactionLocked = interactionLocked,
                        )
                    }
                }
            }

            if (!interactionLocked) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 4.dp),
                    )
                    Text(
                        text = "Swipe right to skip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onSkip,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.buttonHeight)
                    .semantics { contentDescription = "Skip question" },
                enabled = !interactionLocked,
                shape = RoundedCornerShape(Dimens.optionRadius),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(
                    text = "Skip Question",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(Dimens.screenVertical))
        }
    }
}

@Composable
private fun QuestionPage(
    state: QuizUiState.InProgress,
    onOptionSelected: (Int) -> Unit,
    interactionLocked: Boolean,
) {
    val question = state.currentQuestion
    val optionEntrances = remember(state.currentIndex) {
        List(question.options.size) { Animatable(0f) }
    }

    LaunchedEffect(state.currentIndex) {
        optionEntrances.forEach { it.snapTo(0f) }
        optionEntrances.forEachIndexed { index, anim ->
            delay(index * 70L)
            anim.animateTo(1f, tween(350))
        }
    }

    Column {
        if (!interactionLocked && state.isQuestionTimerActive) {
            QuestionTimerBar(
                remainingSeconds = state.questionTimeRemaining,
                progress = 1f - state.questionTimeProgress,
                isTimeLow = state.isQuestionTimeLow,
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        Text(
            text = question.text,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics {
                contentDescription = "Question: ${question.text}"
            },
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)) {
            question.options.forEachIndexed { index, option ->
                OptionCard(
                    label = OPTION_LABELS.getOrElse(index) { "${index + 1}" },
                    text = option,
                    revealState = resolveRevealState(
                        optionIndex = index,
                        state = state,
                        correctIndex = question.correctOptionIndex,
                    ),
                    onClick = { onOptionSelected(index) },
                    enabled = !interactionLocked,
                    entranceProgress = optionEntrances.getOrNull(index)?.value ?: 1f,
                )
            }
        }

        AnimatedVisibility(
            visible = state.isAnswerRevealed,
            enter = fadeIn(tween(350)) + slideInVertically { it / 3 },
        ) {
            Column(modifier = Modifier.padding(top = 18.dp)) {
                val isCorrect = state.selectedOptionIndex == question.correctOptionIndex
                val correctLabel = OPTION_LABELS.getOrElse(question.correctOptionIndex) {
                    "${question.correctOptionIndex + 1}"
                }
                when {
                    state.timedOut -> TimeoutFeedbackBanner(
                        text = "Time's up! — the right answer is $correctLabel",
                    )
                    isCorrect -> CorrectFeedbackBanner(text = "Correct!")
                    else -> WrongFeedbackBanner(
                        text = "Incorrect — the right answer is $correctLabel",
                    )
                }
            }
        }
    }
}

private fun resolveRevealState(
    optionIndex: Int,
    state: QuizUiState.InProgress,
    correctIndex: Int,
): OptionRevealState {
    if (!state.isAnswerRevealed) return OptionRevealState.Default

    return when {
        optionIndex == correctIndex -> OptionRevealState.Correct
        optionIndex == state.selectedOptionIndex -> OptionRevealState.Wrong
        else -> OptionRevealState.Dimmed
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedButton(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.buttonHeight),
            shape = RoundedCornerShape(Dimens.optionRadius),
        ) {
            Text(text = "Retry")
        }
    }
}
