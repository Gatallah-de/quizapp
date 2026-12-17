package dev.quizapp.data.repository

import dev.quizapp.data.local.dao.GameResultDao
import dev.quizapp.data.local.dao.ScoreDao
import dev.quizapp.data.local.entity.GameResultEntity
import dev.quizapp.data.local.entity.ScoreEntity
import dev.quizapp.domain.GameMode
import dev.quizapp.domain.QuizRound
import kotlinx.coroutines.flow.Flow

/**
 * Mediates access to persisted [ScoreEntity] data.
 *
 * A [ScoreEntity] represents the summary of one finished game round
 * (player name, points, mode). Used by the scoreboard screens.
 *
 * Deleting a score also deletes its per-question results
 * ([dev.quizapp.data.local.entity.GameResultEntity]), which are only
 * reachable through their score and would otherwise be left orphaned.
 *
 * @property scoreDao Room DAO used for the actual database access.
 * @property gameResultDao DAO for the per-question results linked to each score.
 */
class ScoreRepository(
    private val scoreDao: ScoreDao,
    private val gameResultDao: GameResultDao
) {

    /**
     * Persists a finished [round]: one [ScoreEntity] per player, each with the
     * per-question results of that player's questions. Unanswered questions
     * are stored as incorrect with an empty answer.
     *
     * @param date Human-readable timestamp stored with every score.
     */
    suspend fun saveRound(round: QuizRound, mode: GameMode, date: String) {
        round.playerNames.forEachIndexed { player, name ->
            val scoreId = scoreDao.insertScore(
                ScoreEntity(playerName = name, score = round.scores[player], mode = mode, date = date)
            ).toInt()
            val results = round.questionIndicesOf(player).map { index ->
                val question = round.questions[index]
                val given = round.answers[index].orEmpty()
                GameResultEntity(
                    scoreId = scoreId,
                    questionText = question.question,
                    correctAnswer = question.correctAnswer,
                    selectedAnswer = given,
                    isCorrect = given == question.correctAnswer
                )
            }
            gameResultDao.insertResults(results)
        }
    }

    /**
     * Emits the scores to show on the scoreboard, highest points first: all
     * scores when [mode] is `null`, otherwise only those of that mode. Emits
     * again whenever scores are added or deleted.
     */
    fun observeScores(mode: GameMode?): Flow<List<ScoreEntity>> =
        if (mode == null) scoreDao.observeScoresSortedByScore() else scoreDao.observeScoresByMode(mode)

    /**
     * Returns the score with the given [id], or `null` if none exists.
     */
    suspend fun getScoreById(id: Int): ScoreEntity? {
        return scoreDao.getScoreById(id)
    }

    /**
     * Deletes the score with the given [id] together with its per-question results.
     */
    suspend fun deleteScoreById(id: Int) {
        gameResultDao.deleteResultsByScoreId(id)
        scoreDao.deleteScoreById(id)
    }

    /**
     * Deletes every score and every per-question result from the database.
     */
    suspend fun deleteAllScores() {
        gameResultDao.deleteAllResults()
        scoreDao.deleteAllScores()
    }
}
