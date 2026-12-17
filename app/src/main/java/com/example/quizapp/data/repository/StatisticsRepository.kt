package com.example.quizapp.data.repository

import com.example.quizapp.data.local.dao.ScoreDao
import com.example.quizapp.domain.model.GameStatistics

/**
 * Aggregates persisted score data into a single [GameStatistics] summary.
 *
 * @property scoreDao Room DAO used for the actual database access.
 */
class StatisticsRepository(
    private val scoreDao: ScoreDao
) {

    /**
     * Builds a [GameStatistics] snapshot from the currently stored scores,
     * combining total games played, the highest score and the average score.
     */
    suspend fun getGameStatistics(): GameStatistics {
        return GameStatistics(
            totalGamesPlayed = scoreDao.getTotalGamesPlayed(),
            highestScore = scoreDao.getHighestScore() ?: 0,
            averageScore = (scoreDao.getAverageScore() ?: 0f).toDouble()
        )
    }
}
