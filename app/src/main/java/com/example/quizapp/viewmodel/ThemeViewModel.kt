package com.example.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.quizapp.data.repository.ThemeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ThemeUiState(
    val isDarkTheme: Boolean = false
)

class ThemeViewModel(
    private val themeRepository: ThemeRepository
) : ViewModel() {

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ThemeViewModel(ThemeRepository(checkNotNull(this[APPLICATION_KEY])))
            }
        }
    }

    val uiState: StateFlow<ThemeUiState> = themeRepository.darkTheme
        .map { ThemeUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ThemeUiState(themeRepository.darkTheme.value)
        )

    fun setDarkTheme(enabled: Boolean) {
        themeRepository.setDarkTheme(enabled)
    }
}
