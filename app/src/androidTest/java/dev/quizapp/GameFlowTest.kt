package dev.quizapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.quizapp.data.local.database.DatabaseProvider
import dev.quizapp.data.local.database.QuizDatabase
import dev.quizapp.ui.components.ANSWER_BUTTON_TAG
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end: the real app, on a fresh in-memory database seeded by the
 * app's own seed callback, plays a singleplayer round and shows it on the
 * scoreboard.
 */
@RunWith(AndroidJUnit4::class)
class GameFlowTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private lateinit var db: QuizDatabase
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        db = inMemoryDatabase(seed = true)
        DatabaseProvider.setDatabaseForTesting(db)
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario.close()
        DatabaseProvider.setDatabaseForTesting(null)
        db.close()
    }

    @Test
    fun singleplayerRoundIsPlayedSavedAndShownOnTheScoreboard() {
        compose.onNodeWithText(str(R.string.mode_singleplayer)).performClick()
        compose.onNodeWithText(str(R.string.setup_player_name)).performTextReplacement("Tester")
        compose.onNodeWithText(str(R.string.setup_question_count)).performTextReplacement("2")
        compose.onNodeWithText(str(R.string.setup_start)).performScrollTo().performClick()

        for (question in 1..2) {
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag(ANSWER_BUTTON_TAG).fetchSemanticsNodes().size == 4
            }
            compose.onNodeWithText(str(R.string.game_question_progress, question, 2)).assertIsDisplayed()
            compose.onAllNodesWithTag(ANSWER_BUTTON_TAG).onFirst().performClick()
            val next = if (question == 2) R.string.game_show_result else R.string.game_next
            compose.onNodeWithText(str(next)).performClick()
        }

        compose.onNodeWithText("Tester").assertIsDisplayed()
        compose.waitUntil(5_000) {
            runBlocking { db.scoreDao().observeScoresSortedByScore().first() }.isNotEmpty()
        }
        val saved = runBlocking { db.scoreDao().observeScoresSortedByScore().first() }.single()
        assertEquals("Tester", saved.playerName)
        assertEquals(2, runBlocking { db.gameResultDao().getResultsByScoreId(saved.id) }.size)

        compose.onNodeWithText(str(R.string.result_main_menu)).performClick()
        compose.onAllNodesWithText(str(R.string.nav_scoreboard)).onFirst().performClick()
        compose.onNodeWithText("Tester").assertIsDisplayed()
    }
}
