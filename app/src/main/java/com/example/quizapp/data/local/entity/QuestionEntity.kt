package com.example.quizapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single quiz question with four multiple-choice options, persisted in the `questions` table.
 *
 * @property id Auto-generated primary key. Leave at the default `0` when
 *   creating a new question (used by [com.example.quizapp.viewmodel.QuestionManagementViewModel.saveQuestion]
 *   to decide between insert and update).
 * @property question The question text shown to the player.
 * @property optionA First answer option.
 * @property optionB Second answer option.
 * @property optionC Third answer option.
 * @property optionD Fourth answer option.
 * @property correctAnswer The correct answer; must exactly match one of [optionA]-[optionD].
 * @property category Category this question belongs to (see [CategoryEntity]).
 * @property difficulty Difficulty level (e.g. "Easy", "Medium", "Hard").
 */
@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String,
    val category: String,
    val difficulty: String
)
