package com.example.quizapp.viewmodel

import com.example.quizapp.MainDispatcherRule
import com.example.quizapp.data.FakeScoreDao
import com.example.quizapp.data.repository.ScoreRepository
import com.example.quizapp.testScore
import com.example.quizapp.utils.QuizOptions
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ScoreboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val scoreDao = FakeScoreDao()

    private fun createViewModel() = ScoreboardViewModel(ScoreRepository(scoreDao))

    private suspend fun seedScores() {
        scoreDao.insertScore(testScore(playerName = "Alice", score = 5, mode = "Singleplayer"))
        scoreDao.insertScore(testScore(playerName = "Bob", score = 9, mode = "Multiplayer"))
        scoreDao.insertScore(testScore(playerName = "Carol", score = 7, mode = "Singleplayer"))
    }

    @Test
    fun `loads all scores sorted descending on creation`() = runTest {
        seedScores()

        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(QuizOptions.FILTER_ALL, state.selectedMode)
        assertEquals(listOf(9, 7, 5), state.scores.map { it.score })
    }

    @Test
    fun `loadScores filters by mode`() = runTest {
        seedScores()
        val viewModel = createViewModel()

        viewModel.loadScores("Singleplayer")

        val state = viewModel.uiState.value
        assertEquals("Singleplayer", state.selectedMode)
        assertEquals(listOf("Carol", "Alice"), state.scores.map { it.playerName })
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
}
