package dev.quizapp.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import dev.quizapp.R
import dev.quizapp.domain.GameMode
import dev.quizapp.ui.components.LocalSnackbarHostState
import dev.quizapp.ui.components.ShowUserMessages
import dev.quizapp.ui.screens.game.GameScreen
import dev.quizapp.ui.screens.home.HomeScreen
import dev.quizapp.ui.screens.multiplayer.MultiplayerResultScreen
import dev.quizapp.ui.screens.multiplayer.MultiplayerSetupScreen
import dev.quizapp.ui.screens.questionmanagement.QuestionDetailScreen
import dev.quizapp.ui.screens.questionmanagement.QuestionManagementScreen
import dev.quizapp.ui.screens.scoreboard.ScoreDetailScreen
import dev.quizapp.ui.screens.scoreboard.ScoreboardScreen
import dev.quizapp.ui.screens.singleplayer.SingleplayerResultScreen
import dev.quizapp.ui.screens.singleplayer.SingleplayerSetupScreen
import dev.quizapp.viewmodel.GameViewModel
import dev.quizapp.viewmodel.QuestionManagementViewModel

private val bottomNavItems = listOf(
    Triple(Screen.Home.route, R.string.nav_home, Icons.Default.Home),
    Triple(Screen.Scoreboard.route, R.string.nav_scoreboard, Icons.Default.Star),
    Triple(Screen.QuestionManagement.route, R.string.nav_questions, Icons.AutoMirrored.Filled.List)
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
    isDarkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit
) {
    val questionManagementViewModel: QuestionManagementViewModel = viewModel(factory = QuestionManagementViewModel.Factory)
    // One GameViewModel per mode, scoped to the activity so a round survives navigation.
    val singleplayerViewModel: GameViewModel =
        viewModel(key = "game_singleplayer", factory = GameViewModel.factory(GameMode.SINGLEPLAYER))
    val multiplayerViewModel: GameViewModel =
        viewModel(key = "game_multiplayer", factory = GameViewModel.factory(GameMode.MULTIPLAYER))
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in screensWithBottomNav
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = stringResource(label)) },
                            label = { Text(stringResource(label)) },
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
        CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
            // Must run inside the provider: ShowUserMessages reads LocalSnackbarHostState.
            ShowUserMessages(singleplayerViewModel.messages)
            ShowUserMessages(multiplayerViewModel.messages)
            ShowUserMessages(questionManagementViewModel.messages)

            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                // Consume what the root scaffold already padded, so the screens' own
                // scaffolds and top bars don't add the status bar inset a second time.
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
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
                    GameScreen(
                        navController = navController,
                        viewModel = singleplayerViewModel,
                        gameRoute = Screen.SingleplayerGame.route,
                        resultRoute = Screen.SingleplayerResult.route
                    )
                }
                composable(Screen.SingleplayerResult.route) {
                    SingleplayerResultScreen(navController = navController, viewModel = singleplayerViewModel)
                }
                composable(Screen.Multiplayer.route) {
                    MultiplayerSetupScreen(navController = navController, viewModel = multiplayerViewModel)
                }
                composable(Screen.MultiplayerGame.route) {
                    GameScreen(
                        navController = navController,
                        viewModel = multiplayerViewModel,
                        gameRoute = Screen.MultiplayerGame.route,
                        resultRoute = Screen.MultiplayerResult.route
                    )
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
                    arguments = listOf(navArgument("scoreId") { type = NavType.IntType })
                ) { backStackEntry ->
                    ScoreDetailScreen(
                        navController = navController,
                        scoreId = backStackEntry.arguments?.getInt("scoreId") ?: 0
                    )
                }
            }
        }
    }
}
