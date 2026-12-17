package com.example.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

import com.example.quizapp.data.local.entity.ScoreEntity

/**
 * Room data access object for the `scores` table.
 *
 * Each row summarizes one finished game round (player, points, mode, date).
 * Accessed through [com.example.quizapp.data.repository.ScoreRepository] and
 * [com.example.quizapp.data.repository.StatisticsRepository].
 */
@Dao
interface ScoreDao {

    /** Inserts a finished game's [score], returning the generated row id. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: ScoreEntity): Long

    /** Returns every stored score, in no particular order. */
    @Query("SELECT * FROM scores")
    suspend fun getAllScores(): List<ScoreEntity>

    /** Returns every stored score, ordered from highest to lowest points. */
    @Query("SELECT * FROM scores ORDER BY score DESC")
    suspend fun getScoresSortedByScore(): List<ScoreEntity>

    /** Returns all scores for the given game [mode], ordered from highest to lowest points. */
    @Query("SELECT * FROM scores WHERE mode = :mode ORDER BY score DESC")
    suspend fun getScoresByMode(mode: String): List<ScoreEntity>

    /** Returns the highest score ever recorded, or `null` if no scores exist. */
    @Query("SELECT MAX(score) FROM scores")
    suspend fun getHighestScore(): Int?

    /** Returns the average score across all recorded games, or `null` if none exist. */
    @Query("SELECT AVG(score) FROM scores")
    suspend fun getAverageScore(): Float?

    /** Returns the total number of games played (i.e. the number of stored scores). */
    @Query("SELECT COUNT(*) FROM scores")
    suspend fun getTotalGamesPlayed(): Int

    /** Returns the score with the given [id], or `null` if none exists. */
    @Query("SELECT * FROM scores WHERE id = :id")
    suspend fun getScoreById(id: Int): ScoreEntity?

    /** Deletes the score with the given [id]. */
    @Query("DELETE FROM scores WHERE id = :id")
    suspend fun deleteScoreById(id: Int)

    /** Deletes every stored score. */
    @Query("DELETE FROM scores")
    suspend fun deleteAllScores()

    /** Returns the most recently played scores, newest first. */
    @Query("SELECT * FROM scores ORDER BY date DESC")
    suspend fun getRecentScores(): List<ScoreEntity>
}
