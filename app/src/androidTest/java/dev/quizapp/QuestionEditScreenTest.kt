package dev.quizapp

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.quizapp.data.local.dao.QuestionDao
import dev.quizapp.data.local.database.QuizDatabase
import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.data.repository.CategoryRepository
import dev.quizapp.data.repository.QuestionRepository
import dev.quizapp.domain.Difficulty
import dev.quizapp.ui.screens.questionmanagement.QuestionDetailScreen
import dev.quizapp.viewmodel.QuestionManagementViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The edit form waits for the question list (e.g. after a process restart)
 * and saving an edit updates the stored question instead of duplicating it
 * or changing its correct answer.
 */
@RunWith(AndroidJUnit4::class)
class QuestionEditScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var db: QuizDatabase

    @Before
    fun setUp() {
        db = inMemoryDatabase(seed = false)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun editFormWaitsForQuestionsAndSavingUpdatesInPlace() {
        val dao = db.questionDao()
        runBlocking {
            dao.insertQuestion(
                QuestionEntity(
                    question = "What is the capital of Germany?",
                    optionA = "Munich", optionB = "Berlin", optionC = "Hamburg", optionD = "Frankfurt",
                    correctAnswer = "Berlin", category = "Geography", difficulty = Difficulty.EASY
                )
            )
        }
        val id = runBlocking { dao.getAllQuestions() }.single().id

        // Hold back the question list, like a slow first load after a process restart.
        val loaded = CompletableDeferred<Unit>()
        val slowDao = object : QuestionDao by dao {
            override fun observeAllQuestions(): Flow<List<QuestionEntity>> =
                dao.observeAllQuestions().onStart { loaded.await() }
        }
        val viewModel = QuestionManagementViewModel(QuestionRepository(slowDao), CategoryRepository(db.categoryDao()))

        compose.setContent {
            val navController = rememberNavController()
            NavHost(navController, startDestination = "detail") {
                composable("detail") { QuestionDetailScreen(navController, id, viewModel) }
            }
        }

        // While loading, no (empty) form that could be saved as a new question.
        compose.onNodeWithText(str(R.string.action_save)).assertDoesNotExist()

        loaded.complete(Unit)
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText(str(R.string.action_save)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("What is the capital of Germany?").performTextReplacement("Which city is Germany's capital?")
        compose.onNodeWithText(str(R.string.action_save)).performScrollTo().performClick()

        compose.waitUntil(5_000) {
            runBlocking { dao.getAllQuestions() }.single().question == "Which city is Germany's capital?"
        }
        val saved = runBlocking { dao.getAllQuestions() }.single()
        assertEquals(id, saved.id)
        assertEquals("Berlin", saved.correctAnswer)
    }
}
