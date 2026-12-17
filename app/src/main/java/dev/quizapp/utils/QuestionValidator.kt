package dev.quizapp.utils

/** Why a field of the question form is invalid; the UI maps each to a localized message. */
enum class ValidationError { QUESTION_BLANK, REQUIRED, DUPLICATE_OPTION }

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
     * A duplicate is reported on the later of the two options.
     *
     * @return a map from field name (`"question"`, `"optionA"`, `"optionB"`,
     *   `"optionC"`, `"optionD"`) to its error. Empty if every field is valid.
     */
    fun validate(
        question: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String
    ): Map<String, ValidationError> {
        val errors = mutableMapOf<String, ValidationError>()
        if (question.isBlank()) errors["question"] = ValidationError.QUESTION_BLANK
        val options = listOf("optionA" to optionA, "optionB" to optionB, "optionC" to optionC, "optionD" to optionD)
        options.filter { (_, text) -> text.isBlank() }.forEach { (field, _) -> errors[field] = ValidationError.REQUIRED }

        val seen = mutableSetOf<String>()
        options.filter { (_, text) -> text.isNotBlank() }.forEach { (field, text) ->
            if (!seen.add(text.trim().lowercase())) errors[field] = ValidationError.DUPLICATE_OPTION
        }
        return errors
    }
}
