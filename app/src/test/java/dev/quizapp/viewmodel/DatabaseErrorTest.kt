package dev.quizapp.viewmodel

import dev.quizapp.MainDispatcherRule
import dev.quizapp.R
import dev.quizapp.data.FailingQuestionDao
import dev.quizapp.data.FailingScoreDao
import dev.quizapp.data.FakeCategoryDao
import dev.quizapp.data.FakeGameResultDao
import dev.quizapp.data.FakeQuestionDao
import dev.quizapp.data.FakeScoreDao
import dev.quizapp.data.local.dao.QuestionDao
import dev.quizapp.data.repository.CategoryRepository
import dev.quizapp.data.repository.QuestionRepository
import dev.quizapp.data.repository.ScoreRepository
import dev.quizapp.domain.GameMode
import dev.quizapp.testQuestion
import dev.quizapp.testScore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Database failures are reported to the user instead of crashing the app. */
class DatabaseErrorTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun gameViewModel(questionDao: QuestionDao, scoreRepository: ScoreRepository) =
        GameViewModel(GameMode.SINGLEPLAYER, QuestionRepository(questionDao), scoreRepository, CategoryRepository(FakeCategoryDao()))

    @Test
    fun `failing to load questions for a round reports an error and stops loading`() = runTest {
        val viewModel = gameViewModel(FailingQuestionDao(), ScoreRepository(FakeScoreDao(), FakeGameResultDao()))

        viewModel.startGame(listOf("Alice"), null, null, 5)

        assertEquals(R.string.error_load_questions, viewModel.messages.first())
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.gameStarted)
    }

    @Test
    fun `failing to save a finished round reports an error but still finishes it`() = runTest {
        val questions = FakeQuestionDao().apply { insertQuestion(testQuestion(question = "Q")) }
        val viewModel = gameViewModel(questions, ScoreRepository(FailingScoreDao(), FakeGameResultDao()))
        viewModel.startGame(listOf("Alice"), null, null, 1)
        viewModel.selectAnswer("A")

        viewModel.nextQuestion()

        assertEquals(R.string.error_save_result, viewModel.messages.first())
        assertTrue(viewModel.uiState.value.isFinished)
    }

    @Test
    fun `failing to save a question reports an error`() = runTest {
        val viewModel = QuestionManagementViewModel(QuestionRepository(FailingQuestionDao()), CategoryRepository(FakeCategoryDao()))

        viewModel.saveQuestion(testQuestion(question = "New"))

        assertEquals(R.string.error_save_question, viewModel.messages.first())
    }

    @Test
    fun `failing to delete a score reports an error`() = runTest {
        val scoreDao = FailingScoreDao()
        val viewModel = ScoreboardViewModel(ScoreRepository(scoreDao, FakeGameResultDao()))

        viewModel.deleteScore(testScore(playerName = "Alice"))

        assertEquals(R.string.error_delete, viewModel.messages.first())
    }
}
