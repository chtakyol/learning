package com.cihatakyol.learning.feature.quiz.presentation.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cihatakyol.learning.feature.quiz.presentation.quiz.components.QuestionCode
import com.cihatakyol.learning.feature.quiz.presentation.quiz.components.QuizOptionRow
import com.cihatakyol.learning.ui.components.BackButton
import com.cihatakyol.learning.ui.components.StatusState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun QuizScreen(
    topicId: String,
    lessonId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = koinViewModel(parameters = { parametersOf(topicId, lessonId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    QuizContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onSelectOption = viewModel::selectOption,
        onCheck = viewModel::checkAnswer,
        onNext = viewModel::next,
        modifier = modifier,
    )
}

@Composable
internal fun QuizContent(
    state: QuizUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectOption: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        QuizUiState.Loading -> StatusState(onBack = onBack, modifier = modifier) {
            CircularProgressIndicator()
        }

        QuizUiState.Empty -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "No questions yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "This lesson has no quiz questions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onBack) {
                Text("Back to lesson")
            }
        }

        QuizUiState.NotFound -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "Quiz not found",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "This lesson's questions may have been removed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onBack) {
                Text("Back to lesson")
            }
        }

        is QuizUiState.Error -> StatusState(onBack = onBack, modifier = modifier) {
            Text(
                text = "Couldn't load the quiz",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }

        is QuizUiState.InProgress -> QuizInProgress(
            state = state,
            onBack = onBack,
            onSelectOption = onSelectOption,
            onCheck = onCheck,
            onNext = onNext,
            modifier = modifier,
        )

        is QuizUiState.Results -> QuizResults(
            state = state,
            onBack = onBack,
            modifier = modifier,
        )
    }
}

@Composable
private fun QuizInProgress(
    state: QuizUiState.InProgress,
    onBack: () -> Unit,
    onSelectOption: (String) -> Unit,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val question = state.currentQuestion
    val questionNumber = state.index + 1
    val isLast = state.index == state.questions.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                QuizHeader(
                    questionNumber = questionNumber,
                    total = state.questions.size,
                    onBack = onBack,
                )
            }

            item(key = "prompt") {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { heading() },
                )
            }

            question.codeText?.takeIf { it.isNotBlank() }?.let { code ->
                item(key = "code") {
                    QuestionCode(code = code, language = question.codeLanguage)
                }
            }

            itemsIndexed(
                items = question.options,
                key = { _, option -> option.id },
            ) { _, option ->
                QuizOptionRow(
                    option = option,
                    type = question.type,
                    selected = option.id in state.selectedOptionIds,
                    checked = state.checked,
                    onClick = { onSelectOption(option.id) },
                )
            }

            if (state.checked) {
                item(key = "feedback") {
                    QuizFeedback(
                        correct = state.answerCorrect == true,
                        explanation = question.explanation,
                    )
                }
            }
        }

        QuizActionBar(
            checked = state.checked,
            hasSelection = state.selectedOptionIds.isNotEmpty(),
            isLast = isLast,
            onCheck = onCheck,
            onNext = onNext,
        )
    }
}

@Composable
private fun QuizHeader(
    questionNumber: Int,
    total: Int,
    onBack: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Question $questionNumber of $total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LinearProgressIndicator(
            progress = { questionNumber / total.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
        )
    }
}

@Composable
private fun QuizFeedback(
    correct: Boolean,
    explanation: String?,
) {
    val color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = if (correct) "Correct" else "Not quite",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
        explanation?.takeIf { it.isNotBlank() }?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuizActionBar(
    checked: Boolean,
    hasSelection: Boolean,
    isLast: Boolean,
    onCheck: () -> Unit,
    onNext: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Button(
            onClick = if (checked) onNext else onCheck,
            enabled = checked || hasSelection,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(text = quizActionLabel(checked = checked, isLast = isLast))
        }
    }
}

@Composable
private fun QuizResults(
    state: QuizUiState.Results,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .safeContentPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Quiz complete",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${state.correctCount} / ${state.total}",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "correct answers",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onBack) {
                Text("Back to lesson")
            }
        }
    }
}

internal fun quizActionLabel(checked: Boolean, isLast: Boolean): String = when {
    checked && isLast -> "See results"
    checked -> "Next"
    else -> "Check"
}
