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
 * Immutable UI state for the singleplayer setup, gameplay and result screens.
 *
 * @property isLoading `true` while questions are being loaded/filtered for a new game.
 * @property gameStarted `true` once a game has been successfully started.
 * @property noQuestionsFound `true` if [SingleplayerViewModel.startGame] found no matching questions.
 * @property categories Available question categories, used to populate the setup screen.
 * @property questions The questions selected for the current game round.
 * @property playerName Name entered by the player for this round.
 * @property currentIndex Index of the question currently being displayed.
 * @property score Number of correctly answered questions so far.
 * @property selectedAnswer The answer the player picked for the current question, if any.
 * @property answerSelected `true` once the current question has been answered (locks further input).
 * @property answersGiven Map of question index to the answer the player selected.
 * @property isFinished `true` once all questions have been answered and the round is over.
 */
data class SingleplayerUiState(
    val isLoading: Boolean = false,
    val gameStarted: Boolean = false,
    val noQuestionsFound: Boolean = false,
    val categories: List<String> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val playerName: String = "",
    val currentIndex: Int = 0,
    val score: Int = 0,
    val selectedAnswer: String? = null,
    val answerSelected: Boolean = false,
    val answersGiven: Map<Int, String> = emptyMap(),
    val isFinished: Boolean = false
)

/**
 * Drives the singleplayer quiz flow: category/difficulty selection, answering
 * questions one at a time, scoring and persisting the result at the end.
 *
 * State is exposed as a single [SingleplayerUiState] via [uiState] and mutated
 * through the public functions below, following a unidirectional data flow.
 */
class SingleplayerViewModel(
    private val questionRepository: QuestionRepository,
    private val scoreRepository: ScoreRepository,
    private val gameResultRepository: GameResultRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    companion object {
        /** Factory that wires up a [SingleplayerViewModel] with its repositories from the app-scoped [DatabaseProvider]. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = DatabaseProvider.getDatabase(checkNotNull(this[APPLICATION_KEY]))
                SingleplayerViewModel(
                    QuestionRepository(db.questionDao()),
                    ScoreRepository(db.scoreDao()),
                    GameResultRepository(db.gameResultDao()),
                    CategoryRepository(db.categoryDao())
                )
            }
        }
    }

    private val _uiState = MutableStateFlow(SingleplayerUiState())
    val uiState: StateFlow<SingleplayerUiState> = _uiState.asStateFlow()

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
     * Starts a new singleplayer round for [playerName].
     *
     * Loads (and seeds, if necessary) all questions, filters them by
     * [category]/[difficulty] and picks [questionCount] of them at random.
     * If the filter yields no matches, falls back to a random selection from
     * all questions; if none exist at all, [SingleplayerUiState.noQuestionsFound]
     * is set instead of starting the game.
     */
    fun startGame(playerName: String, category: String, difficulty: String, questionCount: Int) {
        // Clear the previous round right away: the game screen reacts to isFinished
        // before the new questions have loaded.
        _uiState.update { SingleplayerUiState(isLoading = true, categories = it.categories) }
        viewModelScope.launch {
            val all = questionRepository.ensureSeeded()
            val filtered = all.filterBy(category, difficulty).shuffled().take(questionCount)
            val questions = filtered.ifEmpty { all.shuffled().take(questionCount) }

            if (questions.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, noQuestionsFound = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false, gameStarted = true,
                        questions = questions, playerName = playerName,
                        currentIndex = 0, score = 0,
                        selectedAnswer = null, answerSelected = false,
                        answersGiven = emptyMap(), isFinished = false
                    )
                }
            }
        }
    }

    /**
     * Records [answer] as the player's choice for the current question.
     *
     * No-op if an answer has already been selected for this question
     * (prevents changing the answer after the fact). Updates the score if
     * the answer is correct.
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
                score = if (isCorrect) it.score + 1 else it.score,
                answersGiven = it.answersGiven + (it.currentIndex to answer)
            )
        }
    }

    /**
     * Advances to the next question, or finishes and persists the round if
     * the last question has already been answered.
     *
     * Ignored once the round is finished, so a repeated tap on the last
     * question's button cannot persist the round twice.
     */
    fun nextQuestion() {
        val state = _uiState.value
        if (state.isFinished) return
        val next = state.currentIndex + 1
        if (next >= state.questions.size) {
            saveScore(state)
            _uiState.update { it.copy(isFinished = true) }
        } else {
            _uiState.update {
                it.copy(currentIndex = next, selectedAnswer = null, answerSelected = false)
            }
        }
    }

    /**
     * Persists the final [ScoreEntity] for this round together with a
     * [GameResultEntity] for every answered question, so the round can later
     * be reviewed on the score detail screen.
     */
    private fun saveScore(state: SingleplayerUiState) {
        viewModelScope.launch {
            val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
            val scoreId = scoreRepository.insertScore(
                ScoreEntity(playerName = state.playerName, score = state.score, mode = "Singleplayer", date = date)
            )
            val results = state.questions.mapIndexed { index, question ->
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

    /**
     * Resets the game state back to the setup screen, keeping the already
     * loaded [SingleplayerUiState.categories] so they don't need to be reloaded.
     */
    fun reset() {
        _uiState.update { SingleplayerUiState(categories = it.categories) }
    }
}
