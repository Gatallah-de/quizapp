package com.example.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

import com.example.quizapp.data.local.entity.CategoryEntity

/**
 * Room data access object for the `categories` table.
 *
 * Accessed exclusively through [com.example.quizapp.data.repository.CategoryRepository].
 */
@Dao
interface CategoryDao {

    /** Inserts a single [category]. */
    @Insert
    suspend fun insertCategory(category: CategoryEntity)

    /** Inserts multiple [categories] at once (e.g. when seeding default data). */
    @Insert
    suspend fun insertCategories(categories: List<CategoryEntity>)

    /** Returns every stored category. */
    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>
}