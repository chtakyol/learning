package com.cihatakyol.learning.feature.quiz.presentation.quiz

import androidx.lifecycle.viewModelScope
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.AppException
import com.cihatakyol.learning.feature.quiz.FakeQuizRepository
import com.cihatakyol.learning.feature.quiz.sampleMultiSelectQuestion
import com.cihatakyol.learning.feature.quiz.sampleQuestionSet
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val viewModels = mutableListOf<QuizViewModel>()

    private fun viewModelTest(block: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            block()
        } finally {
            viewModels.forEach { it.viewModelScope.cancel() }
            viewModels.clear()
            backgroundScope.cancel()
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.createViewModel(
        topicId: String = "topic-1",
        lessonId: String = "lesson-1",
        repository: FakeQuizRepository = FakeQuizRepository(),
    ): QuizViewModel {
        val viewModel = QuizViewModel(
            topicId = topicId,
            lessonId = lessonId,
            repository = repository,
        )
        viewModels += viewModel
        backgroundScope.launch { viewModel.uiState.collect {} }
        return viewModel
    }

    private fun TestScope.loadedViewModel(
        repository: FakeQuizRepository = FakeQuizRepository(),
    ): QuizViewModel {
        val viewModel = createViewModel(repository = repository)
        advanceUntilIdle()
        return viewModel
    }

    private fun TestScope.uiState(viewModel: QuizViewModel): QuizUiState {
        runCurrent()
        return viewModel.uiState.value
    }

    private fun TestScope.inProgress(viewModel: QuizViewModel): QuizUiState.InProgress =
        assertIs<QuizUiState.InProgress>(uiState(viewModel))

    @Test
    fun startsInLoadingAndRequestsTheSelectedLesson() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeQuizRepository().apply {
            onGetQuestions = { gate.await() }
        }
        val viewModel = createViewModel(topicId = "topic-42", lessonId = "lesson-42", repository = repository)

        try {
            assertEquals(QuizUiState.Loading, uiState(viewModel))
            runCurrent()
            assertEquals("topic-42", repository.lastRequestedTopicId)
            assertEquals("lesson-42", repository.lastRequestedLessonId)
            gate.complete(Unit)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun successfulLoadStartsAtTheFirstQuestion() = viewModelTest {
        val viewModel = loadedViewModel()

        val state = inProgress(viewModel)
        assertEquals(0, state.index)
        assertEquals("q1", state.currentQuestion.id)
        assertEquals(emptySet(), state.selectedOptionIds)
        assertFalse(state.checked)
        assertNull(state.answerCorrect)
        assertEquals(0, state.correctCount)
    }

    @Test
    fun emptySetPublishesEmpty() = viewModelTest {
        val viewModel = loadedViewModel(
            FakeQuizRepository(Result.success(sampleQuestionSet(questions = emptyList()))),
        )

        assertEquals(QuizUiState.Empty, uiState(viewModel))
    }

    @Test
    fun http404PublishesNotFound() = viewModelTest {
        val viewModel = loadedViewModel(
            FakeQuizRepository(Result.failure(AppException(AppError.Http(404)))),
        )

        assertEquals(QuizUiState.NotFound, uiState(viewModel))
    }

    @Test
    fun networkFailurePublishesError() = viewModelTest {
        val viewModel = loadedViewModel(
            FakeQuizRepository(Result.failure(AppException(AppError.Network()))),
        )

        assertEquals(QuizUiState.Error("Can't reach the server."), uiState(viewModel))
    }

    @Test
    fun retryReloadsAndStartsOver() = viewModelTest {
        val repository = FakeQuizRepository(Result.failure(AppException(AppError.Network())))
        val viewModel = loadedViewModel(repository)
        assertEquals(1, repository.getQuestionsCalls)

        repository.questionSetResult = Result.success(sampleQuestionSet())
        viewModel.retry()
        advanceUntilIdle()

        assertEquals(2, repository.getQuestionsCalls)
        assertEquals("q1", inProgress(viewModel).currentQuestion.id)
    }

    @Test
    fun retryWhileLoadingDoesNotStartAnotherRequest() = viewModelTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeQuizRepository().apply {
            onGetQuestions = { gate.await() }
        }
        val viewModel = createViewModel(repository = repository)

        try {
            runCurrent()
            assertEquals(1, repository.getQuestionsCalls)

            viewModel.retry()
            viewModel.retry()
            runCurrent()

            assertEquals(1, repository.getQuestionsCalls)
            gate.complete(Unit)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun singleChoiceSelectionReplacesThePreviousOption() = viewModelTest {
        val viewModel = loadedViewModel()

        viewModel.selectOption("q1-a")
        assertEquals(setOf("q1-a"), inProgress(viewModel).selectedOptionIds)

        viewModel.selectOption("q1-b")
        assertEquals(setOf("q1-b"), inProgress(viewModel).selectedOptionIds)
    }

    @Test
    fun multiSelectTogglesOptions() = viewModelTest {
        val viewModel = loadedViewModel(
            FakeQuizRepository(Result.success(sampleQuestionSet(questions = listOf(sampleMultiSelectQuestion())))),
        )

        viewModel.selectOption("q3-a")
        viewModel.selectOption("q3-b")
        assertEquals(setOf("q3-a", "q3-b"), inProgress(viewModel).selectedOptionIds)

        viewModel.selectOption("q3-a")
        assertEquals(setOf("q3-b"), inProgress(viewModel).selectedOptionIds)
    }

    @Test
    fun checkingRequiresASelectionAndLocksTheAnswer() = viewModelTest {
        val viewModel = loadedViewModel()

        viewModel.checkAnswer()
        assertFalse(inProgress(viewModel).checked)

        viewModel.selectOption("q1-a")
        viewModel.checkAnswer()
        assertTrue(inProgress(viewModel).checked)
        assertTrue(inProgress(viewModel).answerCorrect == true)

        viewModel.selectOption("q1-b")
        assertEquals(setOf("q1-a"), inProgress(viewModel).selectedOptionIds)
    }

    @Test
    fun multiSelectRequiresAnExactMatch() = viewModelTest {
        val viewModel = loadedViewModel(
            FakeQuizRepository(Result.success(sampleQuestionSet(questions = listOf(sampleMultiSelectQuestion())))),
        )

        viewModel.selectOption("q3-a")
        viewModel.selectOption("q3-b")
        viewModel.checkAnswer()
        assertEquals(false, inProgress(viewModel).answerCorrect)

        val exact = loadedViewModel(
            FakeQuizRepository(Result.success(sampleQuestionSet(questions = listOf(sampleMultiSelectQuestion())))),
        )
        exact.selectOption("q3-a")
        exact.selectOption("q3-b")
        exact.selectOption("q3-d")
        exact.checkAnswer()
        assertEquals(true, inProgress(exact).answerCorrect)
    }

    @Test
    fun nextClearsTheAnswerAndAdvances() = viewModelTest {
        val viewModel = loadedViewModel()

        viewModel.selectOption("q1-a")
        viewModel.checkAnswer()
        viewModel.next()

        val state = inProgress(viewModel)
        assertEquals(1, state.index)
        assertEquals(emptySet(), state.selectedOptionIds)
        assertFalse(state.checked)
        assertNull(state.answerCorrect)
        assertEquals(1, state.correctCount)
    }

    @Test
    fun finalAnswerPublishesTheScore() = viewModelTest {
        val viewModel = loadedViewModel()

        viewModel.selectOption("q1-a")
        viewModel.checkAnswer()
        viewModel.next()

        viewModel.selectOption("q2-a")
        viewModel.checkAnswer()
        viewModel.next()

        viewModel.selectOption("q3-a")
        viewModel.selectOption("q3-b")
        viewModel.checkAnswer()
        viewModel.next()

        assertEquals(QuizUiState.Results(correctCount = 2, total = 3), uiState(viewModel))
    }

    @Test
    fun nextBeforeCheckingDoesNothing() = viewModelTest {
        val viewModel = loadedViewModel()

        viewModel.next()

        assertEquals(0, inProgress(viewModel).index)
        assertFalse(inProgress(viewModel).checked)
    }
}
