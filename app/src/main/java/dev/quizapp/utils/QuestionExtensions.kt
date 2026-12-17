package dev.quizapp.utils

import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.domain.Difficulty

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
 * matching everything when `null`), and optionally
 * by a case-insensitive substring [query] against the question text.
 *
 * Applied client-side against an already-loaded list, e.g. in
 * [dev.quizapp.viewmodel.QuestionManagementViewModel] and
 * [dev.quizapp.viewmodel.SingleplayerViewModel], so filtering stays
 * instant without a database round-trip.
 */
fun List<QuestionEntity>.filterBy(
    category: String?,
    difficulty: Difficulty?,
    query: String = ""
): List<QuestionEntity> = filter { question ->
    (query.isBlank() || question.question.contains(query, ignoreCase = true)) &&
        (category == null || question.category == category) &&
        (difficulty == null || question.difficulty == difficulty)
}
