package com.example.quizapp.viewmodel

import com.example.quizapp.MainDispatcherRule
import com.example.quizapp.data.FakeCategoryDao
import com.example.quizapp.data.FakeQuestionDao
import com.example.quizapp.data.local.SeedData
import com.example.quizapp.data.repository.CategoryRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.testQuestion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class QuestionManagementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val questionDao = FakeQuestionDao()
    private val categoryDao = FakeCategoryDao(SeedData.sampleCategories)

    private fun createViewModel() = QuestionManagementViewModel(
        QuestionRepository(questionDao),
        CategoryRepository(categoryDao)
    )

    private suspend fun seedQuestions() {
        val geography = (1..5).map {
            testQuestion(question = "Capital $it", category = "Geography", difficulty = "Easy")
        }
        val science = (1..10).map {
            testQuestion(question = "Planet $it", category = "Science", difficulty = "Hard")
        }
        questionDao.insertQuestions(geography + science)
    }

    @Test
    fun `loads questions and categories on creation`() = runTest {
        seedQuestions()

        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(15, state.allQuestions.size)
        assertEquals(state.allQuestions, state.filteredQuestions)
        assertEquals(SeedData.sampleCategories.map { it.name }, state.categories)
    }

    @Test
    fun `setCategory narrows the filtered questions`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.setCategory("Geography")

        assertEquals(5, viewModel.uiState.value.filteredQuestions.size)
        assertTrue(viewModel.uiState.value.filteredQuestions.all { it.category == "Geography" })
    }

    @Test
    fun `setDifficulty narrows the filtered questions`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.setDifficulty("Hard")

        assertTrue(viewModel.uiState.value.filteredQuestions.all { it.difficulty == "Hard" })
        assertEquals(10, viewModel.uiState.value.filteredQuestions.size)
    }

    @Test
    fun `setSearchQuery matches question text case-insensitively`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.setSearchQuery("cApItAl")

        assertEquals(5, viewModel.uiState.value.filteredQuestions.size)
    }

    @Test
    fun `filters combine`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.setCategory("Geography")
        viewModel.setSearchQuery("Capital 1")

        assertEquals(1, viewModel.uiState.value.filteredQuestions.size)
    }

    @Test
    fun `saveQuestion inserts a new question`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.saveQuestion(testQuestion(question = "Brand new?"))

        val state = viewModel.uiState.value
        assertEquals(16, state.allQuestions.size)
        assertTrue(state.allQuestions.any { it.question == "Brand new?" })
    }

    @Test
    fun `saveQuestion updates an existing question`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()
        val existing = viewModel.uiState.value.allQuestions.first()

        viewModel.saveQuestion(existing.copy(question = "Changed?"))

        val state = viewModel.uiState.value
        assertEquals(15, state.allQuestions.size)
        assertEquals("Changed?", state.allQuestions.first { it.id == existing.id }.question)
    }

    @Test
    fun `deleteQuestion removes the question`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()
        val existing = viewModel.uiState.value.allQuestions.first()

        viewModel.deleteQuestion(existing)

        assertEquals(14, viewModel.uiState.value.allQuestions.size)
        assertNull(viewModel.getQuestionById(existing.id))
    }

    @Test
    fun `getQuestionById finds a loaded question`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()
        val existing = viewModel.uiState.value.allQuestions.first()

        assertEquals(existing, viewModel.getQuestionById(existing.id))
        assertNull(viewModel.getQuestionById(-1))
    }

    @Test
    fun `deleteAllQuestions stays empty after reloading`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.deleteAllQuestions()
        viewModel.loadQuestions()
        val reopened = createViewModel()

        assertTrue(viewModel.uiState.value.allQuestions.isEmpty())
        assertTrue(reopened.uiState.value.allQuestions.isEmpty())
        assertTrue(questionDao.getAllQuestions().isEmpty())
    }
}
