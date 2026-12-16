@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.androidsprints.features.categories.presentation

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidsprints.core.network.api.RecipeApiService
import com.example.androidsprints.data.database.RecipesDatabase
import com.example.androidsprints.data.database.dao.CategoryDao
import com.example.androidsprints.data.database.entity.CategoryEntity
import com.example.androidsprints.data.model.CategoryDto
import com.example.androidsprints.data.repository.RecipesRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

@RunWith(AndroidJUnit4::class)
class RecipesRepositoryIntegrationTest {

    private lateinit var database: RecipesDatabase
    private lateinit var categoryDao: CategoryDao
    private val apiService = mockk<RecipeApiService>()
    private lateinit var repository: RecipesRepositoryImpl
    private lateinit var externalScope: CoroutineScope

    @Before
    fun setup() {
        externalScope = CoroutineScope(UnconfinedTestDispatcher())
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, RecipesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        categoryDao = database.categoryDao()
        repository = RecipesRepositoryImpl(
            apiService = apiService,
            database = database,
            externalScope = externalScope
        )
    }

    @After
    fun tearDown() {
        database.close()
        externalScope.cancel()
    }

    @Test
    fun savesDataToCacheAfterSuccessfulApiCall() = runTest {
        coEvery { apiService.getCategories() } returns listOf(
            CategoryDto(
                id = 1,
                title = "Завтраки",
                description = "Лёгкие",
                imageUrl = "breakfast.jpg"
            )
        )
        val loaded = withContext(Dispatchers.IO) {
            withTimeout(5_000.milliseconds) {
                repository.getCategories().first { it.isNotEmpty() }
            }
        }

        assertEquals(1, loaded.size)
        coVerify(exactly = 1) { apiService.getCategories() }
    }

    @Test
    fun returnsCachedDataWhenApiFails() = runTest {
        categoryDao.insertCategories(
            listOf(
                CategoryEntity(
                    id = 1,
                    name = "Завтраки",
                    description = "Лёгкие",
                    imageUrl = "breakfast.jpg"
                )
            )
        )
        coEvery { apiService.getCategories() } throws IOException("no network")

        val cached = repository.getCategories().first { it.isNotEmpty() }

        assertEquals(1, cached.size)
        assertEquals("Завтраки", cached.first().title)

        coVerify(exactly = 1) { apiService.getCategories() }
    }
}