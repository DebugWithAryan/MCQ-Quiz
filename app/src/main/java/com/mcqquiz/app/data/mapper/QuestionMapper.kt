package com.mcqquiz.app.data.mapper

import com.mcqquiz.app.data.remote.dto.QuestionDto
import com.mcqquiz.app.domain.model.Question

fun QuestionDto.toDomain(): Question = Question(
    id = id,
    text = question,
    options = options,
    correctOptionIndex = correctOptionIndex,
)

fun List<QuestionDto>.toDomain(): List<Question> = map { it.toDomain() }
