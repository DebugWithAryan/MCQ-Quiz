package com.mcqquiz.app.data.remote

import com.mcqquiz.app.data.remote.dto.QuestionDto
import retrofit2.http.GET
import retrofit2.http.Url

interface QuizApiService {
    @GET
    suspend fun fetchQuestions(@Url url: String): List<QuestionDto>
}
