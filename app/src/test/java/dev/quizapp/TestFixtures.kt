package dev.quizapp

import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.data.local.entity.ScoreEntity
import dev.quizapp.domain.Difficulty
import dev.quizapp.domain.GameMode

fun testQuestion(
    id: Int = 0,
    question: String = "Question $id",
    correctAnswer: String = "A",
    category: String = "Geography",
    difficulty: Difficulty = Difficulty.EASY
) = QuestionEntity(
    id = id,
    question = question,
    optionA = "A", optionB = "B", optionC = "C", optionD = "D",
    correctAnswer = correctAnswer,
    category = category,
    difficulty = difficulty
)

fun testScore(
    id: Int = 0,
    playerName: String = "Player",
    score: Int = 0,
    mode: GameMode = GameMode.SINGLEPLAYER,
    date: String = "01.01.2026 12:00"
) = ScoreEntity(id = id, playerName = playerName, score = score, mode = mode, date = date)
