package com.example.quizapp.data.local.database

import android.content.Context
import androidx.room.Room

/**
 * Provides a single, lazily-created, thread-safe [QuizDatabase] instance for
 * the whole app process (double-checked locking singleton).
 *
 * Used by every ViewModel factory to obtain repositories backed by the same
 * underlying database. Note: no migrations are defined, so
 * [androidx.room.RoomDatabase.Builder.fallbackToDestructiveMigration] means
 * a schema version bump wipes and recreates the local database rather than
 * migrating existing data.
 */
object DatabaseProvider {

    @Volatile
    private var INSTANCE: QuizDatabase? = null

    /**
     * Returns the shared [QuizDatabase] instance, creating it on first call.
     *
     * @param context any [Context]; only its application context is retained.
     */
    fun getDatabase(context: Context): QuizDatabase =
        INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                QuizDatabase::class.java,
                "quiz_database"
            )
                .fallbackToDestructiveMigration()
                .addCallback(SeedDatabaseCallback)
                .build()
                .also { INSTANCE = it }
        }
}
