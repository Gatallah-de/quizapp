package com.example.quizapp.data.repository

import com.example.quizapp.data.local.dao.GameResultDao
import com.example.quizapp.data.local.dao.ScoreDao
import com.example.quizapp.data.local.entity.ScoreEntity

/**
 * Mediates access to persisted [ScoreEntity] data.
 *
 * A [ScoreEntity] represents the summary of one finished game round
 * (player name, points, mode). Used by the scoreboard screens.
 *
 * Deleting a score also deletes its per-question results
 * ([com.example.quizapp.data.local.entity.GameResultEntity]), which are only
 * reachable through their score and would otherwise be left orphaned.
 *
 * @property scoreDao Room DAO used for the actual database access.
 * @property gameResultDao DAO for the per-question results linked to each score.
 */
class ScoreRepository(
    private val scoreDao: ScoreDao,
    private val gameResultDao: GameResultDao
) {

    /**
     * Persists a finished game's [score] and returns the generated row id.
     */
    suspend fun insertScore(score: ScoreEntity): Long {
        return scoreDao.insertScore(score)
    }

    /**
     * Returns all scores currently stored in the database.
     */
    suspend fun getAllScores(): List<ScoreEntity> {
        return scoreDao.getAllScores()
    }

    /**
     * Returns all scores ordered from highest to lowest points.
     */
    suspend fun getScoresSortedByScore(): List<ScoreEntity> {
        return scoreDao.getScoresSortedByScore()
    }

    /**
     * Returns all scores recorded for the given game [mode]
     * (e.g. "singleplayer" or "multiplayer").
     */
    suspend fun getScoresByMode(mode: String): List<ScoreEntity> {
        return scoreDao.getScoresByMode(mode)
    }

    /**
     * Returns the highest score ever recorded, or `0` if no scores exist.
     */
    suspend fun getHighestScore(): Int {
        return scoreDao.getHighestScore() ?: 0
    }

    /**
     * Returns the average score across all recorded games, or `0` if none exist.
     */
    suspend fun getAverageScore(): Float {
        return scoreDao.getAverageScore() ?: 0f
    }

    /**
     * Returns the total number of games played (i.e. the number of stored scores).
     */
    suspend fun getTotalGamesPlayed(): Int {
        return scoreDao.getTotalGamesPlayed()
    }

    /**
     * Returns the most recently played scores, newest first.
     */
    suspend fun getRecentScores(): List<ScoreEntity> {
        return scoreDao.getRecentScores()
    }

    /**
     * Returns the score with the given [id], or `null` if none exists.
     */
    suspend fun getScoreById(id: Int): ScoreEntity? {
        return scoreDao.getScoreById(id)
    }

    /**
     * Deletes the score with the given [id] together with its per-question results.
     */
    suspend fun deleteScoreById(id: Int) {
        gameResultDao.deleteResultsByScoreId(id)
        scoreDao.deleteScoreById(id)
    }

    /**
     * Deletes every score and every per-question result from the database.
     */
    suspend fun deleteAllScores() {
        gameResultDao.deleteAllResults()
        scoreDao.deleteAllScores()
    }
}
