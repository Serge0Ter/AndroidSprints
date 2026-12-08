package com.example.androidsprints.recipeapp.features.recipes.presentetion

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.androidsprints.core.utils.NavArgs
import com.example.androidsprints.data.repository.RecipesRepository
import com.example.androidsprints.features.recipes.presentation.RecipesViewModel
import com.example.androidsprints.recipeapp.fixtures.RecipeTestFixtures.createRecipeDtoList
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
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

class RecipesViewModelTest {
    private val repository = mockk<RecipesRepository>()

    private fun createViewModel(
        categoryId: Int = 1,
        title: String = "Завтраки",
        imageUrl: String = ""
    ) = RecipesViewModel(
        savedStateHandle = SavedStateHandle(
            mapOf(
                NavArgs.CATEGORY_ID to categoryId,
                NavArgs.CATEGORY_TITLE to title,
                NavArgs.CATEGORY_IMAGE_URL to imageUrl
            )
        ),
        repository = repository
    )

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
    fun `loads recipes for category`() = runTest {
        every { repository.getRecipesByCategory(1) } returns flowOf(createRecipeDtoList())
        val viewModel = createViewModel(categoryId = 1, title = "Завтраки")
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.recipes.isNotEmpty())
            assertEquals(createRecipeDtoList().size, state.recipes.size)
            assertFalse(state.isLoading)
            assertFalse(state.isError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `state reflects category title from savedState`() = runTest {
        every { repository.getRecipesByCategory(1) } returns flowOf(createRecipeDtoList())
        val viewModel = createViewModel(categoryId = 1, title = "Завтраки")
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals("Завтраки", state.title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `shows error when repository throws`() = runTest {
        every { repository.getRecipesByCategory(1) } returns flow { throw IOException("boom") }
        val viewModel = createViewModel(categoryId = 1)
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.isError)
            assertFalse(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }
}