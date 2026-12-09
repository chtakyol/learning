package com.cihatakyol.learning.feature.quiz.presentation.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cihatakyol.learning.core.result.AppError
import com.cihatakyol.learning.core.result.toAppError
import com.cihatakyol.learning.feature.quiz.domain.Question
import com.cihatakyol.learning.feature.quiz.domain.QuestionSet
import com.cihatakyol.learning.feature.quiz.domain.QuestionType
import com.cihatakyol.learning.feature.quiz.domain.QuizRepository
import com.cihatakyol.learning.ui.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class QuizSession(
    val questions: List<Question>,
    val index: Int,
    val selectedOptionIds: Set<String>,
    val checked: Boolean,
    val answerCorrect: Boolean?,
    val correctCount: Int,
    val finished: Boolean = false,
)

class QuizViewModel(
    private val topicId: String,
    private val lessonId: String,
    private val repository: QuizRepository,
) : ViewModel() {

    private val loading = MutableStateFlow(false)
    private val loadResult = MutableStateFlow<Result<QuestionSet>?>(null)
    private val session = MutableStateFlow<QuizSession?>(null)
    private var loadJob: Job? = null

    val uiState: StateFlow<QuizUiState> = combine(loading, loadResult, session) { isLoading, result, current ->
        when {
            isLoading -> QuizUiState.Loading
            result == null -> QuizUiState.Loading
            result.isFailure -> result.exceptionOrNull()!!.toQuizUiState()
            result.getOrNull()?.questions?.isEmpty() == true -> QuizUiState.Empty
            current == null -> QuizUiState.Loading
            current.finished -> QuizUiState.Results(
                correctCount = current.correctCount,
                total = current.questions.size,
            )

            else -> QuizUiState.InProgress(
                questions = current.questions,
                index = current.index,
                selectedOptionIds = current.selectedOptionIds,
                checked = current.checked,
                answerCorrect = current.answerCorrect,
                correctCount = current.correctCount,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuizUiState.Loading,
    )

    init {
        retry()
    }

    fun retry() {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            loading.value = true
            session.value = null

            val result = repository.getQuestions(topicId = topicId, lessonId = lessonId)
            session.value = result.getOrNull()
                ?.takeIf { it.questions.isNotEmpty() }
                ?.let { questionSet ->
                    QuizSession(
                        questions = questionSet.questions,
                        index = 0,
                        selectedOptionIds = emptySet(),
                        checked = false,
                        answerCorrect = null,
                        correctCount = 0,
                    )
                }
            loadResult.value = result
            loading.value = false
        }
    }

    fun selectOption(optionId: String) {
        val current = session.value ?: return
        if (current.finished || current.checked) return

        val question = current.questions[current.index]
        if (question.options.none { it.id == optionId }) return

        val selected = if (question.type == QuestionType.MultiSelect) {
            if (optionId in current.selectedOptionIds) {
                current.selectedOptionIds - optionId
            } else {
                current.selectedOptionIds + optionId
            }
        } else {
            setOf(optionId)
        }

        session.value = current.copy(selectedOptionIds = selected)
    }

    fun checkAnswer() {
        val current = session.value ?: return
        if (current.finished || current.checked || current.selectedOptionIds.isEmpty()) return

        val correct = isCorrect(current.questions[current.index], current.selectedOptionIds)
        session.value = current.copy(
            checked = true,
            answerCorrect = correct,
            correctCount = current.correctCount + if (correct) 1 else 0,
        )
    }

    fun next() {
        val current = session.value ?: return
        if (current.finished || !current.checked) return

        session.value = if (current.index == current.questions.lastIndex) {
            current.copy(finished = true)
        } else {
            current.copy(
                index = current.index + 1,
                selectedOptionIds = emptySet(),
                checked = false,
                answerCorrect = null,
            )
        }
    }

    private fun Throwable.toQuizUiState(): QuizUiState {
        val error = toAppError()
        return if (error is AppError.Http && error.code == 404) {
            QuizUiState.NotFound
        } else {
            QuizUiState.Error(error.toUserMessage())
        }
    }

    private fun isCorrect(question: Question, selectedOptionIds: Set<String>): Boolean {
        val correctIds = question.options.filter { it.isCorrect }.map { it.id }.toSet()
        return when (question.type) {
            QuestionType.MultiSelect -> correctIds.isNotEmpty() && selectedOptionIds == correctIds

            QuestionType.SingleChoice, QuestionType.TrueFalse -> {
                selectedOptionIds.size == 1 &&
                    question.options.firstOrNull { it.id == selectedOptionIds.first() }?.isCorrect == true
            }
        }
    }
}
