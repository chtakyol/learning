package com.cihatakyol.learning.feature.quiz.di

import com.cihatakyol.learning.feature.quiz.data.DefaultQuizRepository
import com.cihatakyol.learning.feature.quiz.data.QuizApi
import com.cihatakyol.learning.feature.quiz.domain.QuizRepository
import com.cihatakyol.learning.feature.quiz.presentation.quiz.QuizViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val quizModule = module {
    single { QuizApi(get()) }
    single<QuizRepository> { DefaultQuizRepository(api = get(), logger = get()) }
    viewModel { (topicId: String, lessonId: String) ->
        QuizViewModel(topicId = topicId, lessonId = lessonId, repository = get())
    }
}
