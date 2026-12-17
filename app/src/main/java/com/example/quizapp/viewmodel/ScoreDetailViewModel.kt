package com.example.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.quizapp.data.local.database.DatabaseProvider
import com.example.quizapp.data.local.entity.GameResultEntity
import com.example.quizapp.data.repository.GameResultRepository
import com.example.quizapp.data.repository.ScoreRepository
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
    val uiState: StateFlow<ScoreDetailUiState> = _uiState.asStateFlow()

    /**
     * Loads the score with the given [scoreId] (for the player's name) and its per-question results.
     */
    fun loadResults(scoreId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val playerName = scoreRepository.getScoreById(scoreId)?.playerName.orEmpty()
            val results = gameResultRepository.getResultsByScoreId(scoreId)
            _uiState.update { it.copy(isLoading = false, playerName = playerName, results = results) }
        }
    }
}
