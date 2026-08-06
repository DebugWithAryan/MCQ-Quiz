package com.mcqquiz.app.domain.usecase

import com.mcqquiz.app.domain.model.Question
import com.mcqquiz.app.domain.repository.QuizRepository
import javax.inject.Inject

class GetQuestionsUseCase @Inject constructor(
    private val repository: QuizRepository,
) {
    suspend operator fun invoke(): Result<List<Question>> = repository.getQuestions()
}
