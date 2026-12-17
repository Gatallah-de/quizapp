package dev.quizapp.ui.screens.questionmanagement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.quizapp.R
import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.domain.Difficulty
import dev.quizapp.ui.labelRes
import dev.quizapp.ui.messageRes
import dev.quizapp.utils.ValidationError
import dev.quizapp.utils.QuestionValidator
import dev.quizapp.utils.correctAnswerKey
import dev.quizapp.viewmodel.QuestionManagementViewModel

/**
 * Create (`questionId == -1`) or edit form for a question.
 *
 * When editing, the form is only shown once the question list has loaded,
 * so that it starts from the stored question. Otherwise (e.g. right after
 * Android restored the app process) the question would not be found yet and
 * saving would insert a duplicate instead of updating it.
 */
@Composable
fun QuestionDetailScreen(
    navController: NavController,
    questionId: Int,
    viewModel: QuestionManagementViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = questionId != -1
    val existing = if (isEdit) state.allQuestions.find { it.id == questionId } else null

    when {
        isEdit && state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        isEdit && existing == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.question_not_found))
                OutlinedButton(onClick = { navController.popBackStack() }) { Text(stringResource(R.string.action_back)) }
            }
        }
        else -> QuestionForm(navController, existing, state.categories, viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionForm(
    navController: NavController,
    existing: QuestionEntity?,
    categories: List<String>,
    viewModel: QuestionManagementViewModel
) {
    var questionText by rememberSaveable { mutableStateOf(existing?.question ?: "") }
    var optionA by rememberSaveable { mutableStateOf(existing?.optionA ?: "") }
    var optionB by rememberSaveable { mutableStateOf(existing?.optionB ?: "") }
    var optionC by rememberSaveable { mutableStateOf(existing?.optionC ?: "") }
    var optionD by rememberSaveable { mutableStateOf(existing?.optionD ?: "") }
    var correctAnswer by rememberSaveable { mutableStateOf(existing?.correctAnswerKey() ?: "A") }
    var category by rememberSaveable(categories) { mutableStateOf(existing?.category ?: categories.firstOrNull().orEmpty()) }
    var difficulty by rememberSaveable { mutableStateOf(existing?.difficulty ?: Difficulty.EASY) }

    var errors by remember { mutableStateOf(mapOf<String, ValidationError>()) }

    val options = listOf("A" to optionA, "B" to optionB, "C" to optionC, "D" to optionD)

    fun validate(): Boolean {
        errors = QuestionValidator.validate(questionText, optionA, optionB, optionC, optionD)
        return errors.isEmpty()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (existing == null) R.string.question_new else R.string.question_edit)) },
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                label = { Text(stringResource(R.string.question_text_label)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                isError = errors.containsKey("question"),
                supportingText = errors["question"]?.let { { Text(stringResource(it.messageRes()), color = MaterialTheme.colorScheme.error) } }
            )

            OutlinedTextField(
                value = optionA, onValueChange = { optionA = it },
                label = { Text(stringResource(R.string.question_option_label, "A")) }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionA"),
                supportingText = errors["optionA"]?.let { { Text(stringResource(it.messageRes()), color = MaterialTheme.colorScheme.error) } }
            )
            OutlinedTextField(
                value = optionB, onValueChange = { optionB = it },
                label = { Text(stringResource(R.string.question_option_label, "B")) }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionB"),
                supportingText = errors["optionB"]?.let { { Text(stringResource(it.messageRes()), color = MaterialTheme.colorScheme.error) } }
            )
            OutlinedTextField(
                value = optionC, onValueChange = { optionC = it },
                label = { Text(stringResource(R.string.question_option_label, "C")) }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionC"),
                supportingText = errors["optionC"]?.let { { Text(stringResource(it.messageRes()), color = MaterialTheme.colorScheme.error) } }
            )
            OutlinedTextField(
                value = optionD, onValueChange = { optionD = it },
                label = { Text(stringResource(R.string.question_option_label, "D")) }, modifier = Modifier.fillMaxWidth(),
                isError = errors.containsKey("optionD"),
                supportingText = errors["optionD"]?.let { { Text(stringResource(it.messageRes()), color = MaterialTheme.colorScheme.error) } }
            )

            Text(stringResource(R.string.question_correct_answer), style = MaterialTheme.typography.labelLarge)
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
                label = stringResource(R.string.label_category),
                selected = category,
                options = categories,
                optionLabel = { it },
                onSelect = { category = it }
            )

            DropdownField(
                label = stringResource(R.string.label_difficulty),
                selected = difficulty,
                options = Difficulty.entries,
                optionLabel = { stringResource(it.labelRes()) },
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
                Text(stringResource(R.string.action_save))
            }

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(stringResource(R.string.action_cancel))
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownField(
    label: String,
    selected: T,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = optionLabel(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = { onSelect(option); expanded = false }
                )
            }
        }
    }
}
