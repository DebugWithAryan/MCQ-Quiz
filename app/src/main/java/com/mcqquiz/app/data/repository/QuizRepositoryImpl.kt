package com.mcqquiz.app.data.repository

import com.mcqquiz.app.BuildConfig
import com.mcqquiz.app.data.mapper.toDomain
import com.mcqquiz.app.data.remote.QuizApiService
import com.mcqquiz.app.domain.model.Question
import com.mcqquiz.app.domain.repository.QuizRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepositoryImpl @Inject constructor(
    private val apiService: QuizApiService,
) : QuizRepository {

    override suspend fun getQuestions(): Result<List<Question>> = runCatching {
        apiService.fetchQuestions(BuildConfig.QUESTIONS_URL).toDomain()
    }
}
