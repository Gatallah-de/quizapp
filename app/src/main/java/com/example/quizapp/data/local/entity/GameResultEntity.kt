package com.example.quizapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * How a single question was answered as part of one finished game round,
 * persisted in the `game_results` table.
 *
 * A snapshot of the question text and answers is stored rather than a
 * foreign key to [QuestionEntity], so the result stays reviewable on the
 * score detail screen even if the original question is later edited or deleted.
 *
 * @property id Auto-generated primary key. Leave at the default `0` when
 *   creating a new, not-yet-persisted result.
 * @property scoreId Id of the [ScoreEntity] this result belongs to.
 * @property questionText The question's text at the time it was answered.
 * @property correctAnswer The correct answer at the time the question was answered.
 * @property selectedAnswer The answer the player actually chose.
 * @property isCorrect Whether [selectedAnswer] matched [correctAnswer].
 */
@Entity(tableName = "game_results")
data class GameResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val scoreId: Int,
    val questionText: String,
    val correctAnswer: String,
    val selectedAnswer: String,
    val isCorrect: Boolean
)
