package com.example.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.quizapp.data.local.database.DatabaseProvider
import com.example.quizapp.data.local.entity.QuestionEntity
import com.example.quizapp.data.repository.CategoryRepository
import com.example.quizapp.data.repository.QuestionRepository
import com.example.quizapp.utils.QuizOptions
import com.example.quizapp.utils.filterBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the question management (list + form) screens.
 *
 * @property isLoading `true` while questions are being (re-)loaded from the database.
 * @property categories Available question categories, used to populate filter/form dropdowns.
 * @property allQuestions Every question currently stored, unfiltered.
 * @property filteredQuestions The subset of [allQuestions] matching the current
 *   [searchQuery], [selectedCategory] and [selectedDifficulty] — what the list screen displays.
 * @property searchQuery Free-text search entered by the user.
 * @property selectedCategory Currently active category filter, or [QuizOptions.FILTER_ALL].
 * @property selectedDifficulty Currently active difficulty filter, or [QuizOptions.FILTER_ALL].
 */
data class QuestionManagementUiState(
    val isLoading: Boolean = true,
    val categories: List<String> = emptyList(),
    val allQuestions: List<QuestionEntity> = emptyList(),
    val filteredQuestions: List<QuestionEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = QuizOptions.FILTER_ALL,
    val selectedDifficulty: String = QuizOptions.FILTER_ALL
)

/**
 * Drives the question management screens: listing, searching/filtering,
 * creating, editing and deleting quiz questions.
 *
 * State is exposed as a single [QuestionManagementUiState] via [uiState] and
 * mutated through the public functions below, following a unidirectional
 * data flow. Filtering is applied client-side against [QuestionManagementUiState.allQuestions]
 * so it stays responsive without round-tripping to the database on every keystroke.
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
    val uiState: StateFlow<QuestionManagementUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
        loadQuestions()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val categories = categoryRepository.ensureSeeded().map { it.name }
            _uiState.update { it.copy(categories = categories) }
        }
    }

    /**
     * (Re-)loads all questions from the database (seeding sample data first
     * if the table is empty) and re-applies the current filters.
     */
    fun loadQuestions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            applyQuestions(questionRepository.ensureSeeded())
        }
    }

    private fun applyQuestions(questions: List<QuestionEntity>) {
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                allQuestions = questions,
                filteredQuestions = questions.filterBy(state.selectedCategory, state.selectedDifficulty, state.searchQuery)
            )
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
    fun setCategory(category: String) {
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
    fun setDifficulty(difficulty: String) {
        _uiState.update { state ->
            state.copy(
                selectedDifficulty = difficulty,
                filteredQuestions = state.allQuestions.filterBy(state.selectedCategory, difficulty, state.searchQuery)
            )
        }
    }

    /**
     * Deletes [question] and reloads the list.
     */
    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            questionRepository.deleteQuestion(question)
            loadQuestions()
        }
    }

    /**
     * Deletes every question. Updates the state directly with an empty list
     * instead of via [loadQuestions], since that would call `ensureSeeded()`
     * and immediately re-insert the sample questions.
     */
    fun deleteAllQuestions() {
        viewModelScope.launch {
            questionRepository.deleteAllQuestions()
            // Not via loadQuestions(): ensureSeeded() would immediately restore the sample questions.
            applyQuestions(emptyList())
        }
    }

    /**
     * Re-inserts any missing sample questions (see
     * [QuestionRepository.restoreSeedQuestions]) without touching questions
     * the user added themselves.
     */
    fun restoreInitialQuestions() {
        viewModelScope.launch {
            applyQuestions(questionRepository.restoreSeedQuestions())
        }
    }

    /**
     * Creates or updates [question], depending on whether it already has a
     * persisted id (`0` means "new"), and reloads the list afterwards.
     */
    fun saveQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            if (question.id == 0) questionRepository.insertQuestion(question)
            else questionRepository.updateQuestion(question)
            loadQuestions()
        }
    }

    /**
     * Looks up a single question by [id] from the already-loaded
     * [QuestionManagementUiState.allQuestions] (no database access).
     *
     * Used by the question detail/edit screen to pre-fill its form.
     */
    fun getQuestionById(id: Int): QuestionEntity? =
        _uiState.value.allQuestions.find { it.id == id }
}
