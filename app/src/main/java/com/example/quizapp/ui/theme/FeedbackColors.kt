package com.example.quizapp.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colors for correct/wrong answer feedback. Material's color scheme has no semantic
 * "success" slot, so these are carried alongside it via [LocalFeedbackColors].
 */
@Immutable
data class FeedbackColors(
    val correct: Color,
    val onCorrect: Color,
    val correctContainer: Color,
    val onCorrectContainer: Color,
    val wrong: Color,
    val onWrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color
)

val LightFeedbackColors = FeedbackColors(
    correct = Color(0xFF388E3C),
    onCorrect = Color.White,
    correctContainer = Color(0xFFE8F5E9),
    onCorrectContainer = Color(0xFF0B2E10),
    wrong = Color(0xFFD32F2F),
    onWrong = Color.White,
    wrongContainer = Color(0xFFFFEBEE),
    onWrongContainer = Color(0xFF410E0B)
)

val DarkFeedbackColors = FeedbackColors(
    correct = Color(0xFF7BD98F),
    onCorrect = Color(0xFF00390F),
    correctContainer = Color(0xFF1E3A25),
    onCorrectContainer = Color(0xFFC3F0CC),
    wrong = Color(0xFFFFB4AB),
    onWrong = Color(0xFF690005),
    wrongContainer = Color(0xFF4A2220),
    onWrongContainer = Color(0xFFFFDAD6)
)
