package com.cihatakyol.learning.feature.quiz

import com.cihatakyol.learning.feature.quiz.domain.Question
import com.cihatakyol.learning.feature.quiz.domain.QuestionOption
import com.cihatakyol.learning.feature.quiz.domain.QuestionSet
import com.cihatakyol.learning.feature.quiz.domain.QuestionType
import com.cihatakyol.learning.feature.quiz.domain.QuizRepository

internal class FakeQuizRepository(
    var questionSetResult: Result<QuestionSet> = Result.success(sampleQuestionSet()),
) : QuizRepository {
    var getQuestionsCalls = 0
        private set

    var lastRequestedTopicId: String? = null
        private set

    var lastRequestedLessonId: String? = null
        private set

    var onGetQuestions: suspend () -> Unit = {}

    override suspend fun getQuestions(topicId: String, lessonId: String): Result<QuestionSet> {
        getQuestionsCalls++
        lastRequestedTopicId = topicId
        lastRequestedLessonId = lessonId
        onGetQuestions()
        return questionSetResult
    }
}

internal fun sampleQuestionSet(
    version: String = "v1",
    questions: List<Question> = listOf(
        sampleSingleChoiceQuestion(),
        sampleTrueFalseQuestion(),
        sampleMultiSelectQuestion(),
    ),
): QuestionSet = QuestionSet(version = version, questions = questions)

internal fun sampleSingleChoiceQuestion(
    id: String = "q1",
    prompt: String = "What does a relation correspond to?",
    codeText: String? = null,
    codeLanguage: String? = null,
): Question = Question(
    id = id,
    type = QuestionType.SingleChoice,
    prompt = prompt,
    codeText = codeText,
    codeLanguage = codeLanguage,
    explanation = "A relation is a table.",
    options = listOf(
        sampleOption(id = "$id-a", label = "A table", isCorrect = true),
        sampleOption(id = "$id-b", label = "An index", isCorrect = false),
        sampleOption(id = "$id-c", label = "A view", isCorrect = false),
    ),
)

internal fun sampleTrueFalseQuestion(id: String = "q2"): Question = Question(
    id = id,
    type = QuestionType.TrueFalse,
    prompt = "A relational database stores rows and columns in tables.",
    codeText = null,
    codeLanguage = null,
    explanation = "That is the defining storage shape.",
    options = listOf(
        sampleOption(id = "$id-a", label = "True", isCorrect = true),
        sampleOption(id = "$id-b", label = "False", isCorrect = false),
    ),
)

internal fun sampleMultiSelectQuestion(id: String = "q3"): Question = Question(
    id = id,
    type = QuestionType.MultiSelect,
    prompt = "Which are properties of a relational database?",
    codeText = "SELECT * FROM topics;",
    codeLanguage = "sql",
    explanation = "Tables, foreign keys, and SQL.",
    options = listOf(
        sampleOption(id = "$id-a", label = "Declared schema", isCorrect = true),
        sampleOption(id = "$id-b", label = "Foreign keys", isCorrect = true),
        sampleOption(id = "$id-c", label = "Schemaless JSON rows", isCorrect = false),
        sampleOption(id = "$id-d", label = "SQL", isCorrect = true),
    ),
)

internal fun sampleOption(
    id: String,
    label: String,
    isCorrect: Boolean,
): QuestionOption = QuestionOption(
    id = id,
    label = label,
    isCorrect = isCorrect,
)
