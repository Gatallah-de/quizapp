package com.example.quizapp.domain.model

/**
 * Aggregated statistics across all recorded games, as built by
 * [com.example.quizapp.data.repository.StatisticsRepository.getGameStatistics].
 *
 * @property totalGamesPlayed Total number of games played (i.e. number of stored scores).
 * @property highestScore The highest score ever recorded.
 * @property averageScore The average score across all recorded games.
 */
data class GameStatistics(
    val totalGamesPlayed: Int,
    val highestScore: Int,
    val averageScore: Double
)
