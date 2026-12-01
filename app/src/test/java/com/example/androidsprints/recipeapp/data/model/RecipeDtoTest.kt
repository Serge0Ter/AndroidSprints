package com.example.androidsprints.recipeapp.data.model

import com.example.androidsprints.core.utils.Constants
import com.example.androidsprints.features.recipes.presentation.model.toUiModel
import com.example.androidsprints.recipeapp.fixtures.RecipeTestFixtures.createRecipeDtoList
import junit.framework.TestCase.assertEquals
import org.junit.Test

class RecipeDtoTest {
    @Test
    fun `maps DTO to UI model correctly`() {
        val dto = createRecipeDtoList(1)
        val result = dto.first().toUiModel()
        assertEquals(1, result.id)
        assertEquals("Pasta Carbonara", result.title)
    }

    @Test
    fun `prepends base url to relative imageUrl`() {
        val dto = createRecipeDtoList(1)
        val result = dto.first().toUiModel()
        assertEquals(Constants.IMAGES_BASE_URL + "pasta.jpg", result.imageUrl)
    }

    @Test
    fun `preserves full imageUrl starting with http`() {
        val dto = createRecipeDtoList(1)
        val result = dto.first().toUiModel()
        assertEquals(result.imageUrl, Constants.IMAGES_BASE_URL + "pasta.jpg")
    }
}