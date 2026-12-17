package com.example.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

import com.example.quizapp.data.local.entity.QuestionEntity

/**
 * Room data access object for the `questions` table.
 *
 * Accessed through [com.example.quizapp.data.repository.QuestionRepository]
 * (question management) and [com.example.quizapp.data.repository.GameRepository]
 * (gameplay). Note: some query methods here (e.g. [getRandomQuestions],
 * [getQuestionsSortedByDifficulty]) are not currently used by any repository,
 * as the equivalent logic is instead applied in Kotlin on the already-loaded
 * list (see [com.example.quizapp.data.repository.GameRepository.getRandomQuestions]).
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

    /** Returns the question with the given [id], or `null` if none exists. */
    @Query("SELECT * FROM questions WHERE id = :id")
    suspend fun getQuestionById(id: Int): QuestionEntity?

    /** Returns all questions belonging to the given [category]. */
    @Query("SELECT * FROM questions WHERE category = :category")
    suspend fun getQuestionsByCategory(category: String): List<QuestionEntity>

    /** Returns all questions matching the given [difficulty] level. */
    @Query("SELECT * FROM questions WHERE difficulty = :difficulty")
    suspend fun getQuestionsByDifficulty(difficulty: String): List<QuestionEntity>

    /** Returns all questions whose text contains [searchQuery] (case-insensitive substring match). */
    @Query("SELECT * FROM questions WHERE question LIKE '%' || :searchQuery || '%'")
    suspend fun searchQuestions(searchQuery: String): List<QuestionEntity>

    /** Returns all questions whose category contains [categoryQuery] (case-insensitive substring match). */
    @Query("SELECT * FROM questions WHERE category LIKE '%' || :categoryQuery || '%'")
    suspend fun searchCategories(categoryQuery: String): List<QuestionEntity>

    /** Returns [amount] randomly selected questions directly via SQL `ORDER BY RANDOM()`. */
    @Query("SELECT * FROM questions ORDER BY RANDOM() LIMIT :amount")
    suspend fun getRandomQuestions(amount: Int): List<QuestionEntity>

    /** Returns the total number of stored questions. */
    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    /** Returns all questions ordered by difficulty, ascending. */
    @Query("SELECT * FROM questions ORDER BY difficulty ASC")
    suspend fun getQuestionsSortedByDifficulty(): List<QuestionEntity>

    /** Returns all questions ordered by category name, ascending. */
    @Query("SELECT * FROM questions ORDER BY category ASC")
    suspend fun getQuestionsSortedByCategory(): List<QuestionEntity>
}
