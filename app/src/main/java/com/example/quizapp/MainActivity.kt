package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.quizapp.ui.navigation.AppNavHost
import com.example.quizapp.ui.theme.QuizAppTheme
import com.example.quizapp.viewmodel.SingleplayerViewModel
import com.example.quizapp.viewmodel.ThemeViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModel.Factory)
            val themeState by themeViewModel.uiState.collectAsState()
            val darkTheme = themeState.isDarkTheme

            QuizAppTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val singleplayerViewModel: SingleplayerViewModel = viewModel(factory = SingleplayerViewModel.Factory)
                AppNavHost(
                    navController = navController,
                    singleplayerViewModel = singleplayerViewModel,
                    isDarkTheme = darkTheme,
                    onDarkThemeChange = themeViewModel::setDarkTheme
                )
            }
        }
    }
}
