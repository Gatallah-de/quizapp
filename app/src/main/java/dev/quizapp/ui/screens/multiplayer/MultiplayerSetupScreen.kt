package dev.quizapp.ui.screens.multiplayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.quizapp.R
import dev.quizapp.domain.Difficulty
import dev.quizapp.ui.components.LabeledRadioButton
import dev.quizapp.ui.labelRes
import dev.quizapp.ui.navigation.Screen
import dev.quizapp.viewmodel.GameViewModel

private const val MIN_PLAYERS = 2
private const val MAX_PLAYERS = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiplayerSetupScreen(
    navController: NavController,
    viewModel: GameViewModel
) {
    val state by viewModel.uiState.collectAsState()

    var playerCount by remember { mutableStateOf(MIN_PLAYERS) }
    val playerNames = remember { List(MAX_PLAYERS) { "" }.toMutableStateList() }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var questionCount by remember { mutableStateOf("5") }

    val categories = listOf<String?>(null) + state.categories
    val difficulties = listOf<Difficulty?>(null) + Difficulty.entries
    val activeNames = playerNames.take(playerCount)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.mode_multiplayer)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.setup_player_count), style = MaterialTheme.typography.labelLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                (MIN_PLAYERS..MAX_PLAYERS).forEach { count ->
                    LabeledRadioButton(
                        label = "$count",
                        selected = playerCount == count,
                        onSelect = { playerCount = count }
                    )
                }
            }

            activeNames.forEachIndexed { index, name ->
                OutlinedTextField(
                    value = name,
                    onValueChange = { playerNames[index] = it },
                    label = { Text(stringResource(R.string.setup_player_n, index + 1)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = name.isBlank()
                )
            }

            Text(stringResource(R.string.label_category), style = MaterialTheme.typography.labelLarge)
            categories.forEach { cat ->
                LabeledRadioButton(
                    label = cat ?: stringResource(R.string.filter_all),
                    selected = selectedCategory == cat,
                    onSelect = { selectedCategory = cat },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(stringResource(R.string.label_difficulty), style = MaterialTheme.typography.labelLarge)
            difficulties.forEach { diff ->
                LabeledRadioButton(
                    label = diff?.let { stringResource(it.labelRes()) } ?: stringResource(R.string.filter_all),
                    selected = selectedDifficulty == diff,
                    onSelect = { selectedDifficulty = diff },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = questionCount,
                onValueChange = { questionCount = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.setup_questions_per_player)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    viewModel.startGame(
                        playerNames = activeNames.map { it.trim() },
                        category = selectedCategory,
                        difficulty = selectedDifficulty,
                        questionsPerPlayer = questionCount.toIntOrNull()?.coerceIn(1, 25) ?: 5
                    )
                    navController.navigate(Screen.MultiplayerGame.route)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = activeNames.none { it.isBlank() }
            ) {
                Text(stringResource(R.string.setup_start), fontSize = 16.sp)
            }
        }
    }
}
