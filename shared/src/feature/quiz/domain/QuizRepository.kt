package com.cihatakyol.learning.feature.quiz.domain

interface QuizRepository {
    suspend fun getQuestions(topicId: String, lessonId: String): Result<QuestionSet>
}
