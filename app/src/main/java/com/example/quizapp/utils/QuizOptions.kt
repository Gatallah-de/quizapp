package com.example.quizapp.utils

import com.example.quizapp.data.local.entity.QuestionEntity

/**
 * Shared constants for filter/dropdown options used across the setup,
 * question management and scoreboard screens.
 */
object QuizOptions {
    /** Sentinel value representing "no filter applied" for category/difficulty/mode dropdowns. */
    const val FILTER_ALL = "Alle"

    /** The fixed set of selectable difficulty levels. */
    val difficulties = listOf("Easy", "Medium", "Hard")
}

/**
 * Returns the option key ("A"-"D") whose text equals this question's
 * stored [QuestionEntity.correctAnswer], or `"A"` if none matches.
 *
 * The database stores the correct answer as text, while the edit form
 * selects it by key, so this is needed to pre-select the right radio button.
 */
fun QuestionEntity.correctAnswerKey(): String =
    listOf("A" to optionA, "B" to optionB, "C" to optionC, "D" to optionD)
        .firstOrNull { (_, text) -> text == correctAnswer }
        ?.first ?: "A"

/**
 * Filters this list of questions by [category] and [difficulty] (each
 * matching everything when set to [QuizOptions.FILTER_ALL]), and optionally
 * by a case-insensitive substring [query] against the question text.
 *
 * Applied client-side against an already-loaded list, e.g. in
 * [com.example.quizapp.viewmodel.QuestionManagementViewModel] and
 * [com.example.quizapp.viewmodel.SingleplayerViewModel], so filtering stays
 * instant without a database round-trip.
 */
fun List<QuestionEntity>.filterBy(
    category: String,
    difficulty: String,
    query: String = ""
): List<QuestionEntity> = filter { question ->
    (query.isBlank() || question.question.contains(query, ignoreCase = true)) &&
        (category == QuizOptions.FILTER_ALL || question.category == category) &&
        (difficulty == QuizOptions.FILTER_ALL || question.difficulty == difficulty)
}
