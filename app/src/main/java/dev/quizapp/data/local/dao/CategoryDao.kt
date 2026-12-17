package dev.quizapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

import dev.quizapp.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room data access object for the `categories` table.
 *
 * Accessed exclusively through [dev.quizapp.data.repository.CategoryRepository].
 */
@Dao
interface CategoryDao {

    /** Emits every stored category now and again after each change to the table. */
    @Query("SELECT * FROM categories")
    fun observeAllCategories(): Flow<List<CategoryEntity>>
}