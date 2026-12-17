package com.example.quizapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.quizapp.ui.screens.home.HomeScreen
import com.example.quizapp.ui.screens.multiplayer.MultiplayerGameScreen
import com.example.quizapp.ui.screens.multiplayer.MultiplayerResultScreen
import com.example.quizapp.ui.screens.multiplayer.MultiplayerSetupScreen
import com.example.quizapp.ui.screens.questionmanagement.QuestionDetailScreen
import com.example.quizapp.ui.screens.questionmanagement.QuestionManagementScreen
import com.example.quizapp.ui.screens.scoreboard.ScoreDetailScreen
import com.example.quizapp.ui.screens.scoreboard.ScoreboardScreen
import com.example.quizapp.ui.screens.singleplayer.SingleplayerGameScreen
import com.example.quizapp.ui.screens.singleplayer.SingleplayerResultScreen
import com.example.quizapp.ui.screens.singleplayer.SingleplayerSetupScreen
import com.example.quizapp.viewmodel.MultiplayerViewModel
import com.example.quizapp.viewmodel.QuestionManagementViewModel
import com.example.quizapp.viewmodel.SingleplayerViewModel

private val bottomNavItems = listOf(
    Triple(Screen.Home.route, "Home", Icons.Default.Home),
    Triple(Screen.Scoreboard.route, "Scoreboard", Icons.Default.Star),
    Triple(Screen.QuestionManagement.route, "Fragen", Icons.Default.List)
)

private val screensWithBottomNav = setOf(
    Screen.Home.route,
    Screen.Scoreboard.route,
    Screen.QuestionManagement.route,
    Screen.Multiplayer.route
)

@Composable
fun AppNavHost(
    navController: NavHostController,
    singleplayerViewModel: SingleplayerViewModel,
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val questionManagementViewModel: QuestionManagementViewModel = viewModel(factory = QuestionManagementViewModel.Factory)
    val multiplayerViewModel: MultiplayerViewModel = viewModel(factory = MultiplayerViewModel.Factory)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in screensWithBottomNav

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == route } == true,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    navController = navController,
                    isDarkTheme = isDarkTheme,
                    onDarkThemeChange = onDarkThemeChange
                )
            }
            composable(Screen.SingleplayerSetup.route) {
                SingleplayerSetupScreen(navController = navController, viewModel = singleplayerViewModel)
            }
            composable(Screen.SingleplayerGame.route) {
                SingleplayerGameScreen(navController = navController, viewModel = singleplayerViewModel)
            }
            composable(Screen.SingleplayerResult.route) {
                SingleplayerResultScreen(navController = navController, viewModel = singleplayerViewModel)
            }
            composable(Screen.Multiplayer.route) {
                MultiplayerSetupScreen(navController = navController, viewModel = multiplayerViewModel)
            }
            composable(Screen.MultiplayerGame.route) {
                MultiplayerGameScreen(navController = navController, viewModel = multiplayerViewModel)
            }
            composable(Screen.MultiplayerResult.route) {
                MultiplayerResultScreen(navController = navController, viewModel = multiplayerViewModel)
            }
            composable(Screen.QuestionManagement.route) {
                QuestionManagementScreen(navController = navController, viewModel = questionManagementViewModel)
            }
            composable(
                route = Screen.QuestionDetail.route,
                arguments = listOf(navArgument("questionId") { type = NavType.IntType })
            ) { backStackEntry ->
                QuestionDetailScreen(
                    navController = navController,
                    questionId = backStackEntry.arguments?.getInt("questionId") ?: -1,
                    viewModel = questionManagementViewModel
                )
            }
            composable(Screen.Scoreboard.route) {
                ScoreboardScreen(navController = navController)
            }
            composable(
                route = Screen.ScoreDetail.route,
                arguments = listOf(
                    navArgument("scoreId") { type = NavType.IntType },
                    navArgument("playerName") { type = NavType.StringType },
                    navArgument("score") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                ScoreDetailScreen(
                    navController = navController,
                    scoreId = backStackEntry.arguments?.getInt("scoreId") ?: 0,
                    playerName = backStackEntry.arguments?.getString("playerName") ?: "",
                    score = backStackEntry.arguments?.getInt("score") ?: 0
                )
            }
        }
    }
}
