package com.example.quizapp.utils

import com.example.quizapp.testQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterByTest {

    private val questions = listOf(
        testQuestion(id = 1, question = "What is the capital of Germany?", category = "Geography", difficulty = "Easy"),
        testQuestion(id = 2, question = "Which planet is known as the Red Planet?", category = "Science", difficulty = "Medium"),
        testQuestion(id = 3, question = "Who won the 2014 World Cup?", category = "Sports", difficulty = "Hard")
    )

    @Test
    fun `filterAll matches every question`() {
        assertEquals(questions, questions.filterBy(QuizOptions.FILTER_ALL, QuizOptions.FILTER_ALL))
    }

    @Test
    fun `filters by category`() {
        assertEquals(listOf(questions[1]), questions.filterBy("Science", QuizOptions.FILTER_ALL))
    }

    @Test
    fun `filters by difficulty`() {
        assertEquals(listOf(questions[2]), questions.filterBy(QuizOptions.FILTER_ALL, "Hard"))
    }

    @Test
    fun `search query matches substring case-insensitively`() {
        assertEquals(
            listOf(questions[0]),
            questions.filterBy(QuizOptions.FILTER_ALL, QuizOptions.FILTER_ALL, "gErMaNy")
        )
    }

    @Test
    fun `blank search query is ignored`() {
        assertEquals(questions, questions.filterBy(QuizOptions.FILTER_ALL, QuizOptions.FILTER_ALL, "  "))
    }

    @Test
    fun `combines category difficulty and query`() {
        assertEquals(listOf(questions[1]), questions.filterBy("Science", "Medium", "planet"))
        assertTrue(questions.filterBy("Science", "Hard", "planet").isEmpty())
    }
}
