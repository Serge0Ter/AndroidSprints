package com.example.androidsprints.recipeapp.data.model

import com.example.androidsprints.core.utils.Constants
import com.example.androidsprints.features.recipes.presentation.model.toUiModel
import com.example.androidsprints.recipeapp.fixtures.RecipeTestFixtures.createRecipeDto
import junit.framework.TestCase.assertEquals
import org.junit.Test

class RecipeDtoTest {
    @Test
    fun `maps DTO to UI model correctly`() {
        val dto = createRecipeDto()
        val result = dto.toUiModel()
        assertEquals(1, result.id)
        assertEquals("Pasta Carbonara", result.title)
    }

    @Test
    fun `prepends base url to relative imageUrl`() {
        val dto = createRecipeDto(imageUrl = "pasta.jpg")
        val result = dto.toUiModel()
        assertEquals(Constants.IMAGES_BASE_URL + "pasta.jpg", result.imageUrl)
    }

    @Test
    fun `preserves full imageUrl starting with http`() {
        val dto = createRecipeDto(imageUrl = "https://example.com/pasta.jpg")
        val result = dto.toUiModel()
        assertEquals("https://example.com/pasta.jpg", result.imageUrl)
    }
}