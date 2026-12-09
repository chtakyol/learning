package com.cihatakyol.learning.feature.quiz.data

import com.cihatakyol.learning.feature.quiz.domain.QuestionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QuestionMappersTest {

    private fun question(
        id: String,
        type: String = "single_choice",
        sortOrder: Int = 0,
        options: List<QuestionOptionDto> = listOf(
            QuestionOptionDto(
                id = "$id-a",
                label = "A",
                isCorrect = true,
                sortOrder = 0,
            ),
            QuestionOptionDto(
                id = "$id-b",
                label = "B",
                isCorrect = false,
                sortOrder = 1,
            ),
        ),
    ) = QuestionDto(
        id = id,
        topicId = "topic-1",
        moduleId = "module-1",
        lessonId = "lesson-1",
        type = type,
        prompt = "Prompt $id",
        codeText = "SELECT 1;",
        codeLanguage = "sql",
        explanation = "Explanation $id",
        source = "Seed content",
        sortOrder = sortOrder,
        options = options,
    )

    @Test
    fun mapsQuestionSetAndSortsQuestionsAndOptions() {
        val dto = QuestionSetDto(
            version = "v1",
            questions = listOf(
                question(id = "q2", sortOrder = 2, options = listOf(
                    QuestionOptionDto("q2-b", "B", isCorrect = false, sortOrder = 1),
                    QuestionOptionDto("q2-a", "A", isCorrect = true, sortOrder = 0),
                )),
                question(id = "q1", sortOrder = 1),
                question(id = "q0", sortOrder = 0),
            ),
        )

        val set = dto.toDomain()

        assertEquals("v1", set.version)
        assertEquals(listOf("q0", "q1", "q2"), set.questions.map { it.id })
        assertEquals(listOf("q2-a", "q2-b"), set.questions[2].options.map { it.id })
        assertEquals("Prompt q1", set.questions[1].prompt)
        assertEquals("SELECT 1;", set.questions[1].codeText)
        assertEquals("sql", set.questions[1].codeLanguage)
        assertEquals("Explanation q1", set.questions[1].explanation)
        assertTrue(set.questions[0].options[0].isCorrect)
    }

    @Test
    fun mapsKnownQuestionTypes() {
        assertEquals(QuestionType.SingleChoice, question("q", type = "single_choice").toDomain().type)
        assertEquals(QuestionType.TrueFalse, question("q", type = "true_false").toDomain().type)
        assertEquals(QuestionType.MultiSelect, question("q", type = "multi_select").toDomain().type)
    }

    @Test
    fun unknownTypeFallsBackToSingleChoice() {
        assertEquals(QuestionType.SingleChoice, question("q", type = "ordering").toDomain().type)
    }

    @Test
    fun optionalFieldsStayNullAndMissingOptionsBecomeEmpty() {
        val dto = question("q", options = emptyList()).copy(
            codeText = null,
            codeLanguage = null,
            explanation = null,
        )

        val question = dto.toDomain()

        assertNull(question.codeText)
        assertNull(question.codeLanguage)
        assertNull(question.explanation)
        assertEquals(emptyList(), question.options)
    }

    @Test
    fun missingVersionStaysNull() {
        assertNull(QuestionSetDto(questions = listOf(question("q"))).toDomain().version)
    }
}
