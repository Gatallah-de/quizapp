package dev.quizapp

import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.quizapp.data.local.database.QuizDatabase
import dev.quizapp.data.repository.CategoryRepository
import dev.quizapp.data.repository.QuestionRepository
import dev.quizapp.data.repository.ScoreRepository
import dev.quizapp.domain.GameMode
import dev.quizapp.ui.screens.game.GameScreen
import dev.quizapp.viewmodel.GameViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * A game screen whose ViewModel has no round (as after Android restored the
 * app process mid-game) returns to the setup screen instead of showing a
 * progress indicator forever.
 */
@RunWith(AndroidJUnit4::class)
class LostRoundScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var db: QuizDatabase

    @Before
    fun setUp() {
        db = inMemoryDatabase(seed = true)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun gameScreenWithoutARoundReturnsToSetup() {
        val freshViewModel = GameViewModel(
            GameMode.SINGLEPLAYER,
            QuestionRepository(db.questionDao()),
            ScoreRepository(db.scoreDao(), db.gameResultDao()),
            CategoryRepository(db.categoryDao())
        )
        lateinit var navController: NavHostController

        compose.setContent {
            navController = rememberNavController()
            NavHost(navController, startDestination = "setup") {
                composable("setup") { Text("Setup screen") }
                composable("game") { GameScreen(navController, freshViewModel, "game", "result") }
                composable("result") { Text("Result screen") }
            }
            LaunchedEffect(Unit) { navController.navigate("game") }
        }

        compose.waitUntil(5_000) { navController.currentDestination?.route == "setup" }
        compose.onNodeWithText("Setup screen").assertIsDisplayed()
    }
}
