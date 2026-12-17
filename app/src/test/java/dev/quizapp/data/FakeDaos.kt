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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory [QuestionDao]. The table is a [MutableStateFlow], so the observe
 * queries emit again after every write, like Room's Flow queries.
 */
class FakeQuestionDao : QuestionDao {

    private val questions = MutableStateFlow<List<QuestionEntity>>(emptyList())
    private var nextId = 1

    override suspend fun insertQuestion(question: QuestionEntity) {
        val entity = if (question.id == 0) question.copy(id = nextId++) else question
        questions.update { list -> list.filterNot { it.id == entity.id } + entity }
    }

    override suspend fun insertQuestions(questions: List<QuestionEntity>) {
        questions.forEach { insertQuestion(it) }
    }

    override suspend fun updateQuestion(question: QuestionEntity) {
        questions.update { list -> list.map { if (it.id == question.id) question else it } }
    }

    override suspend fun deleteQuestion(question: QuestionEntity) {
        questions.update { list -> list.filterNot { it.id == question.id } }
    }

    override suspend fun deleteAllQuestions() {
        questions.value = emptyList()
    }

    override suspend fun getAllQuestions(): List<QuestionEntity> = questions.value

    override fun observeAllQuestions(): Flow<List<QuestionEntity>> = questions
}

/** In-memory [ScoreDao] backed by a [MutableStateFlow] (see [FakeQuestionDao]). */
class FakeScoreDao : ScoreDao {

    private val scores = MutableStateFlow<List<ScoreEntity>>(emptyList())
    private var nextId = 1

    override suspend fun insertScore(score: ScoreEntity): Long {
        val entity = if (score.id == 0) score.copy(id = nextId++) else score
        scores.update { list -> list.filterNot { it.id == entity.id } + entity }
        return entity.id.toLong()
    }

    /** Test helper: every stored score (not part of [ScoreDao]). */
    fun getAllScores(): List<ScoreEntity> = scores.value

    override fun observeScoresSortedByScore(): Flow<List<ScoreEntity>> =
        scores.map { list -> list.sortedByDescending { it.score } }

    override fun observeScoresByMode(mode: GameMode): Flow<List<ScoreEntity>> =
        scores.map { list -> list.filter { it.mode == mode }.sortedByDescending { it.score } }

    override suspend fun getScoreById(id: Int): ScoreEntity? = scores.value.find { it.id == id }

    override suspend fun deleteScoreById(id: Int) {
        scores.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun deleteAllScores() {
        scores.value = emptyList()
    }
}

/** In-memory [CategoryDao]; pass [initial] to start from an already seeded database. */
class FakeCategoryDao(initial: List<CategoryEntity> = emptyList()) : CategoryDao {

    private val categories = MutableStateFlow(
        initial.mapIndexed { index, category -> if (category.id == 0) category.copy(id = index + 1) else category }
    )

    override fun observeAllCategories(): Flow<List<CategoryEntity>> = categories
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

/** A [QuestionDao] whose every read and write fails, like a broken database. */
class FailingQuestionDao(private val delegate: QuestionDao = FakeQuestionDao()) : QuestionDao by delegate {
    override suspend fun getAllQuestions(): List<QuestionEntity> = throw IllegalStateException("disk I/O error")
    override suspend fun insertQuestion(question: QuestionEntity) = throw IllegalStateException("disk I/O error")
    override suspend fun updateQuestion(question: QuestionEntity) = throw IllegalStateException("disk I/O error")
}

/** A [ScoreDao] whose writes fail, like a full or read-only database. */
class FailingScoreDao(private val delegate: FakeScoreDao = FakeScoreDao()) : ScoreDao by delegate {
    override suspend fun insertScore(score: ScoreEntity): Long = throw IllegalStateException("database is full")
    override suspend fun deleteScoreById(id: Int) = throw IllegalStateException("database is full")
}
