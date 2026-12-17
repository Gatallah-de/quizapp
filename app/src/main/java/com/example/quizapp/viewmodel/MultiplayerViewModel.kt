package com.example.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.quizapp.data.local.database.DatabaseProvider
import com.example.quizapp.data.local.entity.GameResultEntity
import com.example.quizapp.data.local.entity.QuestionEntity
import com.example.quizapp.data.local.entity.ScoreEntity
import com.example.quizapp.data.repository.CategoryRepository
import com.example.quizapp.data.repository.GameResultRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.data.repository.ScoreRepository
import com.example.quizapp.utils.filterBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Immutable UI state for the local multiplayer setup, gameplay and result screens.
 *
 * Players take turns answering questions on a single device; [currentIndex]
 * counts every answered question across all players and is used (together
 * with [playerNames]) to derive whose turn it currently is.
 *
 * @property isLoading `true` while questions are being loaded/filtered for a new game.
 * @property gameStarted `true` once a game has been successfully started.
 * @property noQuestionsFound `true` if [MultiplayerViewModel.startGame] found no matching questions.
 * @property categories Available question categories, used to populate the setup screen.
 * @property questions The questions selected for the current game round, evenly split across players.
 * @property playerNames Names of the participating players, in turn order.
 * @property currentIndex Index of the question currently being displayed (counts across all players).
 * @property scores Running score per player, indexed the same way as [playerNames].
 * @property selectedAnswer The answer the current player picked for the current question, if any.
 * @property answerSelected `true` once the current question has been answered (locks further input).
 * @property answersGiven Map of question index to the answer that was selected.
 * @property isFinished `true` once all questions have been answered and the round is over.
 */
data class MultiplayerUiState(
    val isLoading: Boolean = false,
    val gameStarted: Boolean = false,
    val noQuestionsFound: Boolean = false,
    val categories: List<String> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val playerNames: List<String> = emptyList(),
    val currentIndex: Int = 0,
    val scores: List<Int> = emptyList(),
    val selectedAnswer: String? = null,
    val answerSelected: Boolean = false,
    val answersGiven: Map<Int, String> = emptyMap(),
    val isFinished: Boolean = false
) {
    /** Index (into [playerNames]/[scores]) of the player whose turn it currently is. */
    val currentPlayerIndex: Int
        get() = if (playerNames.isEmpty()) 0 else currentIndex % playerNames.size

    /** Name of the player whose turn it currently is. */
    val currentPlayerName: String
        get() = playerNames.getOrElse(currentPlayerIndex) { "" }

    /** Number of questions each player answers over the course of the round. */
    val questionsPerPlayer: Int
        get() = if (playerNames.isEmpty()) 0 else questions.size / playerNames.size
}

/**
 * Drives the local (single-device, pass-and-play) multiplayer quiz flow:
 * player/category/difficulty selection, answering questions in turn order,
 * per-player scoring and persisting each player's result at the end.
 *
 * State is exposed as a single [MultiplayerUiState] via [uiState] and mutated
 * through the public functions below, following a unidirectional data flow.
 */
class MultiplayerViewModel(
    private val questionRepository: QuestionRepository,
    private val scoreRepository: ScoreRepository,
    private val gameResultRepository: GameResultRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    companion object {
        /** Factory that wires up a [MultiplayerViewModel] with its repositories from the app-scoped [DatabaseProvider]. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = DatabaseProvider.getDatabase(checkNotNull(this[APPLICATION_KEY]))
                MultiplayerViewModel(
                    QuestionRepository(db.questionDao()),
                    ScoreRepository(db.scoreDao()),
                    GameResultRepository(db.gameResultDao()),
                    CategoryRepository(db.categoryDao())
                )
            }
        }
    }

    private val _uiState = MutableStateFlow(MultiplayerUiState())
    val uiState: StateFlow<MultiplayerUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val categories = categoryRepository.ensureSeeded().map { it.name }
            _uiState.update { it.copy(categories = categories) }
        }
    }

    /**
     * Starts a new multiplayer round for [playerNames].
     *
     * Loads (and seeds, if necessary) all questions, filters them by
     * [category]/[difficulty] (falling back to the unfiltered pool if the
     * filter matches nothing), then randomly picks enough questions for
     * [questionsPerPlayer] questions per player and trims the result down to
     * a multiple of the player count so every player answers equally many
     * questions. If no questions are available at all,
     * [MultiplayerUiState.noQuestionsFound] is set instead of starting the game.
     */
    fun startGame(playerNames: List<String>, category: String, difficulty: String, questionsPerPlayer: Int) {
        // Clear the previous round right away: the game screen reacts to isFinished
        // before the new questions have loaded.
        _uiState.update { MultiplayerUiState(isLoading = true, categories = it.categories) }
        viewModelScope.launch {
            val all = questionRepository.ensureSeeded()
            val pool = all.filterBy(category, difficulty).ifEmpty { all }
            // Trim to a multiple of the player count so every player answers equally many questions.
            val questions = pool.shuffled()
                .take(questionsPerPlayer * playerNames.size)
                .let { it.take(it.size / playerNames.size * playerNames.size) }

            if (questions.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, noQuestionsFound = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false, gameStarted = true,
                        questions = questions, playerNames = playerNames,
                        currentIndex = 0, scores = List(playerNames.size) { 0 },
                        selectedAnswer = null, answerSelected = false,
                        answersGiven = emptyMap(), isFinished = false
                    )
                }
            }
        }
    }

    /**
     * Records [answer] as the current player's choice for the current question.
     *
     * No-op if an answer has already been selected for this question
     * (prevents changing the answer after the fact). Updates only the
     * current player's score if the answer is correct.
     */
    fun selectAnswer(answer: String) {
        val state = _uiState.value
        if (state.answerSelected) return
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        val isCorrect = answer == question.correctAnswer
        _uiState.update {
            it.copy(
                selectedAnswer = answer,
                answerSelected = true,
                scores = if (isCorrect) {
                    it.scores.mapIndexed { index, score ->
                        if (index == it.currentPlayerIndex) score + 1 else score
                    }
                } else it.scores,
                answersGiven = it.answersGiven + (it.currentIndex to answer)
            )
        }
    }

    /**
     * Advances to the next question (and thus the next player's turn), or
     * finishes and persists every player's result if the last question has
     * already been answered.
     *
     * Ignored once the round is finished, so a repeated tap on the last
     * question's button cannot persist the results twice.
     */
    fun nextQuestion() {
        val state = _uiState.value
        if (state.isFinished) return
        val next = state.currentIndex + 1
        if (next >= state.questions.size) {
            saveScores(state)
            _uiState.update { it.copy(isFinished = true) }
        } else {
            _uiState.update {
                it.copy(currentIndex = next, selectedAnswer = null, answerSelected = false)
            }
        }
    }

    /**
     * Persists a final [ScoreEntity] per player together with a
     * [GameResultEntity] for each question that specific player answered,
     * so every player's round can later be reviewed independently on the
     * score detail screen.
     */
    private fun saveScores(state: MultiplayerUiState) {
        viewModelScope.launch {
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
            state.playerNames.forEachIndexed { playerIndex, playerName ->
                val scoreId = scoreRepository.insertScore(
                    ScoreEntity(playerName = playerName, score = state.scores[playerIndex], mode = "Multiplayer", date = date)
                )
                val results = state.questions.withIndex()
                    .filter { (index, _) -> index % state.playerNames.size == playerIndex }
                    .map { (index, question) ->
                        val given = state.answersGiven[index] ?: ""
                        GameResultEntity(
                            scoreId = scoreId.toInt(),
                            questionText = question.question,
                            correctAnswer = question.correctAnswer,
                            selectedAnswer = given,
                            isCorrect = given == question.correctAnswer
                        )
                    }
                gameResultRepository.insertResults(results)
            }
        }
    }

    /**
     * Resets the game state back to the setup screen, keeping the already
     * loaded [MultiplayerUiState.categories] so they don't need to be reloaded.
     */
    fun reset() {
        _uiState.update { MultiplayerUiState(categories = it.categories) }
    }
}
