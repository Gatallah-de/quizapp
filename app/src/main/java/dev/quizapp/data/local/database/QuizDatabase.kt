package dev.quizapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

import dev.quizapp.data.local.dao.CategoryDao
import dev.quizapp.data.local.dao.GameResultDao
import dev.quizapp.data.local.dao.QuestionDao
import dev.quizapp.data.local.dao.ScoreDao

import dev.quizapp.data.local.entity.CategoryEntity
import dev.quizapp.data.local.entity.GameResultEntity
import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.data.local.entity.ScoreEntity
import androidx.room.TypeConverters

/**
 * The app's single local Room database, covering all persisted entities.
 *
 * Not instantiated directly; obtain the shared instance via [DatabaseProvider.getDatabase].
 * No explicit migrations are defined — see [DatabaseProvider], which falls
 * back to destructively recreating the database on a version bump.
 */
@Database(
    entities = [
        QuestionEntity::class,
        ScoreEntity::class,
        CategoryEntity::class,
        GameResultEntity::class
    ],
    version = 2
)
@TypeConverters(Converters::class)
abstract class QuizDatabase : RoomDatabase() {

    /** DAO for [QuestionEntity]. */
    abstract fun questionDao(): QuestionDao

    /** DAO for [ScoreEntity]. */
    abstract fun scoreDao(): ScoreDao

    /** DAO for [CategoryEntity]. */
    abstract fun categoryDao(): CategoryDao

    /** DAO for [GameResultEntity]. */
    abstract fun gameResultDao(): GameResultDao
}
