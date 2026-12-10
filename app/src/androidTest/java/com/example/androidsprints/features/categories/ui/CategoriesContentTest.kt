package com.example.androidsprints.features.categories.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.androidsprints.features.categories.presentation.CategoriesUiState
import com.example.androidsprints.features.categories.presentation.model.CategoryUiModel
import junit.framework.TestCase.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoriesContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun tesCategories(
        id: Int = 1,
        title: String = "Завтрак",
        description: String = "",
        imageUrl: String = ""
    ) = CategoryUiModel(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl
    )

    @Test
    fun showsLoadingState() {
        composeTestRule.setContent {
            CategoriesContent(
                uiState = CategoriesUiState(isLoading = true),
                onRetry = {},
                onCategoryClick = { _, _, _ -> },
            )
        }
        composeTestRule.onNodeWithTag("loading_indicator").assertIsDisplayed()
    }

    @Test
    fun displaysCategories() {
        composeTestRule.setContent {
            CategoriesContent(
                uiState = CategoriesUiState(
                    categories = listOf(tesCategories(title = "Завтраки"))
                ),
                onRetry = {},
                onCategoryClick = { _, _, _ -> },
            )
        }
        composeTestRule.onNodeWithText("ЗАВТРАКИ").assertIsDisplayed()
    }

    @Test
    fun clickingCategoryNavigatesToRecipes() {
        var clickedId: Int? = null
        composeTestRule.setContent {
            CategoriesContent(
                uiState = CategoriesUiState(categories = listOf(tesCategories(id = 42))),
                onRetry = {},
                onCategoryClick = { id, _, _ -> clickedId = id },
            )
        }
        composeTestRule.onNodeWithText("ЗАВТРАК").performClick()
        assertEquals("Клик по категории должен передать её id", 42, clickedId)
    }
}