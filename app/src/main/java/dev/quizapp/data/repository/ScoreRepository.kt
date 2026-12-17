package dev.quizapp.data.repository

import dev.quizapp.data.local.dao.GameResultDao
import dev.quizapp.data.local.dao.ScoreDao
import dev.quizapp.data.local.entity.ScoreEntity
import dev.quizapp.domain.GameMode

/**
 * Mediates access to persisted [ScoreEntity] data.
 *
 * A [ScoreEntity] represents the summary of one finished game round
 * (player name, points, mode). Used by the scoreboard screens.
 *
 * Deleting a score also deletes its per-question results
 * ([dev.quizapp.data.local.entity.GameResultEntity]), which are only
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
     * Returns all scores ordered from highest to lowest points.
     */
    suspend fun getScoresSortedByScore(): List<ScoreEntity> {
        return scoreDao.getScoresSortedByScore()
    }

    /**
     * Returns all scores recorded for the given game [mode]
     * (e.g. "singleplayer" or "multiplayer").
     */
    suspend fun getScoresByMode(mode: GameMode): List<ScoreEntity> {
        return scoreDao.getScoresByMode(mode)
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
