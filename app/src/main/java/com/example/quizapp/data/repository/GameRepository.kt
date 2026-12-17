package com.example.quizapp.data.repository

import com.example.quizapp.data.local.dao.QuestionDao
import com.example.quizapp.data.local.entity.QuestionEntity

/**
 * Read-oriented repository providing the questions needed to run a quiz game.
 *
 * Unlike [QuestionRepository] (which handles CRUD for question management),
 * this repository focuses on the queries needed while a singleplayer or
 * multiplayer round is being played, e.g. picking random questions.
 *
 * @property questionDao Room DAO used for the actual database access.
 */
class GameRepository(
    private val questionDao: QuestionDao
) {

    /**
     * Returns all questions currently stored in the database.
     */
    suspend fun getAllQuestions(): List<QuestionEntity> {
        return questionDao.getAllQuestions()
    }

    /**
     * Returns the question with the given [id], or `null` if none exists.
     */
    suspend fun getQuestionById(id: Int): QuestionEntity? {
        return questionDao.getQuestionById(id)
    }

    /**
     * Returns all questions belonging to the given [category].
     */
    suspend fun getQuestionsByCategory(category: String): List<QuestionEntity> {
        return questionDao.getQuestionsByCategory(category)
    }

    /**
     * Returns all questions matching the given [difficulty] level.
     */
    suspend fun getQuestionsByDifficulty(difficulty: String): List<QuestionEntity> {
        return questionDao.getQuestionsByDifficulty(difficulty)
    }

    /**
     * Returns all questions whose text or category matches the given [query].
     */
    suspend fun searchQuestions(query: String): List<QuestionEntity> {
        return questionDao.searchQuestions(query)
    }

    /**
     * Returns up to [amount] randomly selected, non-repeating questions.
     *
     * If fewer than [amount] questions exist in total, all of them are
     * returned.
     */
    suspend fun getRandomQuestions(amount: Int): List<QuestionEntity> {
        return questionDao.getAllQuestions().shuffled().take(amount)
    }

    /**
     * Returns the total number of questions stored in the database.
     */
    suspend fun getQuestionCount(): Int {
        return questionDao.getAllQuestions().size
    }

    /**
     * Returns a single random question, or `null` if none exist.
     */
    suspend fun getRandomQuestion(): QuestionEntity? {
        return questionDao.getAllQuestions().randomOrNull()
    }
}
