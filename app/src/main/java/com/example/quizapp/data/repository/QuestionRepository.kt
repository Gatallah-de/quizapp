package com.example.quizapp.data.repository

import com.example.quizapp.data.local.SeedData
import com.example.quizapp.data.local.dao.QuestionDao
import com.example.quizapp.data.local.entity.QuestionEntity

/**
 * Mediates access to persisted [QuestionEntity] data for question management.
 *
 * Provides full CRUD access used by the question management screens, as
 * well as seeding of default sample questions on first launch. For
 * gameplay-focused reads (e.g. random selection), see [GameRepository].
 *
 * @property questionDao Room DAO used for the actual database access.
 */
class QuestionRepository(
    private val questionDao: QuestionDao
) {

    /**
     * Inserts a single new [question] into the database.
     */
    suspend fun insertQuestion(question: QuestionEntity) {
        questionDao.insertQuestion(question)
    }

    /**
     * Inserts multiple [questions] into the database at once.
     */
    suspend fun insertQuestions(questions: List<QuestionEntity>) {
        questionDao.insertQuestions(questions)
    }

    /**
     * Persists changes to an existing [question] (matched by its id).
     */
    suspend fun updateQuestion(question: QuestionEntity) {
        questionDao.updateQuestion(question)
    }

    /**
     * Removes the given [question] from the database.
     */
    suspend fun deleteQuestion(question: QuestionEntity) {
        questionDao.deleteQuestion(question)
    }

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
     * Returns all questions whose text or category matches the given [query].
     */
    suspend fun searchQuestions(query: String): List<QuestionEntity> {
        return questionDao.searchQuestions(query)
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
     * Deletes every question from the database.
     */
    suspend fun deleteAllQuestions() {
        questionDao.deleteAllQuestions()
    }

    /**
     * Re-inserts the seed questions that are currently missing, matched by question text,
     * so questions the user added stay untouched and nothing is duplicated.
     *
     * @return the full list of questions after restoring.
     */
    suspend fun restoreSeedQuestions(): List<QuestionEntity> {
        val existingTexts = questionDao.getAllQuestions().mapTo(mutableSetOf()) { it.question }
        val missing = SeedData.sampleQuestions.filterNot { it.question in existingTexts }
        if (missing.isNotEmpty()) {
            questionDao.insertQuestions(missing)
        }
        return questionDao.getAllQuestions()
    }

    /**
     * Ensures the database contains at least the default set of sample questions.
     *
     * If no questions are present yet, [SeedData.sampleQuestions] is
     * inserted. Safe to call on every app start.
     *
     * @return the full list of questions after seeding (if it was needed).
     */
    suspend fun ensureSeeded(): List<QuestionEntity> {
        var questions = questionDao.getAllQuestions()
        if (questions.isEmpty()) {
            questionDao.insertQuestions(SeedData.sampleQuestions)
            questions = questionDao.getAllQuestions()
        }
        return questions
    }
}
