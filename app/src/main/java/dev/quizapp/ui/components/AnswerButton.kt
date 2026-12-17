package dev.quizapp.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.quizapp.ui.theme.LocalFeedbackColors

/** Test tag of every [AnswerButton]; question texts are random, so UI tests find answers by tag. */
const val ANSWER_BUTTON_TAG = "answer_button"

@Composable
fun AnswerButton(
    option: String,
    correctAnswer: String,
    selectedAnswer: String?,
    answerSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feedback = LocalFeedbackColors.current

    // Buttons are disabled after answering, so the feedback colors
    // must also be set as disabled colors to stay visible.
    val colors = when {
        !answerSelected -> ButtonDefaults.buttonColors()
        option == correctAnswer -> ButtonDefaults.buttonColors(
            containerColor = feedback.correct,
            contentColor = feedback.onCorrect,
            disabledContainerColor = feedback.correct,
            disabledContentColor = feedback.onCorrect
        )
        option == selectedAnswer -> ButtonDefaults.buttonColors(
            containerColor = feedback.wrong,
            contentColor = feedback.onWrong,
            disabledContainerColor = feedback.wrong,
            disabledContentColor = feedback.onWrong
        )
        else -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp).testTag(ANSWER_BUTTON_TAG),
        colors = colors,
        enabled = !answerSelected
    ) {
        Text(option, fontSize = 14.sp)
    }
}
