package com.example.quizapp.data.repository

import com.example.quizapp.data.FakeQuestionDao
import com.example.quizapp.testQuestion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameRepositoryTest {

    private val dao = FakeQuestionDao()
    private val repository = GameRepository(dao)

    private suspend fun insertQuestions(count: Int) =
        dao.insertQuestions((1..count).map { testQuestion(question = "Question $it") })

    @Test
    fun `getRandomQuestions returns the requested amount of distinct questions`() = runTest {
        insertQuestions(5)

        val random = repository.getRandomQuestions(3)

        assertEquals(3, random.size)
        assertEquals(3, random.distinctBy { it.id }.size)
        assertTrue(dao.getAllQuestions().containsAll(random))
    }

    @Test
    fun `getQuestionCount returns the number of stored questions`() = runTest {
        insertQuestions(5)

        assertEquals(5, repository.getQuestionCount())
    }

    @Test
    fun `getRandomQuestion returns null when no questions exist`() = runTest {
        assertNull(repository.getRandomQuestion())
    }
}
