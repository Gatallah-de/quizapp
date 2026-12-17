package dev.quizapp.domain

import dev.quizapp.data.local.entity.QuestionEntity

/**
 * Immutable state of one quiz round, shared by singleplayer (one player) and
 * local multiplayer (several players taking turns on one device).
 *
 * Players answer in turn: question `i` belongs to player `i % playerNames.size`.
 * Scores are derived from [answers], so they can never disagree with what
 * was actually answered.
 *
 * @property questions The round's questions, in play order.
 * @property playerNames Names of the players, in turn order (at least one).
 * @property currentIndex Index of the question currently shown.
 * @property answers The answer given for each question index answered so far.
 * @property isFinished `true` once the player moved on from the last question.
 */
data class QuizRound(
    val questions: List<QuestionEntity>,
    val playerNames: List<String>,
    val currentIndex: Int = 0,
    val answers: Map<Int, String> = emptyMap(),
    val isFinished: Boolean = false
) {
    init {
        require(questions.isNotEmpty()) { "A round needs at least one question" }
        require(playerNames.isNotEmpty()) { "A round needs at least one player" }
    }

    val currentQuestion: QuestionEntity get() = questions[currentIndex]
    val currentPlayerIndex: Int get() = currentIndex % playerNames.size
    val currentPlayerName: String get() = playerNames[currentPlayerIndex]

    /** The answer given to the current question, or `null` if not answered yet. */
    val currentAnswer: String? get() = answers[currentIndex]
    val isCurrentAnswered: Boolean get() = currentIndex in answers
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
    val questionsPerPlayer: Int get() = questions.size / playerNames.size

    /** Indices of the questions that belong to the player at [playerIndex]. */
    fun questionIndicesOf(playerIndex: Int): List<Int> =
        questions.indices.filter { it % playerNames.size == playerIndex }

    /** Correct answers per player, in [playerNames] order. */
    val scores: List<Int>
        get() = playerNames.indices.map { player ->
            questionIndicesOf(player).count { answers[it] == questions[it].correctAnswer }
        }

    /** Records [answer] for the current question; ignored if it is already answered or the round is over. */
    fun answer(answer: String): QuizRound =
        if (isFinished || isCurrentAnswered) this else copy(answers = answers + (currentIndex to answer))

    /**
     * Moves to the next question, or finishes the round after the last one.
     * Ignored once the round is finished, so the round can only finish once.
     */
    fun next(): QuizRound = when {
        isFinished -> this
        isLastQuestion -> copy(isFinished = true)
        else -> copy(currentIndex = currentIndex + 1)
    }

    companion object {
        /**
         * Starts a round with up to [questionsPerPlayer] random questions from
         * [pool] for each of [playerNames]. The selection is trimmed to a
         * multiple of the player count so everyone answers equally many.
         *
         * @return the new round, or `null` if not even one question per player is available.
         */
        fun start(pool: List<QuestionEntity>, playerNames: List<String>, questionsPerPlayer: Int): QuizRound? {
            if (playerNames.isEmpty() || questionsPerPlayer <= 0) return null
            val picked = pool.shuffled().take(questionsPerPlayer * playerNames.size)
            val fair = picked.take(picked.size / playerNames.size * playerNames.size)
            return if (fair.isEmpty()) null else QuizRound(fair, playerNames)
        }
    }
}
