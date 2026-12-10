package com.example.androidsprints.features.recipes.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.androidsprints.R
import com.example.androidsprints.features.recipes.presentation.model.IngredientUiModel
import com.example.androidsprints.features.recipes.presentation.model.RecipeUiModel
import com.example.androidsprints.features.recipes.presentation.model.RecipesUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecipesContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun testRecipe(
        id: Int = 1,
        title: String = "Паста",
        imageUrl: String = "",
        ingredients: List<IngredientUiModel> = emptyList(),
        method: List<String> = emptyList(),
        serving: Int = 2,
        isFavorite: Boolean = false
    ) = RecipeUiModel(id, title, imageUrl, ingredients, method, serving, isFavorite)

    @Test
    fun showsLoadingState() {
        composeTestRule.setContent {
            RecipesContent(
                uiState = RecipesUiState(isLoading = true),
                onRecipeClick = {},
                onRetry = {}
            )
        }
        composeTestRule.onNodeWithTag("loading_indicator").assertIsDisplayed()
    }

    @Test
    fun showsEmptyState() {
        composeTestRule.setContent {
            RecipesContent(
                uiState = RecipesUiState(),
                onRecipeClick = {},
                onRetry = {}
            )
        }
        composeTestRule.onNodeWithTag("empty_state").assertIsDisplayed()
    }

    @Test
    fun displaysRecipeList() {
        composeTestRule.setContent {
            RecipesContent(
                uiState = RecipesUiState(
                    recipes = listOf(testRecipe(title = "Паста"))
                ),
                onRecipeClick = {},
                onRetry = {}
            )
        }
        composeTestRule.onNodeWithText("ПАСТА").assertIsDisplayed()
    }

    @Test
    fun showsErrorState() {
        composeTestRule.setContent {
            RecipesContent(
                uiState = RecipesUiState(isError = true),
                onRecipeClick = {},
                onRetry = {}
            )
        }
        val expectedText = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.errorMessageRecipe)
        composeTestRule.onNodeWithTag("error_message").assertIsDisplayed()
        composeTestRule.onNodeWithText(expectedText).assertIsDisplayed()
    }
}