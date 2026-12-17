package dev.quizapp.utils

import dev.quizapp.testQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.quizapp.domain.Difficulty

class FilterByTest {

    private val questions = listOf(
        testQuestion(id = 1, question = "What is the capital of Germany?", category = "Geography", difficulty = Difficulty.EASY),
        testQuestion(id = 2, question = "Which planet is known as the Red Planet?", category = "Science", difficulty = Difficulty.MEDIUM),
        testQuestion(id = 3, question = "Who won the 2014 World Cup?", category = "Sports", difficulty = Difficulty.HARD)
    )

    @Test
    fun `filterAll matches every question`() {
        assertEquals(questions, questions.filterBy(null, null))
    }

    @Test
    fun `filters by category`() {
        assertEquals(listOf(questions[1]), questions.filterBy("Science", null))
    }

    @Test
    fun `filters by difficulty`() {
        assertEquals(listOf(questions[2]), questions.filterBy(null, Difficulty.HARD))
    }

    @Test
    fun `search query matches substring case-insensitively`() {
        assertEquals(
            listOf(questions[0]),
            questions.filterBy(null, null, "gErMaNy")
        )
    }

    @Test
    fun `blank search query is ignored`() {
        assertEquals(questions, questions.filterBy(null, null, "  "))
    }

    @Test
    fun `combines category difficulty and query`() {
        assertEquals(listOf(questions[1]), questions.filterBy("Science", Difficulty.MEDIUM, "planet"))
        assertTrue(questions.filterBy("Science", Difficulty.HARD, "planet").isEmpty())
    }
}
