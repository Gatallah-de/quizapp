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
import dev.quizapp.domain.Difficulty
import dev.quizapp.utils.filterBy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the question management (list + form) screens.
 *
 * @property isLoading `true` until the questions have been loaded for the first time.
 * @property categories Available question categories, used to populate filter/form dropdowns.
 * @property allQuestions Every question currently stored, unfiltered.
 * @property filteredQuestions The subset of [allQuestions] matching the current
 *   [searchQuery], [selectedCategory] and [selectedDifficulty] — what the list screen displays.
 * @property searchQuery Free-text search entered by the user.
 * @property selectedCategory Currently active category filter, or `null` for all.
 * @property selectedDifficulty Currently active difficulty filter, or `null` for all.
 */
data class QuestionManagementUiState(
    val isLoading: Boolean = true,
    val categories: List<String> = emptyList(),
    val allQuestions: List<QuestionEntity> = emptyList(),
    val filteredQuestions: List<QuestionEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedDifficulty: Difficulty? = null
)

/**
 * Drives the question management screens: listing, searching/filtering,
 * creating, editing and deleting quiz questions.
 *
 * State is exposed as a single [QuestionManagementUiState] via [uiState] and
 * mutated through the public functions below, following a unidirectional
 * data flow. Questions and categories are observed from the database, so the
 * list updates by itself after every insert, update or delete. Filtering is
 * applied client-side against [QuestionManagementUiState.allQuestions] so it
 * stays responsive without round-tripping to the database on every keystroke.
 */
class QuestionManagementViewModel(
    private val questionRepository: QuestionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    companion object {
        /** Factory that wires up a [QuestionManagementViewModel] with its repositories from the app-scoped [DatabaseProvider]. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = DatabaseProvider.getDatabase(checkNotNull(this[APPLICATION_KEY]))
                QuestionManagementViewModel(
                    QuestionRepository(db.questionDao()),
                    CategoryRepository(db.categoryDao())
                )
            }
        }
    }

    private val _uiState = MutableStateFlow(QuestionManagementUiState())

    private val userMessages = UserMessages()

    /** One-shot error messages (string resource ids) for the user. */
    val messages: Flow<Int> = userMessages.messages
    val uiState: StateFlow<QuestionManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.observeCategoryNames()
                .catch { userMessages.report(it, R.string.error_load_questions) }
                .collect { categories -> _uiState.update { it.copy(categories = categories) } }
        }
        viewModelScope.launch {
            questionRepository.observeAllQuestions()
                .catch {
                    userMessages.report(it, R.string.error_load_questions)
                    _uiState.update { state -> state.copy(isLoading = false) }
                }
                .collect { questions ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        allQuestions = questions,
                        filteredQuestions = questions.filterBy(state.selectedCategory, state.selectedDifficulty, state.searchQuery)
                    )
                }
            }
        }
    }

    /**
     * Updates the search text and re-filters [QuestionManagementUiState.allQuestions] accordingly.
     */
    fun setSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredQuestions = state.allQuestions.filterBy(state.selectedCategory, state.selectedDifficulty, query)
            )
        }
    }

    /**
     * Updates the active category filter and re-filters the question list accordingly.
     */
    fun setCategory(category: String?) {
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                filteredQuestions = state.allQuestions.filterBy(category, state.selectedDifficulty, state.searchQuery)
            )
        }
    }

    /**
     * Updates the active difficulty filter and re-filters the question list accordingly.
     */
    fun setDifficulty(difficulty: Difficulty?) {
        _uiState.update { state ->
            state.copy(
                selectedDifficulty = difficulty,
                filteredQuestions = state.allQuestions.filterBy(state.selectedCategory, difficulty, state.searchQuery)
            )
        }
    }

    /** Deletes [question]; the list updates through the observed questions. */
    fun deleteQuestion(question: QuestionEntity) {
        launchCatching(userMessages, R.string.error_delete) { questionRepository.deleteQuestion(question) }
    }

    /**
     * Deletes every question. Sample data is only seeded when the database is
     * first created, so the list stays empty until the user restores it.
     */
    fun deleteAllQuestions() {
        launchCatching(userMessages, R.string.error_delete) { questionRepository.deleteAllQuestions() }
    }

    /**
     * Re-inserts any missing sample questions (see
     * [QuestionRepository.restoreSeedQuestions]) without touching questions
     * the user added themselves.
     */
    fun restoreInitialQuestions() {
        launchCatching(userMessages, R.string.error_restore_questions) { questionRepository.restoreSeedQuestions() }
    }

    /**
     * Creates or updates [question], depending on whether it already has a
     * persisted id (`0` means "new").
     */
    fun saveQuestion(question: QuestionEntity) {
        launchCatching(userMessages, R.string.error_save_question) {
            if (question.id == 0) questionRepository.insertQuestion(question)
            else questionRepository.updateQuestion(question)
        }
    }
}
