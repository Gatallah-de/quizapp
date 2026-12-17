package com.example.quizapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A quiz question category (e.g. "Geography", "Science"), persisted in the `categories` table.
 *
 * @property id Auto-generated primary key. Leave at the default `0` when
 *   creating a new, not-yet-persisted category.
 * @property name Display name of the category.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String
)
