package com.example.quizapp.data.repository

import com.example.quizapp.data.local.dao.CategoryDao
import com.example.quizapp.data.local.entity.CategoryEntity

/**
 * Mediates access to persisted [CategoryEntity] data.
 *
 * Acts as the single source of truth for question categories, sitting
 * between the ViewModels and the [CategoryDao].
 * Default categories are seeded once at database creation (see
 * [com.example.quizapp.data.local.database.SeedDatabaseCallback]).
 *
 * @property categoryDao Room DAO used for the actual database access.
 */
class CategoryRepository(
    private val categoryDao: CategoryDao
) {

    /**
     * Inserts a single [category] into the database.
     */
    suspend fun insertCategory(category: CategoryEntity) {
        categoryDao.insertCategory(category)
    }

    /**
     * Returns all categories currently stored in the database.
     */
    suspend fun getAllCategories(): List<CategoryEntity> {
        return categoryDao.getAllCategories()
    }

    /**
     * Checks whether a category with the given [categoryName] already exists.
     *
     * The comparison is case-insensitive.
     *
     * @return `true` if a matching category is found, `false` otherwise.
     */
    suspend fun categoryExists(categoryName: String): Boolean {
        return categoryDao.getAllCategories().any {
            it.name.equals(categoryName, ignoreCase = true)
        }
    }
}
