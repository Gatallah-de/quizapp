package com.example.quizapp.utils

/**
 * Form validation for the question create/edit screen.
 */
object QuestionValidator {

    /**
     * Validates the question text and its four answer options.
     *
     * Each field must be non-blank; error messages are user-facing (German)
     * since they are shown directly on the form.
     *
     * @return a map from field name (`"question"`, `"optionA"`, `"optionB"`,
     *   `"optionC"`, `"optionD"`) to its error message. Empty if every field is valid.
     */
    fun validate(
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (question.isBlank()) errors["question"] = "Frage darf nicht leer sein"
        if (optionA.isBlank()) errors["optionA"] = "Pflichtfeld"
        if (optionB.isBlank()) errors["optionB"] = "Pflichtfeld"
        if (optionC.isBlank()) errors["optionC"] = "Pflichtfeld"
        if (optionD.isBlank()) errors["optionD"] = "Pflichtfeld"
        return errors
    }
}
