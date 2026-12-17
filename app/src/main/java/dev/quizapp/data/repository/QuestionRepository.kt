package dev.quizapp.data.repository

import dev.quizapp.data.local.SeedData
import dev.quizapp.data.local.dao.QuestionDao
import dev.quizapp.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Mediates access to persisted [QuestionEntity] data for question management.
 *
 * Provides the CRUD access used by the question management screens and the
 * question loading for both game modes, as well as restoring the default
 * sample questions on request.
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

    /** Emits all stored questions, and again whenever the questions change. */
    fun observeAllQuestions(): Flow<List<QuestionEntity>> = questionDao.observeAllQuestions()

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
}
