package dev.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.quizapp.R
import dev.quizapp.data.local.database.DatabaseProvider
import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.data.repository.CategoryRepository
import dev.quizapp.data.repository.QuestionRepository
import dev.quizapp.data.repository.ScoreRepository
import dev.quizapp.domain.Difficulty
import dev.quizapp.domain.GameMode
import dev.quizapp.domain.QuizRound
import dev.quizapp.utils.filterBy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI state of the setup, game and result screens of one game mode.
 *
 * @property isLoading `true` while questions for a new round are being loaded.
 * @property noQuestionsFound `true` if the chosen settings matched too few
 *   questions to start a round.
 * @property categories Category names offered on the setup screen.
 * @property round The round being played or just finished, or `null` before
 *   the first round and after [GameViewModel.reset].
 */
data class GameUiState(
    val isLoading: Boolean = false,
    val noQuestionsFound: Boolean = false,
    val categories: List<String> = emptyList(),
    val round: QuizRound? = null
) {
    val gameStarted: Boolean get() = round != null
    val isFinished: Boolean get() = round?.isFinished == true
    val questions: List<QuestionEntity> get() = round?.questions.orEmpty()
    val playerNames: List<String> get() = round?.playerNames.orEmpty()
    val currentIndex: Int get() = round?.currentIndex ?: 0
    val currentPlayerIndex: Int get() = round?.currentPlayerIndex ?: 0
    val currentPlayerName: String get() = round?.currentPlayerName.orEmpty()
    val scores: List<Int> get() = round?.scores.orEmpty()
    val questionsPerPlayer: Int get() = round?.questionsPerPlayer ?: 0
    val selectedAnswer: String? get() = round?.currentAnswer
    val answerSelected: Boolean get() = round?.isCurrentAnswered == true
    val answersGiven: Map<Int, String> get() = round?.answers.orEmpty()
}

/**
 * Drives a quiz round for one [mode]: singleplayer is a round with one
 * player, multiplayer one with several players taking turns. The game rules
 * live in [QuizRound]; this class loads questions, applies the setup filters
 * and saves the finished round.
 *
 * The app keeps one instance per mode (see [factory]).
 */
class GameViewModel(
    private val mode: GameMode,
    private val questionRepository: QuestionRepository,
    private val scoreRepository: ScoreRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    companion object {
        /** Factory for the [GameViewModel] of the given [mode]. */
        fun factory(mode: GameMode): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = DatabaseProvider.getDatabase(checkNotNull(this[APPLICATION_KEY]))
                GameViewModel(
                    mode,
                    QuestionRepository(db.questionDao()),
                    ScoreRepository(db.scoreDao(), db.gameResultDao()),
                    CategoryRepository(db.categoryDao())
                )
            }
        }
    }

    private val _uiState = MutableStateFlow(GameUiState())

    private val userMessages = UserMessages()

    /** One-shot error messages (string resource ids) for the user. */
    val messages: Flow<Int> = userMessages.messages
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.observeCategoryNames()
                .catch { userMessages.report(it, R.string.error_load_questions) }
                .collect { categories -> _uiState.update { it.copy(categories = categories) } }
        }
    }

    /**
     * Starts a new round for [playerNames] with up to [questionsPerPlayer]
     * random questions each, filtered by [category] and [difficulty] (`null`
     * = any). If too few questions match, [GameUiState.noQuestionsFound] is
     * set instead, so the player can change the settings rather than silently
     * getting questions they did not choose.
     */
    fun startGame(playerNames: List<String>, category: String?, difficulty: Difficulty?, questionsPerPlayer: Int) {
        // Clear the previous round right away: the game screen reacts to isFinished
        // before the new questions have loaded.
        _uiState.update { GameUiState(isLoading = true, categories = it.categories) }
        launchCatching(
            userMessages, R.string.error_load_questions,
            onError = { _uiState.update { it.copy(isLoading = false) } }
        ) {
            val pool = questionRepository.getAllQuestions().filterBy(category, difficulty)
            val round = QuizRound.start(pool, playerNames, questionsPerPlayer)
            _uiState.update { it.copy(isLoading = false, noQuestionsFound = round == null, round = round) }
        }
    }

    /** Records [answer] for the current question; later selections for the same question are ignored. */
    fun selectAnswer(answer: String) {
        _uiState.update { state -> state.copy(round = state.round?.answer(answer)) }
    }

    /**
     * Advances to the next question, or finishes and saves the round after
     * the last one. Ignored once the round is finished, so a repeated tap on
     * the last question's button cannot save the round twice.
     */
    fun nextQuestion() {
        val round = _uiState.value.round ?: return
        if (round.isFinished) return
        val next = round.next()
        _uiState.update { it.copy(round = next) }
        if (next.isFinished) {
            launchCatching(userMessages, R.string.error_save_result) {
                val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
                scoreRepository.saveRound(next, mode, date)
            }
        }
    }

    /** Discards the current round, keeping the loaded categories. */
    fun reset() {
        _uiState.update { GameUiState(categories = it.categories) }
    }
}
