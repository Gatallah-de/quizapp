package com.example.quizapp.viewmodel

import com.example.quizapp.MainDispatcherRule
import com.example.quizapp.data.FakeGameResultDao
import com.example.quizapp.data.FakeScoreDao
import com.example.quizapp.data.local.entity.GameResultEntity
import com.example.quizapp.data.local.entity.ScoreEntity
import com.example.quizapp.data.repository.GameResultRepository
import com.example.quizapp.data.repository.ScoreRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ScoreDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val gameResultDao = FakeGameResultDao()
    private val scoreDao = FakeScoreDao()

    private fun createViewModel() =
        ScoreDetailViewModel(GameResultRepository(gameResultDao), ScoreRepository(scoreDao, gameResultDao))

    @Test
    fun `loadResults returns only the results of the requested score`() = runTest {
        gameResultDao.insertResults(
            listOf(
                GameResultEntity(scoreId = 1, questionText = "Q1", correctAnswer = "A", selectedAnswer = "A", isCorrect = true),
                GameResultEntity(scoreId = 1, questionText = "Q2", correctAnswer = "B", selectedAnswer = "C", isCorrect = false),
                GameResultEntity(scoreId = 2, questionText = "Q3", correctAnswer = "A", selectedAnswer = "A", isCorrect = true)
            )
        )
        val viewModel = createViewModel()

        viewModel.loadResults(1)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.results.size)
        assertTrue(state.results.all { it.scoreId == 1 })
    }

    @Test
    fun `loadResults loads the player name, including characters that would break a route`() = runTest {
        val id = scoreDao.insertScore(
            ScoreEntity(playerName = "Wer?#1/2", score = 3, mode = "Singleplayer", date = "01.01.2026 10:00")
        ).toInt()
        val viewModel = createViewModel()

        viewModel.loadResults(id)

        assertEquals("Wer?#1/2", viewModel.uiState.value.playerName)
    }
}
