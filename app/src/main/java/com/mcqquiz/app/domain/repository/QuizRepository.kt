package com.mcqquiz.app.domain.repository

import com.mcqquiz.app.domain.model.Question

interface QuizRepository {
    suspend fun getQuestions(): Result<List<Question>>
}
