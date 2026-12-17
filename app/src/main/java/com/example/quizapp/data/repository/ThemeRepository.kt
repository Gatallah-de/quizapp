package com.example.quizapp.data.repository

import android.content.Context
import android.content.res.Configuration
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeRepository(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private val _darkTheme = MutableStateFlow(
        preferences.getBoolean(KEY_DARK_THEME, isSystemInDarkMode(context))
    )
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        preferences.edit { putBoolean(KEY_DARK_THEME, enabled) }
        _darkTheme.value = enabled
    }

    /** Non-composable equivalent of `isSystemInDarkTheme()`, used until the user picks a theme. */
    private fun isSystemInDarkMode(context: Context): Boolean =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES

    private companion object {
        const val PREFERENCES_NAME = "quiz_app_settings"
        const val KEY_DARK_THEME = "dark_theme"
    }
}
