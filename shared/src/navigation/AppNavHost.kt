package com.cihatakyol.learning.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.cihatakyol.learning.feature.topics.presentation.catalog.TopicsScreen
import com.cihatakyol.learning.feature.topics.presentation.detail.TopicDetailScreen
import com.cihatakyol.learning.feature.quiz.presentation.quiz.QuizScreen
import com.cihatakyol.learning.feature.topics.presentation.lesson.LessonDetailScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = TopicsRoute,
        modifier = modifier,
    ) {
        composable<TopicsRoute> {
            TopicsScreen(
                onTopicClick = { topicId ->
                    navController.navigate(TopicDetailRoute(topicId))
                },
            )
        }
        composable<TopicDetailRoute> { entry ->
            val route = entry.toRoute<TopicDetailRoute>()
            TopicDetailScreen(
                topicId = route.topicId,
                onBack = { navController.popBackStack() },
                onLessonClick = { lessonId ->
                    navController.navigate(LessonDetailRoute(lessonId))
                },
            )
        }
        composable<LessonDetailRoute> { entry ->
            val route = entry.toRoute<LessonDetailRoute>()
            LessonDetailScreen(
                lessonId = route.lessonId,
                onBack = { navController.popBackStack() },
                onStartQuiz = { topicId, lessonId ->
                    navController.navigate(QuizRoute(topicId = topicId, lessonId = lessonId))
                },
            )
        }
        composable<QuizRoute> { entry ->
            val route = entry.toRoute<QuizRoute>()
            QuizScreen(
                topicId = route.topicId,
                lessonId = route.lessonId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
