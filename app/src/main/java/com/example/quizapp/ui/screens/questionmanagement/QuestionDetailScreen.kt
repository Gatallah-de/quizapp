package com.example.quizapp.ui.screens.questionmanagement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.quizapp.data.local.entity.QuestionEntity
import com.example.quizapp.utils.QuestionValidator
import com.example.quizapp.utils.QuizOptions
import com.example.quizapp.utils.correctAnswerKey
import com.example.quizapp.viewmodel.QuestionManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionDetailScreen(
    navController: NavController,
    questionId: Int,
    viewModel: QuestionManagementViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val categories = state.categories
    val existing = remember(questionId) { if (questionId != -1) viewModel.getQuestionById(questionId) else null }

    var questionText by remember { mutableStateOf(existing?.question ?: "") }
    var optionA by remember { mutableStateOf(existing?.optionA ?: "") }
    var optionB by remember { mutableStateOf(existing?.optionB ?: "") }
    var optionC by remember { mutableStateOf(existing?.optionC ?: "") }
    var optionD by remember { mutableStateOf(existing?.optionD ?: "") }
    var correctAnswer by remember { mutableStateOf(existing?.correctAnswerKey() ?: "A") }
    var category by remember(categories) { mutableStateOf(existing?.category ?: categories.firstOrNull().orEmpty()) }
    var difficulty by remember { mutableStateOf(existing?.difficulty ?: QuizOptions.difficulties.first()) }

    var errors by remember { mutableStateOf(mapOf<String, String>()) }

    val options = listOf("A" to optionA, "B" to optionB, "C" to optionC, "D" to optionD)

    fun validate(): Boolean {
        errors = QuestionValidator.validate(questionText, optionA, optionB, optionC, optionD)
        return errors.isEmpty()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (questionId == -1) "Neue Frage" else "Frage bearbeiten") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Zurück")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                label = { Text("Frage *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                isError = errors.containsKey("question"),
                supportingText = errors["question"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } }
            )

            OutlinedTextField(
                value = optionA, onValueChange = { optionA = it },
                label = { Text("Option A *") }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionA"),
                supportingText = errors["optionA"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } }
            )
            OutlinedTextField(
                value = optionB, onValueChange = { optionB = it },
                label = { Text("Option B *") }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionB"),
                supportingText = errors["optionB"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } }
            )
            OutlinedTextField(
                value = optionC, onValueChange = { optionC = it },
                label = { Text("Option C *") }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionC"),
                supportingText = errors["optionC"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } }
            )
            OutlinedTextField(
                value = optionD, onValueChange = { optionD = it },
                label = { Text("Option D *") }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionD"),
                supportingText = errors["optionD"]?.let { { Text(it, color = MaterialTheme.colorScheme.error) } }
            )

            Text("Richtige Antwort *", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("A", "B", "C", "D").forEach { key ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = correctAnswer == key,
                            onClick = { correctAnswer = key }
                        )
                        Text(key)
                    }
                }
            }

            DropdownField(
                label = "Kategorie",
                selected = category,
                options = categories,
                onSelect = { category = it }
            )

            DropdownField(
                label = "Schwierigkeit",
                selected = difficulty,
                options = QuizOptions.difficulties,
                onSelect = { difficulty = it }
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (validate()) {
                        val correctText = when (correctAnswer) {
                            "A" -> optionA; "B" -> optionB; "C" -> optionC; else -> optionD
                        }
                        viewModel.saveQuestion(
                            QuestionEntity(
                                id = existing?.id ?: 0,
                                question = questionText.trim(),
                                optionA = optionA.trim(),
                                optionB = optionB.trim(),
                                optionC = optionC.trim(),
                                optionD = optionD.trim(),
                                correctAnswer = correctText.trim(),
                                category = category,
                                difficulty = difficulty
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Speichern")
            }

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Abbrechen")
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}
