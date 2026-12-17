package com.example.quizapp.data.repository

import com.example.quizapp.data.FakeQuestionDao
import com.example.quizapp.data.local.SeedData
import com.example.quizapp.testQuestion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class QuestionRepositoryTest {

    private lateinit var dao: FakeQuestionDao
    private lateinit var repository: QuestionRepository

    @Before
    fun setUp() {
        dao = FakeQuestionDao()
        repository = QuestionRepository(dao)
    }

    @Test
    fun `restoreSeedQuestions brings back only the missing seed questions`() = runTest {
        dao.insertQuestions(SeedData.sampleQuestions)
        val deleted = dao.getAllQuestions().first()
        repository.deleteQuestion(deleted)

        val questions = repository.restoreSeedQuestions()

        assertEquals(SeedData.sampleQuestions.size, questions.size)
        assertTrue(questions.any { it.question == deleted.question })
    }

    @Test
    fun `restoreSeedQuestions does not duplicate seed questions that are still present`() = runTest {
        dao.insertQuestions(SeedData.sampleQuestions)

        val questions = repository.restoreSeedQuestions()

        assertEquals(SeedData.sampleQuestions.size, questions.size)
    }

    @Test
    fun `restoreSeedQuestions keeps questions added by the user`() = runTest {
        repository.insertQuestion(testQuestion(question = "Selbst erstellte Frage"))

        val questions = repository.restoreSeedQuestions()

        assertEquals(SeedData.sampleQuestions.size + 1, questions.size)
        assertTrue(questions.any { it.question == "Selbst erstellte Frage" })
    }
}
