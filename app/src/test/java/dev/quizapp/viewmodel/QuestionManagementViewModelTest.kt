package dev.quizapp.viewmodel

import dev.quizapp.MainDispatcherRule
import dev.quizapp.data.FakeCategoryDao
import dev.quizapp.data.FakeQuestionDao
import dev.quizapp.data.local.SeedData
import dev.quizapp.data.repository.CategoryRepository
import dev.quizapp.data.repository.QuestionRepository
import dev.quizapp.testQuestion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.quizapp.domain.Difficulty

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
            testQuestion(question = "Capital $it", category = "Geography", difficulty = Difficulty.EASY)
        }
        val science = (1..10).map {
            testQuestion(question = "Planet $it", category = "Science", difficulty = Difficulty.HARD)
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

        viewModel.setDifficulty(Difficulty.HARD)

        assertTrue(viewModel.uiState.value.filteredQuestions.all { it.difficulty == Difficulty.HARD })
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
    fun `questions changed elsewhere appear without reloading`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()
        viewModel.setDifficulty(Difficulty.EASY)

        questionDao.insertQuestion(testQuestion(question = "Added elsewhere", difficulty = Difficulty.EASY))

        assertEquals(16, viewModel.uiState.value.allQuestions.size)
        assertTrue(viewModel.uiState.value.filteredQuestions.any { it.question == "Added elsewhere" })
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
        assertTrue(viewModel.uiState.value.allQuestions.none { it.id == existing.id })
    }

    @Test
    fun `deleteAllQuestions stays empty after reloading`() = runTest {
        seedQuestions()
        val viewModel = createViewModel()

        viewModel.deleteAllQuestions()
        val reopened = createViewModel()

        assertTrue(viewModel.uiState.value.allQuestions.isEmpty())
        assertTrue(reopened.uiState.value.allQuestions.isEmpty())
        assertTrue(questionDao.getAllQuestions().isEmpty())
    }
}
