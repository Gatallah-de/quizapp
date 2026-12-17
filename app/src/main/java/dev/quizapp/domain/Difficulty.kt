package dev.quizapp.domain

/**
 * Difficulty level of a question.
 *
 * @property storageValue The text stored in the `questions.difficulty` column.
 *   Kept identical to the values written before this enum existed, so
 *   existing databases need no migration.
 *
 * UI labels come from string resources (see [dev.quizapp.ui.labelRes]).
 */
enum class Difficulty(val storageValue: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        /** Returns the difficulty stored as [value]; fails on values the app never writes. */
        fun fromStorage(value: String): Difficulty =
            requireNotNull(entries.firstOrNull { it.storageValue == value }) { "Unknown difficulty '$value'" }
    }
}
