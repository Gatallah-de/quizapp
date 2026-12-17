package dev.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

import dev.quizapp.data.local.entity.ScoreEntity
import dev.quizapp.domain.GameMode
import kotlinx.coroutines.flow.Flow

/**
 * Room data access object for the `scores` table.
 *
 * Each row summarizes one finished game round (player, points, mode, date).
 * Accessed exclusively through [dev.quizapp.data.repository.ScoreRepository].
 */
@Dao
interface ScoreDao {

    /** Inserts a finished game's [score], returning the generated row id. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: ScoreEntity): Long

    /** Emits every stored score, highest points first, and again after each change. */
    @Query("SELECT * FROM scores ORDER BY score DESC")
    fun observeScoresSortedByScore(): Flow<List<ScoreEntity>>

    /** Emits the scores of the given game [mode], highest points first, and again after each change. */
    @Query("SELECT * FROM scores WHERE mode = :mode ORDER BY score DESC")
    fun observeScoresByMode(mode: GameMode): Flow<List<ScoreEntity>>

    /** Returns the score with the given [id], or `null` if none exists. */
    @Query("SELECT * FROM scores WHERE id = :id")
    suspend fun getScoreById(id: Int): ScoreEntity?

    /** Deletes the score with the given [id]. */
    @Query("DELETE FROM scores WHERE id = :id")
    suspend fun deleteScoreById(id: Int)

    /** Deletes every stored score. */
    @Query("DELETE FROM scores")
    suspend fun deleteAllScores()
}
