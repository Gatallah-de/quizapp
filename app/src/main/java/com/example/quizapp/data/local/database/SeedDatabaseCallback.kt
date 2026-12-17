package com.example.quizapp.data.local.database

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.quizapp.data.local.SeedData

/**
 * Inserts the sample categories and questions exactly once, when Room first
 * creates the database file.
 *
 * Room runs [onCreate] while opening the database, before any DAO query can
 * execute, so seeding here cannot race with the ViewModels' first reads, and
 * it never runs again: a user who deletes every question keeps an empty
 * question list. The sample questions can still be brought back on demand via
 * [com.example.quizapp.data.repository.QuestionRepository.restoreSeedQuestions].
 */
object SeedDatabaseCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        SeedData.sampleCategories.forEach { category ->
            db.insert("categories", SQLiteDatabase.CONFLICT_ABORT, ContentValues().apply {
                put("name", category.name)
            })
        }
        SeedData.sampleQuestions.forEach { q ->
            db.insert("questions", SQLiteDatabase.CONFLICT_ABORT, ContentValues().apply {
                put("question", q.question)
                put("optionA", q.optionA)
                put("optionB", q.optionB)
                put("optionC", q.optionC)
                put("optionD", q.optionD)
                put("correctAnswer", q.correctAnswer)
                put("category", q.category)
                put("difficulty", q.difficulty)
            })
        }
    }
}
