package dev.quizapp.data

import dev.quizapp.data.local.dao.CategoryDao
import dev.quizapp.data.local.dao.GameResultDao
import dev.quizapp.data.local.dao.QuestionDao
import dev.quizapp.data.local.dao.ScoreDao
import dev.quizapp.data.local.entity.CategoryEntity
import dev.quizapp.data.local.entity.GameResultEntity
import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.data.local.entity.ScoreEntity
import dev.quizapp.domain.GameMode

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

    /** Test helper: every stored score (no longer part of [ScoreDao]). */
    suspend fun getAllScores(): List<ScoreEntity> = scores.toList()

    override suspend fun getScoresSortedByScore(): List<ScoreEntity> =
        scores.sortedByDescending { it.score }

    override suspend fun getScoresByMode(mode: GameMode): List<ScoreEntity> =
        scores.filter { it.mode == mode }.sortedByDescending { it.score }

    override suspend fun getScoreById(id: Int): ScoreEntity? = scores.find { it.id == id }

    override suspend fun deleteScoreById(id: Int) {
        scores.removeAll { it.id == id }
    }

    override suspend fun deleteAllScores() = scores.clear()
}

/** In-memory [CategoryDao]; pass [initial] to start from an already seeded database. */
class FakeCategoryDao(initial: List<CategoryEntity> = emptyList()) : CategoryDao {

    private val categories = mutableListOf<CategoryEntity>()
    private var nextId = 1

    init {
        initial.forEach { categories.add(if (it.id == 0) it.copy(id = nextId++) else it) }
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
