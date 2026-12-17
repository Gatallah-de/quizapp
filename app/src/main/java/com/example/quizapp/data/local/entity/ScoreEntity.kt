package com.example.quizapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Summary of one finished game round for a single player, persisted in the `scores` table.
 *
 * In a multiplayer round, each player gets their own [ScoreEntity]; the
 * per-question breakdown is stored separately in [GameResultEntity], linked via [id].
 *
 * @property id Auto-generated primary key. Leave at the default `0` when
 *   creating a new, not-yet-persisted score.
 * @property playerName Name of the player this score belongs to.
 * @property score Number of correctly answered questions.
 * @property mode Game mode this score was achieved in (e.g. "Singleplayer", "Multiplayer").
 * @property date Human-readable timestamp of when the round was played
 *   (formatted as `dd.MM.yyyy HH:mm`).
 */
@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerName: String,
    val score: Int,
    val mode: String,
    val date: String
)
