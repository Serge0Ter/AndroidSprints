package com.example.androidsprints.data.repository

import app.cash.turbine.test
import com.example.androidsprints.core.network.api.RecipeApiService
import com.example.androidsprints.data.database.RecipesDatabase
import com.example.androidsprints.data.database.dao.CategoryDao
import com.example.androidsprints.data.database.dao.RecipesDao
import com.example.androidsprints.data.database.entity.CategoryEntity
import com.example.androidsprints.data.model.CategoryDto
import com.example.androidsprints.data.model.IngredientDto
import com.example.androidsprints.data.model.RecipeDto
import com.example.androidsprints.data.model.toEntity
import io.mockk.Runs
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

class RecipesRepositoryImplTest {

    private val apiService = mockk<RecipeApiService>()
    private val database = mockk<RecipesDatabase>(relaxed = true)
    private val categoryDao = mockk<CategoryDao>()
    private val recipeDao = mockk<RecipesDao>()

    @Before
    fun setup() {
        every { database.categoryDao() } returns categoryDao
        every { database.recipesDao() } returns recipeDao
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `getCategories emits categories from database`() = runTest {
        val repository = RecipesRepositoryImpl(
            apiService,
            database,
            backgroundScope
        )
        every { categoryDao.getAllCategories() } returns flowOf(
            listOf(
                CategoryEntity(
                    id = 1,
                    name = "Завтраки",
                    description = "Утренние блюда",
                    imageUrl = "breakfast.jpg"
                )
            )
        )
        coEvery { apiService.getCategories() } throws IOException("Нет сети")
        coEvery { categoryDao.insertCategories(any()) } just Runs

        repository.getCategories().test {
            val categories = awaitItem()
            assertEquals(1, categories.size)
            assertEquals("Завтраки", categories[0].title)
            cancelAndIgnoreRemainingEvents()
            runCurrent()
            coVerify { apiService.getCategories() }
        }
    }

    @Test
    fun `getCategories saves fresh categories from api to database`() = runTest {
        val repository = RecipesRepositoryImpl(apiService, database, backgroundScope)
        val dto = CategoryDto(
            id = 1,
            title = "Завтраки",
            description = "Утренние блюда",
            imageUrl = "breakfast.jpg"
        )
        // 1. база отдаёт что-то (пусть пустой список — кэш пуст)
        every { categoryDao.getAllCategories() } returns flowOf(emptyList())

        // 2. сеть отвечает УСПЕШНО — вернуть список из одного CategoryDto
        coEvery { apiService.getCategories() } returns listOf(dto)

        // 3. база принимает запись
        coEvery { categoryDao.insertCategories(any()) } just Runs

        // 4. вызвать репозиторий и дождаться, пока фоновый launch отработает
        repository.getCategories().first()
        runCurrent()

        // 5. проверить, что в базу ушли правильные данные
        coVerify {
            categoryDao.insertCategories(
                listOf(
                    CategoryEntity(
                        id = 1,
                        name = "Завтраки",            // title из DTO → name в entity
                        description = "Утренние блюда",
                        imageUrl = "breakfast.jpg"
                    )
                )
            )
        }
    }

    @Test
    fun `getRecipesByCategory returns flow filtered by categoryId`() = runTest {
        val repository = RecipesRepositoryImpl(apiService, database, backgroundScope)
        val dto = RecipeDto(
            id = 1,
            title = "Pasta Carbonara",
            ingredients = listOf(
                IngredientDto("200", "г", "Паста")
            ),
            method = listOf("Отварить пасту", "Смешать с соусом"),
            imageUrl = "pasta.jpg"
        )
        // база отдаёт один рецепт — для категории 5
        every { recipeDao.getRecipesByCategory(5) } returns flowOf(
            listOf(
                dto.toEntity(5)
            )
        )

        coEvery { apiService.getRecipesByCategory(5) } throws IOException("Нет сети")
        coEvery { recipeDao.insertRecipes(any()) } just Runs

        repository.getRecipesByCategory(5).test {
            val recipes = awaitItem()
            assertEquals(1, recipes.size)
            assertEquals("Pasta Carbonara", recipes[0].title)
            cancelAndIgnoreRemainingEvents()
        }

        runCurrent()
        coVerify { apiService.getRecipesByCategory(5) }
    }
}