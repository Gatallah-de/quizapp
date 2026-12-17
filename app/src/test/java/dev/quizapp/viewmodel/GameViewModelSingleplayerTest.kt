package dev.quizapp.viewmodel

import dev.quizapp.MainDispatcherRule
import dev.quizapp.data.FakeCategoryDao
import dev.quizapp.data.FakeGameResultDao
import dev.quizapp.data.FakeQuestionDao
import dev.quizapp.data.FakeScoreDao
import dev.quizapp.data.local.SeedData
import dev.quizapp.data.repository.CategoryRepository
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

class GameViewModelSingleplayerTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val questionDao = FakeQuestionDao()
    private val scoreDao = FakeScoreDao()
    private val gameResultDao = FakeGameResultDao()
    private val categoryDao = FakeCategoryDao(SeedData.sampleCategories)

    private lateinit var viewModel: GameViewModel

    @Before
    fun setUp() {
        viewModel = GameViewModel(
            GameMode.SINGLEPLAYER,
            QuestionRepository(questionDao),
            ScoreRepository(scoreDao, gameResultDao),
            CategoryRepository(categoryDao)
        )
    }

    private suspend fun seedQuestions() {
        val math = (1..3).map {
            testQuestion(question = "Math $it", category = "Math", difficulty = Difficulty.EASY)
        }
        val other = (1..5).map {
            testQuestion(question = "Other $it", category = "Other", difficulty = Difficulty.HARD)
        }
        questionDao.insertQuestions(math + other)
    }

    private suspend fun startTwoQuestionGame() {
        seedQuestions()
        viewModel.startGame(listOf("Alice"), "Math", Difficulty.EASY, 2)
    }

    @Test
    fun `loads categories on creation`() = runTest {
        assertEquals(
            SeedData.sampleCategories.map { it.name },
            viewModel.uiState.value.categories
        )
    }

    @Test
    fun `startGame picks matching questions up to the requested count`() = runTest {
        seedQuestions()

        viewModel.startGame(listOf("Alice"), "Math", Difficulty.EASY, 2)

        val state = viewModel.uiState.value
        assertTrue(state.gameStarted)
        assertFalse(state.isLoading)
        assertEquals("Alice", state.playerNames.single())
        assertEquals(2, state.questions.size)
        assertTrue(state.questions.all { it.category == "Math" && it.difficulty == Difficulty.EASY })
        assertEquals(0, state.currentIndex)
        assertEquals(0, state.scores.single())
    }

    @Test
    fun `startGame reports no questions when nothing matches the filter`() = runTest {
        seedQuestions()

        viewModel.startGame(listOf("Alice"), "Math", Difficulty.HARD, 4)

        val state = viewModel.uiState.value
        assertFalse(state.gameStarted)
        assertTrue(state.noQuestionsFound)
        assertTrue(state.questions.isEmpty())
    }

    @Test
    fun `startGame reports no questions for a zero question count`() = runTest {
        seedQuestions()

        viewModel.startGame(listOf("Alice"), "Math", Difficulty.EASY, 0)

        val state = viewModel.uiState.value
        assertFalse(state.gameStarted)
        assertTrue(state.noQuestionsFound)
    }

    @Test
    fun `selectAnswer scores a correct answer`() = runTest {
        startTwoQuestionGame()

        viewModel.selectAnswer("A")

        val state = viewModel.uiState.value
        assertEquals(1, state.scores.single())
        assertEquals("A", state.selectedAnswer)
        assertTrue(state.answerSelected)
        assertEquals("A", state.answersGiven[0])
    }

    @Test
    fun `selectAnswer does not score a wrong answer`() = runTest {
        startTwoQuestionGame()

        viewModel.selectAnswer("B")

        val state = viewModel.uiState.value
        assertEquals(0, state.scores.single())
        assertEquals("B", state.answersGiven[0])
    }

    @Test
    fun `selectAnswer ignores a second selection for the same question`() = runTest {
        startTwoQuestionGame()

        viewModel.selectAnswer("B")
        viewModel.selectAnswer("A")

        val state = viewModel.uiState.value
        assertEquals("B", state.selectedAnswer)
        assertEquals(0, state.scores.single())
    }

    @Test
    fun `nextQuestion advances and clears the selection`() = runTest {
        startTwoQuestionGame()
        viewModel.selectAnswer("A")

        viewModel.nextQuestion()

        val state = viewModel.uiState.value
        assertEquals(1, state.currentIndex)
        assertNull(state.selectedAnswer)
        assertFalse(state.answerSelected)
        assertFalse(state.isFinished)
    }

    @Test
    fun `finishing the game persists the score and one result per question`() = runTest {
        startTwoQuestionGame()
        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        viewModel.selectAnswer("B")
        viewModel.nextQuestion()

        assertTrue(viewModel.uiState.value.isFinished)

        val score = scoreDao.getAllScores().single()
        assertEquals("Alice", score.playerName)
        assertEquals(1, score.score)
        assertEquals(GameMode.SINGLEPLAYER, score.mode)

        val results = gameResultDao.getResultsByScoreId(score.id)
        assertEquals(2, results.size)
        assertEquals(listOf(true, false), results.map { it.isCorrect })
        assertEquals(listOf("A", "B"), results.map { it.selectedAnswer })
    }

    @Test
    fun `a repeated nextQuestion after the last question saves the round only once`() = runTest {
        startTwoQuestionGame()
        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        viewModel.selectAnswer("A")

        viewModel.nextQuestion()
        viewModel.nextQuestion()

        assertEquals(1, scoreDao.getAllScores().size)
    }

    @Test
    fun `unanswered questions are saved as incorrect with an empty answer`() = runTest {
        startTwoQuestionGame()
        viewModel.selectAnswer("A")
        viewModel.nextQuestion()
        viewModel.nextQuestion()

        val score = scoreDao.getAllScores().single()
        val unanswered = gameResultDao.getResultsByScoreId(score.id)[1]
        assertEquals("", unanswered.selectedAnswer)
        assertFalse(unanswered.isCorrect)
    }

    @Test
    fun `startGame clears the previous round before the new questions have loaded`() = runTest {
        seedQuestions()
        val slowViewModel = GameViewModel(
            GameMode.SINGLEPLAYER,
            QuestionRepository(DelayedQuestionDao(questionDao)),
            ScoreRepository(scoreDao, gameResultDao),
            CategoryRepository(categoryDao)
        )
        slowViewModel.startGame(listOf("Alice"), "Math", Difficulty.EASY, 1)
        advanceUntilIdle()
        slowViewModel.selectAnswer("A")
        slowViewModel.nextQuestion()
        assertTrue(slowViewModel.uiState.value.isFinished)

        // Back from the result screen skips reset(); a new round is started directly.
        slowViewModel.startGame(listOf("Bob"), "Math", Difficulty.EASY, 1)

        val loading = slowViewModel.uiState.value
        assertTrue(loading.isLoading)
        assertFalse(loading.isFinished)
        assertEquals(0, loading.scores.sum())

        advanceUntilIdle()
        assertEquals("Bob", slowViewModel.uiState.value.playerNames.single())
        assertTrue(slowViewModel.uiState.value.gameStarted)
    }

    @Test
    fun `startGame with an empty question table reports no questions and does not reseed`() = runTest {
        viewModel.startGame(listOf("Alice"), null, null, 5)

        assertTrue(viewModel.uiState.value.noQuestionsFound)
        assertTrue(questionDao.getAllQuestions().isEmpty())
    }

    @Test
    fun `reset returns to the initial state but keeps categories`() = runTest {
        startTwoQuestionGame()
        viewModel.selectAnswer("A")

        viewModel.reset()

        assertEquals(
            GameUiState(categories = SeedData.sampleCategories.map { it.name }),
            viewModel.uiState.value
        )
    }
}
