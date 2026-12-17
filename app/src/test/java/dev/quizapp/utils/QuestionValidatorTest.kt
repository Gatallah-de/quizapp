package dev.quizapp.utils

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

    @Test
    fun `duplicate option is reported on the later field`() {
        val errors = QuestionValidator.validate("Question?", "Berlin", "Paris", " berlin ", "Rome")
        assertEquals(setOf("optionC"), errors.keys)
    }

    @Test
    fun `blank options are not reported as duplicates of each other`() {
        val errors = QuestionValidator.validate("Question?", "A", "", "", "D")
        assertEquals(ValidationError.REQUIRED, errors["optionB"])
        assertEquals(ValidationError.REQUIRED, errors["optionC"])
    }
}
