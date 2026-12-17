package com.example.quizapp.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionValidatorTest {

    @Test
    fun `valid input produces no errors`() {
        val errors = QuestionValidator.validate("Question?", "A", "B", "C", "D")
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `all blank fields produce one error per field`() {
        val errors = QuestionValidator.validate("", " ", "", "  ", "")
        assertEquals(setOf("question", "optionA", "optionB", "optionC", "optionD"), errors.keys)
    }

    @Test
    fun `single blank field is the only error`() {
        val errors = QuestionValidator.validate("Question?", "A", "", "C", "D")
        assertEquals(setOf("optionB"), errors.keys)
    }
}
