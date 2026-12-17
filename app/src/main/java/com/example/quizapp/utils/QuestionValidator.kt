package com.example.quizapp.utils

/**
 * Form validation for the question create/edit screen.
 */
object QuestionValidator {

    /**
     * Validates the question text and its four answer options.
     *
     * Each field must be non-blank, and no two options may be the same
     * (ignoring surrounding whitespace and case): the correct answer is stored
     * and compared as text, so duplicate options would make it ambiguous.
     * Error messages are user-facing (German) since they are shown directly
     * on the form. A duplicate is reported on the later of the two options.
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

        val seen = mutableSetOf<String>()
        listOf("optionA" to optionA, "optionB" to optionB, "optionC" to optionC, "optionD" to optionD)
            .filter { (_, text) -> text.isNotBlank() }
            .forEach { (field, text) ->
                if (!seen.add(text.trim().lowercase())) errors[field] = "Antwort kommt doppelt vor"
            }
        return errors
    }
}
