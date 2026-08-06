package com.mcqquiz.app.presentation.quiz

import com.mcqquiz.app.domain.model.Question

const val STREAK_MILESTONE = 3

sealed interface QuizUiState {
    data object Loading : QuizUiState

    data class Error(val message: String) : QuizUiState

    data class InProgress(
        val questions: List<Question>,
        val currentIndex: Int,
        val selectedOptionIndex: Int? = null,
        val isAnswerRevealed: Boolean = false,
        val correctCount: Int = 0,
        val skippedCount: Int = 0,
        val currentStreak: Int = 0,
        val longestStreak: Int = 0,
        val streakBroken: Boolean = false,
        val answers: List<QuestionAnswer> = emptyList(),
        val totalElapsedSeconds: Int = 0,
        val questionElapsedSeconds: Int = 0,
        val questionTimeLimitSeconds: Int = 30,
        val timedOut: Boolean = false,
        val showTotalTimer: Boolean = true,
        val isQuestionTimerActive: Boolean = true,
    ) : QuizUiState {
        val currentQuestion: Question get() = questions[currentIndex]
        val totalQuestions: Int get() = questions.size
        val questionNumber: Int get() = currentIndex + 1
        val isStreakActive: Boolean get() = currentStreak >= STREAK_MILESTONE
        val questionTimeRemaining: Int
            get() = (questionTimeLimitSeconds - questionElapsedSeconds).coerceAtLeast(0)
        val questionTimeProgress: Float
            get() = if (questionTimeLimitSeconds > 0) {
                questionElapsedSeconds.toFloat() / questionTimeLimitSeconds.toFloat()
            } else {
                0f
            }
        val isQuestionTimeLow: Boolean get() = questionTimeRemaining <= 10 && !isAnswerRevealed
    }

    data class Finished(
        val correctCount: Int,
        val totalQuestions: Int,
        val skippedCount: Int,
        val longestStreak: Int,
        val totalElapsedSeconds: Int,
        val answers: List<QuestionAnswer>,
    ) : QuizUiState
}
