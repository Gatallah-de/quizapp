package dev.quizapp.viewmodel

import dev.quizapp.MainDispatcherRule
import dev.quizapp.data.FakeGameResultDao
import dev.quizapp.data.FakeScoreDao
import dev.quizapp.data.local.entity.GameResultEntity
import dev.quizapp.data.repository.ScoreRepository
import dev.quizapp.testScore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import dev.quizapp.domain.GameMode

class ScoreboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val scoreDao = FakeScoreDao()
    private val gameResultDao = FakeGameResultDao()

    private fun createViewModel() = ScoreboardViewModel(ScoreRepository(scoreDao, gameResultDao))

    private suspend fun addResultFor(scoreId: Int) = gameResultDao.insertResults(
        listOf(GameResultEntity(scoreId = scoreId, questionText = "Q", correctAnswer = "A", selectedAnswer = "A", isCorrect = true))
    )

    private suspend fun seedScores() {
        scoreDao.insertScore(testScore(playerName = "Alice", score = 5, mode = GameMode.SINGLEPLAYER))
        scoreDao.insertScore(testScore(playerName = "Bob", score = 9, mode = GameMode.MULTIPLAYER))
        scoreDao.insertScore(testScore(playerName = "Carol", score = 7, mode = GameMode.SINGLEPLAYER))
    }

    @Test
    fun `loads all scores sorted descending on creation`() = runTest {
        seedScores()

        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(null, state.selectedMode)
        assertEquals(listOf(9, 7, 5), state.scores.map { it.score })
    }

    @Test
    fun `selectMode filters by mode`() = runTest {
        seedScores()
        val viewModel = createViewModel()

        viewModel.selectMode(GameMode.SINGLEPLAYER)

        val state = viewModel.uiState.value
        assertEquals(GameMode.SINGLEPLAYER, state.selectedMode)
        assertEquals(listOf("Carol", "Alice"), state.scores.map { it.playerName })
    }

    @Test
    fun `a score saved while the scoreboard is open appears without reloading`() = runTest {
        seedScores()
        val viewModel = createViewModel()
        viewModel.selectMode(GameMode.MULTIPLAYER)

        scoreDao.insertScore(testScore(playerName = "Dave", score = 10, mode = GameMode.MULTIPLAYER))
        scoreDao.insertScore(testScore(playerName = "Erin", score = 1, mode = GameMode.SINGLEPLAYER))

        assertEquals(listOf("Dave", "Bob"), viewModel.uiState.value.scores.map { it.playerName })
    }

    @Test
    fun `deleteScore removes the score and reloads`() = runTest {
        seedScores()
        val viewModel = createViewModel()
        val bob = viewModel.uiState.value.scores.first { it.playerName == "Bob" }

        viewModel.deleteScore(bob)

        assertEquals(listOf("Carol", "Alice"), viewModel.uiState.value.scores.map { it.playerName })
    }

    @Test
    fun `deleteAllScores empties the scoreboard`() = runTest {
        seedScores()
        val viewModel = createViewModel()

        viewModel.deleteAllScores()

        assertTrue(viewModel.uiState.value.scores.isEmpty())
    }

    @Test
    fun `deleteScore also deletes that score's per-question results`() = runTest {
        seedScores()
        val viewModel = createViewModel()
        val (bob, alice) = listOf("Bob", "Alice").map { name -> viewModel.uiState.value.scores.first { it.playerName == name } }
        addResultFor(bob.id)
        addResultFor(alice.id)

        viewModel.deleteScore(bob)

        assertTrue(gameResultDao.getResultsByScoreId(bob.id).isEmpty())
        assertEquals(1, gameResultDao.getResultsByScoreId(alice.id).size)
    }

    @Test
    fun `deleteAllScores also deletes all per-question results`() = runTest {
        seedScores()
        val viewModel = createViewModel()
        val ids = viewModel.uiState.value.scores.map { it.id }
        ids.forEach { addResultFor(it) }

        viewModel.deleteAllScores()

        assertTrue(ids.all { gameResultDao.getResultsByScoreId(it).isEmpty() })
    }
}
