package dev.quizapp.data.local.database

import androidx.room.TypeConverter
import dev.quizapp.domain.Difficulty
import dev.quizapp.domain.GameMode

/** Stores the app's enums as their [Difficulty.storageValue] / [GameMode.storageValue] text. */
class Converters {
    @TypeConverter fun difficultyToText(value: Difficulty): String = value.storageValue
    @TypeConverter fun textToDifficulty(value: String): Difficulty = Difficulty.fromStorage(value)
    @TypeConverter fun gameModeToText(value: GameMode): String = value.storageValue
    @TypeConverter fun textToGameMode(value: String): GameMode = GameMode.fromStorage(value)
}
