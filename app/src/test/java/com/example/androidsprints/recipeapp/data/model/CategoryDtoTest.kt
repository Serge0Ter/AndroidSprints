package com.example.androidsprints.recipeapp.data.model

import com.example.androidsprints.data.model.CategoryDto
import com.example.androidsprints.features.categories.presentation.model.toUiModel
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryDtoTest {
    @Test
    fun `converts DTO to UI model`() {
        val dto = CategoryDto(
            id = 1,
            title = "Завтраки",
            description = "Утренние блюда",
            imageUrl = "breakfast.jpg"
        )
        val result = dto.toUiModel()
        assertEquals("Завтраки", result.title)
    }

    @Test
    fun `mapper maps empty title correctly`() {
        val dto = CategoryDto(
            id = 1,
            title = "",
            description = "Утренние блюда",
            imageUrl = "breakfast.jpg"
        )
        val result = dto.toUiModel()
        assertEquals("Пустой заголовок", result.title)
    }

    @Test
    fun `mapper preserves very long description`() {
        val dto = CategoryDto(
            id = 1,
            title = "Завтраки",
            description = "Утренние блюда",
            imageUrl = "breakfast.jpg"
        )
        val result = dto.toUiModel()
        val head = "BEGIN"
        val tail = "END"
        val longDescription = head + "x".repeat(10_000) + tail
        assertEquals(longDescription, result.description)
    }
}