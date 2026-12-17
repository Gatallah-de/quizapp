package com.example.quizapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

import com.example.quizapp.data.local.dao.CategoryDao
import com.example.quizapp.data.local.dao.GameResultDao
import com.example.quizapp.data.local.dao.QuestionDao
import com.example.quizapp.data.local.dao.ScoreDao

import com.example.quizapp.data.local.entity.CategoryEntity
import com.example.quizapp.data.local.entity.GameResultEntity
import com.example.quizapp.data.local.entity.QuestionEntity
import com.example.quizapp.data.local.entity.ScoreEntity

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
