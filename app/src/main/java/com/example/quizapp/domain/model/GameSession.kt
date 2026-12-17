package com.example.quizapp.domain.model

/**
 * Domain-level snapshot of an in-progress or finished singleplayer game session.
 *
 * Note: not currently wired up to any ViewModel — [com.example.quizapp.viewmodel.SingleplayerViewModel]
 * tracks equivalent state directly in its own `SingleplayerUiState` instead.
 * Kept here as the intended domain representation for future refactoring.
 *
 * @property playerName Name of the player.
 * @property selectedCategory Category chosen for this session.
 * @property difficulty Difficulty level chosen for this session.
 * @property totalQuestions Total number of questions in this session.
 * @property currentQuestionIndex Index of the question currently being answered.
 * @property score Number of correctly answered questions so far.
 * @property correctAnswers Total count of correct answers.
 * @property wrongAnswers Total count of incorrect answers.
 * @property isGameFinished Whether all questions have been answered.
 * @property startTime Epoch millis when the session started.
 * @property endTime Epoch millis when the session finished, or `null` while still in progress.
 */
data class GameSession(
    val playerName: String,
    val selectedCategory: String,
    val difficulty: String,
    val totalQuestions: Int,
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val isGameFinished: Boolean = false,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null
)
