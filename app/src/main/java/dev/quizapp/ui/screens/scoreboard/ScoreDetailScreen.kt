package dev.quizapp.ui.screens.scoreboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import dev.quizapp.R
import dev.quizapp.data.local.entity.GameResultEntity
import dev.quizapp.ui.components.ShowUserMessages
import dev.quizapp.ui.theme.LocalFeedbackColors
import dev.quizapp.viewmodel.ScoreDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreDetailScreen(
    navController: NavController,
    scoreId: Int,
    viewModel: ScoreDetailViewModel = viewModel(factory = ScoreDetailViewModel.Factory)
) {
    LaunchedEffect(scoreId) { viewModel.loadResults(scoreId) }
    val state by viewModel.uiState.collectAsState()
    ShowUserMessages(viewModel.messages)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title, state.playerName)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.results.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.detail_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            val correct = state.results.count { it.isCorrect }
            val total = state.results.size

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.detail_final_result), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                stringResource(R.string.detail_correct_of, correct, total),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }

                itemsIndexed(state.results) { index, result ->
                    ResultItem(index = index + 1, result = result)
                }
            }
        }
    }
}

@Composable
private fun ResultItem(index: Int, result: GameResultEntity) {
    val feedback = LocalFeedbackColors.current
    val containerColor = if (result.isCorrect) feedback.correctContainer else feedback.wrongContainer
    val contentColor = if (result.isCorrect) feedback.onCorrectContainer else feedback.onWrongContainer
    val iconColor = if (result.isCorrect) feedback.correct else feedback.wrong

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (result.isCorrect) Icons.Default.Check else Icons.Default.Close,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp).padding(top = 2.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "$index. ${result.questionText}",
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(6.dp))
                if (!result.isCorrect) {
                    Text(
                        stringResource(R.string.detail_your_answer, result.selectedAnswer),
                        fontSize = 13.sp,
                        color = feedback.wrong
                    )
                }
                Text(
                    stringResource(R.string.detail_correct_answer, result.correctAnswer),
                    fontSize = 13.sp,
                    color = feedback.correct,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
