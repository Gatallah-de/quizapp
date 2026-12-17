package com.example.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.quizapp.data.local.database.DatabaseProvider
import com.example.quizapp.data.local.entity.ScoreEntity
import com.example.quizapp.data.repository.ScoreRepository
import com.example.quizapp.utils.QuizOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the scoreboard screen.
 *
 * @property isLoading `true` while scores are being (re-)loaded from the database.
 * @property scores The scores to display, already sorted/filtered according to [selectedMode].
 * @property selectedMode Currently active game-mode filter (e.g. "Singleplayer",
 *   "Multiplayer"), or [QuizOptions.FILTER_ALL].
 */
data class ScoreboardUiState(
    val isLoading: Boolean = true,
    val scores: List<ScoreEntity> = emptyList(),
    val selectedMode: String = QuizOptions.FILTER_ALL
)

/**
 * Drives the scoreboard screen: listing past game results, filtering them by
 * game mode, and deleting individual or all scores via its options menu.
 */
class ScoreboardViewModel(
    private val scoreRepository: ScoreRepository
) : ViewModel() {

    companion object {
        /** Factory that wires up a [ScoreboardViewModel] with its repository from the app-scoped [DatabaseProvider]. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = DatabaseProvider.getDatabase(checkNotNull(this[APPLICATION_KEY]))
                ScoreboardViewModel(ScoreRepository(db.scoreDao(), db.gameResultDao()))
            }
        }
    }

    private val _uiState = MutableStateFlow(ScoreboardUiState())
    val uiState: StateFlow<ScoreboardUiState> = _uiState.asStateFlow()

    init { loadScores() }

    /**
     * (Re-)loads scores for the given [mode] (defaults to the currently
     * selected mode). Passing [QuizOptions.FILTER_ALL] loads every score,
     * sorted from highest to lowest; any other value loads only scores for
     * that specific game mode.
     */
    fun loadScores(mode: String = _uiState.value.selectedMode) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedMode = mode) }
            val scores = if (mode == QuizOptions.FILTER_ALL) scoreRepository.getScoresSortedByScore()
                         else scoreRepository.getScoresByMode(mode)
            _uiState.update { it.copy(isLoading = false, scores = scores) }
        }
    }

    /**
     * Deletes a single [score] and reloads the list.
     */
    fun deleteScore(score: ScoreEntity) {
        viewModelScope.launch {
            scoreRepository.deleteScoreById(score.id)
            loadScores()
        }
    }

    /**
     * Deletes every stored score and reloads the (now empty) list.
     */
    fun deleteAllScores() {
        viewModelScope.launch {
            scoreRepository.deleteAllScores()
            loadScores()
        }
    }
}
