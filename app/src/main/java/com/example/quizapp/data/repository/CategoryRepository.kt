package com.example.quizapp.data.repository

import com.example.quizapp.data.local.SeedData
import com.example.quizapp.data.local.dao.CategoryDao
import com.example.quizapp.data.local.entity.CategoryEntity

/**
 * Mediates access to persisted [CategoryEntity] data.
 *
 * Acts as the single source of truth for question categories, sitting
 * between the ViewModels and the [CategoryDao]. Also owns the logic for
 * seeding the database with default categories on first launch.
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

    /**
     * Ensures the database contains at least the default set of categories.
     *
     * If no categories are present yet, [SeedData.sampleCategories] is
     * inserted. Safe to call on every app start.
     *
     * @return the full list of categories after seeding (if it was needed).
     */
    suspend fun ensureSeeded(): List<CategoryEntity> {
        var categories = categoryDao.getAllCategories()
        if (categories.isEmpty()) {
            categoryDao.insertCategories(SeedData.sampleCategories)
            categories = categoryDao.getAllCategories()
        }
        return categories
    }
}
