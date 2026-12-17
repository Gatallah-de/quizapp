package dev.quizapp.utils

import dev.quizapp.data.local.entity.QuestionEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import dev.quizapp.domain.Difficulty

class CorrectAnswerKeyTest {

    private fun question(correctAnswer: String) = QuestionEntity(
        question = "What is the capital of Germany?",
        optionA = "Munich", optionB = "Berlin", optionC = "Hamburg", optionD = "Frankfurt",
        correctAnswer = correctAnswer, category = "Geography", difficulty = Difficulty.EASY
    )

    @Test
    fun `returns the key of the option holding the correct answer`() {
        assertEquals("B", question("Berlin").correctAnswerKey())
        assertEquals("D", question("Frankfurt").correctAnswerKey())
    }

    @Test
    fun `falls back to A when no option matches`() {
        assertEquals("A", question("Paris").correctAnswerKey())
    }
}
