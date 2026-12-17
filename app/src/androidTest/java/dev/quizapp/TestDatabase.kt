package dev.quizapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dev.quizapp.data.local.database.QuizDatabase
import dev.quizapp.data.local.database.SeedDatabaseCallback

/** The application context of the app under test. */
val appContext: Context get() = ApplicationProvider.getApplicationContext()

/** A fresh in-memory database; with [seed], filled by the app's real seed callback. */
fun inMemoryDatabase(seed: Boolean): QuizDatabase =
    Room.inMemoryDatabaseBuilder(appContext, QuizDatabase::class.java)
        .apply { if (seed) addCallback(SeedDatabaseCallback) }
        .build()

/** Resolves a string resource the way the app shows it in the current locale. */
fun str(id: Int, vararg args: Any): String = appContext.getString(id, *args)
