package com.example.quizapp.viewmodel

import com.example.quizapp.MainDispatcherRule
import com.example.quizapp.data.FakeGameResultDao
import com.example.quizapp.data.local.entity.GameResultEntity
import com.example.quizapp.data.repository.GameResultRepository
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

    @Test
    fun `loadResults returns only the results of the requested score`() = runTest {
        gameResultDao.insertResults(
            listOf(
                GameResultEntity(scoreId = 1, questionText = "Q1", correctAnswer = "A", selectedAnswer = "A", isCorrect = true),
                GameResultEntity(scoreId = 1, questionText = "Q2", correctAnswer = "B", selectedAnswer = "C", isCorrect = false),
                GameResultEntity(scoreId = 2, questionText = "Q3", correctAnswer = "A", selectedAnswer = "A", isCorrect = true)
            )
        )
        val viewModel = ScoreDetailViewModel(GameResultRepository(gameResultDao))

        viewModel.loadResults(1)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.results.size)
        assertTrue(state.results.all { it.scoreId == 1 })
    }
}
