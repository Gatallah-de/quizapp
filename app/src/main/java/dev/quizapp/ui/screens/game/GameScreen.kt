package dev.quizapp.ui.screens.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.quizapp.R
import dev.quizapp.ui.components.AnswerButton
import dev.quizapp.viewmodel.GameViewModel

/**
 * Plays a round of either game mode. Shows whose turn it is when more than
 * one player takes part.
 *
 * @param gameRoute This screen's route, removed from the back stack when the
 *   round finishes.
 * @param resultRoute Route of the result screen to show after the last question.
 */
@Composable
fun GameScreen(
    navController: NavController,
    viewModel: GameViewModel,
    gameRoute: String,
    resultRoute: String
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isFinished) {
        if (state.isFinished) {
            navController.navigate(resultRoute) {
                popUpTo(gameRoute) { inclusive = true }
            }
        }
    }

    if (state.noQuestionsFound) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.game_no_questions), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.game_no_questions_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { navController.popBackStack() }) {
                    Text(stringResource(R.string.action_back))
                }
            }
        }
        return
    }

    // No round is loading or running, e.g. Android restored the app on this
    // screen after the in-memory round was lost: go back to the setup screen
    // instead of showing the progress indicator forever.
    val roundLost = !state.isLoading && !state.gameStarted
    LaunchedEffect(roundLost) {
        if (roundLost) navController.popBackStack()
    }

    if (state.isLoading || !state.gameStarted) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val question = state.questions[state.currentIndex]
    val options = listOf(question.optionA, question.optionB, question.optionC, question.optionD)
    val progress = (state.currentIndex + 1).toFloat() / state.questions.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.game_question_progress, state.currentIndex + 1, state.questions.size),
                fontWeight = FontWeight.Medium
            )
            Text(
                stringResource(R.string.game_score, state.scores[state.currentPlayerIndex]),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (state.playerNames.size > 1) {
            Text(
                stringResource(R.string.game_turn, state.currentPlayerName),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = question.question,
                modifier = Modifier.padding(16.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 26.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        options.forEach { option ->
            AnswerButton(
                option = option,
                correctAnswer = question.correctAnswer,
                selectedAnswer = state.selectedAnswer,
                answerSelected = state.answerSelected,
                onClick = { viewModel.selectAnswer(option) }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (state.answerSelected) {
            val isLast = state.currentIndex == state.questions.size - 1
            Button(
                onClick = { viewModel.nextQuestion() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(stringResource(if (isLast) R.string.game_show_result else R.string.game_next), fontSize = 16.sp)
            }
        }
    }
}
