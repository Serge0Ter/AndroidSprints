@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.androidsprints.recipeapp.features.categories.presentation

import app.cash.turbine.test
import com.example.androidsprints.data.repository.RecipesRepository
import com.example.androidsprints.features.categories.presentation.CategoriesViewModel
import com.example.androidsprints.recipeapp.fixtures.CategoryTestFixtures.createCategoryDtoList
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okio.IOException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CategoriesViewModelTest {

    private val repository = mockk<RecipesRepository>()

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())

    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        clearAllMocks()
    }

    @Test
    fun `loads categories from repository`() = runTest {
        every { repository.getCategories() } returns flowOf(createCategoryDtoList())
        val viewModel = CategoriesViewModel(repository)
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(createCategoryDtoList().size, state.categories.size)
            assertFalse(state.isLoading)
            assertFalse(state.isError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `shows empty list when repository returns no data`() = runTest {
        every { repository.getCategories() } returns flowOf(emptyList())
        val viewModel = CategoriesViewModel(repository)
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.categories.isEmpty())
            assertFalse(state.isError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `shows error when repository throws`() = runTest {
        every { repository.getCategories() } returns flow { throw IOException("boom") }
        every { repository.getCategories() } returns flowOf(emptyList())
        val viewModel = CategoriesViewModel(repository)
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.categories.isEmpty())
            assertFalse(state.isError)
            assertTrue(state.isError)
            cancelAndIgnoreRemainingEvents()
        }
        verify(exactly = 1) { repository.getCategories() }
    }
}