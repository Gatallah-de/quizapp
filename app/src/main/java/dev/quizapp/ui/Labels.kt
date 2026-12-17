package dev.quizapp.ui

import androidx.annotation.StringRes
import dev.quizapp.R
import dev.quizapp.domain.Difficulty
import dev.quizapp.domain.GameMode
import dev.quizapp.utils.ValidationError

/** String resources for values the domain layer keeps free of Android types. */

@StringRes
fun Difficulty.labelRes(): Int = when (this) {
    Difficulty.EASY -> R.string.difficulty_easy
    Difficulty.MEDIUM -> R.string.difficulty_medium
    Difficulty.HARD -> R.string.difficulty_hard
}

@StringRes
fun GameMode.labelRes(): Int = when (this) {
    GameMode.SINGLEPLAYER -> R.string.mode_singleplayer
    GameMode.MULTIPLAYER -> R.string.mode_multiplayer
}

@StringRes
fun ValidationError.messageRes(): Int = when (this) {
    ValidationError.QUESTION_BLANK -> R.string.error_question_blank
    ValidationError.REQUIRED -> R.string.error_required
    ValidationError.DUPLICATE_OPTION -> R.string.error_duplicate_option
}
