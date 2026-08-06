package com.mcqquiz.app.presentation.quiz

data class QuestionAnswer(
    val questionId: Int,
    val selectedOptionIndex: Int?,
    val isCorrect: Boolean,
    val wasSkipped: Boolean,
)
