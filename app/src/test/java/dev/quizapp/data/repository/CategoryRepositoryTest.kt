package dev.quizapp.data.repository

import dev.quizapp.data.FakeCategoryDao
import dev.quizapp.data.local.SeedData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CategoryRepositoryTest {

    private lateinit var dao: FakeCategoryDao
    private lateinit var repository: CategoryRepository

    @Before
    fun setUp() {
        dao = FakeCategoryDao()
        repository = CategoryRepository(dao)
    }

    @Test
    fun `categoryExists matches case-insensitively`() = runTest {
        dao.insertCategories(SeedData.sampleCategories)

        assertTrue(repository.categoryExists("gEoGrAphY"))
        assertFalse(repository.categoryExists("Music"))
    }
}
