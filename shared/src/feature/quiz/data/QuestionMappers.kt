package com.cihatakyol.learning.feature.quiz.data

import com.cihatakyol.learning.feature.quiz.domain.Question
import com.cihatakyol.learning.feature.quiz.domain.QuestionOption
import com.cihatakyol.learning.feature.quiz.domain.QuestionSet
import com.cihatakyol.learning.feature.quiz.domain.QuestionType

internal fun QuestionSetDto.toDomain(): QuestionSet = QuestionSet(
    version = version,
    questions = questions.sortedBy(QuestionDto::sortOrder).map(QuestionDto::toDomain),
)

internal fun QuestionDto.toDomain(): Question = Question(
    id = id,
    type = questionTypeOf(type),
    prompt = prompt,
    codeText = codeText,
    codeLanguage = codeLanguage,
    explanation = explanation,
    options = options.sortedBy(QuestionOptionDto::sortOrder).map(QuestionOptionDto::toDomain),
)

internal fun QuestionOptionDto.toDomain(): QuestionOption = QuestionOption(
    id = id,
    label = label,
    isCorrect = isCorrect,
)

private val knownQuestionTypes = setOf("single_choice", "true_false", "multi_select")

internal fun questionTypeOf(value: String): QuestionType = when (value.lowercase()) {
    "true_false" -> QuestionType.TrueFalse
    "multi_select" -> QuestionType.MultiSelect
    else -> QuestionType.SingleChoice
}

internal fun isKnownQuestionType(value: String): Boolean = value.lowercase() in knownQuestionTypes
