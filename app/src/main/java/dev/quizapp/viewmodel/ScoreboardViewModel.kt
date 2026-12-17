package dev.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.quizapp.R
import dev.quizapp.data.local.database.DatabaseProvider
import dev.quizapp.data.local.entity.ScoreEntity
import dev.quizapp.data.repository.ScoreRepository
import dev.quizapp.domain.GameMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the scoreboard screen.
 *
 * @property isLoading `true` until the scores for [selectedMode] have been loaded.
 * @property scores The scores to display, already sorted/filtered according to [selectedMode].
 * @property selectedMode Currently active game-mode filter, or `null` for all modes.
 */
data class ScoreboardUiState(
    val isLoading: Boolean = true,
    val scores: List<ScoreEntity> = emptyList(),
    val selectedMode: GameMode? = null
)

/**
 * Drives the scoreboard screen: listing past game results, filtering them by
 * game mode, and deleting individual or all scores via its options menu.
 *
 * Scores are observed from the database for the selected mode, so the list
 * is current even when the screen's ViewModel outlives a finished game.
 */
@OptIn(ExperimentalCoroutinesApi::class)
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

    private val userMessages = UserMessages()

    /** One-shot error messages (string resource ids) for the user. */
    val messages: Flow<Int> = userMessages.messages
    val uiState: StateFlow<ScoreboardUiState> = _uiState.asStateFlow()

    private val selectedMode = MutableStateFlow<GameMode?>(null)

    init {
        viewModelScope.launch {
            selectedMode
                .flatMapLatest { mode -> scoreRepository.observeScores(mode) }
                .catch {
                    userMessages.report(it, R.string.error_load_scores)
                    _uiState.update { state -> state.copy(isLoading = false) }
                }
                .collect { scores -> _uiState.update { it.copy(isLoading = false, scores = scores) } }
        }
    }

    /**
     * Shows only scores of [mode], or every score when `null`, highest points
     * first.
     */
    fun selectMode(mode: GameMode?) {
        if (mode == selectedMode.value) return
        _uiState.update { it.copy(isLoading = true, selectedMode = mode) }
        selectedMode.value = mode
    }

    /** Deletes a single [score]; the list updates through the observed scores. */
    fun deleteScore(score: ScoreEntity) {
        launchCatching(userMessages, R.string.error_delete) { scoreRepository.deleteScoreById(score.id) }
    }

    /** Deletes every stored score; the list updates through the observed scores. */
    fun deleteAllScores() {
        launchCatching(userMessages, R.string.error_delete) { scoreRepository.deleteAllScores() }
    }
}
