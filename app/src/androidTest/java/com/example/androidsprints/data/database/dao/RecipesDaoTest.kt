package com.example.androidsprints.data.database.dao

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidsprints.data.database.RecipesDatabase
import com.example.androidsprints.data.database.entity.CategoryEntity
import com.example.androidsprints.data.database.entity.RecipeEntity
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipesDaoTest {

    private lateinit var database: RecipesDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var recipeDao: RecipesDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, RecipesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        categoryDao = database.categoryDao()   // RecipesDatabase имеет categoryDao() и recipeDao()
        recipeDao = database.recipeDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertsAndRetrievesCategories() = runTest {
        val categories = listOf(
            CategoryEntity(id = 1, name = "Завтраки", description = "Лёгкие", imageUrl = ""),
            CategoryEntity(id = 2, name = "Обеды", description = "Основные", imageUrl = "")
        )

        categoryDao.insertCategories(categories)
        val retrieved = categoryDao.getAllCategories().first()  // Flow → .first()

        assertEquals(2, retrieved.size)
    }

    @Test
    fun insertReplacesDuplicateCategory() = runTest {
        val categories = listOf(
            CategoryEntity(id = 2, name = "Завтраки", description = "Лёгкие", imageUrl = ""),
            CategoryEntity(id = 2, name = "Обеды", description = "Основные", imageUrl = "")
        )

        categoryDao.insertCategories(categories)
        val retrieved = categoryDao.getAllCategories().first()  // Flow → .first()

        assertEquals(1, retrieved.size)
        assertEquals(2, retrieved[0].id)
    }

    @Test
    fun getRecipesByCategoryReturnsCorrectItems() = runTest {
        val recipes = listOf(
            RecipeEntity(
                id = 1,
                title = "Блины",
                categoryId = 1,
                ingredients = "",
                method = "",
                imageUrl = ""
            ),
            RecipeEntity(
                id = 2,
                title = "Борщ",
                categoryId = 2,
                ingredients = "",
                method = "",
                imageUrl = ""
            ),
        )
        categoryDao.insertCategories(
            listOf(
                CategoryEntity(id = 1, name = "Завтраки", description = "", imageUrl = ""),
                CategoryEntity(id = 2, name = "Обеды", description = "", imageUrl = "")
            )
        )
        recipeDao.insertRecipes(recipes)
        val retrieved = recipeDao.getRecipesByCategory(1).first()
        assertEquals(listOf(1), retrieved.map { it.id })
    }

    @Test
    fun emptyDatabaseReturnsEmptyList() = runTest {
        val retrieved = categoryDao.getAllCategories().first()
        assertTrue(retrieved.isEmpty())
    }
}