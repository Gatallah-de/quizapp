package dev.quizapp.data.local.database

import dev.quizapp.domain.Difficulty
import dev.quizapp.domain.GameMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `enums are stored as the text written before they existed`() {
        assertEquals(listOf("Easy", "Medium", "Hard"), Difficulty.entries.map { converters.difficultyToText(it) })
        assertEquals(listOf("Singleplayer", "Multiplayer"), GameMode.entries.map { converters.gameModeToText(it) })
    }

    @Test
    fun `stored text converts back to the same enum`() {
        Difficulty.entries.forEach { assertEquals(it, converters.textToDifficulty(converters.difficultyToText(it))) }
        GameMode.entries.forEach { assertEquals(it, converters.textToGameMode(converters.gameModeToText(it))) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `unknown stored difficulty is rejected`() {
        converters.textToDifficulty("Expert")
    }
}
