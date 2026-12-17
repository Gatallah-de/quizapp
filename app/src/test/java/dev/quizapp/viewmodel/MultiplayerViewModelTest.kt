package dev.quizapp.viewmodel

import dev.quizapp.MainDispatcherRule
import dev.quizapp.data.FakeCategoryDao
import dev.quizapp.data.FakeGameResultDao
import dev.quizapp.data.FakeQuestionDao
import dev.quizapp.data.FakeScoreDao
import dev.quizapp.data.local.SeedData
import dev.quizapp.data.repository.CategoryRepository
import dev.quizapp.data.repository.GameResultRepository
import dev.quizapp.data.repository.QuestionRepository
import dev.quizapp.data.repository.ScoreRepository
import dev.quizapp.testQuestion
import dev.quizapp.data.DelayedQuestionDao
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import dev.quizapp.domain.Difficulty
import dev.quizapp.domain.GameMode

class MultiplayerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val questionDao = FakeQuestionDao()
    private val scoreDao = FakeScoreDao()
    private val gameResultDao = FakeGameResultDao()
    private val categoryDao = FakeCategoryDao(SeedData.sampleCategories)

    private lateinit var viewModel: MultiplayerViewModel

    @Before
    fun setUp() {
        viewModel = MultiplayerViewModel(
            QuestionRepository(questionDao),
            ScoreRepository(scoreDao, gameResultDao),
            GameResultRepository(gameResultDao),
            CategoryRepository(categoryDao)
        )
    }

    private suspend fun seedQuestions() {
        val math = (1..6).map {
            testQuestion(question = "Math $it", category = "Math", difficulty = Difficulty.EASY)
        }
        val other = (1..5).map {
            testQuestion(question = "Other $it", category = "Other", difficulty = Difficulty.HARD)
        }
        questionDao.insertQuestions(math + other)
    }

    private suspend fun startTwoPlayerGame(questionsPerPlayer: Int = 2) {
        seedQuestions()
        viewModel.startGame(listOf("Alice", "Bob"), "Math", Difficulty.EASY, questionsPerPlayer)
    }

    @Test
    fun `loads categories on creation`() = runTest {
        assertEquals(
            SeedData.sampleCategories.map { it.name },
            viewModel.uiState.value.categories
        )
    }

    @Test
    fun `startGame picks one question per player and round`() = runTest {
        startTwoPlayerGame(questionsPerPlayer = 2)

        val state = viewModel.uiState.value
        assertTrue(state.gameStarted)
        assertFalse(state.isLoading)
        assertEquals(listOf("Alice", "Bob"), state.playerNames)
        assertEquals(4, state.questions.size)
        assertTrue(state.questions.all { it.category == "Math" && it.difficulty == Difficulty.EASY })
        assertEquals(listOf(0, 0), state.scores)
        assertEquals(0, state.currentIndex)
        assertEquals("Alice", state.currentPlayerName)
    }

    @Test
    fun `startGame trims questions so every player gets the same amount`() = runTest {
        seedQuestions()

        viewModel.startGame(listOf("Alice", "Bob"), "Other", Difficulty.HARD, 3)

        val state = viewModel.uiState.value
        assertTrue(state.gameStarted)
        assertEquals(4, state.questions.size)
        assertEquals(2, state.questionsPerPlayer)
    }

    @Test
    fun `startGame reports no questions when nothing matches the filter`() = runTest {
        seedQuestions()

        viewModel.startGame(listOf("Alice", "Bob"), "Math", Difficulty.HARD, 2)

        val state = viewModel.uiState.value
        assertFalse(state.gameStarted)
        assertTrue(state.noQuestionsFound)
        assertTrue(state.questions.isEmpty())
    }

    @Test
    fun `startGame reports no questions for a zero question count`() = runTest {
        seedQuestions()

        viewModel.startGame(listOf("Alice", "Bob"), "Math", Difficulty.EASY, 0)

        val state = viewModel.uiState.value
        assertFalse(state.gameStarted)
        assertTrue(state.noQuestionsFound)
    }

    @Test
    fun `players take turns in order`() = runTest {
        startTwoPlayerGame()

        assertEquals("Alice", viewModel.uiState.value.currentPlayerName)

        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        assertEquals("Bob", viewModel.uiState.value.currentPlayerName)

        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        assertEquals("Alice", viewModel.uiState.value.currentPlayerName)
    }

    @Test
    fun `selectAnswer scores only the current player`() = runTest {
        startTwoPlayerGame()

        viewModel.selectAnswer("A")

        val state = viewModel.uiState.value
        assertEquals(listOf(1, 0), state.scores)
        assertTrue(state.answerSelected)
        assertEquals("A", state.answersGiven[0])
    }

    @Test
    fun `selectAnswer does not score a wrong answer`() = runTest {
        startTwoPlayerGame()

        viewModel.selectAnswer("B")

        val state = viewModel.uiState.value
        assertEquals(listOf(0, 0), state.scores)
        assertEquals("B", state.answersGiven[0])
    }

    @Test
    fun `selectAnswer ignores a second selection for the same question`() = runTest {
        startTwoPlayerGame()

        viewModel.selectAnswer("B")
        viewModel.selectAnswer("A")

        val state = viewModel.uiState.value
        assertEquals("B", state.selectedAnswer)
        assertEquals(listOf(0, 0), state.scores)
    }

    @Test
    fun `nextQuestion advances and clears the selection`() = runTest {
        startTwoPlayerGame()
        viewModel.selectAnswer("A")

        viewModel.nextQuestion()

        val state = viewModel.uiState.value
        assertEquals(1, state.currentIndex)
        assertNull(state.selectedAnswer)
        assertFalse(state.answerSelected)
        assertFalse(state.isFinished)
    }

    @Test
    fun `finishing the game persists one score per player with their results`() = runTest {
        startTwoPlayerGame(questionsPerPlayer = 1)
        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        viewModel.selectAnswer("B")
        viewModel.nextQuestion()

        assertTrue(viewModel.uiState.value.isFinished)

        val scores = scoreDao.getAllScores()
        assertEquals(2, scores.size)
        assertTrue(scores.all { it.mode == GameMode.MULTIPLAYER })

        val alice = scores.single { it.playerName == "Alice" }
        assertEquals(1, alice.score)
        val aliceResults = gameResultDao.getResultsByScoreId(alice.id)
        assertEquals(1, aliceResults.size)
        assertTrue(aliceResults.single().isCorrect)

        val bob = scores.single { it.playerName == "Bob" }
        assertEquals(0, bob.score)
        val bobResults = gameResultDao.getResultsByScoreId(bob.id)
        assertEquals(1, bobResults.size)
        assertEquals("B", bobResults.single().selectedAnswer)
        assertFalse(bobResults.single().isCorrect)
    }

    @Test
    fun `a repeated nextQuestion after the last question saves the results only once`() = runTest {
        startTwoPlayerGame(questionsPerPlayer = 1)
        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        viewModel.selectAnswer("A")

        viewModel.nextQuestion()
        viewModel.nextQuestion()

        assertEquals(2, scoreDao.getAllScores().size)
    }

    @Test
    fun `unanswered questions are saved as incorrect with an empty answer`() = runTest {
        startTwoPlayerGame(questionsPerPlayer = 1)
        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        viewModel.nextQuestion()

        val bob = scoreDao.getAllScores().single { it.playerName == "Bob" }
        val unanswered = gameResultDao.getResultsByScoreId(bob.id).single()
        assertEquals("", unanswered.selectedAnswer)
        assertFalse(unanswered.isCorrect)
    }

    @Test
    fun `startGame clears the previous round before the new questions have loaded`() = runTest {
        seedQuestions()
        val slowViewModel = MultiplayerViewModel(
            QuestionRepository(DelayedQuestionDao(questionDao)),
            ScoreRepository(scoreDao, gameResultDao),
            GameResultRepository(gameResultDao),
            CategoryRepository(categoryDao)
        )
        slowViewModel.startGame(listOf("Alice", "Bob"), "Math", Difficulty.EASY, 1)
        advanceUntilIdle()
        repeat(2) {
            slowViewModel.selectAnswer("A")
            slowViewModel.nextQuestion()
        }
        assertTrue(slowViewModel.uiState.value.isFinished)

        // Back from the result screen skips reset(); a new round is started directly.
        slowViewModel.startGame(listOf("Carol", "Dave"), "Math", Difficulty.EASY, 1)

        val loading = slowViewModel.uiState.value
        assertTrue(loading.isLoading)
        assertFalse(loading.isFinished)
        assertTrue(loading.scores.isEmpty())

        advanceUntilIdle()
        assertEquals(listOf("Carol", "Dave"), slowViewModel.uiState.value.playerNames)
    }

    @Test
    fun `reset returns to the initial state but keeps categories`() = runTest {
        startTwoPlayerGame()
        viewModel.selectAnswer("A")

        viewModel.reset()

        assertEquals(
            MultiplayerUiState(categories = SeedData.sampleCategories.map { it.name }),
            viewModel.uiState.value
        )
    }
}
