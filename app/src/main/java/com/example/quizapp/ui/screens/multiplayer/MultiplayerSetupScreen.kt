package com.example.quizapp.ui.screens.multiplayer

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
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quizapp.ui.navigation.Screen
import com.example.quizapp.utils.QuizOptions
import com.example.quizapp.viewmodel.MultiplayerViewModel

private const val MIN_PLAYERS = 2
private const val MAX_PLAYERS = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiplayerSetupScreen(
    navController: NavController,
    viewModel: MultiplayerViewModel
) {
    val state by viewModel.uiState.collectAsState()

    var playerCount by remember { mutableStateOf(MIN_PLAYERS) }
    val playerNames = remember { List(MAX_PLAYERS) { "" }.toMutableStateList() }
    var selectedCategory by remember { mutableStateOf(QuizOptions.FILTER_ALL) }
    var selectedDifficulty by remember { mutableStateOf(QuizOptions.FILTER_ALL) }
    var questionCount by remember { mutableStateOf("5") }

    val categories = listOf(QuizOptions.FILTER_ALL) + state.categories
    val difficulties = listOf(QuizOptions.FILTER_ALL) + QuizOptions.difficulties
    val activeNames = playerNames.take(playerCount)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Multiplayer") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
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
            Text("Anzahl Spieler", style = MaterialTheme.typography.labelLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                (MIN_PLAYERS..MAX_PLAYERS).forEach { count ->
                    RadioButton(selected = playerCount == count, onClick = { playerCount = count })
                    Text("$count")
                }
            }

            activeNames.forEachIndexed { index, name ->
                OutlinedTextField(
                    value = name,
                    onValueChange = { playerNames[index] = it },
                    label = { Text("Spieler ${index + 1}") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = name.isBlank()
                )
            }

            Text("Kategorie", style = MaterialTheme.typography.labelLarge)
            categories.forEach { cat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedCategory == cat, onClick = { selectedCategory = cat })
                    Text(cat)
                }
            }

            Text("Schwierigkeit", style = MaterialTheme.typography.labelLarge)
            difficulties.forEach { diff ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedDifficulty == diff, onClick = { selectedDifficulty = diff })
                    Text(diff)
                }
            }

            OutlinedTextField(
                value = questionCount,
                onValueChange = { questionCount = it.filter { c -> c.isDigit() } },
                label = { Text("Fragen pro Spieler") },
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
                Text("Spiel starten", fontSize = 16.sp)
            }
        }
    }
}
