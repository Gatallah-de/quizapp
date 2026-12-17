package com.example.quizapp.data.repository

import com.example.quizapp.data.FakeScoreDao
import com.example.quizapp.domain.model.GameStatistics
import com.example.quizapp.testScore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class StatisticsRepositoryTest {

    private val dao = FakeScoreDao()
    private val repository = StatisticsRepository(dao)

    @Test
    fun `empty database yields zeroed statistics`() = runTest {
        assertEquals(GameStatistics(0, 0, 0.0), repository.getGameStatistics())
    }

    @Test
    fun `statistics aggregate stored scores`() = runTest {
        dao.insertScore(testScore(playerName = "Alice", score = 5))
        dao.insertScore(testScore(playerName = "Bob", score = 10))

        val statistics = repository.getGameStatistics()

        assertEquals(2, statistics.totalGamesPlayed)
        assertEquals(10, statistics.highestScore)
        assertEquals(7.5, statistics.averageScore, 0.0001)
    }
}
