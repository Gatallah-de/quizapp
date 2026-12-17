package com.example.quizapp.data.mapper

import com.example.quizapp.data.local.entity.QuestionEntity

/**
 * Converts [QuestionEntity] instances into presentation-ready values.
 *
 * Note: not currently used anywhere in the app; the UI reads
 * `QuestionEntity.question` directly instead.
 */
object QuestionMapper {

    /**
     * Returns the plain display text for [question] (currently just its
     * question text, with no additional formatting).
     */
    fun toDisplayText(question: QuestionEntity): String {
        return question.question
    }
}