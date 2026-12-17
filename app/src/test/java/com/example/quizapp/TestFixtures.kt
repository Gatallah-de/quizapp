package com.example.quizapp

import com.example.quizapp.data.local.entity.QuestionEntity
import com.example.quizapp.data.local.entity.ScoreEntity

fun testQuestion(
    id: Int = 0,
    question: String = "Question $id",
    correctAnswer: String = "A",
    category: String = "Geography",
    difficulty: String = "Easy"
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
    mode: String = "Singleplayer",
    date: String = "01.01.2026 12:00"
) = ScoreEntity(id = id, playerName = playerName, score = score, mode = mode, date = date)
