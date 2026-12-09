package com.cihatakyol.learning.feature.quiz.presentation.quiz

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.cihatakyol.learning.feature.quiz.domain.Question
import com.cihatakyol.learning.feature.quiz.domain.QuestionOption
import com.cihatakyol.learning.feature.quiz.domain.QuestionType
import com.cihatakyol.learning.ui.theme.LearningTheme

private val singleQuestion = Question(
    id = "q1",
    type = QuestionType.SingleChoice,
    prompt = "In the relational model, what does a \"relation\" correspond to?",
    codeText = null,
    codeLanguage = null,
    explanation = "A relation is the formal name for a table: a set of rows with the same columns.",
    options = listOf(
        QuestionOption("q1-a", "A table", isCorrect = true),
        QuestionOption("q1-b", "An index", isCorrect = false),
        QuestionOption("q1-c", "A view", isCorrect = false),
        QuestionOption("q1-d", "A trigger", isCorrect = false),
    ),
)

private val multiQuestion = Question(
    id = "q3",
    type = QuestionType.MultiSelect,
    prompt = "Which of these are properties of a relational database? Select all that apply.",
    codeText = "SELECT t.id, t.title\nFROM topics t\nWHERE t.id = :id;",
    codeLanguage = "sql",
    explanation = "Relational databases store typed tables, connect them with foreign keys, and are queried with SQL.",
    options = listOf(
        QuestionOption("q3-a", "Data is stored in tables with a declared schema", isCorrect = true),
        QuestionOption("q3-b", "Relationships are expressed with foreign keys", isCorrect = true),
        QuestionOption("q3-c", "Rows are schemaless JSON documents", isCorrect = false),
        QuestionOption("q3-d", "SQL is the usual query language", isCorrect = true),
    ),
)

private fun inProgress(
    question: Question,
    selected: Set<String> = emptySet(),
    checked: Boolean = false,
    correct: Boolean? = null,
) = QuizUiState.InProgress(
    questions = listOf(question),
    index = 0,
    selectedOptionIds = selected,
    checked = checked,
    answerCorrect = correct,
    correctCount = if (correct == true) 1 else 0,
)

@Preview
@Composable
private fun QuizSingleChoicePreview() {
    LearningTheme {
        QuizContent(
            state = inProgress(singleQuestion, selected = setOf("q1-a")),
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizMultiSelectWithCodePreview() {
    LearningTheme {
        QuizContent(
            state = inProgress(multiQuestion, selected = setOf("q3-a", "q3-b")),
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizCorrectFeedbackPreview() {
    LearningTheme {
        QuizContent(
            state = inProgress(singleQuestion, selected = setOf("q1-a"), checked = true, correct = true),
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizIncorrectFeedbackPreview() {
    LearningTheme {
        QuizContent(
            state = inProgress(singleQuestion, selected = setOf("q1-b"), checked = true, correct = false),
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizResultsPreview() {
    LearningTheme {
        QuizContent(
            state = QuizUiState.Results(correctCount = 2, total = 3),
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizLoadingPreview() {
    LearningTheme {
        QuizContent(
            state = QuizUiState.Loading,
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizEmptyPreview() {
    LearningTheme {
        QuizContent(
            state = QuizUiState.Empty,
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizErrorPreview() {
    LearningTheme {
        QuizContent(
            state = QuizUiState.Error("Can't reach the server."),
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun QuizNotFoundPreview() {
    LearningTheme {
        QuizContent(
            state = QuizUiState.NotFound,
            onBack = {},
            onRetry = {},
            onSelectOption = {},
            onCheck = {},
            onNext = {},
        )
    }
}
