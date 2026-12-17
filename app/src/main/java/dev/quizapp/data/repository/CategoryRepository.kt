package dev.quizapp.data.repository

import dev.quizapp.data.local.dao.CategoryDao
import dev.quizapp.data.local.entity.CategoryEntity

/**
 * Mediates access to persisted [CategoryEntity] data.
 *
 * Acts as the single source of truth for question categories, sitting
 * between the ViewModels and the [CategoryDao].
 * Default categories are seeded once at database creation (see
 * [dev.quizapp.data.local.database.SeedDatabaseCallback]).
 *
 * @property categoryDao Room DAO used for the actual database access.
 */
class CategoryRepository(
    private val categoryDao: CategoryDao
) {

    /**
     * Returns all categories currently stored in the database.
     */
    suspend fun getAllCategories(): List<CategoryEntity> {
        return categoryDao.getAllCategories()
    }
}
