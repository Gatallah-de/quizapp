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
    fun `ensureSeeded populates an empty database with the sample questions`() = runTest {
        val questions = repository.ensureSeeded()

        assertEquals(SeedData.sampleQuestions.size, questions.size)
        assertEquals(
            SeedData.sampleQuestions.map { it.question },
            questions.map { it.question }
        )
    }

    @Test
    fun `ensureSeeded does not reseed an already seeded database`() = runTest {
        repository.ensureSeeded()

        val questions = repository.ensureSeeded()

        assertEquals(SeedData.sampleQuestions.size, questions.size)
    }

    @Test
    fun `ensureSeeded does not reseed after a question was deleted`() = runTest {
        repository.ensureSeeded()
        repository.deleteQuestion(dao.getAllQuestions().first())

        val questions = repository.ensureSeeded()

        assertEquals(SeedData.sampleQuestions.size - 1, questions.size)
    }

    @Test
    fun `restoreSeedQuestions brings back only the missing seed questions`() = runTest {
        repository.ensureSeeded()
        val deleted = dao.getAllQuestions().first()
        repository.deleteQuestion(deleted)

        val questions = repository.restoreSeedQuestions()

        assertEquals(SeedData.sampleQuestions.size, questions.size)
        assertTrue(questions.any { it.question == deleted.question })
    }

    @Test
    fun `restoreSeedQuestions does not duplicate seed questions that are still present`() = runTest {
        repository.ensureSeeded()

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
