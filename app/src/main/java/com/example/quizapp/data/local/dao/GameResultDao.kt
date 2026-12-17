package com.example.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quizapp.data.local.entity.GameResultEntity

/**
 * Room data access object for the `game_results` table.
 *
 * Each row represents how one specific question was answered as part of a
 * finished game, linked to a [com.example.quizapp.data.local.entity.ScoreEntity]
 * via `scoreId`. Accessed exclusively through
 * [com.example.quizapp.data.repository.GameResultRepository].
 */
@Dao
interface GameResultDao {

    /** Inserts the per-question [results] of a finished game, replacing any conflicting rows. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResults(results: List<GameResultEntity>)

    /** Returns all per-question results belonging to the score with the given [scoreId]. */
    @Query("SELECT * FROM game_results WHERE scoreId = :scoreId")
    suspend fun getResultsByScoreId(scoreId: Int): List<GameResultEntity>

    /** Deletes all per-question results belonging to the score with the given [scoreId]. */
    @Query("DELETE FROM game_results WHERE scoreId = :scoreId")
    suspend fun deleteResultsByScoreId(scoreId: Int)

    /** Deletes every stored per-question result. */
    @Query("DELETE FROM game_results")
    suspend fun deleteAllResults()
}
