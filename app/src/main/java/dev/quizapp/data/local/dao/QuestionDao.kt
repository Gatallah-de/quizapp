package dev.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

import dev.quizapp.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room data access object for the `questions` table.
 *
 * Accessed exclusively through [dev.quizapp.data.repository.QuestionRepository].
 * Filtering and random selection happen in Kotlin on the loaded list
 * (see [dev.quizapp.utils.filterBy]).
 */
@Dao
interface QuestionDao {

    /** Inserts a single [question], replacing it if a row with the same id already exists. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    /** Inserts multiple [questions] at once, replacing any conflicting rows. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    /** Persists changes to an existing [question] (matched by its id). */
    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    /** Removes the given [question]. */
    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)

    /** Deletes every question. */
    @Query("DELETE FROM questions")
    suspend fun deleteAllQuestions()

    /** Returns every stored question. */
    @Query("SELECT * FROM questions")
    suspend fun getAllQuestions(): List<QuestionEntity>

    /** Emits every stored question now and again after each change to the table. */
    @Query("SELECT * FROM questions")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>
}
