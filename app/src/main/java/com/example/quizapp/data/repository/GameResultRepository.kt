package com.example.quizapp.data.repository

import com.example.quizapp.data.local.dao.GameResultDao
import com.example.quizapp.data.local.entity.GameResultEntity

/**
 * Mediates access to persisted [GameResultEntity] data.
 *
 * A [GameResultEntity] represents the outcome of a single question within a
 * finished game (was it answered correctly, which answer was picked, ...).
 * These per-question results are linked to a [com.example.quizapp.data.local.entity.ScoreEntity]
 * via `scoreId` and are used to render the score detail / review screen.
 *
 * @property gameResultDao Room DAO used for the actual database access.
 */
class GameResultRepository(
    private val gameResultDao: GameResultDao
) {

    /**
     * Persists the given per-question [results] of a finished game.
     */
    suspend fun insertResults(results: List<GameResultEntity>) {
        gameResultDao.insertResults(results)
    }

    /**
     * Returns all per-question results belonging to the score with the given [scoreId].
     */
    suspend fun getResultsByScoreId(scoreId: Int): List<GameResultEntity> {
        return gameResultDao.getResultsByScoreId(scoreId)
    }
}
