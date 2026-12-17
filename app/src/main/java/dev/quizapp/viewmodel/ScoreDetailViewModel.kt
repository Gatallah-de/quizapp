package dev.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.quizapp.R
import dev.quizapp.data.local.database.DatabaseProvider
import dev.quizapp.data.local.entity.GameResultEntity
import dev.quizapp.data.repository.GameResultRepository
import dev.quizapp.data.repository.ScoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the score detail (per-question review) screen.
 *
 * @property isLoading `true` while the results are being loaded from the database.
 * @property playerName Name of the player the selected score belongs to.
 * @property results The per-question answers/results belonging to the selected score.
 */
data class ScoreDetailUiState(
    val isLoading: Boolean = true,
    val playerName: String = "",
    val results: List<GameResultEntity> = emptyList()
)

/**
 * Drives the score detail screen, showing how each individual question of a
 * finished game was answered (correct/incorrect, chosen answer).
 */
class ScoreDetailViewModel(
    private val gameResultRepository: GameResultRepository,
    private val scoreRepository: ScoreRepository
) : ViewModel() {

    companion object {
        /** Factory that wires up a [ScoreDetailViewModel] with its repository from the app-scoped [DatabaseProvider]. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = DatabaseProvider.getDatabase(checkNotNull(this[APPLICATION_KEY]))
                ScoreDetailViewModel(GameResultRepository(db.gameResultDao()), ScoreRepository(db.scoreDao(), db.gameResultDao()))
            }
        }
    }

    private val _uiState = MutableStateFlow(ScoreDetailUiState())

    private val userMessages = UserMessages()

    /** One-shot error messages (string resource ids) for the user. */
    val messages: Flow<Int> = userMessages.messages
    val uiState: StateFlow<ScoreDetailUiState> = _uiState.asStateFlow()

    /**
     * Loads the score with the given [scoreId] (for the player's name) and its per-question results.
     */
    fun loadResults(scoreId: Int) {
        _uiState.update { it.copy(isLoading = true) }
        launchCatching(
            userMessages, R.string.error_load_details,
            onError = { _uiState.update { it.copy(isLoading = false) } }
        ) {
            val playerName = scoreRepository.getScoreById(scoreId)?.playerName.orEmpty()
            val results = gameResultRepository.getResultsByScoreId(scoreId)
            _uiState.update { it.copy(isLoading = false, playerName = playerName, results = results) }
        }
    }
}
