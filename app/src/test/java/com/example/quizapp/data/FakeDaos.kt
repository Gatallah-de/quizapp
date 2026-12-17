package com.example.quizapp.data

import com.example.quizapp.data.local.dao.CategoryDao
import com.example.quizapp.data.local.dao.GameResultDao
import com.example.quizapp.data.local.dao.QuestionDao
import com.example.quizapp.data.local.dao.ScoreDao
import com.example.quizapp.data.local.entity.CategoryEntity
import com.example.quizapp.data.local.entity.GameResultEntity
import com.example.quizapp.data.local.entity.QuestionEntity
import com.example.quizapp.data.local.entity.ScoreEntity

class FakeQuestionDao : QuestionDao {

    private val questions = mutableListOf<QuestionEntity>()
    private var nextId = 1

    override suspend fun insertQuestion(question: QuestionEntity) {
        val entity = if (question.id == 0) question.copy(id = nextId++) else question
        questions.removeAll { it.id == entity.id }
        questions.add(entity)
    }

    override suspend fun insertQuestions(questions: List<QuestionEntity>) {
        questions.forEach { insertQuestion(it) }
    }

    override suspend fun updateQuestion(question: QuestionEntity) {
        questions.replaceAll { if (it.id == question.id) question else it }
    }

    override suspend fun deleteQuestion(question: QuestionEntity) {
        questions.removeAll { it.id == question.id }
    }

    override suspend fun deleteAllQuestions() = questions.clear()

    override suspend fun getAllQuestions(): List<QuestionEntity> = questions.toList()

    override suspend fun getQuestionById(id: Int): QuestionEntity? = questions.find { it.id == id }

    override suspend fun getQuestionsByCategory(category: String): List<QuestionEntity> =
        questions.filter { it.category == category }

    override suspend fun getQuestionsByDifficulty(difficulty: String): List<QuestionEntity> =
        questions.filter { it.difficulty == difficulty }

    override suspend fun searchQuestions(searchQuery: String): List<QuestionEntity> =
        questions.filter { it.question.contains(searchQuery, ignoreCase = true) }

    override suspend fun searchCategories(categoryQuery: String): List<QuestionEntity> =
        questions.filter { it.category.contains(categoryQuery, ignoreCase = true) }

    override suspend fun getRandomQuestions(amount: Int): List<QuestionEntity> =
        questions.shuffled().take(amount)

    override suspend fun getQuestionCount(): Int = questions.size

    override suspend fun getQuestionsSortedByDifficulty(): List<QuestionEntity> =
        questions.sortedBy { it.difficulty }

    override suspend fun getQuestionsSortedByCategory(): List<QuestionEntity> =
        questions.sortedBy { it.category }
}

class FakeScoreDao : ScoreDao {

    private val scores = mutableListOf<ScoreEntity>()
    private var nextId = 1

    override suspend fun insertScore(score: ScoreEntity): Long {
        val entity = if (score.id == 0) score.copy(id = nextId++) else score
        scores.removeAll { it.id == entity.id }
        scores.add(entity)
        return entity.id.toLong()
    }

    override suspend fun getAllScores(): List<ScoreEntity> = scores.toList()

    override suspend fun getScoresSortedByScore(): List<ScoreEntity> =
        scores.sortedByDescending { it.score }

    override suspend fun getScoresByMode(mode: String): List<ScoreEntity> =
        scores.filter { it.mode == mode }.sortedByDescending { it.score }

    override suspend fun getHighestScore(): Int? = scores.maxOfOrNull { it.score }

    override suspend fun getAverageScore(): Float? =
        if (scores.isEmpty()) null else scores.map { it.score }.average().toFloat()

    override suspend fun getTotalGamesPlayed(): Int = scores.size

    override suspend fun getScoreById(id: Int): ScoreEntity? = scores.find { it.id == id }

    override suspend fun deleteScoreById(id: Int) {
        scores.removeAll { it.id == id }
    }

    override suspend fun deleteAllScores() = scores.clear()

    override suspend fun getRecentScores(): List<ScoreEntity> =
        scores.sortedByDescending { it.date }
}

/** In-memory [CategoryDao]; pass [initial] to start from an already seeded database. */
class FakeCategoryDao(initial: List<CategoryEntity> = emptyList()) : CategoryDao {

    private val categories = mutableListOf<CategoryEntity>()
    private var nextId = 1

    init {
        initial.forEach { categories.add(if (it.id == 0) it.copy(id = nextId++) else it) }
    }

    override suspend fun insertCategory(category: CategoryEntity) {
        categories.add(if (category.id == 0) category.copy(id = nextId++) else category)
    }

    override suspend fun insertCategories(categories: List<CategoryEntity>) {
        categories.forEach { insertCategory(it) }
    }

    override suspend fun getAllCategories(): List<CategoryEntity> = categories.toList()
}

class FakeGameResultDao : GameResultDao {

    private val results = mutableListOf<GameResultEntity>()
    private var nextId = 1

    override suspend fun insertResults(results: List<GameResultEntity>) {
        this.results.addAll(results.map { if (it.id == 0) it.copy(id = nextId++) else it })
    }

    override suspend fun getResultsByScoreId(scoreId: Int): List<GameResultEntity> =
        results.filter { it.scoreId == scoreId }

    override suspend fun deleteResultsByScoreId(scoreId: Int) {
        results.removeAll { it.scoreId == scoreId }
    }

    override suspend fun deleteAllResults() = results.clear()
}

/**
 * Wraps a [QuestionDao] so that reads suspend for [latencyMs], like real Room
 * queries that complete on a background executor. Lets tests observe the UI
 * state while a load is still in flight.
 */
class DelayedQuestionDao(
    private val delegate: QuestionDao,
    private val latencyMs: Long = 100
) : QuestionDao by delegate {
    override suspend fun getAllQuestions(): List<QuestionEntity> {
        val result = delegate.getAllQuestions()
        kotlinx.coroutines.delay(latencyMs)
        return result
    }
}
