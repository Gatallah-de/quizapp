package dev.quizapp.domain

import dev.quizapp.testQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRoundTest {

    // testQuestion's correct answer is "A".
    private val questions = (1..4).map { testQuestion(id = it, question = "Q$it") }

    @Test
    fun `players take turns question by question`() {
        var round = QuizRound(questions, listOf("Alice", "Bob"))
        val turns = mutableListOf<String>()
        repeat(questions.size) {
            turns += round.currentPlayerName
            round = round.answer("A").next()
        }
        assertEquals(listOf("Alice", "Bob", "Alice", "Bob"), turns)
    }

    @Test
    fun `scores count only each player's own correct answers`() {
        val round = QuizRound(questions, listOf("Alice", "Bob"))
            .answer("A").next()   // Alice correct
            .answer("B").next()   // Bob wrong
            .answer("A").next()   // Alice correct
            .answer("A")          // Bob correct
        assertEquals(listOf(2, 1), round.scores)
    }

    @Test
    fun `a second answer to the same question is ignored`() {
        val round = QuizRound(questions, listOf("Alice")).answer("B").answer("A")
        assertEquals("B", round.currentAnswer)
        assertEquals(listOf(0), round.scores)
    }

    @Test
    fun `next after the last question finishes the round exactly once`() {
        val last = QuizRound(questions.take(1), listOf("Alice")).answer("A")
        val finished = last.next()
        assertTrue(finished.isFinished)
        assertSame(finished, finished.next())
        assertSame(finished, finished.answer("B"))
    }

    @Test
    fun `start trims the selection so every player gets the same number of questions`() {
        val round = QuizRound.start(questions.take(3), listOf("Alice", "Bob"), questionsPerPlayer = 5)!!
        assertEquals(2, round.questions.size)
        assertEquals(1, round.questionsPerPlayer)
        assertFalse(round.isFinished)
    }

    @Test
    fun `start returns null when there is not one question per player`() {
        assertNull(QuizRound.start(questions.take(1), listOf("Alice", "Bob"), questionsPerPlayer = 3))
        assertNull(QuizRound.start(questions, listOf("Alice"), questionsPerPlayer = 0))
        assertNull(QuizRound.start(emptyList(), listOf("Alice"), questionsPerPlayer = 3))
    }
}
